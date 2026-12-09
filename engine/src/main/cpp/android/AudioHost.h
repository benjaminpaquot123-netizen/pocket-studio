#pragma once

// MOTEUR-V21 E1 (docs/lots/MOTEUR-V21.md): the output-opening policy sits first and depends on
// nothing Android, so the host tests include this header with PS_OUTPUT_POLICY_ONLY and prove it.
#include <cstdint>

namespace ps {

struct OutputOpenPolicy {
    // Result of one open: the stream could not be opened, or it opened shared, or exclusive.
    enum Got : int { Failed = -1, Shared = 0, Exclusive = 1 };
    struct Outcome {
        Got got = Failed;
        int attempts = 0;
    };

    // Waits before each new try when exclusive was asked and a shared stream came back: an
    // exclusive endpoint is often still held a few ms after the previous exclusive stream closed
    // (the latency test closes the usual output and opens its own at once).
    static constexpr int kRetryDelaysMs[2] = {20, 50};
    static constexpr int kRetries = 2;
    // Underruns reported this long after a stream started are the start itself (every new
    // stream reports some on many phones), not a buffer too small.
    static constexpr int64_t kStartupSettleMs = 500;

    // Opens the output. open(bool exclusive) -> Got; close() closes what open() returned;
    // sleepMs(int) waits; log(const char* what, int a, int b) writes the engine log (never the
    // audio thread: this runs where streams are opened).
    template <typename Open, typename Close, typename Sleep, typename Log>
    static Outcome open(bool wantExclusive, Open&& open, Close&& close, Sleep&& sleepMs, Log&& log) {
        return OutputOpenPolicy::open(wantExclusive, [] { return true; }, open, close, sleepMs, log);
    }

    // Same, with enableMMap() -> bool: turns the MMAP path on before an exclusive open (AAudio
    // only grants exclusive on MMAP); returns whether MMAP is on.
    template <typename EnableMMap, typename Open, typename Close, typename Sleep, typename Log>
    static Outcome open(bool wantExclusive, EnableMMap&& enableMMap, Open&& open, Close&& close, Sleep&& sleepMs,
                        Log&& log) {
        Outcome out;
        if (wantExclusive && !enableMMap()) {
            log("output: MMAP not available, exclusive cannot be granted; attempt, retries", 0, kRetries);
        }
        out.got = open(wantExclusive);
        out.attempts = 1;
        if (!wantExclusive) return out;
        for (int retry = 0; retry < kRetries && out.got == Shared; ++retry) {
            log("output: exclusive asked, shared given; attempt, retry in ms", out.attempts, kRetryDelaysMs[retry]);
            close();
            sleepMs(kRetryDelaysMs[retry]);
            out.got = open(true);
            ++out.attempts;
            if (out.got == Failed) {
                // Never leave the output closed: a shared stream plays.
                log("output: exclusive retry failed to open; attempt, fallback to shared", out.attempts, 0);
                out.got = open(false);
                ++out.attempts;
                return out;
            }
        }
        if (out.got == Shared) {
            log("output: device refused exclusive, stays shared (smallest buffer); attempts, retries", out.attempts,
                kRetries);
        } else if (out.got == Exclusive && out.attempts > 1) {
            log("output: exclusive granted; attempts, retries allowed", out.attempts, kRetries);
        }
        return out;
    }

    // Underruns the buffer tuning may answer: newXruns seen msSinceStart after the stream started.
    static int countableXruns(int newXruns, int64_t msSinceStart) {
        return msSinceStart < kStartupSettleMs ? 0 : newXruns;
    }

    // Bursts of buffer for a freshly opened output: tunedBursts is what underruns taught,
    // userBursts the user's setting. A latency test measures with the user's setting (the
    // smallest buffer); its underruns, if any, still grow it as usual.
    static int burstsAtOpen(int tunedBursts, int userBursts, bool latencyTest) {
        return latencyTest ? userBursts : tunedBursts;
    }

    // Same, knowing whether the output opened exclusive.
    // An exclusive MMAP output measures with a single burst (the smallest safe buffer: an
    // underrun still grows it through BufferTuner); a shared one keeps the user's setting.
    static int burstsAtOpen(int tunedBursts, int userBursts, bool latencyTest, bool exclusive) {
        if (latencyTest && exclusive) return 1;
        return burstsAtOpen(tunedBursts, userBursts, latencyTest);
    }
};

}  // namespace ps

#ifndef PS_OUTPUT_POLICY_ONLY

#include <oboe/Oboe.h>

#include <atomic>
#include <condition_variable>
#include <memory>
#include <mutex>
#include <string>
#include <thread>
#include <vector>

#include "Engine.h"
#include "OutputFade.h"
#include "SpscFloatRing.h"

namespace ps {

struct StreamInfo {
    int sampleRate = 0;
    int framesPerBurst = 0;
    int bufferSize = 0;
    int bufferCapacity = 0;
    bool exclusive = false;
    bool aaudio = false;
    bool mmap = false;
    bool lowLatency = false;
    int xruns = 0;
    double outputLatencyMs = -1.0;
    bool running = false;
    // Times the output stream was reopened after Oboe closed it (headphones, Bluetooth, reroute).
    int restarts = 0;
};

// Input-stream callback: pushes microphone samples (first channel) into a lock-free ring
// that the output callback drains. Each stream keeps its own audio thread, which works on
// devices where reading the input from the output thread returns nothing.
class InputCallback : public oboe::AudioStreamDataCallback {
public:
    explicit InputCallback(SpscFloatRing& ring) : ring_(ring) {}
    oboe::DataCallbackResult onAudioReady(oboe::AudioStream* stream, void* audioData, int32_t numFrames) override {
        ring_.write(static_cast<const float*>(audioData), static_cast<std::size_t>(numFrames),
                    static_cast<std::size_t>(stream->getChannelCount()));
        frames_.fetch_add(numFrames, std::memory_order_relaxed);
        return oboe::DataCallbackResult::Continue;
    }
    void reset() { frames_.store(0, std::memory_order_relaxed); }
    int64_t frames() const { return frames_.load(std::memory_order_relaxed); }

private:
    SpscFloatRing& ring_;
    std::atomic<int64_t> frames_{0};
};

// Owns the Oboe output stream (and the input stream during latency tests)
// and drives the platform-independent Engine from the audio callback.
class AudioHost : public oboe::AudioStreamDataCallback, public oboe::AudioStreamErrorCallback {
public:
    AudioHost();
    ~AudioHost() override;

    bool start();
    void stop();
    // An output device appeared or went (any thread, never blocks): a revival waiting for its
    // next attempt tries at once.
    void retryOutput();
    bool post(const Command& command);
    StreamInfo info();
    Engine& engine() { return engine_; }
    // Output buffer in bursts: 2 = lowest latency, more = safer on busy phones. Applies at once.
    void setBufferBursts(int bursts);

    enum class LatencyStart : int { Ok = 0, MicUnavailable = 1, OutputFailed = 2, NotForeground = 3, MicSilent = 4 };

    // Opens output then microphone with the current latency configuration, waits until the
    // microphone really delivers, then launches the round-trip measurement.
    LatencyStart startLatencyTest();
    // True when a stream was cut (e.g. audio rerouting) during the last test.
    bool latencyTestInterrupted() const { return testInterrupted_.load(std::memory_order_acquire); }
    // Human-readable description of the last microphone attempt (for reports).
    std::string inputDescription();
    // Closes the input stream once the measurement is finished. When the test failed for lack
    // of microphone data, the next test uses the next configuration.
    void finishLatencyTest(bool succeededInput);

    // Who listens to the microphone: it closes only when the last of them lets go (a take ending
    // must not cut the tuner's microphone, nor the other way round).
    enum MicUser : int { MicRecording = 1, MicTuner = 2 };
    // Microphone for recording audio tracks, alongside the running output. False when the
    // microphone cannot be opened or stays silent (no permission, busy).
    bool startRecordingInput(MicUser user);
    void stopRecordingInput(MicUser user);
    // Runs `fn` only while no output stream exists (the audio thread cannot run until a start(),
    // which waits for `fn`); false when the stream is open.
    template <typename F>
    bool runWhileStopped(F&& fn) {
        std::lock_guard<std::mutex> guard(lock_);
        if (output_ || closingOutput_) return false;
        fn();
        return true;
    }

    oboe::DataCallbackResult onAudioReady(oboe::AudioStream* stream, void* audioData,
                                          int32_t numFrames) override;
    void onErrorBeforeClose(oboe::AudioStream* stream, oboe::Result error) override;
    void onErrorAfterClose(oboe::AudioStream* stream, oboe::Result error) override;

private:
    // latencyTest: the round-trip test's own output, opened with the user's buffer setting.
    bool openOutputLocked(oboe::SharingMode sharing = oboe::SharingMode::Exclusive, bool latencyTest = false);
    bool openInputLocked();
    void closeLocked();
    void restoreOutputLocked();
    void describeLocked(const char* status);
    void noteGrantedLocked();
    void advanceConfigLocked();
    // Opens and starts the output (and a take's microphone) after a disconnect; false when it failed.
    bool reopenOutputLocked();
    // Asks the revival thread (started on first need) to keep trying to reopen the output.
    void scheduleReviveLocked();
    void reviveLoop();

    std::mutex lock_;
    std::mutex postLock_;
    // Callback count when a full queue last failed to drain (stream stopped); guarded by postLock_.
    uint64_t stalledAt_ = UINT64_MAX;
    Engine engine_;
    // The stream's ends ramp (no pop when the sound opens or closes): apply() on the audio thread only.
    OutputFade fade_;
    std::shared_ptr<oboe::AudioStream> output_;
    std::shared_ptr<oboe::AudioStream> input_;
    // A stream Oboe is closing after a disconnect (headphones, Bluetooth): taken out of output_ /
    // input_ before the close so no other thread calls into it (calls into a closed AAudio stream
    // crash), kept alive until onErrorAfterClose.
    std::shared_ptr<oboe::AudioStream> closingOutput_;
    std::shared_ptr<oboe::AudioStream> closingInput_;
    std::vector<float> inputBuffer_;
    SpscFloatRing inputRing_;
    InputCallback inputCallback_;
    int config_ = 0;
    std::string inputDescription_ = "aucun";
    std::string grantedDescription_;  // what the latency test's streams really got
    bool testOutput_ = false;         // the open output is the latency test's own
    int testBursts_ = 1;              // its buffer in bursts, tuned by info() after underruns
    int testFloorBursts_ = 1;         // what it opened with
    std::atomic<bool> drainInput_{false};
    // The audio thread reads the microphone ring only while this is set (never input_ itself).
    std::atomic<bool> inputLive_{false};
    // The microphone is open for recording (not a latency test): reopened after a reroute.
    bool recordingInput_ = false;
    int micUsers_ = 0;  // MicUser bits; guarded by lock_
    // Reopened after a reroute: no input reaches the engine until the microphone delivers again
    // (it then records silence, so a take stays in time).
    std::atomic<bool> inputWarming_{false};
    bool reopenRecordingInputLocked();
    std::atomic<bool> testInterrupted_{false};
    bool wantRunning_ = false;
    int bufferBursts_ = 2;
    int tunedBursts_ = 2;  // bufferBursts_ grown after underruns (BufferTuner); guarded by lock_
    int tunedXruns_ = 0;   // xrun total already answered by the tuning; guarded by lock_
    int64_t tunedQuietSinceMs_ = 0;  // steady-clock start of the quiet stretch (0 = not yet); guarded by lock_
    int64_t outputOpenedMs_ = 0;     // steady-clock time the output was opened (start-up underruns); guarded by lock_
    int xrunBase_ = 0;
    int lastXruns_ = 0;
    int restarts_ = 0;  // guarded by lock_; see StreamInfo::restarts
    // Revival (audit 13 M3): a thread that retries the output with a growing delay once the quick
    // retries of the error callback failed. reviveWanted_ and quitting_ guarded by lock_.
    std::thread reviver_;
    std::condition_variable reviveCv_;
    bool reviveWanted_ = false;
    bool quitting_ = false;
    std::atomic<bool> reviveNow_{false};
    // lastInfo_ is read by a caller that could not take lock_: it has its own small lock.
    std::mutex infoLock_;
    StreamInfo lastInfo_;
};

}  // namespace ps

#endif  // PS_OUTPUT_POLICY_ONLY
