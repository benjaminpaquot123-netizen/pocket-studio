#pragma once
// Output buffer policy, kept free of Android so the host tests can prove it.
// When the stream reports new underruns (xruns), the buffer grows by one burst,
// up to a cap. It never shrinks on its own: the user's setting resets it.
// Called from the UI poll, never from the audio callback.

#include <algorithm>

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
};

}  // namespace ps
