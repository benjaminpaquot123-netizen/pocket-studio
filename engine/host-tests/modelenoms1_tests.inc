// CMA-62 (lot MODELE-NOMS-1): « La courbe de la partie Break montre ses 8 mesures. » A curve over the
// whole part (a loop of its own, loopSteps) holds 8 bars of 16 steps: the engine keeps and plays the
// points past step 64, and allocates nothing for it (fixed arrays). Included by engine_tests.cpp.

namespace modelenoms1 {

static ps::Sample* longClip(float level, int frames) {
    std::vector<float> d(size_t(frames) * 2);
    for (int i = 0; i < frames; ++i) {
        const float v = level * float(std::sin(2 * M_PI * 220.0 * i / kRate));
        d[size_t(2 * i)] = v;
        d[size_t(2 * i + 1)] = -v;
    }
    return ps::Sample::create(d.data(), frames, 2, kRate, kRate);
}

static void aCurveOverEightBarsPlaysItsLastBars() {
    CHECK(ps::Automation::kSteps >= 128);
    ps::Engine e(kRate);
    e.post({ps::CommandType::SetTempo, 120.0f});  // a step = 6000 frames
    ps::Command c{ps::CommandType::InstallAudioClip, 0.0f, 0};
    c.sample = longClip(0.3f, kRate * 20);  // 160 steps: plays through the 8 bars
    e.post(c);
    const int32_t target = ps::Automation::pack(ps::Automation::Volume, ps::audioChannel(0), 0, 0);
    e.post({ps::CommandType::SetAutomationTarget, 0.0f, 0, target});
    // A loop of its own of 128 steps (8 bars): loud up to step 96, silent from there.
    e.post({ps::CommandType::SetAutomationMode, 0.0f, 0, 128 << 8});
    for (int st = 0; st < 128; ++st) e.post({ps::CommandType::SetAutomationPoint, st < 96 ? 0.8f : 0.0f, 0, st});
    e.post({ps::CommandType::SetTransport, 1.0f, 0});
    auto& m = e.mixer();
    render(e, 6000 * 80, 256);
    m.takeChannelPeak(ps::audioChannel(0));
    render(e, 6000 * 8, 256);
    const float before = m.takeChannelPeak(ps::audioChannel(0));  // steps 80..87
    render(e, 6000 * 12, 256);
    m.takeChannelPeak(ps::audioChannel(0));
    render(e, 6000 * 10, 256);
    const float after = m.takeChannelPeak(ps::audioChannel(0));  // steps 100..109: bar 7, silent
    std::printf("  curve over 8 bars: %.3f at bar 6, then %.5f at bar 7\n", double(before), double(after));
    CHECK(before > 0.1f);
    CHECK(after < 1e-3f);
}

}  // namespace modelenoms1

#define PS_MODELENOMS1_TESTS \
    {"modelenoms1_curve_over_eight_bars", modelenoms1::aCurveOverEightBarsPlaysItsLastBars},
