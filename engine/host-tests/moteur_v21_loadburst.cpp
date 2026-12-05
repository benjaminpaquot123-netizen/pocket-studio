// MOTEUR-V21 E3 (docs/lots/MOTEUR-V21.md): on the phone the worst blocks of a song (103 to 140 %
// of the block's time) came about one second after the start, in every style: the commands that
// load the song (thousands of steps, instruments and effect switches) were applied by a few
// callbacks, kLiveCommandBudget each, however long they took on a slow phone. A live stream now
// also stops applying commands once they have used their share of the block's time; the rest
// waits for the next callback (a staged scene is still taken whole).
// The slow phone is simulated by commands that cost more than usual: instruments put in use and
// out again (each stops its voices), 1024 of them take longer than a whole 64-frame block here,
// as a song load does on a 192-frame block of the phone.

#include "Effects.h"
#include "Engine.h"
#include "Mixer.h"

#include <algorithm>
#include <chrono>
#include <cstdio>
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
constexpr int kBlock = 64;  // 1.33 ms

using Clock = std::chrono::steady_clock;

// A song load: costly commands, then the transport. Returns the worst callback (us) and how
// many callbacks it took for everything to be applied.
struct Burst {
    double worstUs = 0.0;
    double quietUs = 0.0;
    int callbacks = 0;
    bool playing = false;
};

Burst load(bool live) {
    using ps::CommandType;
    ps::Engine e(kRate);
    if (live) e.setCommandBudget(ps::Engine::kLiveCommandBudget);
    std::vector<float> out(2 * kBlock);
    Burst b;
    for (int i = 0; i < 200; ++i) {  // warm up, then the cost of a callback with nothing to apply
        const auto t0 = Clock::now();
        e.process(nullptr, 0, 0, out.data(), kBlock, 2);
        if (i >= 100) b.quietUs = std::max(b.quietUs, std::chrono::duration<double, std::micro>(Clock::now() - t0).count());
    }
    int posted = 0;
    for (int i = 0; i < 4000; ++i)  // instruments put in use and out again (each stops its voices)
        posted += e.post({CommandType::SetTrackOn, float((i / 7) % 2), 1 + i % 7}) ? 1 : 0;
    posted += e.post({CommandType::SetPlaying, 1.0f}) ? 1 : 0;
    CHECK(posted == 4001);
    while (!e.isPlaying() && b.callbacks < 100000) {
        const auto t0 = Clock::now();
        e.process(nullptr, 0, 0, out.data(), kBlock, 2);
        b.worstUs = std::max(b.worstUs, std::chrono::duration<double, std::micro>(Clock::now() - t0).count());
        ++b.callbacks;
    }
    b.playing = e.isPlaying();
    return b;
}

void testLoadBurst() {
    const double periodUs = 1e6 * kBlock / kRate;
    const Burst offline = load(false);
    std::printf("  everything in one callback: %.0f us (block %.0f us)\n", offline.worstUs, periodUs);
    CHECK(offline.callbacks == 1);
    CHECK(offline.playing);
    // Best of three live runs: a single run can catch the host's scheduler (shared CI machine).
    Burst live = load(true);
    for (int run = 1; run < 3 && live.worstUs >= 0.6 * periodUs + live.quietUs; ++run) {
        const Burst again = load(true);
        if (again.worstUs - again.quietUs < live.worstUs - live.quietUs) live = again;
    }
    std::printf("  live: worst callback %.0f us over %d callbacks (quiet %.0f us)\n", live.worstUs, live.callbacks,
                live.quietUs);
    CHECK(live.playing);  // everything applied in the end, the transport last
#if defined(__SANITIZE_ADDRESS__) || defined(__SANITIZE_THREAD__)
    std::printf("  time share skipped under a sanitizer\n");
#else
    // The simulated load must really be too long for a block, or the test proves nothing.
    CHECK(offline.worstUs > 2.0 * periodUs);
    // Commands keep to their share (a quarter of the block, plus the one command that ends it).
    CHECK(live.worstUs < 0.6 * periodUs + live.quietUs);
    CHECK(live.callbacks < 2000);  // and the song still loads quickly (well under a second here)
#endif
}

}  // namespace

int main() {
    std::printf("moteur_v21_loadburst\n");
    testLoadBurst();
    if (g_failures) {
        std::printf("moteur_v21_loadburst: %d FAILED\n", g_failures);
        return 1;
    }
    std::printf("moteur_v21_loadburst: all passed\n");
    return 0;
}
