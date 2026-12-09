// MOTEUR-V21 E3 (docs/lots/MOTEUR-V21.md): on the phone the worst blocks of a song (103 to 140 %
// of the block's time) came about one second after the start, in every style: the commands that
// load the song (thousands of steps, instruments and effect switches) were applied by a few
// callbacks, kLiveCommandBudget each, however long they took on a slow phone. A live stream now
// also stops applying commands once they have used their share of the block's time; the rest
// waits for the next callback (a staged scene is still taken whole).
// The slow phone is simulated by commands that cost more than usual: instruments put in use and
// out again (each stops its voices), 1024 of them take longer than a whole 64-frame block here,
// as a song load does on a 192-frame block of the phone.

// Lot K3 (2026-12-09): nothing here is timed any more. The engine is the counted copy
// (CMakeLists.txt, ps_core_counted: -fsanitize-coverage=trace-pc), every basic block it runs adds
// one to g_blocks, and its steady_clock::now() is wrapped to read that count as time
// (kNsPerBlock each). The engine's own time share (Engine.cpp, kCommandTimeShare) then cuts the
// commands on counted work, and the verdict is the same on any machine, loaded or not.

#include "Effects.h"
#include "Engine.h"
#include "Mixer.h"

#include <algorithm>
#include <chrono>
#include <cstdint>
#include <cstdio>
#include <vector>

#if PS_COUNTED_CLOCK
namespace {
uint64_t g_blocks = 0;
// Close to what a block costs on this machine's x86 core (2026-12-09: a quiet 64-frame callback is
// 39 852 blocks counted and about 32 us timed, about 0.8 ns a block). A phone is 3 to 4 times slower; the share logic
// only needs the load to be really longer than a block, which the offline check holds.
constexpr uint64_t kNsPerBlock = 1;
}  // namespace
extern "C" void __sanitizer_cov_trace_pc() { ++g_blocks; }
extern "C" std::chrono::steady_clock::time_point __wrap__ZNSt6chrono3_V212steady_clock3nowEv() {
    return std::chrono::steady_clock::time_point(std::chrono::nanoseconds(int64_t(g_blocks * kNsPerBlock)));
}
#endif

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

#if PS_COUNTED_CLOCK
uint64_t work() { return g_blocks; }
#else
uint64_t work() { return 0; }  // under the sanitizers: nothing counted, the cost checks are skipped
#endif

// A song load: costly commands, then the transport. The worst callback and the quiet one in
// counted blocks, and how many callbacks it took for everything to be applied.
struct Burst {
    uint64_t worst = 0;
    uint64_t quiet = 0;
    uint64_t total = 0;  // the whole load, every callback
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
        const uint64_t w0 = work();
        e.process(nullptr, 0, 0, out.data(), kBlock, 2);
        if (i >= 100) b.quiet = std::max(b.quiet, work() - w0);
    }
    int posted = 0;
    for (int i = 0; i < 4000; ++i)  // instruments put in use and out again (each stops its voices)
        posted += e.post({CommandType::SetTrackOn, float((i / 7) % 2), 1 + i % 7}) ? 1 : 0;
    posted += e.post({CommandType::SetPlaying, 1.0f}) ? 1 : 0;
    CHECK(posted == 4001);
    while (!e.isPlaying() && b.callbacks < 100000) {
        const uint64_t w0 = work();
        e.process(nullptr, 0, 0, out.data(), kBlock, 2);
        b.worst = std::max(b.worst, work() - w0);
        b.total += work() - w0;
        ++b.callbacks;
    }
    b.playing = e.isPlaying();
    return b;
}

void testLoadBurst() {
    const Burst offline = load(false);
    const Burst live = load(true);
    CHECK(offline.callbacks == 1);
    CHECK(offline.playing);
    CHECK(live.playing);  // everything applied in the end, the transport last
#if PS_COUNTED_CLOCK
    const double period = 1e9 * kBlock / kRate / double(kNsPerBlock);  // a block's time, in counted blocks
    std::printf("  everything in one callback: %llu blocks counted (%.2f periods)\n",
                static_cast<unsigned long long>(offline.worst), double(offline.worst) / period);
    std::printf("  live: worst callback %llu blocks (%.2f periods) over %d callbacks, quiet %llu, load %llu\n",
                static_cast<unsigned long long>(live.worst), double(live.worst) / period, live.callbacks,
                static_cast<unsigned long long>(live.quiet), static_cast<unsigned long long>(live.total));
    // Counted, so the same on every pass.
    const Burst again = load(true);
    CHECK(again.worst == live.worst && again.callbacks == live.callbacks && again.total == live.total);
    // The simulated load must really be too long for a block, or the test proves nothing.
    CHECK(double(offline.worst) > 2.0 * period);
    // Commands keep to their share (a fifth of the block, plus the commands that end it).
    CHECK(double(live.worst) < 0.6 * period + double(live.quiet));
    // The song still loads quickly, and its cost holds: bars at 1.4x the counts measured with GCC 13
    // (2026-12-09), so that twice the work per command goes over them.
    constexpr double kMeasuredLoad = 6353593, kMeasuredCallbacks = 24, kMeasuredLiveLoad = 7562122;
    std::printf("  bars: load %.0f, live load %.0f, callbacks %.0f\n", 1.4 * kMeasuredLoad, 1.4 * kMeasuredLiveLoad,
                1.4 * kMeasuredCallbacks);
    CHECK(double(offline.worst) < 1.4 * kMeasuredLoad);
    CHECK(double(live.total) < 1.4 * kMeasuredLiveLoad);
    CHECK(live.callbacks < 1.4 * kMeasuredCallbacks);
#else
    std::printf("  costs skipped under a sanitizer (nothing counted)\n");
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
