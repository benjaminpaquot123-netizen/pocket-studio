// Lot D (docs/lots/D-MOTEUR.md), D1 and D2: the output-opening policy, free of Android.
//  D1: the phone measured 83.67 ms round trip with a SHARED output of 192 x 2 frames although the
//      app asks for Exclusive + LowLatency. Many devices give their MMAP endpoint only in I16/I24:
//      the open must climb an explicit ladder (exclusive, exclusive with format conversion, shared,
//      shared with conversion) and publish what it got (rung, sharing, burst, capacity) through
//      atomics any thread reads, so the report says what the phone really granted.
//  D2: a shared output called back with 2.7 to 3.4 blocks between callbacks for a buffer of two
//      blocks: the buffer must count the real callback size (not only the reported burst), never
//      hold less than two of them, and grow after underruns.

#define PS_OUTPUT_POLICY_ONLY
#include "AudioHost.h"
#include "OutputTuning.h"

#include <cstdio>
#include <string>
#include <thread>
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

// A device that grants its exclusive (MMAP) endpoint only to some requests.
struct LadderDevice {
    bool exclusivePlain = false;      // exclusive in Float, no conversion
    bool exclusiveConverted = false;  // exclusive once Oboe may convert I16/I24 <-> Float
    bool failShared = false;          // a shared open fails too
    std::vector<Policy::Request> asked;
    int64_t sleptMs = 0;
    std::vector<std::string> log;

    Policy::Got open(Policy::Request r) {
        asked.push_back(r);
        if (r.exclusive) {
            if (exclusivePlain || (r.conversion && exclusiveConverted)) return Policy::Exclusive;
        }
        return failShared ? Policy::Failed : Policy::Shared;
    }
    Policy::LadderOutcome openOutput(bool wantExclusive) {
        return Policy::openLadder(
            wantExclusive, [this](Policy::Request r) { return open(r); }, [] {},
            [this](int ms) { sleptMs += ms; },
            [this](const char* what, int a, int b) {
                char line[160];
                std::snprintf(line, sizeof(line), "%s (%d, %d)", what, a, b);
                log.emplace_back(line);
            });
    }
};

void testLadderOrder() {
    std::printf("explicit fallback ladder\n");
    CHECK(Policy::kLadder[Policy::ExclusivePlain].exclusive && !Policy::kLadder[Policy::ExclusivePlain].conversion);
    CHECK(Policy::kLadder[Policy::ExclusiveConverted].exclusive &&
          Policy::kLadder[Policy::ExclusiveConverted].conversion);
    CHECK(!Policy::kLadder[Policy::SharedPlain].exclusive && !Policy::kLadder[Policy::SharedPlain].conversion);
    CHECK(!Policy::kLadder[Policy::SharedConverted].exclusive && Policy::kLadder[Policy::SharedConverted].conversion);
    {
        LadderDevice d;
        d.exclusivePlain = true;
        const auto o = d.openOutput(true);
        CHECK(o.got == Policy::Exclusive);
        CHECK(o.rung == Policy::ExclusivePlain);
        CHECK(o.attempts == 1);
    }
    {
        // The usual phone case: Float refused in exclusive, granted once conversion is allowed.
        LadderDevice d;
        d.exclusiveConverted = true;
        const auto o = d.openOutput(true);
        std::printf("  I16-only MMAP endpoint: got %s, rung %d after %d attempt(s)\n",
                    o.got == Policy::Exclusive ? "exclusive" : "shared", o.rung, o.attempts);
        CHECK(o.got == Policy::Exclusive);
        CHECK(o.rung == Policy::ExclusiveConverted);
        CHECK(d.sleptMs <= 100);
        CHECK(!d.log.empty());
    }
    {
        // A phone that really refuses: shared, and the rung says it was asked all the way down.
        LadderDevice d;
        const auto o = d.openOutput(true);
        CHECK(o.got == Policy::Shared);
        CHECK(o.rung == Policy::SharedConverted);
        CHECK(d.asked.size() >= 2);
        CHECK(d.asked.back().exclusive && d.asked.back().conversion);
    }
    {
        // Exclusive opens fail outright: the shared rungs in order, never a closed output.
        LadderDevice d;
        int n = 0;
        const auto o = Policy::openLadder(
            true,
            [&](Policy::Request r) {
                ++n;
                d.asked.push_back(r);
                return r.exclusive ? Policy::Failed : Policy::Shared;
            },
            [] {}, [](int) {}, [](const char*, int, int) {});
        CHECK(o.got == Policy::Shared);
        CHECK(o.rung == Policy::SharedPlain);
        CHECK(o.attempts == n);
    }
    {
        // Shared asked (a latency configuration): no exclusive rung at all.
        LadderDevice d;
        d.exclusivePlain = true;
        const auto o = d.openOutput(false);
        CHECK(o.got == Policy::Shared);
        CHECK(o.rung == Policy::SharedPlain);
        CHECK(d.asked.size() == 1);
    }
}

void testModePublished() {
    std::printf("mode published through atomics\n");
    ps::OutputModeBoard board;
    CHECK(board.read().rung == -1);
    ps::OutputMode m;
    m.rung = Policy::ExclusiveConverted;
    m.attempts = 4;
    m.exclusive = true;
    m.mmap = true;
    m.burst = 96;
    m.capacity = 3072;
    m.buffer = 192;
    std::thread writer([&] { board.publish(m); });
    writer.join();
    const auto r = board.read();
    CHECK(r.rung == Policy::ExclusiveConverted);
    CHECK(r.attempts == 4);
    CHECK(r.exclusive && r.mmap);
    CHECK(r.burst == 96 && r.capacity == 3072 && r.buffer == 192);
}

void testRealBurstSizing() {
    std::printf("buffer sized on the real callback size\n");
    ps::RealBurst real;
    CHECK(real.frames() == 0);
    real.see(192);
    real.see(384);
    real.see(192);
    CHECK(real.frames() == 384);
    real.reset();
    CHECK(real.frames() == 0);

    // Reported burst 192, callbacks of 384: two real bursts, not two reported ones.
    CHECK(Policy::bufferFrames(192, 384, 2, 3072) == 768);
    CHECK(Policy::bufferFrames(192, 0, 2, 3072) == 384);
    // Never fewer than two bursts, in shared as in exclusive.
    CHECK(Policy::bufferFrames(96, 96, 1, 3072) == 192);
    CHECK(Policy::bufferFrames(192, 192, 0, 3072) == 384);
    // Capped by what the stream can hold.
    CHECK(Policy::bufferFrames(192, 384, 8, 1920) == 1920);
    // The user's setting and a fresh open never go below two bursts.
    CHECK(Policy::clampUserBursts(1) == 2);
    CHECK(Policy::clampUserBursts(0) == 2);
    CHECK(Policy::clampUserBursts(3) == 3);
    CHECK(Policy::clampUserBursts(12) == ps::BufferTuner::kMaxBursts);
    CHECK(Policy::burstsAtOpen(1, 1, true) >= 2);
    CHECK(Policy::burstsAtOpen(1, 2, false) >= 2);

    // Underruns still grow the buffer, on the real burst's scale.
    int64_t quiet = 0;
    const int maxBursts = 3072 / 384;
    CHECK(ps::BufferTuner::next(2, 1, 1000, quiet, 2, maxBursts) == 3);
    CHECK(Policy::bufferFrames(192, 384, 3, 3072) == 1152);
}

}  // namespace

int main() {
    std::printf("lotd_output\n");
    testLadderOrder();
    testModePublished();
    testRealBurstSizing();
    if (g_failures) {
        std::printf("lotd_output: %d FAILED\n", g_failures);
        return 1;
    }
    std::printf("lotd_output: all passed\n");
    return 0;
}
