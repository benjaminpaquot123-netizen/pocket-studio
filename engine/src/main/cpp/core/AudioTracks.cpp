#include "AudioTracks.h"

#include <cmath>
#include <cstdlib>

namespace ps {

namespace {
// The softest volume a clip glides to: a volume pulled to nothing ends there, then is exactly zero.
constexpr float kSoftest = 1e-7f;

// A pass on its way out: it fades over `declick`; one still waiting for its frame (the clip shifted
// later) never made a sound, it is forgotten (it would start after a stop).
template <typename Voice>
void letGo(Voice& v, int declick) {
    if (!v.sample) return;
    if (v.due > 0) {
        v = Voice{};
    } else if (v.fade == 0) {
        v.fade = declick;
    }
}

// The seconds a frozen track goes on after its song, as its last frames say them (Freeze.TAIL_MARK, far under what is
// heard), 0 for any other sound. By their ratios: a frozen sound made louder or softer still says them.
int markedSeconds(const Sample& s) {
    constexpr int kMark[] = {3, 1, 4, 1, 5, 9, 2, 6}, kCount = 8;
    if (s.frames() <= kCount) return 0;
    const int64_t step = s.channels();
    const float* d = s.data() + (s.frames() - 1 - kCount) * step;
    const float unit = d[step];
    if (unit == 0.0f) return 0;
    for (int i = 0; i < kCount; ++i) {
        if (!(std::fabs(d[i * step] / unit - static_cast<float>(kMark[i])) < 0.001f)) return 0;
    }
    const float seconds = d[kCount * step] / unit;
    if (!(seconds > 0.5f && seconds < 8.5f)) return 0;
    const int whole = static_cast<int>(seconds + 0.5f);
    return std::fabs(seconds - static_cast<float>(whole)) < 0.001f ? whole : 0;
}

// Whether what is left of `s` past the song's end is a frozen track's tail (P-33, S-86-8). « Geler la piste » says at the
// end of the sound how many seconds it left there (markedSeconds): half a second around that many, wherever the clip
// starts (cut at its start, the rest of the cut is in `offset`); a song made shorter since is a bar away at least.
// A sound frozen before that has no mark: one second, from the song's start. The song ends inside a block (256 frames at
// most), all of it still to play here. A clip moved by `offset` frames has that much more left.
bool frozenTail(const Sample& s, int64_t pos, int start, int offset, int declick) {
    const int64_t second = int64_t{declick} * 200;  // the declick lasts 5 ms
    const int64_t left = s.frames() - pos - offset;
    if (const int seconds = markedSeconds(s)) return std::llabs(left - seconds * second) < second / 2;
    return start == 0 && left >= second - 64 && left <= second + 256 + 64;
}
}  // namespace

AudioTracks::~AudioTracks() {
    for (auto& t : tracks_) {
        if (t.sample && t.sample->release()) delete t.sample;
        if (t.held && t.held->release()) delete t.held;
        t.sample = t.held = nullptr;
    }
    collectGarbage();
}

void AudioTracks::releaseHeld(Track& t) {
    if (!t.held) return;
    if (t.voice.sample == t.held) t.voice = Voice{};
    for (Voice& v : t.tails) {
        if (v.sample == t.held) v = Voice{};
    }
    retire(t.held);
    t.held = nullptr;
}

void AudioTracks::fadeAway(Track& t) {
    letGo(t.voice, declick_);
    if (!t.voice.sample) return;
    Voice* to = &t.tails[0];
    for (Voice& v : t.tails) {
        if (!v.sample) {
            to = &v;
            break;
        }
        if (to->sample && v.fade < to->fade) to = &v;
    }
    *to = t.voice;
    t.voice = Voice{};
}

void AudioTracks::retire(Sample* s) {
    if (s && s->release() && !retired_.push(s)) {
        // Queue full (64 releases without a collection): leak rather than free here.
    }
}

void AudioTracks::collectGarbage() {
    Sample* s = nullptr;
    while (retired_.pop(s)) delete s;
}

void AudioTracks::install(int track, Sample* sample, bool refit, double steps, double stepFrames) {
    if (track < 0 || track >= kTracks) {
        retire(sample);
        return;
    }
    Track& t = tracks_[static_cast<size_t>(track)];
    if (sample == t.sample) {  // the same clip again (resync, undo): keep playing
        retire(sample);
        return;
    }
    const Voice was = t.voice;
    // A clip replaced before (still fading): cut now, it is let go.
    releaseHeld(t);
    // The sounding pass fades out over the declick (audit 13: it was cut, a click), the old clip
    // held until it is done; render() lets it go then.
    fadeAway(t);
    if (t.sample && t.tailOf(t.sample)) {
        t.held = t.sample;
    } else {
        retire(t.sample);
    }
    t.sample = sample;
    t.resync = true;  // a song clip replaced while the song plays picks up where the song is
    // A loop refitted to a new tempo: the transport's place in its pass, in the new copy (made for
    // the tempo playing now), faded in.
    if (refit && sample && !t.song && was.sample && was.fade == 0 && was.due == 0 && was.sample->frames() > 0) {
        const double at = stepFrames > 1.0 ? (steps - was.zero) * stepFrames
                                            : static_cast<double>(was.pos) * static_cast<double>(sample->frames()) / static_cast<double>(was.sample->frames());
        const auto pos = static_cast<int64_t>(std::llround(at));
        if (pos >= 0 && pos < sample->frames()) t.voice = Voice{sample, pos, 0, 0, declick_, was.zero};
    }
}

void AudioTracks::setParam(int track, int param, float value) {
    if (track < 0 || track >= kTracks || !std::isfinite(value)) return;
    Track& t = tracks_[static_cast<size_t>(track)];
    switch (param) {
        case Start: {
            const int start = std::clamp(static_cast<int>(std::lround(value)), 0, 65535);
            if (start != t.start && t.song) t.resync = true;
            t.start = start;
            break;
        }
        case LoopSteps: t.loopSteps = std::clamp(static_cast<int>(std::lround(value)), 0, 4096); break;
        case Gain: {
            const float gain = std::clamp(value, 0.0f, 4.0f);
            if (!t.voice.sample && !t.tails[0].sample && !t.tails[1].sample) {
                t.gain = gain;
                break;
            }
            // Turned while it sounds: the level takes up the difference, and render() brings it
            // back to its place (a jump of the volume clicked).
            const float next = std::max(gain, kSoftest);
            t.level *= t.gain / next;
            t.gain = next;
            break;
        }
        case FadeIn: t.fadeIn = std::clamp(static_cast<int>(value), 0, 48000 * 10); break;
        case FadeOut: t.fadeOut = std::clamp(static_cast<int>(value), 0, 48000 * 10); break;
        case Song: {
            const bool song = value > 0.5f;
            if (song == t.song) break;
            t.song = song;
            t.resync = true;
            t.level = t.on ? 1.0f : 0.0f;
            // What played in the other mode fades: the clip starts again from its new anchor.
            letGo(t.voice, declick_);
            break;
        }
        case Offset: {
            const int frames = std::clamp(static_cast<int>(std::lround(value)), -kMaxOffset, kMaxOffset);
            if (frames != t.offset && t.song) t.resync = true;
            t.offset = frames;
            break;
        }
        default: break;
    }
}

void AudioTracks::setOn(int track, bool on) {
    if (track < 0 || track >= kTracks) return;
    Track& t = tracks_[static_cast<size_t>(track)];
    t.on = on;
    // A song clip keeps its place: it only goes quiet (render() ramps its level).
    if (t.song) return;
    if (!on) letGo(t.voice, declick_);
}

void AudioTracks::songJump() {
    for (auto& t : tracks_) {
        if (!t.song) continue;
        t.resync = true;
        t.ringing = false;
        letGo(t.voice, declick_);
    }
}

// Whether a start at frame `at` of `s` makes no click of its own: its first frame is next to nothing (under
// -60 dB, or 30 dB under the sound of the declick to come: a wave that crosses zero does not leap), or
// it is the take's own attack, out of a silence (about a millisecond, or since the last sound cut
// there). The declick would only take that attack away (P-33, S-n1-1).
// Bounded: the audio thread calls it.
bool AudioTracks::quietFrom(const Sample& s, int64_t at) const {
    const int ch = s.channels();
    const float* d = s.data();
    // The loudest value of the frames [from, to).
    const auto peak = [&](int64_t from, int64_t to) {
        float p = 0.0f;
        for (int64_t i = std::max<int64_t>(0, from) * ch; i < std::min(to, s.frames()) * ch; ++i) p = std::max(p, std::fabs(d[i]));
        return p;
    };
    const float quiet = std::max(0.001f, 0.03f * peak(at, at + declick_));
    return peak(at, at + 1) < quiet || peak(at - std::max(1, declick_ / 5), at) < quiet;
}

// The clip `pos` frames past its step (before the offset) starts sounding `offset` frames into the block.
void AudioTracks::startVoice(Track& t, int offset, int64_t pos, double zero) {
    // The previous pass, if still sounding, fades out under the new one.
    fadeAway(t);
    const int64_t at = pos - t.offset;  // a later clip (offset > 0) is that much behind
    // Picked up in its middle (the song started from there, or the clip moved earlier: C18T-N1), it
    // rises over the declick: its first sample is anywhere on the wave. From its own start, or where
    // nothing leaps (a take moved to make up for the latency), it keeps its attack whole.
    if (at >= t.sample->frames()) return;  // moved earlier by more than its length: nothing left
    const int rise = at > 0 && !quietFrom(*t.sample, at) ? declick_ : 0;
    t.voice = at >= 0 ? Voice{t.sample, at, offset, 0, rise, zero} : Voice{t.sample, 0, offset - at, 0, 0, zero};
}

void AudioTracks::onStep(int offset, const std::array<int, kTracks>& locals, int songStep, double samplesPerStep, double swing, int songOrigin,
                         int transportStep) {
    for (size_t k = 0; k < tracks_.size(); ++k) {
        auto& t = tracks_[k];
        const int local = locals[k];
        if (!t.sample) continue;
        if (t.song) {
            if (songStep < 0) continue;
            const bool resync = t.resync;
            t.resync = false;
            if (songStep == t.start) {
                startVoice(t, offset, 0);
            } else if (resync && songStep > t.start && samplesPerStep > 0.0) {
                // Started in its middle: where it would be had it played from its step (odd
                // sequencer steps sound `swing` of a step late).
                const auto late = [&](int s) { return ((s + songOrigin) & 1) != 0 ? swing * samplesPerStep : 0.0; };
                const double elapsed = (songStep - t.start) * samplesPerStep + late(songStep) - late(t.start);
                const auto pos = static_cast<int64_t>(std::llround(elapsed));
                if (pos - t.offset < t.sample->frames()) startVoice(t, offset, pos);
            }
            continue;
        }
        if (!t.on || local < t.start) continue;
        const int since = local - t.start;
        if (t.loopSteps > 0 ? since % t.loopSteps != 0 : since != 0) continue;
        // Frame 0 on this step, later by its swing (an odd step) and the clip's offset.
        const double late = (transportStep & 1) != 0 && samplesPerStep > 0.0 ? swing : 0.0;
        startVoice(t, offset, 0, transportStep + late + (samplesPerStep > 0.0 ? t.offset / samplesPerStep : 0.0));
    }
}

void AudioTracks::stop(bool songEnds) {
    for (auto& t : tracks_) {
        // A frozen track's last note goes on to its end, as the live track does; a recording that runs on past the song is
        // cut there. One already ringing goes on (the app says « stop » in its turn).
        const bool tail = songEnds && t.song && t.voice.sample && (t.ringing || (t.on && frozenTail(*t.voice.sample, t.voice.pos, t.start, t.offset, declick_)));
        // The passes already fading go on to their end: cut, the one that just started over clicked.
        t.ringing = tail;
        if (!tail) letGo(t.voice, declick_);
        t.resync = true;
    }
}

void AudioTracks::play(const Track& t, Voice& v, float& l, float& r) {
    if (!v.sample) return;
    if (v.due > 0) {
        --v.due;
        return;
    }
    const int64_t frames = v.sample->frames();
    // Past its end, the last value comes down over the declick: a take cut dead there clicked (P-33, N-n1-1).
    // Except under the next pass of a loop, which takes over right there (a frame or so later when the
    // tempo rounds the loop): held under it, that value would sound twice.
    const int64_t past = v.pos - frames + 1;
    if (past > 0) {
        const int64_t faded = v.fade > 0 ? declick_ - v.fade : 0;
        if (frames <= 0 || past >= declick_ || (&v != &t.voice && past - 1 - faded < declick_ / 5)) {
            v = Voice{};
            return;
        }
    }
    const int64_t pos = std::min(v.pos, frames - 1);
    float g = t.gain * t.level;
    if (past > 0) g *= 1.0f - static_cast<float>(past) / static_cast<float>(declick_);
    if (t.fadeIn > 0 && pos < t.fadeIn) g *= static_cast<float>(pos) / static_cast<float>(t.fadeIn);
    if (t.fadeOut > 0 && frames - pos < t.fadeOut + int64_t{declick_} * 1400) {
        // A frozen track fades to a second after its song, however long its tail: heard at the song's end (P-33, S-86-8).
        const int64_t left = frames - pos - int64_t{std::max(0, markedSeconds(*v.sample) - 1)} * declick_ * 200;
        if (left < t.fadeOut) g *= static_cast<float>(std::max<int64_t>(0, left)) / static_cast<float>(t.fadeOut);
    }
    if (v.fade > 0) {
        g *= static_cast<float>(v.fade) / static_cast<float>(declick_);
        if (--v.fade == 0) {
            v = Voice{};
            return;
        }
    }
    if (v.rise > 0) g *= 1.0f - static_cast<float>(v.rise--) / static_cast<float>(declick_);
    const float* d = v.sample->data();
    if (v.sample->channels() == 2) {
        l += d[pos * 2] * g;
        r += d[pos * 2 + 1] * g;
    } else {
        l += d[pos] * g;
        r += d[pos] * g;
    }
    ++v.pos;
}

void AudioTracks::render(float* const* lefts, float* const* rights, int numFrames) {
    for (int k = 0; k < kTracks; ++k) {
        Track& t = tracks_[static_cast<size_t>(k)];
        const float target = !t.song || t.on || t.ringing ? 1.0f : 0.0f;
        if (!t.voice.sample && !t.tails[0].sample && !t.tails[1].sample) {
            t.level = target;
            t.ringing = false;
            if (t.gain <= kSoftest) t.gain = 0.0f;
            continue;
        }
        const float ramp = 1.0f / static_cast<float>(declick_);
        float* L = lefts[k];
        float* R = rights[k];
        for (int i = 0; i < numFrames; ++i) {
            if (t.level != target) {
                // Over the declick; a volume turned down (the level then well over its place) comes
                // down by a share of what is left, never by less than the ramp.
                const float step = std::max(1.0f, std::fabs(target - t.level)) * ramp;
                t.level = t.level < target ? std::min(target, t.level + step) : std::max(target, t.level - step);
            }
            float l = 0.0f, r = 0.0f;
            play(t, t.voice, l, r);
            play(t, t.tails[0], l, r);
            play(t, t.tails[1], l, r);
            L[i] += l;
            R[i] += r;
        }
        if (t.held && t.voice.sample != t.held && !t.tailOf(t.held)) releaseHeld(t);
    }
}

}  // namespace ps
