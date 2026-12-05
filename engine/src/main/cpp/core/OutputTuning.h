#pragma once
// Output buffer policy, kept free of Android so the host tests can prove it.
// When the stream reports new underruns (xruns), the buffer grows by one burst,
// up to a cap; after kShrinkAfterMs without any underrun it gives one burst back,
// down to the user's setting, so latency returns to normal after a busy passage.
// Called from the UI poll, never from the audio callback.

#include <algorithm>
#include <cstdint>

namespace ps {

struct BufferTuner {
    static constexpr int kMaxBursts = 8;

    // current: bursts in use; newXruns: underruns since the last check;
    // maxBursts: what the stream's capacity allows (capacity / burst).
    static int grow(int current, int newXruns, int maxBursts) {
        if (newXruns <= 0) return current;
        int cap = std::min(kMaxBursts, maxBursts);
        if (cap < current) cap = current;
        return std::min(current + 1, cap);
    }

    static constexpr int64_t kShrinkAfterMs = 10000;

    // One poll: grow on new underruns (and restart the quiet wait), otherwise give one
    // burst back every kShrinkAfterMs of quiet, never below userBursts.
    // quietSinceMs: start of the current quiet stretch, updated here.
    static int next(int current, int newXruns, int64_t nowMs, int64_t& quietSinceMs, int userBursts, int maxBursts) {
        if (newXruns > 0) {
            quietSinceMs = nowMs;
            return grow(current, newXruns, maxBursts);
        }
        if (current > userBursts && nowMs - quietSinceMs >= kShrinkAfterMs) {
            quietSinceMs = nowMs;
            return current - 1;
        }
        return current;
    }
};

}  // namespace ps
