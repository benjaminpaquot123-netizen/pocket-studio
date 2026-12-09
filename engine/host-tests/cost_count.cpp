// Lot K2 (2026-12-09): the render cost of the master chain, the 808 and the wide synth, counted
// instead of timed. MasterChain.cpp, DrumKit.cpp and Synth.cpp are compiled a second time with
// -fsanitize-coverage=trace-pc (CMakeLists.txt, ps_cost_counted): the compiler calls
// __sanitizer_cov_trace_pc() at the head of every basic block of those files, and this file counts
// the calls. The count depends on the code and its input only: not on the machine, its load or the
// CPU family (lot K's timed ratio moved 3x between two GitHub runner families, INSTABLES.md).
// The bars are 1.4x the count measured here; twice the work goes over them.
#include "DrumKit.h"
#include "MasterChain.h"
#include "Synth.h"

#include <cmath>
#include <cstdint>
#include <cstdio>
#include <vector>

namespace {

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

}  // namespace

extern "C" void __sanitizer_cov_trace_pc() { ++g_blocks; }

int main() {
    struct Budget {
        const char* name;
        double (*count)();
        double measured;  // millions of blocks per second of audio, GCC 13 (2026-12-09)
    };
    const Budget budgets[] = {
        {"master chain", masterCount, 13.068},
        {"808", bass808Count, 1.801},
        {"wide synth", wideSynthCount, 14.887},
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
    return failures == 0 ? 0 : 1;
}
