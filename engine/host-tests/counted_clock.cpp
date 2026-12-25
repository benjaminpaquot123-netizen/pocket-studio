// Lot K4 (2026-12-09): the host tests that judged a CPU load or a duration on the wall clock
// (engine_tests.cpp, CHECK_COST / CHECK_COUNTED) are judged here on a counted clock instead: the
// engine's own sources are compiled with -fsanitize-coverage=trace-pc (ps_core_counted) and every
// basic block they run advances the clock: one nanosecond for the engine's steady_clock::now()
// (wrapped at link time), 2^-30 s for threadSeconds() (exact in a double). Both read it, so a load or a duration follows the work
// only: the same verdict on every machine and under any load. The bars are 1.4x the counted value.
// engine_tests.cpp is included whole with PS_COUNTED_CLOCK (its main renamed engineTestsMain).
// CMakeLists.txt links this file as a library after the counted objects, so that their copies of
// the headers' inline functions are the ones kept (counted), as for cost_count.
#define PS_COUNTED_CLOCK 1
#include "engine_tests.cpp"

#include <chrono>
#include <cstdint>
#include <cstdio>
#include <string>
#include <vector>

uint64_t g_ticks = 0;  // basic blocks of the engine run since start: the counted clock

extern "C" std::chrono::steady_clock::time_point __wrap__ZNSt6chrono3_V212steady_clock3nowEv() {
    return std::chrono::steady_clock::time_point(std::chrono::nanoseconds(int64_t(g_ticks)));
}

extern "C" void __sanitizer_cov_trace_pc() { ++g_ticks; }

int main(int argc, char** argv) {
    // Each timed test runs twice: the same counted values both times, bit for bit (the counted clock
    // follows the work only), each under its bar.
    const char* const timed[] = {
        "round_trip_analysis_fast", "full_kit_cpu", "acid_cpu", "synth_voices_and_cpu", "synth_unison",
        "eight_inserts_cpu", "plaits", "a4_worst_case_at_every_buffer_and_rate", "ht_engine_reports_its_worst_block",
        "g1b_layers_cpu_budget", "m17_worst_case_live_cpu_bench", "p38_multizone_no_alloc_and_cpu",
        "restes_eight_audio_tracks", "r3539_clear_zones_cheap", "r3539_eight_multizone_tracks", "kit_v3_cpu",
        "tempo4e_live_tempo_bench",
    };
    int failures = 0, judged = 0;
    for (const char* name : timed) {
        if (argc > 1 && std::string(argv[1]) != name) continue;  // one test by name (measuring a bar)
        const char* const args[] = {"engine_tests_counted", name};
        g_counted.clear();
        const int first = engineTestsMain(2, args);
        if (g_testsRun != 1) std::printf("  FAIL: %s is not a test (renamed?): nothing judged\n", name);
        const bool ran = g_testsRun == 1;
        const std::vector<double> once = g_counted;
        g_counted.clear();
        const int again = engineTestsMain(2, args);
        bool same = once.size() == g_counted.size();
        for (size_t i = 0; same && i < once.size(); ++i) same = once[i] == g_counted[i];
        if (!same) {
            std::printf("  FAIL: %s not the same counted values twice (%zu, then %zu)\n", name, once.size(), g_counted.size());
            for (size_t i = 0; i < once.size() && i < g_counted.size(); ++i)
                if (once[i] != g_counted[i]) std::printf("    #%zu: %.17g then %.17g\n", i, once[i], g_counted[i]);
        }
        failures += (ran && first == 0 && again == 0 && same) ? 0 : 1;
        ++judged;
    }
    if (judged == 0) {  // a name that is not a timed test (or an option): say so, never a silent pass
        std::printf("engine_tests_counted: %s is not a timed test, nothing judged here\n", argc > 1 ? argv[1] : "?");
        return 0;
    }
    std::printf(failures == 0 ? "engine_tests_counted: all timed tests judged on counted work\n"
                              : "engine_tests_counted: %d timed test(s) failed\n", failures);
    return failures == 0 ? 0 : 1;
}
