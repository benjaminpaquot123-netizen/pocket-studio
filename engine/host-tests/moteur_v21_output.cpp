// MOTEUR-V21 E1 (docs/lots/MOTEUR-V21.md): on the phone the latency test reported "output shared,
// 192 x 5 frames" although the output asks for Exclusive. Two causes are simulated here:
//  - an exclusive endpoint that is still busy right after the previous exclusive stream closed
//    (AAudio then quietly hands a shared stream): the open must try again a few ms later, and
//    write in the engine log why the output stays shared when the device keeps refusing;
//  - the underruns every new stream reports at its start (each latency measure reopens the
//    streams): they taught the buffer tuning one burst per reopen, 2 -> 5 after three measures.
// The policy lives at the top of android/AudioHost.h, free of Android (PS_OUTPUT_POLICY_ONLY).

#define PS_OUTPUT_POLICY_ONLY
#include "AudioHost.h"
#include "OutputTuning.h"

#include <cstdio>
#include <cstring>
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

// A device whose exclusive endpoint frees busyAfterCloseMs after an exclusive stream closed.
struct FakeDevice {
    int64_t nowMs = 0;
    int64_t exclusiveFreeAtMs = 0;
    int busyAfterCloseMs = 30;
    bool grantsExclusive = true;
    int failNextOpens = 0;
    Policy::Got current = Policy::Failed;
    int opens = 0;
    int64_t sleptMs = 0;
    std::vector<std::string> log;

    Policy::Got open(bool exclusive) {
        ++opens;
        if (failNextOpens > 0) {
            --failNextOpens;
            current = Policy::Failed;
            return current;
        }
        current = (exclusive && grantsExclusive && nowMs >= exclusiveFreeAtMs) ? Policy::Exclusive : Policy::Shared;
        return current;
    }
    void close() {
        if (current == Policy::Exclusive) exclusiveFreeAtMs = nowMs + busyAfterCloseMs;
        current = Policy::Failed;
    }
    Policy::Outcome openOutput(bool wantExclusive) {
        return Policy::open(
            wantExclusive, [this](bool e) { return open(e); }, [this] { close(); },
            [this](int ms) {
                nowMs += ms;
                sleptMs += ms;
            },
            [this](const char* what, int a, int b) {
                char line[160];
                std::snprintf(line, sizeof(line), "%s (%d, %d)", what, a, b);
                log.emplace_back(line);
            });
    }
};

void testReopenRightAfterClose() {
    std::printf("exclusive endpoint still busy right after a close\n");
    FakeDevice d;
    CHECK(d.openOutput(true).got == Policy::Exclusive);  // the normal output
    d.close();                                             // the latency test closes it...
    const auto o = d.openOutput(true);                     // ...and opens its own at once
    std::printf("  got %s after %d attempt(s), %lld ms of waiting, %zu log line(s)\n",
                o.got == Policy::Exclusive ? "exclusive" : "shared", o.attempts,
                static_cast<long long>(d.sleptMs), d.log.size());
    CHECK(o.got == Policy::Exclusive);
    CHECK(o.attempts >= 2);
    CHECK(d.sleptMs <= 100);
    CHECK(!d.log.empty());  // the downgrade seen on the way is written down
}

void testDeviceRefusesExclusive() {
    std::printf("device that never grants exclusive\n");
    FakeDevice d;
    d.grantsExclusive = false;
    const auto o = d.openOutput(true);
    std::printf("  got %s after %d attempt(s), %lld ms of waiting\n", o.got == Policy::Exclusive ? "exclusive" : "shared",
                o.attempts, static_cast<long long>(d.sleptMs));
    for (const auto& line : d.log) std::printf("  log: %s\n", line.c_str());
    CHECK(o.got == Policy::Shared);  // still plays
    CHECK(o.attempts <= 3);
    CHECK(d.sleptMs <= 100);
    CHECK(!d.log.empty());           // and the engine log says why
}

void testPlainCases() {
    std::printf("exclusive at once, shared asked, open failing on a retry\n");
    {
        FakeDevice d;
        const auto o = d.openOutput(true);
        CHECK(o.got == Policy::Exclusive);
        CHECK(o.attempts == 1);
        CHECK(d.sleptMs == 0);
        CHECK(d.log.empty());
    }
    {
        FakeDevice d;
        const auto o = d.openOutput(false);
        CHECK(o.got == Policy::Shared);
        CHECK(o.attempts == 1);
        CHECK(d.sleptMs == 0);
    }
    {
        // The first open gives shared, the retry fails to open: fall back to a shared stream
        // rather than leave the output closed.
        struct Seq {
            int n = 0;
        } seq;
        int64_t slept = 0;
        const auto o = Policy::open(
            true,
            [&](bool) {
                ++seq.n;
                return seq.n == 2 ? Policy::Failed : Policy::Shared;
            },
            [] {}, [&](int ms) { slept += ms; }, [](const char*, int, int) {});
        CHECK(o.got == Policy::Shared);
        CHECK(slept <= 100);
    }
}

// Buffer tuning across a latency test of three measures: every stream opening reports one
// underrun at its start; the user's setting is 2 bursts and nothing else underruns.
void testTuningAcrossReopens() {
    std::printf("buffer tuning across three latency measures\n");
    const int user = 2, maxBursts = 8;
    int tuned = user, xruns = 0, answered = 0;
    int64_t nowMs = 0, quietSince = 0, startedAt = 0;
    auto poll = [&] {
        const int counted = Policy::countableXruns(xruns - answered, nowMs - startedAt);
        tuned = ps::BufferTuner::next(tuned, counted, nowMs, quietSince, user, maxBursts);
        answered = xruns;
    };
    auto openStream = [&](bool latencyTest) {
        const int bursts = Policy::burstsAtOpen(tuned, user, latencyTest);
        if (!latencyTest) tuned = bursts;  // as AudioHost::openOutput: the test keeps what was learned
        startedAt = nowMs;
    };
    openStream(false);
    for (int measure = 0; measure < 3; ++measure) {
        openStream(true);  // the test's own output
        nowMs += 40;
        ++xruns;           // the start-up underrun
        for (int i = 0; i < 8; ++i, nowMs += 250) poll();
        openStream(false);  // the usual output back
        nowMs += 40;
        ++xruns;
        for (int i = 0; i < 2; ++i, nowMs += 250) poll();
    }
    std::printf("  bursts after the test: %d (user setting %d)\n", tuned, user);
    CHECK(tuned == user);
    CHECK(Policy::burstsAtOpen(5, 2, true) == 2);   // a latency test measures the smallest buffer
    CHECK(Policy::burstsAtOpen(5, 2, false) == 5);  // a reopen keeps what underruns taught

    // A size learned from underruns survives a latency test (the test measures with its own).
    tuned = 4;
    openStream(true);
    openStream(false);
    CHECK(tuned == 4);
    tuned = user;

    // A real underrun once the stream runs still grows the buffer.
    nowMs += 3000;
    ++xruns;
    poll();
    std::printf("  bursts after an underrun in steady play: %d\n", tuned);
    CHECK(tuned == user + 1);
}


// MS29-03 (tri moteur seul v29): the output ran shared without MMAP. The order of the tries is
// proven here: Exclusive + LowLatency with MMAP allowed first, shared only when the device
// refuses, and the reason of a fallback readable afterwards (not only in the log).
void testOpenOrderAndFallbackReason() {
    std::printf("MS29-03: exclusive + low latency + MMAP first, fallback reason readable\n");
    using R = Policy::Fallback;
    // Every try asks low latency with MMAP allowed; the first asks exclusive.
    const auto first = Policy::request(true);
    CHECK(first.exclusive);
    CHECK(first.lowLatency);
    CHECK(first.mmapAllowed);
    const auto shared = Policy::request(false);
    CHECK(!shared.exclusive);
    CHECK(shared.lowLatency);
    CHECK(shared.mmapAllowed);
    // MMAP switched on before opening when the phone supports it and it is off.
    CHECK(Policy::shouldEnableMMap(true, false));
    CHECK(!Policy::shouldEnableMMap(true, true));
    CHECK(!Policy::shouldEnableMMap(false, false));
    {
        // A device that grants exclusive: one try, exclusive, no fallback.
        FakeDevice d;
        std::vector<bool> asked;
        const auto o = Policy::open(
            true, [&](bool e) { asked.push_back(e); return d.open(e); }, [&] { d.close(); }, [](int) {},
            [](const char*, int, int) {});
        CHECK(asked.size() == 1 && asked[0]);
        CHECK(Policy::fallbackReason(true, o, true, true, true) == R::None);
        CHECK(Policy::fallbackReason(true, o, true, true, false) == R::NoMMap);
        CHECK(Policy::fallbackReason(true, o, false, true, true) == R::LowLatencyRefused);
        CHECK(Policy::fallbackReason(true, o, true, false, false) == R::None);  // no MMAP on this phone
    }
    {
        // A device that never grants exclusive: every try asks exclusive, it stays shared.
        FakeDevice d;
        d.grantsExclusive = false;
        std::vector<bool> asked;
        const auto o = Policy::open(
            true, [&](bool e) { asked.push_back(e); return d.open(e); }, [&] { d.close(); }, [](int) {},
            [](const char*, int, int) {});
        CHECK(!asked.empty() && asked[0]);
        for (bool e : asked) CHECK(e);
        CHECK(o.got == Policy::Shared);
        CHECK(Policy::fallbackReason(true, o, true, true, true) == R::ExclusiveRefused);
    }
    {
        // A retry fails to open: the shared fallback is the last try, never the first.
        int n = 0;
        std::vector<bool> asked;
        const auto o = Policy::open(
            true,
            [&](bool e) {
                asked.push_back(e);
                ++n;
                return n == 2 ? Policy::Failed : Policy::Shared;
            },
            [] {}, [](int) {}, [](const char*, int, int) {});
        CHECK(asked.size() == 3 && asked[0] && asked[1] && !asked[2]);
        CHECK(o.retryFailed);
        CHECK(Policy::fallbackReason(true, o, true, true, true) == R::ExclusiveRetryFailed);
    }
    {
        // Shared asked (the latency test's shared configs) and an open that fails.
        Policy::Outcome sharedOut;
        sharedOut.got = Policy::Shared;
        sharedOut.attempts = 1;
        CHECK(Policy::fallbackReason(false, sharedOut, true, true, true) == R::SharedAsked);
        Policy::Outcome failed;
        CHECK(Policy::fallbackReason(true, failed, true, true, true) == R::OpenFailed);
    }
    // Every reason reads as text.
    for (int r = 0; r <= static_cast<int>(Policy::kLastFallback); ++r) {
        const char* t = Policy::fallbackText(static_cast<R>(r));
        CHECK(t != nullptr && t[0] != '\0');
    }
}

// M3 (tour-9 moteur-1215): v34 said "shared, no MMAP" on every run, never why. AAudio gives an
// exclusive stream only on the MMAP path: when the phone refuses MMAP to the app (the phone's
// log: "mmap mode denied for clientName ..."), or has no MMAP at all, exclusive comes back
// shared. The reason says that, in the stream info the report reads (index 18 of
// nativeStreamInfo), not "device refused exclusive" with no cause.
void testSharedBecauseOfMMapSaysWhy() {
    std::printf("M3: exclusive refused because MMAP was refused or missing says so\n");
    using R = Policy::Fallback;
    FakeDevice d;
    d.grantsExclusive = false;
    std::vector<bool> asked;
    const auto o = Policy::open(
        true, [&](bool e) { asked.push_back(e); return d.open(e); }, [&] { d.close(); }, [](int) {},
        [](const char*, int, int) {});
    // Exclusive asked on every try, shared only because the device handed it.
    CHECK(!asked.empty());
    for (bool e : asked) CHECK(e);
    CHECK(o.got == Policy::Shared);
    // MMAP supported by the phone but not given to this stream: the phone refused MMAP.
    CHECK(Policy::fallbackReason(true, o, true, true, false) == R::MMapDenied);
    // No MMAP on this phone at all: exclusive cannot exist here.
    CHECK(Policy::fallbackReason(true, o, true, false, false) == R::NoMMapOnPhone);
    // MMAP given yet still shared: the device refused exclusive itself.
    CHECK(Policy::fallbackReason(true, o, true, true, true) == R::ExclusiveRefused);
    // The retry that failed to open stays its own reason only when MMAP was there.
    Policy::Outcome retry = o;
    retry.retryFailed = true;
    CHECK(Policy::fallbackReason(true, retry, true, true, true) == R::ExclusiveRetryFailed);
    CHECK(Policy::fallbackReason(true, retry, true, true, false) == R::MMapDenied);
    // Granted exclusive stays "none"; shared asked stays "shared asked" whatever MMAP did.
    Policy::Outcome ok;
    ok.got = Policy::Exclusive;
    ok.attempts = 1;
    CHECK(Policy::fallbackReason(true, ok, true, true, true) == R::None);
    Policy::Outcome sharedAsked;
    sharedAsked.got = Policy::Shared;
    CHECK(Policy::fallbackReason(false, sharedAsked, true, true, false) == R::SharedAsked);
    // The texts name MMAP, and the codes stay stable for the report (append only).
    CHECK(std::strstr(Policy::fallbackText(R::MMapDenied), "MMAP") != nullptr);
    CHECK(std::strstr(Policy::fallbackText(R::NoMMapOnPhone), "MMAP") != nullptr);
    CHECK(static_cast<int>(R::OpenFailed) == 6);
    CHECK(static_cast<int>(R::MMapDenied) == 7);
    CHECK(static_cast<int>(R::NoMMapOnPhone) == 8);
    CHECK(Policy::kLastFallback == R::NoMMapOnPhone);
}

}  // namespace

int main() {
    std::printf("moteur_v21_output\n");
    testReopenRightAfterClose();
    testDeviceRefusesExclusive();
    testPlainCases();
    testTuningAcrossReopens();
    testOpenOrderAndFallbackReason();
    testSharedBecauseOfMMapSaysWhy();
    if (g_failures) {
        std::printf("moteur_v21_output: %d FAILED\n", g_failures);
        return 1;
    }
    std::printf("moteur_v21_output: all passed\n");
    return 0;
}
