// Lot K2 (2026-12-09): the render cost of the master chain, the 808 and the wide synth, counted
// instead of timed. MasterChain.cpp, DrumKit.cpp and Synth.cpp are compiled a second time with
// -fsanitize-coverage=trace-pc (CMakeLists.txt, ps_cost_counted): the compiler calls
// __sanitizer_cov_trace_pc() at the head of every basic block of those files, and this file counts
// the calls. The count depends on the code and its input only: not on the machine, its load or the
// CPU family (lot K's timed ratio moved 3x between two GitHub runner families, INSTABLES.md).
// The bars are 1.4x the count measured here; twice the work goes over them.
// Lot K4 (2026-12-09): the host tests that judged a CPU load or a duration on the clock
// (engine_tests.cpp, CHECK_COST / CHECK_COUNTED) run here too, by name, on the counted clock: the
// file is included whole with PS_COUNTED_CLOCK, its main renamed engineTestsMain.
#define PS_COUNTED_CLOCK 1
#ifndef PS_REFERENCE_DIR
#define PS_REFERENCE_DIR "reference"  // none of the timed tests reads a reference or a sample
#define PS_SAMPLES_DIR "samples"
#define PS_OUTPUT_DIR "."
#endif
#include "engine_tests.cpp"

#include "DrumKit.h"
#include "Effects.h"
#include "Engine.h"
#include "MasterChain.h"
#include "Mixer.h"
#include "Synth.h"

#include <algorithm>
#include <chrono>
#include <cmath>
#include <cstdint>
#include <cstdio>
#include <vector>

namespace costcount {

uint64_t g_blocks = 0;

constexpr int kRate = 48000;
constexpr int kBlock = 192;

// Kicks and noise, loud and dense, like master_tests.inc's material; its own generator so that the
// input never depends on the standard library's distributions.
void material(std::vector<float>& l, std::vector<float>& r) {
    uint32_t seed = 3;
    double phase = 0.0;
    const int beat = kRate * 60 / 128;
    for (size_t i = 0; i < l.size(); ++i) {
        const double tb = double(int(i) % beat) / kRate;
        phase += 2.0 * M_PI * (50.0 + 110.0 * std::exp(-tb * 40.0)) / kRate;
        seed = seed * 1664525u + 1013904223u;
        const float noise = float(seed >> 8) / float(1u << 24) * 2.0f - 1.0f;
        const float kick = float(std::sin(phase) * std::exp(-tb * 8.0));
        l[i] = 0.9f * (0.8f * kick + 0.3f * noise);
        r[i] = 0.9f * (0.8f * kick - 0.3f * noise);
    }
}

// Blocks counted per second of audio, for 2 s of each render.
double masterCount() {
    ps::MasterChain chain;
    chain.prepare(kRate);
    chain.setTarget(-8.0f);
    std::vector<float> l(size_t(kRate) * 2), r(l.size());
    material(l, r);
    g_blocks = 0;
    for (size_t pos = 0; pos < l.size(); pos += kBlock) chain.process(l.data() + pos, r.data() + pos, nullptr, kBlock);
    return double(g_blocks) / 2.0;
}

double bass808Count() {
    ps::DrumKit kit;
    kit.prepare(kRate);
    kit.setKind(0, ps::DrumKit::Bass808);
    std::vector<float> out(size_t(kRate) * 2, 0.0f);
    g_blocks = 0;
    // 8 notes in 2 s (4 a second), pitched and some with a glide, as in studio_tests.inc.
    for (int pos = 0; pos < int(out.size()); pos += kBlock) {
        for (int k = 0; k < 8; ++k) {
            const int frame = k * 12000;
            if (frame >= pos && frame < pos + kBlock) kit.trigger(0, 0.9f, frame - pos, 0.0f, float(k % 5), k % 2 ? 2400 : 0);
        }
        kit.render(out.data() + pos, kBlock);
    }
    return double(g_blocks) / 2.0;
}

double wideSynthCount() {
    ps::Synth s;
    s.prepare(kRate);
    s.setParam(ps::Synth::AmpAttack, 0.0f);
    s.setParam(ps::Synth::AmpSustain, 1.0f);
    s.setParam(ps::Synth::FilterEnvAmount, 0.0f);
    s.setParam(ps::Synth::SubLevel, 0.0f);
    // The heaviest synth there is (wide_tests.inc, s4_no_alloc_and_cpu): 8 voices x 7 copies, oversampled.
    s.setParam(ps::Synth::Unison, 1.0f);
    s.setParam(ps::Synth::Width, 1.0f);
    s.setParam(ps::Synth::OctaveDown, 0.5f);
    s.setParam(ps::Synth::Drive, 0.5f);
    s.setParam(ps::Synth::Formant, 0.5f);
    s.setParam(ps::Synth::MidLayer, 0.5f);
    s.setParam(ps::Synth::Oversample, 1.0f);
    s.setParam(ps::Synth::NoiseLevel, 0.2f);
    s.setParam(ps::Synth::CycleBars, 0.8f);
    s.setParam(ps::Synth::CycleDepth, 0.5f);
    s.setParam(ps::Synth::Resonance, 0.8f);
    for (int n = 0; n < 8; ++n) s.noteOn(48 + n * 3, 1.0f);
    std::vector<float> l(size_t(kRate) * 2, 0.0f), r(l.size(), 0.0f);
    g_blocks = 0;
    for (size_t pos = 0; pos < l.size(); pos += kBlock) s.render(l.data() + pos, r.data() + pos, kBlock);
    return double(g_blocks) / 2.0;
}

// Lot K3 (master_tests.inc, drive_effects_cpu): a Distortion or Saturation insert driven at 0.8,
// 4x with its anti-aliasing, on the loud material.
double insertCount(int type) {
    ps::InsertSlot slot;
    slot.prepare(kRate);
    slot.setType(type);
    slot.setParam(0, 0.8f);
    std::vector<float> l(size_t(kRate) * 2), r(l.size());
    material(l, r);
    g_blocks = 0;
    for (size_t pos = 0; pos < l.size(); pos += kBlock) slot.process(l.data() + pos, r.data() + pos, kBlock);
    return double(g_blocks) / 2.0;
}
double distortionCount() { return insertCount(ps::InsertSlot::DistortionFx); }
double saturationCount() { return insertCount(ps::InsertSlot::Saturation); }

// Lot K3 (charge_tests.inc, charge_silent_strips_stay_in_budget): a song whose silent strips carry
// heavy effects and whose idle synths have their drive on costs about what the same song costs
// without them, block by block. The same song as charge_tests.inc's setUpSong.
void chargeSong(ps::Engine& engine, bool heavy) {
    engine.post({ps::CommandType::SetTempo, 174.0f});
    for (int step = 0; step < 16; step += 4) engine.post({ps::CommandType::SetDrumHit, 1.0f, ps::DrumKit::Kick, step});
    engine.post({ps::CommandType::SetDrumHit, 1.0f, ps::DrumKit::Snare, 4});
    engine.post({ps::CommandType::SetDrumHit, 1.0f, ps::DrumKit::Snare, 12});
    if (heavy) {
        using S = ps::InsertSlot;
        for (int ch = 1; ch < ps::Mixer::kChannels; ++ch) {
            if (ch == ps::Mixer::kMaster || ps::Mixer::isPad(ch)) continue;
            const int types[4] = {S::Saturation, S::DistortionFx, S::ClipperFx, S::Comp};
            for (int k = 0; k < 4; ++k) {
                const int slot = ch * ps::Mixer::kInserts + k;
                engine.post({ps::CommandType::SetInsertType, 0.0f, slot, types[k]});
                engine.post({ps::CommandType::SetInsertParam, 0.8f, slot, 0});
            }
        }
        for (int s = 0; s < ps::kSounds; ++s) {
            engine.post({ps::CommandType::SynthParam, 1.0f, (s << 16) | ps::Synth::Drive});
            engine.post({ps::CommandType::SynthParam, 0.5f, (s << 16) | ps::Synth::MidLayer});
        }
    }
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
}

// Blocks counted for each 192-frame block of the second second after 3 s (the effects' tails
// settled on silence).
std::vector<uint64_t> chargeBlocks(bool heavy) {
    ps::Engine engine(kRate);
    chargeSong(engine, heavy);
    std::vector<float> out(kBlock * 2);
    for (int i = 0; i < 3 * kRate / kBlock; ++i) engine.process(nullptr, 0, 0, out.data(), kBlock, 2);
    std::vector<uint64_t> counts(size_t(kRate / kBlock));
    for (auto& c : counts) {
        const uint64_t before = g_blocks;
        engine.process(nullptr, 0, 0, out.data(), kBlock, 2);
        c = g_blocks - before;
    }
    return counts;
}

int silentStrips() {
    const auto light = chargeBlocks(false), heavy = chargeBlocks(true), again = chargeBlocks(true);
    uint64_t lSum = 0, hSum = 0, lWorst = 0, hWorst = 0;
    for (size_t i = 0; i < light.size(); ++i) {
        lSum += light[i];
        hSum += heavy[i];
        lWorst = std::max(lWorst, light[i]);
        hWorst = std::max(hWorst, heavy[i]);
    }
    // Measured with GCC 13 (2026-12-09), M blocks for that second; the bar is 1.4x it.
    constexpr double kMeasuredHeavy = 52.100;
    const double h = double(hSum) / 1e6, bar = 1.4 * kMeasuredHeavy;
    const bool same = heavy == again;
    const bool ok = same && double(hSum) < 1.5 * double(lSum) && double(hWorst) < 2.0 * double(lWorst) && h < bar;
    std::printf("  cost counted, silent heavy strips: %.3f M blocks per audio second vs %.3f without (x%.2f), "
                "worst block x%.2f (bar %.3f)%s\n",
                h, double(lSum) / 1e6, double(hSum) / double(lSum), double(hWorst) / double(lWorst), bar, ok ? "" : "  FAIL");
    if (!same) std::printf("  FAIL: silent heavy strips counted differently twice\n");
    return ok ? 0 : 1;
}

}  // namespace costcount

// The engine's command time share (Engine.cpp, kCommandTimeShare) reads steady_clock::now; under
// load the real clock cut a different number of commands per callback and the song's count moved
// (lot K3, 6 runs in 20 under 4 busy loops). CMakeLists.txt wraps that call at link time to this
// virtual clock, one nanosecond per block counted since start, so the cut follows the work only.
uint64_t g_ticks = 0;  // engine_tests.cpp reads it (threadSeconds)

extern "C" std::chrono::steady_clock::time_point __wrap__ZNSt6chrono3_V212steady_clock3nowEv() {
    return std::chrono::steady_clock::time_point(std::chrono::nanoseconds(int64_t(g_ticks)));
}

extern "C" void __sanitizer_cov_trace_pc() { ++costcount::g_blocks; ++g_ticks; }

int main() {
    using namespace costcount;
    struct Budget {
        const char* name;
        double (*count)();
        double measured;  // millions of blocks per second of audio, GCC 13 (2026-12-09)
    };
    const Budget budgets[] = {
        {"master chain", masterCount, 13.068},
        {"808", bass808Count, 1.802},
        {"wide synth", wideSynthCount, 14.887},
        {"distortion insert", distortionCount, 2.719},
        {"saturation insert", saturationCount, 2.588},
    };
    int failures = 0;
    for (const auto& b : budgets) {
        const double first = b.count() / 1e6, again = b.count() / 1e6;
        const double bar = 1.4 * b.measured;
        const bool ok = first == again && first < bar;
        std::printf("  cost counted, %s: %.3f M blocks per audio second (bar %.3f)%s\n", b.name, first, bar, ok ? "" : "  FAIL");
        if (first != again) std::printf("  FAIL: %s counted %.3f then %.3f\n", b.name, first, again);
        failures += ok ? 0 : 1;
    }
    failures += silentStrips();
    // Lot K4: the tests that judged a load or a duration on the clock, each run twice: the same
    // counted values both times (the counted clock follows the work only), each under its bar.
    const char* const timed[] = {
        "round_trip_analysis_fast", "full_kit_cpu", "acid_cpu", "synth_voices_and_cpu", "synth_unison",
        "eight_inserts_cpu", "plaits", "a4_worst_case_at_every_buffer_and_rate", "ht_engine_reports_its_worst_block",
        "g1b_layers_cpu_budget", "m17_worst_case_live_cpu_bench", "p38_multizone_no_alloc_and_cpu",
        "restes_eight_audio_tracks", "r3539_clear_zones_cheap", "r3539_eight_multizone_tracks", "kit_v3_cpu",
        "tempo4e_live_tempo_bench",
    };
    for (const char* name : timed) {
        const char* const args[] = {"cost_count", name};
        g_counted.clear();
        const int first = engineTestsMain(2, args);
        const std::vector<double> once = g_counted;
        g_counted.clear();
        const int again = engineTestsMain(2, args);
        const bool same = once == g_counted && !once.empty();
        if (!same) std::printf("  FAIL: %s counted %zu values, then %zu, not the same\n", name, once.size(), g_counted.size());
        failures += (first == 0 && again == 0 && same) ? 0 : 1;
    }
    return failures == 0 ? 0 : 1;
}
