// MOTEUR-V21 E2 (docs/lots/MOTEUR-V21.md): the frequency shifter's worst block on the phone was
// 179 % of the block's time. Its oscillator called std::cos and std::sin (double) on every sample.
// This test keeps the old per-sample oscillator as the reference: the shifter must sound the same
// (render compared sample by sample) and cost much less than the reference on the same blocks.
// Built and run by the host-tests build (CMakeLists.txt, POST_BUILD), so host-tests.sh runs it.

#include "Effects.h"

#include <algorithm>
#include <array>
#include <chrono>
#include <cmath>
#include <cstddef>
#include <cstdio>
#include <cstdint>
#include <vector>

namespace {

int g_failures = 0;
#define CHECK(cond)                                                              \
    do {                                                                         \
        if (!(cond)) {                                                           \
            std::printf("  FAIL %s:%d: %s\n", __FILE__, __LINE__, #cond);        \
            ++g_failures;                                                        \
        }                                                                        \
    } while (0)

constexpr int kRate = 48000;
constexpr double kTwoPi = 6.283185307179586476925286766559;

// The shifter as it was before MOTEUR-V21 (ExtraEffects.cpp), cos and sin on every sample.
struct RefShifter {
    struct Allpass2 {
        float a2 = 0, x1 = 0, x2 = 0, y1 = 0, y2 = 0;
        float run(float x) {
            const float y = a2 * (x + y2) - x2;
            x2 = x1; x1 = x; y2 = y1; y1 = y;
            return y;
        }
    };
    struct Hilbert {
        std::array<Allpass2, 4> a, b;
        float aDelay = 0;
        void init() {
            static constexpr float kA[4] = {0.6923878f, 0.9360654322959f, 0.9882295226860f, 0.9987488452737f};
            static constexpr float kB[4] = {0.4021921162426f, 0.8561710882420f, 0.9722909545651f, 0.9952884791278f};
            for (size_t k = 0; k < 4; ++k) {
                a[k] = Allpass2{};
                b[k] = Allpass2{};
                a[k].a2 = kA[k] * kA[k];
                b[k].a2 = kB[k] * kB[k];
            }
            aDelay = 0.0f;
        }
        void run(float x, float& re, float& im) {
            float ya = x, yb = x;
            for (size_t k = 0; k < 4; ++k) {
                ya = a[k].run(ya);
                yb = b[k].run(yb);
            }
            re = aDelay;
            aDelay = ya;
            im = yb;
        }
    };
    std::array<float, 4> p{0.6f, 0.0f, 0.5f, 0.0f};
    Hilbert hL, hR;
    double phase = 0.0;
    float fbL = 0, fbR = 0;
    RefShifter() { hL.init(); hR.init(); }
    static float fin(float x) { return std::isfinite(x) ? x : 0.0f; }
    void process(float* l, float* r, int n) {
        const double inc = ps::FreqShifter::shiftHz(p[0]) / kRate;
        const float feedback = 0.8f * p[1], mix = p[2];
        for (int i = 0; i < n; ++i) {
            const float c = static_cast<float>(std::cos(kTwoPi * phase));
            const float s = static_cast<float>(std::sin(kTwoPi * phase));
            const float xl = fin(l[i]), xr = fin(r[i]);
            float re, im;
            hL.run(xl + feedback * fbL, re, im);
            const float yl = re * c + im * s;
            hR.run(xr + feedback * fbR, re, im);
            const float yr = re * c + im * s;
            fbL = yl;
            fbR = yr;
            l[i] = xl + mix * (yl - xl);
            r[i] = xr + mix * (yr - xr);
            phase += inc;
            if (phase >= 1.0) phase -= 1.0;
            if (phase < 0.0) phase += 1.0;
        }
    }
};

// A deterministic test signal: two sines and a little noise (an LCG, no libc rand).
void makeInput(std::vector<float>& l, std::vector<float>& r) {
    uint32_t seed = 12345u;
    for (size_t i = 0; i < l.size(); ++i) {
        seed = seed * 1664525u + 1013904223u;
        const float noise = (static_cast<float>(seed >> 8) / 16777216.0f - 0.5f) * 0.1f;
        const double t = static_cast<double>(i) / kRate;
        l[i] = static_cast<float>(0.5 * std::sin(kTwoPi * 220.0 * t)) + noise;
        r[i] = static_cast<float>(0.4 * std::sin(kTwoPi * 1330.0 * t)) - noise;
    }
}

// Same sound: 10 s of signal through the new shifter and the reference, in blocks of changing
// size, for shifts up, down, slow (a few hertz) and none, with and without feedback.
void testSameSound() {
    const int frames = kRate * 10;
    std::vector<float> inL(static_cast<size_t>(frames)), inR(static_cast<size_t>(frames));
    makeInput(inL, inR);
    const float shifts[] = {0.5f, 0.52f, 0.75f, 0.1f, 1.0f, 0.0f, 0.4999f};
    const float feedbacks[] = {0.0f, 0.9f};
    const int blocks[] = {192, 96, 1, 37, 256, 480};
    for (float shift : shifts) {
        for (float fb : feedbacks) {
            ps::FreqShifter fx;
            fx.prepare(static_cast<float>(kRate));
            RefShifter ref;
            fx.setParam(0, shift);
            fx.setParam(1, fb);
            fx.setParam(2, 1.0f);
            ref.p = {shift, fb, 1.0f, 0.0f};
            std::vector<float> aL = inL, aR = inR, bL = inL, bR = inR;
            int pos = 0, k = 0;
            while (pos < frames) {
                const int n = std::min(blocks[k++ % 6], frames - pos);
                fx.process(aL.data() + pos, aR.data() + pos, n);
                ref.process(bL.data() + pos, bR.data() + pos, n);
                pos += n;
            }
            double worst = 0.0;
            bool finite = true;
            for (int i = 0; i < frames; ++i) {
                worst = std::max(worst, static_cast<double>(std::fabs(aL[static_cast<size_t>(i)] - bL[static_cast<size_t>(i)])));
                worst = std::max(worst, static_cast<double>(std::fabs(aR[static_cast<size_t>(i)] - bR[static_cast<size_t>(i)])));
                finite = finite && std::isfinite(aL[static_cast<size_t>(i)]) && std::isfinite(aR[static_cast<size_t>(i)]);
            }
            double moved = 0.0;
            for (int i = 0; i < frames; ++i) moved = std::max(moved, static_cast<double>(std::fabs(aL[static_cast<size_t>(i)] - inL[static_cast<size_t>(i)])));
            std::printf("  shift %.4f feedback %.1f: largest difference %.2e (changed the input by up to %.2f)\n", shift, fb, worst, moved);
            CHECK(moved > 0.05);
            CHECK(finite);
            CHECK(worst < 2e-5);  // -94 dB: the same sound
        }
    }
}

// Cost: the new shifter against the reference on the same 192-frame blocks. Each block is timed for
// both, back to back (order swapped every block), and the test reads the median of the per-block
// ratios: a preemption or a busy neighbour slows a few blocks, not the median, so the measure no longer
// follows the machine's load; a new shifter as slow as the reference still puts the median near 100 %.
// The oscillator was most of the shifter's cost.
void testCost() {
#if defined(__SANITIZE_ADDRESS__) || defined(__SANITIZE_THREAD__)
    std::printf("  cost skipped under a sanitizer\n");
#else
    constexpr int kBlock = 192, kBlocks = 20000;
    std::vector<float> inL(kBlock), inR(kBlock), l(kBlock), r(kBlock);
    makeInput(inL, inR);
    ps::FreqShifter fx;
    fx.prepare(static_cast<float>(kRate));
    fx.setParam(0, 0.7f);
    fx.setParam(1, 0.0f);  // the effect's default: no feedback (with it, the loop is serial anyway)
    RefShifter ref;
    ref.p = {0.7f, 0.0f, 0.5f, 0.0f};
    using Clock = std::chrono::steady_clock;
    auto timeNew = [&] {
        std::copy(inL.begin(), inL.end(), l.begin());
        std::copy(inR.begin(), inR.end(), r.begin());
        auto t0 = Clock::now();
        fx.process(l.data(), r.data(), kBlock);
        return std::chrono::duration<double, std::micro>(Clock::now() - t0).count();
    };
    auto timeRef = [&] {
        std::copy(inL.begin(), inL.end(), l.begin());
        std::copy(inR.begin(), inR.end(), r.begin());
        auto t0 = Clock::now();
        ref.process(l.data(), r.data(), kBlock);
        return std::chrono::duration<double, std::micro>(Clock::now() - t0).count();
    };
    for (int b = 0; b < 500; ++b) { timeNew(); timeRef(); }  // warm caches and clocks
    std::vector<double> ratios, news, refs;
    ratios.reserve(kBlocks);
    news.reserve(kBlocks);
    refs.reserve(kBlocks);
    for (int b = 0; b < kBlocks; ++b) {
        double tNew, tRef;
        if (b & 1) {
            tRef = timeRef();
            tNew = timeNew();
        } else {
            tNew = timeNew();
            tRef = timeRef();
        }
        if (tRef <= 0.0) continue;
        ratios.push_back(tNew / tRef);
        news.push_back(tNew);
        refs.push_back(tRef);
    }
    auto median = [](std::vector<double>& v) {
        std::nth_element(v.begin(), v.begin() + static_cast<std::ptrdiff_t>(v.size() / 2), v.end());
        return v[v.size() / 2];
    };
    CHECK(ratios.size() > kBlocks / 2);
    if (ratios.empty()) return;
    const double ratio = median(ratios);
    std::printf("  192-frame block (median): %.2f us now, %.2f us with cos and sin per sample (median ratio %.0f %%)\n",
                median(news), median(refs), 100.0 * ratio);
    CHECK(ratio < 0.6);
#endif
}

}  // namespace

int main() {
    std::printf("moteur_v21_freqshift\n");
    testSameSound();
    testCost();
    if (g_failures) {
        std::printf("moteur_v21_freqshift: %d FAILED\n", g_failures);
        return 1;
    }
    std::printf("moteur_v21_freqshift: all passed\n");
    return 0;
}
