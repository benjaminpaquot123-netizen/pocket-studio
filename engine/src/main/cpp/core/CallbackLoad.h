#pragma once

#include <algorithm>
#include <atomic>
#include <cstdint>
#include <limits>

namespace ps {

// How the audio thread keeps up, callback by callback (docs/audits/ultra/tour-5-hardtechno-rapport.md).
// add() runs on the audio thread at the end of each callback: plain arithmetic and relaxed atomics,
// no allocation, no lock. The readings are taken from any other thread.
//  - smoothed(): the time a callback takes over the time its frames last, smoothed over about half a
//    second (the app's « charge »). One callback 20 times too slow moves it by a few percent only.
//  - takeWorstBlock(): the slowest callback since the last take, the same ratio, neither smoothed nor
//    capped (the « pire bloc »): a stall inside the callback.
//  - takeWorstGap(): the longest wait between the starts of two callbacks since the last take, over
//    the duration of the first one's frames: 1 is on time; a callback started late (the thread kept
//    off its core) shows here and not in the worst block.
// The robot's probes (lot sondes, 2026-12-09), read by the bentest robot only:
//  - bin(i): how many callbacks had their time share in each bin (< 25, < 50, < 70, < 100, < 150,
//    >= 150 %), cumulative: they only go up, a read zeroes nothing.
//  - takeProbe(): since the last take (one reader), the worst block again (its own window, apart
//    from takeWorstBlock's) with the thread CPU time of that same block over its frames' duration
//    (-1: not measured), and the smallest and largest numFrames (0: no callback).
class CallbackLoad {
public:
    static constexpr int kBins = 6;
    struct Probe {
        float worstBlock = 0.0f;
        float worstCpu = -1.0f;
        int minFrames = 0;
        int maxFrames = 0;
    };

    static int binOf(float ratio) {
        if (ratio < 0.25f) return 0;
        if (ratio < 0.5f) return 1;
        if (ratio < 0.7f) return 2;
        if (ratio < 1.0f) return 3;
        if (ratio < 1.5f) return 4;
        return 5;
    }

    // A gap longer than this is the stream stopped and opened again, not a callback late.
    static constexpr double kRestartGapSeconds = 1.0;

    // took: the callback's time (s); lasted: its frames' duration (s); started: when it began (s, any
    // steady clock); frames: its numFrames (0: not given); cpuTook: its thread CPU time (s, < 0: not
    // measured).
    void add(float took, float lasted, double started, int frames = 0, float cpuTook = -1.0f) {
        if (!(lasted > 0.0f)) return;
        const float ratio = took / lasted;
        if (ratio >= 0.0f) bins_[binOf(ratio)].fetch_add(1, std::memory_order_relaxed);
        if (ratio > probeWorst_.load(std::memory_order_relaxed)) {
            probeWorst_.store(ratio, std::memory_order_relaxed);
            probeCpu_.store(cpuTook >= 0.0f ? cpuTook / lasted : -1.0f, std::memory_order_relaxed);
        }
        if (frames > 0) {
            int seen = minFrames_.load(std::memory_order_relaxed);
            while (frames < seen && !minFrames_.compare_exchange_weak(seen, frames, std::memory_order_relaxed)) {
            }
            seen = maxFrames_.load(std::memory_order_relaxed);
            while (frames > seen && !maxFrames_.compare_exchange_weak(seen, frames, std::memory_order_relaxed)) {
            }
        }
        // About half a second of smoothing whatever the callback's size (capped as it always was).
        const float k = std::min(1.0f, lasted / 0.5f);
        smoothed_ += k * (std::min(ratio, 4.0f) - smoothed_);
        published_.store(smoothed_, std::memory_order_relaxed);
        raise(worstBlock_, ratio);
        if (lastLasted_ > 0.0f) {
            const double gap = started - lastStarted_;
            if (gap >= 0.0 && gap < kRestartGapSeconds) raise(worstGap_, static_cast<float>(gap / lastLasted_));
        }
        lastStarted_ = started;
        lastLasted_ = lasted;
    }

    float smoothed() const { return published_.load(std::memory_order_relaxed); }
    // One reader (the UI thread's health poll): each take starts a new window (0: no callback since).
    float takeWorstBlock() { return worstBlock_.exchange(0.0f, std::memory_order_relaxed); }
    float takeWorstGap() { return worstGap_.exchange(0.0f, std::memory_order_relaxed); }
    uint64_t bin(int i) const {
        return i >= 0 && i < kBins ? bins_[i].load(std::memory_order_relaxed) : 0;
    }
    // One reader (the robot's probe): each take starts a new window.
    Probe takeProbe() {
        Probe p;
        p.worstCpu = probeCpu_.exchange(-1.0f, std::memory_order_relaxed);
        p.worstBlock = probeWorst_.exchange(0.0f, std::memory_order_relaxed);
        const int lo = minFrames_.exchange(kNoFrames, std::memory_order_relaxed);
        const int hi = maxFrames_.exchange(0, std::memory_order_relaxed);
        p.minFrames = lo == kNoFrames ? 0 : lo;
        p.maxFrames = hi;
        if (p.worstBlock <= 0.0f) p.worstCpu = -1.0f;
        return p;
    }

private:
    // The largest of the window: the audio thread raises it, a take zeroes it (no lost maximum).
    static void raise(std::atomic<float>& worst, float v) {
        if (!(v >= 0.0f)) return;  // NaN: nothing to keep
        float seen = worst.load(std::memory_order_relaxed);
        while (v > seen && !worst.compare_exchange_weak(seen, v, std::memory_order_relaxed)) {
        }
    }

    float smoothed_ = 0.0f;  // audio thread
    double lastStarted_ = 0.0;
    float lastLasted_ = 0.0f;  // 0: no callback yet
    std::atomic<float> published_{0.0f};
    std::atomic<float> worstBlock_{0.0f};
    std::atomic<float> worstGap_{0.0f};
    static constexpr int kNoFrames = std::numeric_limits<int>::max();
    std::atomic<uint64_t> bins_[kBins] = {};
    std::atomic<float> probeWorst_{0.0f};
    std::atomic<float> probeCpu_{-1.0f};
    std::atomic<int> minFrames_{kNoFrames};
    std::atomic<int> maxFrames_{0};
};

}  // namespace ps
