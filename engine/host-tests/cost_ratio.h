#pragma once
// Lot K (2026-12-09): CPU budgets measured against a reference run in the same pass, not against
// the clock alone. A thread's CPU time still stretches when another process shares its core (the
// hyper-thread sibling, the caches, the memory bus): an absolute bound then said « slow machine »,
// not « costly code ». Here each round times a slice of the work, then a slice of a fixed
// reference kernel, back to back; the median of the per-round ratios cancels what the machine
// does to both. The answer reads « one second of this costs as much as N reference units », a
// unit that stretches with the machine as the work does.
//
// The reference unit: 64 Ki floats (256 KB, out of L1 and L2 like the engine's buffers) through 8
// plain biquads in place, 4 interleaved channels (independent chains: throughput-bound, as DSP
// code is). Its coefficients go through volatile loads so the compiler cannot fold it. Each
// round repeats it until it takes as long as the work's slice, so a burst of interference falls
// on both sides alike.
#include <algorithm>
#include <ctime>
#include <vector>

namespace cost_ratio {

inline double cpuSeconds() {
    timespec ts{};
    clock_gettime(CLOCK_THREAD_CPUTIME_ID, &ts);
    return static_cast<double>(ts.tv_sec) + static_cast<double>(ts.tv_nsec) * 1e-9;
}

// One reference unit.
inline void referenceUnit() {
    static volatile float coeff[5] = {0.2066f, 0.4131f, 0.2066f, -0.3695f, 0.1958f};
    static volatile float sink;
    static std::vector<float> buffer = [] {
        std::vector<float> b(size_t(1) << 16);
        for (size_t i = 0; i < b.size(); ++i) b[i] = ((i >> 6) & 1) ? 0.5f : -0.5f;  // never denormal
        return b;
    }();
    const float b0 = coeff[0], b1 = coeff[1], b2 = coeff[2], a1 = coeff[3], a2 = coeff[4];
    float z1[8][4] = {}, z2[8][4] = {};
    float acc = 0.0f;
    for (size_t n = 0; n < buffer.size(); n += 4) {
        for (int c = 0; c < 4; ++c) {
            float x = buffer[n + size_t(c)];
            for (int k = 0; k < 8; ++k) {
                const float y = b0 * x + z1[k][c];
                z1[k][c] = b1 * x - a1 * y + z2[k][c];
                z2[k][c] = b2 * x - a2 * y;
                x = y;
            }
            buffer[n + size_t(c)] = x * 4.0f;  // the biquads' gain is 1/4 at most: level held, the buffer written
            acc += x;
        }
    }
    sink = acc;
    (void)sink;
}

// Cost of `work` (one call renders `audioSeconds` of audio) in reference units per audio second:
// median over `rounds` of (work time / audioSeconds) / (time of one reference unit), the two
// timed back to back for about as long each, their order swapped every round.
template <class Work>
double unitsPerSecond(Work&& work, double audioSeconds, int rounds = 15) {
    int reps = 1;
    auto timeRef = [&] {
        const double t0 = cpuSeconds();
        for (int s = 0; s < reps; ++s) referenceUnit();
        return (cpuSeconds() - t0) / reps;
    };
    auto timeWork = [&] {
        const double t0 = cpuSeconds();
        work();
        return (cpuSeconds() - t0) / audioSeconds;
    };
    // Warm both (code and data in cache), then size the reference's slice on the work's.
    const double unit = timeRef();
    const double slice = timeWork() * audioSeconds;
    reps = std::max(1, static_cast<int>(slice / std::max(unit, 1e-9) + 0.5));
    std::vector<double> ratios;
    for (int r = 0; r < rounds; ++r) {
        double w, ref;
        if (r & 1) {
            ref = timeRef();
            w = timeWork();
        } else {
            w = timeWork();
            ref = timeRef();
        }
        ratios.push_back(w / std::max(ref, 1e-9));
    }
    std::nth_element(ratios.begin(), ratios.begin() + rounds / 2, ratios.end());
    return ratios[rounds / 2];
}

}  // namespace cost_ratio
