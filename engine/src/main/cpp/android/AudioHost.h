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
        bool retryFailed = false;  // an exclusive retry failed to open: the shared stream is the fallback
    };

    // MS29-03: what each try asks. Always low latency with MMAP allowed (the fast AAudio path);
    // exclusive first, shared only once the device refused exclusive.
    struct Request {
        bool exclusive = true;
        bool lowLatency = true;
        bool mmapAllowed = true;
    };
    static Request request(bool exclusive) { return Request{exclusive, true, true}; }
    // MMAP is switched on before opening when the phone supports it and it is off.
    static bool shouldEnableMMap(bool supported, bool enabled) { return supported && !enabled; }

    // Why the output is not exclusive + low latency + MMAP, kept after the open (readable by
    // AudioHost::outputFallbackReason, not only in the log). Order: the first that applies.
    enum class Fallback : int {
        None = 0,              // exclusive, low latency, MMAP when the phone has it
        SharedAsked = 1,       // shared was asked (a latency-test config)
        ExclusiveRefused = 2,  // the device kept handing a shared stream
        ExclusiveRetryFailed = 3,  // an exclusive retry failed to open: shared fallback
        LowLatencyRefused = 4,     // exclusive, but not the low-latency path
        NoMMap = 5,                // exclusive and low latency, but MMAP not used though supported
        OpenFailed = 6,            // no stream at all
        // M3: exclusive asked, shared given, and the stream is not on the MMAP path. AAudio's
        // exclusive mode exists only on MMAP, so the cause is MMAP, not the exclusive request.
        MMapDenied = 7,     // the phone supports MMAP but refused it to this app
        NoMMapOnPhone = 8,  // the phone has no MMAP: exclusive cannot exist here
    };
    // Codes are read by the report (nativeStreamInfo index 18): append only, never renumber.
    static constexpr Fallback kLastFallback = Fallback::NoMMapOnPhone;
    static Fallback fallbackReason(bool wantExclusive, const Outcome& o, bool lowLatencyGiven, bool mmapSupported,
                                   bool mmapUsed) {
        if (o.got == Failed) return Fallback::OpenFailed;
        if (!wantExclusive) return Fallback::SharedAsked;
        if (o.got == Shared) {
            if (!mmapUsed) return mmapSupported ? Fallback::MMapDenied : Fallback::NoMMapOnPhone;
            return o.retryFailed ? Fallback::ExclusiveRetryFailed : Fallback::ExclusiveRefused;
        }
        if (!lowLatencyGiven) return Fallback::LowLatencyRefused;
        if (mmapSupported && !mmapUsed) return Fallback::NoMMap;
        return Fallback::None;
    }
    static const char* fallbackText(Fallback f) {
        switch (f) {
            case Fallback::None: return "none";
            case Fallback::SharedAsked: return "shared asked";
            case Fallback::ExclusiveRefused: return "device refused exclusive";
            case Fallback::ExclusiveRetryFailed: return "exclusive retry failed to open, shared fallback";
            case Fallback::LowLatencyRefused: return "low latency refused";
            case Fallback::NoMMap: return "MMAP not used";
            case Fallback::OpenFailed: return "open failed";
            case Fallback::MMapDenied: return "phone refused MMAP to the app, exclusive needs it";
            case Fallback::NoMMapOnPhone: return "no MMAP on this phone, exclusive needs it";
        }
        return "unknown";
    }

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
        Outcome out;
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
                out.retryFailed = true;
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
    // Lot sondes: the buffer set when the output opened and the largest seen since (grown only by
    // the underrun tuning), and the output device's id (0: unknown) for the robot's report.
    int startBufferSize = 0;
    int maxBufferSize = 0;
    int deviceId = 0;
    // M3: why the output is not exclusive + low latency + MMAP (OutputOpenPolicy::Fallback code).
    int outputFallback = 0;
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
    // MS29-03: why the output is not exclusive + low latency + MMAP (OutputOpenPolicy::Fallback),
    // set where the output opens, readable from any thread.
    OutputOpenPolicy::Fallback outputFallbackReason() const {
        return static_cast<OutputOpenPolicy::Fallback>(outputFallback_.load(std::memory_order_relaxed));
    }
    const char* outputFallbackText() const { return OutputOpenPolicy::fallbackText(outputFallbackReason()); }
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
    std::atomic<int> outputFallback_{static_cast<int>(OutputOpenPolicy::Fallback::OpenFailed)};
    int64_t outputOpenedMs_ = 0;     // steady-clock time the output was opened (start-up underruns); guarded by lock_
    int xrunBase_ = 0;
    int lastXruns_ = 0;
    int restarts_ = 0;  // guarded by lock_; see StreamInfo::restarts
    int startBuffer_ = 0;  // guarded by lock_; see StreamInfo::startBufferSize
    int maxBuffer_ = 0;    // guarded by lock_; see StreamInfo::maxBufferSize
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
