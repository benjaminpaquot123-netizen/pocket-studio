// MOTEUR-V21 E2 (docs/lots/MOTEUR-V21.md): the frequency shifter's worst block on the phone was
// 179 % of the block's time. Its oscillator called std::cos and std::sin (double) on every sample.
// This test keeps the old per-sample oscillator as the reference: the shifter must sound the same
// (render compared sample by sample) and no longer evaluate cos and sin on every sample (counted).
// Built and run by the host-tests build (CMakeLists.txt, POST_BUILD), so host-tests.sh runs it.

#include "Effects.h"

#include <algorithm>
#include <array>
#include <cmath>
#include <cstddef>
#include <cstdio>
#include <cstdint>
#include <vector>

namespace {

int g_failures = 0;
long g_trigCalls = 0;  // single-threaded program: a plain counter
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

// Cost (lot I, 2026-12-09): the per-sample std::cos and std::sin were most of the shifter's cost, so
// the test counts them instead of timing them. Timing the new shifter against the reference put the
// median ratio at 58 to 61 % against a 60 % bar, on a quiet machine as on a busy runner (red one run in
// two, docs/audits/ultra/INSTABLES.md): a verdict that followed the clock, not the code. The count is
// exact: this program is linked with --wrap for cos, sin, sincos and their float forms (CMakeLists.txt),
// so every call from ps_core or from this file goes through the counters below. The reference first
// proves the counter sees the calls (2 per sample, or one sincos per sample when the compiler merges
// them); the new shifter must then evaluate them a fixed few times per block, whatever its size.
void testCost() {
    constexpr int kBlocks = 50;
    const int sizes[] = {192, 1, 37, 480, 4096};
    std::vector<float> l, r;
    for (int n : sizes) {
        std::vector<float> inL(static_cast<size_t>(n)), inR(static_cast<size_t>(n));
        makeInput(inL, inR);
        ps::FreqShifter fx;
        fx.prepare(static_cast<float>(kRate));
        fx.setParam(0, 0.7f);
        fx.setParam(1, 0.0f);
        RefShifter ref;
        ref.p = {0.7f, 0.0f, 0.5f, 0.0f};
        long refCalls = 0, newCalls = 0;
        for (int b = 0; b < kBlocks; ++b) {
            l = inL;
            r = inR;
            const long t0 = g_trigCalls;
            ref.process(l.data(), r.data(), n);
            refCalls += g_trigCalls - t0;
            l = inL;
            r = inR;
            const long t1 = g_trigCalls;
            fx.process(l.data(), r.data(), n);
            newCalls += g_trigCalls - t1;
        }
        std::printf("  %4d-frame blocks: %.1f trig calls per block now, %.1f with cos and sin per sample\n", n,
                    static_cast<double>(newCalls) / kBlocks, static_cast<double>(refCalls) / kBlocks);
        CHECK(refCalls >= static_cast<long>(kBlocks) * n);  // the counter sees the per-sample calls
        CHECK(newCalls <= 4L * kBlocks);                   // a few per block, not per sample
        CHECK(newCalls >= kBlocks);                        // the counter sees ps_core's own calls (2 per block today)
    }
}

}  // namespace

// The linker sends every cos, sin and sincos call here (--wrap, CMakeLists.txt); counted, then the real one.
extern "C" {
double __real_cos(double);
double __real_sin(double);
void __real_sincos(double, double*, double*);
float __real_cosf(float);
float __real_sinf(float);
void __real_sincosf(float, float*, float*);
double __wrap_cos(double x) { ++g_trigCalls; return __real_cos(x); }
double __wrap_sin(double x) { ++g_trigCalls; return __real_sin(x); }
void __wrap_sincos(double x, double* s, double* c) { ++g_trigCalls; __real_sincos(x, s, c); }
float __wrap_cosf(float x) { ++g_trigCalls; return __real_cosf(x); }
float __wrap_sinf(float x) { ++g_trigCalls; return __real_sinf(x); }
void __wrap_sincosf(float x, float* s, float* c) { ++g_trigCalls; __real_sincosf(x, s, c); }
}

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
