// Lot sondes (2026-12-09, AUDIT-PLAN § 2.3, CONTRE-AUDIT § 2-3): what the robot reads of each
// callback, besides the worst block.
//  S1: six cumulative counters of the blocks' time share (< 25, < 50, < 70, < 100, < 150, >= 150 %);
//      a read zeroes nothing.
//  S2: the thread CPU time of the probe's worst block next to its wall time (only when asked for).
//  S3: the smallest and largest numFrames seen.

#include "CallbackLoad.h"
#include "Engine.h"

#include <cstdint>
#include <cstdio>
#include <vector>

namespace {

int g_failures = 0;
#define CHECK(cond)                                                       \
    do {                                                                  \
        if (!(cond)) {                                                    \
            std::printf("  FAIL %s:%d: %s\n", __FILE__, __LINE__, #cond); \
            ++g_failures;                                                 \
        }                                                                 \
    } while (0)

uint64_t total(const ps::CallbackLoad& l) {
    uint64_t n = 0;
    for (int i = 0; i < ps::CallbackLoad::kBins; ++i) n += l.bin(i);
    return n;
}

// S1: a block at 60 % lands in the < 70 % bin; reading (twice) zeroes nothing; each edge goes up.
void testHistogram() {
    ps::CallbackLoad l;
    const float lasted = 0.004f;
    l.add(0.6f * lasted, lasted, 1.0, 192);
    CHECK(l.bin(2) == 1);
    CHECK(total(l) == 1);
    CHECK(l.bin(2) == 1);  // a read is not a take
    const float shares[] = {0.10f, 0.30f, 0.69f, 0.99f, 1.20f, 1.50f, 3.0f};
    const int bins[] = {0, 1, 2, 3, 4, 5, 5};
    for (int i = 0; i < 7; ++i) {
        ps::CallbackLoad one;
        one.add(shares[i] * lasted, lasted, 1.0, 192);
        CHECK(one.bin(bins[i]) == 1);
        CHECK(total(one) == 1);
    }
    for (int i = 0; i < 9; ++i) l.add(0.1f * lasted, lasted, 1.0 + 0.004 * (i + 1), 192);
    CHECK(l.bin(0) == 9);
    CHECK(l.bin(2) == 1);
    (void)l.takeProbe();
    (void)l.takeWorstBlock();
    CHECK(total(l) == 10);  // neither take zeroes the counters
}

// S2 and S3 on the class: the probe's worst block keeps its CPU share; frames range; a take restarts.
void testProbe() {
    ps::CallbackLoad l;
    const float lasted = 0.004f;
    ps::CallbackLoad::Probe p = l.takeProbe();
    CHECK(p.minFrames == 0 && p.maxFrames == 0);  // nothing seen
    CHECK(p.worstCpu < 0.0f);
    l.add(0.3f * lasted, lasted, 1.0, 192, 0.25f * lasted);
    l.add(0.8f * lasted, lasted, 1.004, 96, 0.4f * lasted);
    l.add(0.2f * lasted, lasted, 1.008, 384, 0.2f * lasted);
    p = l.takeProbe();
    CHECK(p.worstBlock > 0.79f && p.worstBlock < 0.81f);
    CHECK(p.worstCpu > 0.39f && p.worstCpu < 0.41f);  // the CPU share of that same block
    CHECK(p.minFrames == 96);
    CHECK(p.maxFrames == 384);
    p = l.takeProbe();
    CHECK(p.worstBlock == 0.0f && p.minFrames == 0 && p.maxFrames == 0);
    l.add(0.5f * lasted, lasted, 1.012, 192);  // no CPU time given: unknown, not zero
    p = l.takeProbe();
    CHECK(p.worstCpu < 0.0f);
    CHECK(p.minFrames == 192 && p.maxFrames == 192);
}

// The engine fills them from process(): every callback counted once, the sizes seen, and the CPU
// time only once the probe is on.
void testEngine() {
    ps::Engine e(48000);
    std::vector<float> out(2 * 512);
    for (int i = 0; i < 20; ++i) e.process(nullptr, 0, 0, out.data(), i % 2 ? 64 : 256, 2);
    uint64_t n = 0;
    for (int i = 0; i < ps::CallbackLoad::kBins; ++i) n += e.loadBin(i);
    CHECK(n == 20);
    ps::CallbackLoad::Probe p = e.takeProbe();
    CHECK(p.minFrames == 64 && p.maxFrames == 256);
    CHECK(p.worstBlock > 0.0f);
    CHECK(p.worstCpu < 0.0f);  // probe off
    e.setCpuProbe(true);
    for (int i = 0; i < 20; ++i) e.process(nullptr, 0, 0, out.data(), 128, 2);
    p = e.takeProbe();
    CHECK(p.worstCpu >= 0.0f);
    CHECK(p.minFrames == 128 && p.maxFrames == 128);
    n = 0;
    for (int i = 0; i < ps::CallbackLoad::kBins; ++i) n += e.loadBin(i);
    CHECK(n == 40);
}

}  // namespace

int main() {
    testHistogram();
    testProbe();
    testEngine();
    if (g_failures) {
        std::printf("callback_probes: %d failure(s)\n", g_failures);
        return 1;
    }
    std::printf("callback_probes: ok\n");
    return 0;
}
