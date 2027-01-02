#include "OfflineRenderer.h"

#include <algorithm>
#include <cmath>
#include <cstdint>
#include <cstdio>
#include <string>

#include <samplerate.h>

#include "Loudness.h"
#include "LoudnessRange.h"
#include "MasterChain.h"
#include "WavWriter.h"

namespace ps {

// --- The music before the master chain, between the two passes ----------------------------

class OfflineRenderer::Store {
public:
    virtual ~Store() = default;
    virtual bool write(const float* frames, int n) = 0;
    virtual bool rewind() = 0;
    virtual int read(float* frames, int max) = 0;  // 0 at the end, -1 on an error
};

// A raw float file next to the WAV (a 3-minute song is 70 MB: never in memory).
class OfflineRenderer::FileStore : public Store {
public:
    explicit FileStore(std::string path) : path_(std::move(path)), file_(std::fopen(path_.c_str(), "w+b")) {}
    ~FileStore() override {
        if (file_) std::fclose(file_);
        std::remove(path_.c_str());
    }
    bool ok() const { return file_ != nullptr; }
    bool write(const float* frames, int n) override {
        return std::fwrite(frames, sizeof(float) * 2, static_cast<size_t>(n), file_) == static_cast<size_t>(n);
    }
    bool rewind() override { return std::fflush(file_) == 0 && std::fseek(file_, 0, SEEK_SET) == 0; }
    int read(float* frames, int max) override {
        const size_t n = std::fread(frames, sizeof(float) * 2, static_cast<size_t>(max), file_);
        return n == 0 && std::ferror(file_) ? -1 : static_cast<int>(n);
    }

private:
    std::string path_;
    std::FILE* file_;
};

// In memory (renderToBuffer): the mastered frames are written back over the ones already read.
class OfflineRenderer::MemoryStore : public Store {
public:
    explicit MemoryStore(std::vector<float>& data) : data_(data) {}
    bool write(const float* frames, int n) override {
        data_.insert(data_.end(), frames, frames + 2 * n);
        return true;
    }
    bool rewind() override {
        read_ = 0;
        return true;
    }
    int read(float* frames, int max) override {
        const size_t n = std::min(static_cast<size_t>(max), data_.size() / 2 - read_);
        std::copy(data_.begin() + static_cast<std::ptrdiff_t>(2 * read_), data_.begin() + static_cast<std::ptrdiff_t>(2 * (read_ + n)), frames);
        read_ += n;
        return static_cast<int>(n);
    }

private:
    std::vector<float>& data_;
    size_t read_ = 0;
};

// The last stage, whatever the passes: the fades (counted from the render's length cap), lot E's
// finish (a fade-in, the silence trimmed at either end, silence added after it), the resampling (44.1
// or 96 kHz), the report's meters, then the file or the buffer.
class OfflineRenderer::Output {
public:
    // `postCeilingDb` (dBTP; NaN: none): resampled, the file goes through a true-peak limiter again at its
    // own rate (lot E: a 44.1 or 96 kHz file of a mix limited at 48 kHz read up to 0.5 dB over the ceiling).
    Output(int engineRate, int outRate, int64_t frames, int64_t tailFrames, int64_t fadeOut, Sink sink, const Finish& finish = Finish{},
           float postCeilingDb = NAN)
        : total_(frames + tailFrames), sink_(std::move(sink)), ratio_(static_cast<double>(outRate) / engineRate), finish_(finish) {
        if (outRate != engineRate && std::isfinite(postCeilingDb)) {
            post_ = std::make_unique<MasterChain>();
            post_->setCeilingDb(postCeilingDb);
            post_->prepare(outRate);
            postL_.resize(static_cast<size_t>(4 * kBlock));
            postR_.resize(static_cast<size_t>(4 * kBlock));
            postOut_.resize(static_cast<size_t>(8 * kBlock));
        }
        // The tail's last half second fades out: a long reverb is not cut dead at the file's end
        // (with the automatic tail, only one still ringing at the cap gets there).
        fade_ = std::min<int64_t>(tailFrames, engineRate / 2);
        fadeOut_ = std::min(fadeOut, total_);
        fadeIn_ = std::clamp<int64_t>(finish.fadeInFrames, 0, std::max<int64_t>(0, total_ / 2));
        trimming_ = finish.trimStart;
        meter_.prepare(outRate);
        range_.prepare(outRate);
        if (outRate != engineRate) {
            int err = 0;
            src_ = src_new(SRC_SINC_BEST_QUALITY, 2, &err);
            resampled_.resize(static_cast<size_t>(2 * (static_cast<int>(kBlock * ratio_) + 64)));
        }
        staged_.resize(static_cast<size_t>(2 * kBlock));
    }
    ~Output() {
        if (src_) src_delete(src_);
    }
    Output(const Output&) = delete;
    Output& operator=(const Output&) = delete;

    bool write(float* out, int m) {
        // A requested fade-out takes the end of the file down to silence along a squared curve
        // (closer to how loudness is heard than a straight line). Gains never exceed 1: no clipping.
        for (int i = 0; i < m && (fade_ > 0 || fadeOut_ > 0); ++i) {
            const int64_t left = total_ - (done_ + i);
            if (left >= fade_ && left >= fadeOut_) continue;
            float g = 1.0f;
            if (left < fade_) g = static_cast<float>(left) / static_cast<float>(fade_);
            if (left < fadeOut_) {
                const float x = static_cast<float>(left) / static_cast<float>(fadeOut_);
                g = std::min(g, x * x);
            }
            out[2 * i] *= g;
            out[2 * i + 1] *= g;
        }
        done_ += m;
        if (!finish_.trimStart && !finish_.trimEnd && fadeIn_ == 0) return pass(out, m);
        // Lot E: frame by frame (the file's first sound, a fade-in from it, silence held back at the end).
        int staged = 0;
        for (int i = 0; i < m; ++i) {
            float l = out[2 * i], r = out[2 * i + 1];
            const bool silent = std::fabs(l) < kSilence && std::fabs(r) < kSilence;
            if (trimming_) {
                if (silent) continue;
                trimming_ = false;
            }
            if (inFaded_ < fadeIn_) {
                const float x = static_cast<float>(inFaded_++) / static_cast<float>(fadeIn_);
                l *= x * x;
                r *= x * x;
            }
            if (finish_.trimEnd) {
                if (silent) {
                    held_.push_back(l);
                    held_.push_back(r);
                    continue;
                }
                if (!held_.empty()) {
                    if (staged > 0 && !pass(staged_.data(), staged)) return false;
                    staged = 0;
                    if (!passAll(held_)) return false;
                    held_.clear();
                }
            }
            staged_[static_cast<size_t>(2 * staged)] = l;
            staged_[static_cast<size_t>(2 * staged + 1)] = r;
            ++staged;
        }
        return staged == 0 || pass(staged_.data(), staged);
    }
    bool finish() {
        // Silence held back at the end is the end trimmed (never written); then the silence asked for.
        if (!finish_.trimEnd && !held_.empty() && !passAll(held_)) return false;
        held_.clear();
        std::vector<float> zeros(static_cast<size_t>(2 * kBlock), 0.0f);
        for (int64_t left = finish_.endSilenceFrames; left > 0;) {
            const int n = static_cast<int>(std::min<int64_t>(kBlock, left));
            std::fill(zeros.begin(), zeros.end(), 0.0f);
            if (!pass(zeros.data(), n)) return false;
            left -= n;
        }
        if (src_ && !resample(nullptr, 0, true)) return false;
        // The post limiter's look-ahead: zeros push its last frames out.
        if (post_) {
            std::vector<float> zero(static_cast<size_t>(2 * kBlock), 0.0f);
            while (postFlushed_ < post_->latency()) {
                const int n = std::min(kBlock, post_->latency() - postFlushed_);
                postFlushed_ += n;
                if (!limitAndDeliver(zero.data(), n)) return false;
            }
        }
        return !failed_;
    }
    void report(Report& r) const {
        r.lufs = meter_.integratedLufs();
        r.truePeak = meter_.peakSinceReset();
        r.frames = written_;
        r.maxMomentary = range_.maxMomentary();
        r.maxShortTerm = range_.maxShortTerm();
        r.lra = range_.lra();
        r.correlation = range_.correlation();
        r.monoLufs = range_.monoLufs();
    }
    bool ok() const { return !failed_ && (src_ != nullptr || ratio_ == 1.0); }

private:
    bool passAll(std::vector<float>& frames) {
        for (size_t at = 0; at < frames.size(); at += 2 * kBlock) {
            const int n = static_cast<int>(std::min<size_t>(2 * kBlock, frames.size() - at) / 2);
            if (!pass(frames.data() + at, n)) return false;
        }
        return true;
    }
    bool pass(float* out, int m) {
        if (m <= 0) return !failed_;
        if (!src_) return deliver(out, m);
        return resample(out, m, false);
    }
    bool deliver(float* out, int m) {
        if (post_) return limitAndDeliver(out, m);
        return deliverNow(out, m);
    }
    // Through the post limiter, its latency dropped.
    bool limitAndDeliver(const float* in, int m) {
        for (int at = 0; at < m;) {
            const int n = std::min(m - at, static_cast<int>(postL_.size()));
            for (int i = 0; i < n; ++i) {
                postL_[static_cast<size_t>(i)] = in[2 * (at + i)];
                postR_[static_cast<size_t>(i)] = in[2 * (at + i) + 1];
            }
            post_->process(postL_.data(), postR_.data(), nullptr, n);
            const int first = std::min(n, post_->latency() - postSkip_);
            postSkip_ += first;
            int k = 0;
            for (int i = first; i < n; ++i, ++k) {
                postOut_[static_cast<size_t>(2 * k)] = postL_[static_cast<size_t>(i)];
                postOut_[static_cast<size_t>(2 * k + 1)] = postR_[static_cast<size_t>(i)];
            }
            if (k > 0 && !deliverNow(postOut_.data(), k)) return false;
            at += n;
        }
        return !failed_;
    }
    bool deliverNow(float* out, int m) {
        for (int i = 0; i < m; ++i) {
            meter_.add(out[2 * i], out[2 * i + 1]);
            range_.add(out[2 * i], out[2 * i + 1]);
        }
        written_ += m;
        if (!sink_(out, m)) failed_ = true;
        return !failed_;
    }
    bool resample(const float* in, int m, bool last) {
        SRC_DATA d{};
        d.data_in = in;
        d.input_frames = m;
        d.src_ratio = ratio_;
        d.end_of_input = last ? 1 : 0;
        do {
            d.data_out = resampled_.data();
            d.output_frames = static_cast<long>(resampled_.size() / 2);
            if (src_process(src_, &d) != 0) return false;
            if (d.output_frames_gen > 0 && !deliver(resampled_.data(), static_cast<int>(d.output_frames_gen))) return false;
            d.data_in += 2 * d.input_frames_used;
            d.input_frames -= d.input_frames_used;
        } while (d.input_frames > 0 || (last && d.output_frames_gen > 0));
        return true;
    }

    int64_t total_;
    int64_t fade_ = 0, fadeOut_ = 0;
    int64_t done_ = 0;     // frames received (the engine's rate)
    int64_t written_ = 0;  // frames delivered (the file's rate)
    Sink sink_;
    double ratio_;
    Finish finish_;
    int64_t fadeIn_ = 0, inFaded_ = 0;
    bool trimming_ = false;
    std::vector<float> held_;    // silent frames at the end so far (trimEnd)
    std::vector<float> staged_;  // one block's kept frames
    SRC_STATE* src_ = nullptr;
    std::vector<float> resampled_;
    LoudnessMeter meter_;
    LoudnessRange range_;
    bool failed_ = false;
    std::unique_ptr<MasterChain> post_;
    std::vector<float> postL_, postR_, postOut_;
    int postSkip_ = 0, postFlushed_ = 0;
};

// --- The renderer ---------------------------------------------------------------------------

namespace {
// The engine's mixer builds its pool of long effects in Engine's constructor: the size is set
// for that construction only (this thread, off the audio thread).
std::unique_ptr<Engine> makeEngine(int sampleRate, OfflineRenderer::Kind kind) {
    if (kind == OfflineRenderer::Kind::Preview) {
        LongFxPool::SizeScope light(LongFxPool::kPreview);
        return std::make_unique<Engine>(sampleRate);
    }
    return std::make_unique<Engine>(sampleRate);
}
}  // namespace

OfflineRenderer::OfflineRenderer(int sampleRate, Kind kind)
    : sampleRate_(sampleRate), kind_(kind), engine_(makeEngine(sampleRate, kind)), outRate_(sampleRate) {
    engine_->setCommandBudget(0);  // every command at once: the scheduled ones land on their frame
}

OfflineRenderer::~OfflineRenderer() {
    // Scheduled commands never reached (cancelled render) may still own references.
    for (size_t i = nextScheduled_; i < scheduled_.size(); ++i) {
        const Command& c = scheduled_[i].second;
        if (c.sample && c.sample->release()) delete c.sample;
        SoundFontPlayer::close(c.font);
        if (c.stems && c.stems->release()) delete c.stems;
    }
}

void OfflineRenderer::post(const Command& command) {
    if (scheduleAt_ >= 0) {
        // Keep the order: a later frame never runs before an earlier one already scheduled.
        const int64_t at = scheduled_.empty() ? scheduleAt_ : std::max(scheduleAt_, scheduled_.back().first);
        scheduled_.emplace_back(at, command);
        return;
    }
    postNow(command);
}

void OfflineRenderer::postNow(const Command& command) {
    while (!engine_->post(command)) {
        // Queue full: let the engine apply what it holds (zero frames rendered).
        engine_->process(nullptr, 0, 0, block_, 0, 2);
    }
}

void OfflineRenderer::postDue(int64_t frame) {
    while (nextScheduled_ < scheduled_.size() && scheduled_[nextScheduled_].first <= frame) {
        postNow(scheduled_[nextScheduled_].second);
        ++nextScheduled_;
    }
}

int64_t OfflineRenderer::nextDue() const {
    return nextScheduled_ < scheduled_.size() ? scheduled_[nextScheduled_].first : INT64_MAX;
}

void OfflineRenderer::renderSilent(int frames) {
    for (int done = 0; done < frames; done += kBlock) {
        engine_->process(nullptr, 0, 0, block_, std::min(kBlock, frames - done), 2);
    }
}

OfflineRenderer::Result OfflineRenderer::renderEngine(int64_t frames, int64_t tailFrames, const Sink& sink, float progressTo) {
    // Let parameter smoothers reach the project's settings before the first beat.
    renderSilent(sampleRate_ / 10);
    engine_->mixer().settle();
    postNow({CommandType::SetTransport, 1.0f, 0});

    const int64_t total = frames + tailFrames;
    int64_t quiet = 0;  // frames in a row under -90 dBFS, in the tail
    // The master chain's look-ahead delays the output: the file drops its first frames, so that it
    // starts on the song's first frame (a hit on step 0 is on frame 0, as on the grid). The engine
    // runs in the same blocks as without it: the same sound as live, sample for sample.
    const int64_t skip = engine_->mixer().outputLatency();
    for (int64_t at = 0; at < total + skip;) {  // `at`: the engine's frame
        if (cancelled_.load(std::memory_order_relaxed)) return Result::Cancelled;
        // Stop exactly at the end of the loop, then render the tail.
        int n = static_cast<int>(std::min<int64_t>(kBlock, total + skip - at));
        if (at < frames) n = static_cast<int>(std::min<int64_t>(n, frames - at));
        // Scheduled commands land on their exact frame: the block stops there.
        postDue(at);
        n = static_cast<int>(std::min<int64_t>(n, std::max<int64_t>(1, nextDue() - at)));
        if (at == frames) postNow({CommandType::SetTransport, 0.0f, 0, 1});
        engine_->process(nullptr, 0, 0, block_, n, 2);
        const int first = static_cast<int>(std::clamp<int64_t>(skip - at, 0, n));
        if (first == n) {
            at += n;
            continue;
        }
        float* out = block_ + 2 * first;
        const int m = n - first;
        const int64_t done = at + first - skip;  // the file's frame of out[0]
        // The automatic tail ends on the frame where the output has been quiet long enough.
        int keep = m;
        bool ended = false;
        if (autoTail_ && done + m > frames) {
            auto& mixer = engine_->mixer();
            const int64_t window = sampleRate_ / 5 + (mixer.echoInUse() ? static_cast<int64_t>(mixer.echoFrames()) : 0);
            for (int i = static_cast<int>(std::max<int64_t>(0, frames - done)); i < m; ++i) {
                const bool silent = std::fabs(out[2 * i]) < kSilence && std::fabs(out[2 * i + 1]) < kSilence;
                quiet = silent ? quiet + 1 : 0;
                if (quiet >= window) {
                    keep = i + 1;
                    ended = true;
                    break;
                }
            }
        }
        // Lot E: a part or a selection keeps the song's frames from its start on.
        const int drop = static_cast<int>(std::clamp<int64_t>(finish_.rangeStart - done, 0, keep));
        if (keep > drop && !sink(out + 2 * drop, keep - drop)) return Result::IoError;
        at += first + keep;
        if (ended) break;
        progress_.store(progressTo * static_cast<float>(done + keep) / static_cast<float>(total), std::memory_order_relaxed);
    }
    return Result::Ok;
}

OfflineRenderer::Result OfflineRenderer::masterPass(Store& store, float driveDb, const Sink& sink, float progressFrom, float progressTo,
                                                    double* lufs, double* loud) {
    if (!store.rewind()) return Result::IoError;
    // A chain like the engine's (its ceiling), fresh, at a held drive.
    auto chain = std::make_unique<MasterChain>();
    chain->setCeilingDb(engine_->mixer().masterChain().ceilingDb());
    // Mix version 3: its low cut at 25 Hz (an export sounds as the song plays).
    chain->setLowCut(engine_->mixer().masterChain().lowCut());
    chain->prepare(sampleRate_);
    // Lot E: the limiter as the user set it.
    chain->setLimiterAttack(engine_->mixer().masterChain().limiterAttack());
    chain->setLimiterRelease(engine_->mixer().masterChain().limiterRelease());
    chain->holdDrive(driveDb);
    const int latency = chain->latency();
    std::vector<float> buf(2 * kBlock), l(kBlock), r(kBlock);
    std::unique_ptr<LoudPartMeter> loudMeter;
    if (loud) {
        loudMeter = std::make_unique<LoudPartMeter>();
        loudMeter->prepare(sampleRate_);
    }
    int64_t read = 0, skipped = 0, flushed = 0;
    // Progress: the frames read, against the stored length (known to the caller through `read`).
    for (;;) {
        if (cancelled_.load(std::memory_order_relaxed)) return Result::Cancelled;
        int n = store.read(buf.data(), kBlock);
        if (n < 0) return Result::IoError;
        if (n == 0) {
            // The end: zeros push the last frames out of the look-ahead.
            if (flushed >= latency) break;
            n = static_cast<int>(std::min<int64_t>(kBlock, latency - flushed));
            std::fill(buf.begin(), buf.begin() + 2 * n, 0.0f);
            flushed += n;
        } else {
            read += n;
        }
        for (int i = 0; i < n; ++i) {
            l[static_cast<size_t>(i)] = buf[static_cast<size_t>(2 * i)];
            r[static_cast<size_t>(i)] = buf[static_cast<size_t>(2 * i + 1)];
        }
        chain->process(l.data(), r.data(), nullptr, n);
        const int first = static_cast<int>(std::clamp<int64_t>(latency - skipped, 0, n));
        skipped += first;
        for (int i = first; i < n; ++i) {
            buf[static_cast<size_t>(2 * (i - first))] = l[static_cast<size_t>(i)];
            buf[static_cast<size_t>(2 * (i - first) + 1)] = r[static_cast<size_t>(i)];
            if (loudMeter) loudMeter->add(l[static_cast<size_t>(i)], r[static_cast<size_t>(i)]);
        }
        if (n > first && !sink(buf.data(), n - first)) return Result::IoError;
        const float done = std::min(1.0f, static_cast<float>(read) / static_cast<float>(std::max<int64_t>(1, report_.frames)));
        progress_.store(progressFrom + (progressTo - progressFrom) * done, std::memory_order_relaxed);
    }
    if (lufs) *lufs = chain->meter().integratedLufs();
    if (loud) *loud = loudMeter->lufs();
    return Result::Ok;
}

OfflineRenderer::Result OfflineRenderer::render(int64_t frames, int64_t tailFrames, const std::function<std::unique_ptr<Store>()>& makeStore,
                                                Output& output) {
    progress_.store(0.0f, std::memory_order_relaxed);
    report_ = Report{};
    // The commands posted so far applied (zero frames rendered): the master's target is known.
    engine_->process(nullptr, 0, 0, block_, 0, 2);
    auto& mixer = engine_->mixer();
    MasterChain& live = mixer.masterChain();
    Result result = Result::Ok;
    if (!live.targetActive()) {
        mixer.setMasterChainBypass(false);
        result = renderEngine(frames, tailFrames, [&output](float* p, int n) { return output.write(p, n); }, 1.0f);
        report_.driveDb = 0.0f;
    } else {
        // 1. The music, before the master chain, and its loudness (S5: its loud part's too).
        auto store = makeStore();
        if (!store) return Result::IoError;
        const bool drop = live.mode() == MasterChain::Mode::Drop;
        LoudnessMeter music;
        music.prepare(sampleRate_);
        std::unique_ptr<LoudPartMeter> musicLoud;
        if (drop) {
            musicLoud = std::make_unique<LoudPartMeter>();
            musicLoud->prepare(sampleRate_);
        }
        int64_t stored = 0;
        mixer.setMasterChainBypass(true);
        result = renderEngine(frames, tailFrames, [&](float* p, int n) {
            for (int i = 0; i < n; ++i) music.add(p[2 * i], p[2 * i + 1]);
            if (musicLoud) {
                for (int i = 0; i < n; ++i) musicLoud->add(p[2 * i], p[2 * i + 1]);
            }
            stored += n;
            return store->write(p, n);
        }, 0.8f);
        mixer.setMasterChainBypass(false);
        if (result != Result::Ok) return result;
        report_.frames = stored;  // the passes' progress counts against it
        report_.targetLufs = live.target();
        if (drop) {
            report_.mode = 1;
            report_.musicLufs = music.integratedLufs();
            report_.musicLoudLufs = musicLoud->lufs();
            float drive = 0.0f;
            // S6 (G6): an M4A (its ceiling under the WAV's, SetMaster 9) may take that much more off its
            // loud part: what the codec's headroom costs comes off the peaks, not off its loudness.
            // At most 1 dB (the WAV's -1 dBTP over the codec's -2): a retry at a lower ceiling (M4aGuard)
            // must not crush the loud part harder.
            const double extra = std::isfinite(live.driveCeilingDb()) ? std::clamp(double(live.driveCeilingDb()) - live.ceilingDb(), 0.0, 1.0) : 0.0;
            if ((result = dropDrive(*store, report_.musicLoudLufs, live.target(), drive, extra)) != Result::Ok) return result;
            double lufs = 0.0, loud = 0.0;
            result = masterPass(*store, drive, [&output](float* p, int n) { return output.write(p, n); }, 0.95f, 1.0f, &lufs, &loud);
            if (result != Result::Ok) return result;
            report_.driveDb = drive;
            report_.loudLufs = loud;
            report_.lossDb = report_.musicLoudLufs > -999.0 && loud > -999.0
                                 ? static_cast<float>(std::max(0.0, report_.musicLoudLufs + drive - loud)) : 0.0f;
            // An M4A's: the loss as its WAV would have it (the codec's own headroom is not the mix's).
            if (extra > 0.0) report_.lossDb = static_cast<float>(std::max(0.0, double(report_.lossDb) - extra));
            if (!output.finish()) return Result::IoError;
            output.report(report_);
            progress_.store(1.0f, std::memory_order_relaxed);
            return Result::Ok;
        }
        // 2. The drive: from the music's loudness, corrected by what the chain takes off (its
        // loudness bends as it is pushed): two measured tries at most, then the secant.
        const double target = live.target(), pre = music.integratedLufs();
        report_.musicLufs = pre;
        auto clampDrive = [](double d) { return std::clamp(d, double(MasterChain::kMinDriveDb), double(MasterChain::kMaxDriveDb)); };
        double drive = 0.0;
        if (pre > GatedLoudness::kGateAbs) {
            const auto measure = [&](double d, float from, float to, double& lufs) {
                return masterPass(*store, static_cast<float>(d), [](float*, int) { return true; }, from, to, &lufs);
            };
            // Lot E: an M4A's limiter sits under its WAV's ceiling (SetMaster 9): the codec's headroom (1 dB
            // at most) comes off the peaks, as in the Drop mode, not off the loudness asked.
            const double maxLoss = MasterChain::kMaxLossDb +
                                   (std::isfinite(live.driveCeilingDb()) ? std::clamp(double(live.driveCeilingDb()) - live.ceilingDb(), 0.0, 1.0) : 0.0);
            // What the chain takes off the driven music (LU): past kMaxLossDb it only squashes.
            const auto loss = [pre](double d, double l) { return pre + d - l; };
            const double d0 = clampDrive(target - pre);
            double l0 = 0.0, l1 = 0.0;
            if ((result = measure(d0, 0.8f, 0.875f, l0)) != Result::Ok) return result;
            drive = d0;
            if (std::fabs(l0 - target) > 0.1 && !(l0 < target && loss(d0, l0) >= maxLoss)) {
                const double d1 = clampDrive(d0 + (target - l0));
                if ((result = measure(d1, 0.875f, 0.95f, l1)) != Result::Ok) return result;
                drive = d1;
                if (std::fabs(l1 - target) > 0.1) {
                    const double slope = d1 != d0 ? (l1 - l0) / (d1 - d0) : 0.0;
                    double d2 = d1 + (target - l1) / (slope > 0.05 ? slope : 1.0);
                    // Louder only while the chain gives loudness for its reduction.
                    const double lossSlope = 1.0 - slope;
                    if (d2 > d1 && lossSlope > 0.05) d2 = std::min(d2, d1 + (maxLoss - loss(d1, l1)) / lossSlope);
                    drive = clampDrive(d2);
                }
            }
        }
        // 3. The master chain at that drive, into the file.
        double finalLufs = 0.0;
        result = masterPass(*store, static_cast<float>(drive), [&output](float* p, int n) { return output.write(p, n); }, 0.95f, 1.0f, &finalLufs);
        report_.driveDb = static_cast<float>(drive);
        if (pre > GatedLoudness::kGateAbs && finalLufs > GatedLoudness::kGateAbs) report_.lossDb = static_cast<float>(std::max(0.0, pre + drive - finalLufs));
    }
    if (result != Result::Ok) return result;
    if (!output.finish()) return Result::IoError;
    output.report(report_);
    progress_.store(1.0f, std::memory_order_relaxed);
    return Result::Ok;
}

OfflineRenderer::Result OfflineRenderer::dropDrive(Store& store, double preLoud, double target, float& drive, double extraLoss) {
    // S5: the drive that brings the loud part (the Drop) to the target, the clipper and the limiter
    // taking at most kMaxLossDropDb off it there: measured passes of the chain alone (at most four),
    // each next try by the secant of what the last two gave. Kept: the measured try nearest the
    // target within the cap (a song whose sounds cannot be that loud stays under its target).
    drive = 0.0f;
    if (!(preLoud > LoudPart::kGateAbs)) return Result::Ok;
    const double kMax = MasterChain::kMaxLossDropDb + std::max(0.0, extraLoss);
    constexpr double kSlack = 0.05;  // the cap's tolerance (LU)
    auto clampDrive = [](double d) { return std::clamp(d, double(MasterChain::kMinDriveDb), double(MasterChain::kMaxDriveDb)); };
    struct Try {
        double d, loud, loss;
    };
    std::array<Try, 4> tries{};
    int count = 0;
    double d = clampDrive(target - preLoud);
    for (int k = 0; k < 4; ++k) {
        double lufs = 0.0, loud = 0.0;
        const float from = 0.8f + 0.0375f * k, to = from + 0.0375f;
        const Result r = masterPass(store, static_cast<float>(d), [](float*, int) { return true; }, from, to, &lufs, &loud);
        if (r != Result::Ok) return r;
        const Try t{d, loud, preLoud + d - loud};
        tries[static_cast<size_t>(count++)] = t;
        const bool met = std::fabs(t.loud - target) <= 0.1;
        if (met && t.loss <= kMax + kSlack) break;
        double next;
        if (t.loss > kMax + kSlack || (t.loud < target && t.loss >= kMax - kSlack)) {
            // At the cap: the drive whose loss is just under it.
            double lossSlope = 0.7;  // LU of loss per dB of drive, past the knee (a first guess)
            if (count >= 2) {
                const Try& a = tries[static_cast<size_t>(count - 2)];
                if (std::fabs(t.d - a.d) > 1e-3) lossSlope = std::clamp((t.loss - a.loss) / (t.d - a.d), 0.2, 1.0);
            }
            next = t.d + (kMax - 0.5 * kSlack - t.loss) / lossSlope;
            if (t.loud < target) next = std::min(next, t.d + (target - t.loud));
        } else {
            double slope = 1.0;  // LU of output per dB of drive
            if (count >= 2) {
                const Try& a = tries[static_cast<size_t>(count - 2)];
                if (std::fabs(t.d - a.d) > 1e-3) slope = std::clamp((t.loud - a.loud) / (t.d - a.d), 0.05, 1.0);
            }
            next = t.d + (target - t.loud) / slope;
            // Louder only as far as the cap allows (the loss grows by 1 - slope per dB).
            if (next > t.d && 1.0 - slope > 0.05) next = std::min(next, t.d + (kMax - 0.5 * kSlack - t.loss) / (1.0 - slope));
        }
        next = clampDrive(next);
        if (std::fabs(next - t.d) < 0.02) break;
        d = next;
    }
    // The measured try nearest the target within the cap; none (a mix far too dense): the last
    // secant's guess under the cap.
    int best = -1;
    for (int k = 0; k < count; ++k) {
        const Try& t = tries[static_cast<size_t>(k)];
        if (t.loss > kMax + kSlack) continue;
        if (best < 0 || std::fabs(t.loud - target) < std::fabs(tries[static_cast<size_t>(best)].loud - target) - 1e-6) best = k;
    }
    drive = static_cast<float>(best >= 0 ? tries[static_cast<size_t>(best)].d : d);
    if (best < 0) {
        const Try& t = tries[static_cast<size_t>(count - 1)];
        drive = static_cast<float>(clampDrive(t.d - (t.loss - kMax) / 0.7));
    }
    return Result::Ok;
}

OfflineRenderer::Result OfflineRenderer::renderToWav(const char* path, int64_t frames, int64_t tailFrames) {
    WavWriter wav;
    wav.setNoiseShaping(finish_.noiseShaping);
    if (!wav.openBits(path, outRate_, 2, bits_)) return Result::IoError;
    // The commands so far applied: the master's limiter and ceiling are known (resampled files are limited again).
    engine_->process(nullptr, 0, 0, block_, 0, 2);
    const MasterChain& mc = engine_->mixer().masterChain();
    const float postCeiling = outRate_ != sampleRate_ && mc.limiterOn() ? mc.ceilingDb() : NAN;
    Output output(sampleRate_, outRate_, kept(frames), tailFrames, fadeOut_, [&wav](float* b, int n) { return wav.write(b, n); }, finish_, postCeiling);
    if (!output.ok()) return Result::IoError;
    const std::string temp = std::string(path) + ".premaster";
    const Result r = render(frames, tailFrames, [&temp]() -> std::unique_ptr<Store> {
        auto store = std::make_unique<FileStore>(temp);
        if (!store->ok()) return nullptr;
        return store;
    }, output);
    report_.sampleRate = outRate_;
    const bool closed = wav.close();
    if (r != Result::Ok) return r;
    return closed ? Result::Ok : Result::IoError;
}

std::vector<float> OfflineRenderer::renderToBuffer(int64_t frames, int64_t tailFrames, bool mono) {
    std::vector<float> out;
    out.reserve(static_cast<size_t>((frames + tailFrames) * (mono ? 1 : 2)));
    // Two passes: the music is kept in `out` (stereo, the chain reads it again), and the mastered
    // frames are written back over it (never ahead of what the chain has read); mono, it is folded
    // down at the end. One pass, mono: each frame folded as it comes.
    bool stored = false;
    size_t written = 0;
    Output output(sampleRate_, sampleRate_, kept(frames), tailFrames, fadeOut_, [&out, &stored, &written, mono](float* b, int n) {
        if (stored) {
            // Lot E's silence after the end goes past what was stored.
            if (written + static_cast<size_t>(2 * n) > out.size()) out.resize(written + static_cast<size_t>(2 * n));
            std::copy(b, b + 2 * n, out.begin() + static_cast<std::ptrdiff_t>(written));
            written += static_cast<size_t>(2 * n);
        } else if (mono) {
            for (int i = 0; i < n; ++i) out.push_back(0.5f * (b[2 * i] + b[2 * i + 1]));
            written += static_cast<size_t>(n);
        } else {
            out.insert(out.end(), b, b + n * 2);
            written += static_cast<size_t>(2 * n);
        }
        return true;
    }, finish_);
    const Result r = render(frames, tailFrames, [&out, &stored]() -> std::unique_ptr<Store> {
        stored = true;
        return std::make_unique<MemoryStore>(out);
    }, output);
    report_.sampleRate = sampleRate_;
    if (r != Result::Ok) {
        out.clear();
        return out;
    }
    out.resize(written);
    if (mono && stored) {
        const size_t n = written / 2;
        for (size_t i = 0; i < n; ++i) out[i] = 0.5f * (out[2 * i] + out[2 * i + 1]);
        out.resize(n);
        out.shrink_to_fit();
    }
    return out;
}

OfflineRenderer::Result OfflineRenderer::renderForReport(int64_t frames, int64_t tailFrames) {
    std::vector<float> music;
    Output output(sampleRate_, sampleRate_, kept(frames), tailFrames, fadeOut_, [](float*, int) { return true; }, finish_);
    const Result r = render(frames, tailFrames, [&music, frames, tailFrames]() -> std::unique_ptr<Store> {
        music.reserve(static_cast<size_t>((frames + tailFrames) * 2));
        return std::make_unique<MemoryStore>(music);
    }, output);
    report_.sampleRate = sampleRate_;
    return r;
}

}  // namespace ps
