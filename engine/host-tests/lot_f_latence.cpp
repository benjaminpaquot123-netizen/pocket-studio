// Lot F, F1 (BenStudio Test v24, Xiaomi 2611FPNFAG, Android 17): the latency test measured
// 85 ms round trip with the output reported shared (192 x 2 frames). AAudio grants exclusive
// only on the MMAP path: the open policy makes sure MMAP is on before an exclusive open (a
// policy-level model; on the phone Oboe usually has it on already, so the real cause is checked
// there through the report, which now says what the test's streams were really granted). The
// latency test measures with one burst when it got exclusive; info() tunes that test buffer
// from one burst (BufferTuner::next(1, ...) below is the call it makes), never the usual one.
// The policy lives at the top of android/AudioHost.h, free of Android (PS_OUTPUT_POLICY_ONLY).

#define PS_OUTPUT_POLICY_ONLY
#include "AudioHost.h"
#include "OutputTuning.h"

#include <cstdio>
#include <string>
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

using Policy = ps::OutputOpenPolicy;

// A phone that supports MMAP but keeps it off until asked; exclusive only exists on MMAP.
struct MMapPhone {
    bool mmapSupported = true;
    bool mmapEnabled = false;
    int enableCalls = 0;
    int opens = 0;
    std::vector<std::string> log;

    bool enableMMap() {
        ++enableCalls;
        if (mmapSupported) mmapEnabled = true;
        return mmapEnabled;
    }
    Policy::Got open(bool exclusive) {
        ++opens;
        return (exclusive && mmapEnabled) ? Policy::Exclusive : Policy::Shared;
    }
    Policy::Outcome openOutput(bool wantExclusive) {
        return Policy::open(
            wantExclusive, [this] { return enableMMap(); }, [this](bool e) { return open(e); }, [] {},
            [](int) {},
            [this](const char* what, int a, int b) {
                char line[160];
                std::snprintf(line, sizeof(line), "%s (%d, %d)", what, a, b);
                log.emplace_back(line);
            });
    }
};

void testMMapOffByDefault() {
    std::printf("phone with MMAP supported but off by default\n");
    MMapPhone p;
    const auto o = p.openOutput(true);
    std::printf("  got %s after %d attempt(s), MMAP %s\n", o.got == Policy::Exclusive ? "exclusive" : "shared",
                o.attempts, p.mmapEnabled ? "on" : "off");
    CHECK(p.mmapEnabled);
    CHECK(o.got == Policy::Exclusive);
    CHECK(o.attempts == 1);
}

void testNoMMapFallsBackShared() {
    std::printf("phone without MMAP: shared, and the log says why\n");
    MMapPhone p;
    p.mmapSupported = false;
    const auto o = p.openOutput(true);
    for (const auto& line : p.log) std::printf("  log: %s\n", line.c_str());
    CHECK(o.got == Policy::Shared);  // still plays
    CHECK(!p.log.empty());
    bool saysMMap = false;
    for (const auto& line : p.log) saysMMap = saysMMap || line.find("MMAP") != std::string::npos;
    CHECK(saysMMap);
}

void testSharedAskedLeavesMMapAlone() {
    std::printf("shared asked: MMAP left as it is\n");
    MMapPhone p;
    const auto o = p.openOutput(false);
    CHECK(o.got == Policy::Shared);
    CHECK(p.enableCalls == 0);
}

void testLatencyTestBuffer() {
    std::printf("latency test buffer: one burst when exclusive\n");
    CHECK(Policy::burstsAtOpen(2, 2, true, true) == 1);   // exclusive MMAP: smallest safe buffer
    CHECK(Policy::burstsAtOpen(2, 2, true, false) == 2);  // shared: the user's setting
    CHECK(Policy::burstsAtOpen(4, 2, false, true) == 4);  // usual output: what underruns taught
    CHECK(Policy::burstsAtOpen(4, 2, false, false) == 4);
    // An underrun during the test still grows the one-burst buffer.
    int64_t quietSince = 0;
    const int grown = ps::BufferTuner::next(1, 1, 3000, quietSince, 1, 8);
    std::printf("  one burst after an underrun: %d\n", grown);
    CHECK(grown == 2);
}

}  // namespace

int main() {
    std::printf("lot_f_latence\n");
    testMMapOffByDefault();
    testNoMMapFallsBackShared();
    testSharedAskedLeavesMMapAlone();
    testLatencyTestBuffer();
    if (g_failures) {
        std::printf("lot_f_latence: %d FAILED\n", g_failures);
        return 1;
    }
    std::printf("lot_f_latence: all passed\n");
    return 0;
}
