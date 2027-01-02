// MS28-05 (Moteur seul v28): « La colonne Kick donne crête et RMS sur les coups (dB). » The engine measures
// the kick lane (pad 1, lane 0) alone, on its hits only, once the bentest turns the meter on: the peak since
// the last take and a cumulative sum of squares with its frame count. Off by default, the sound unchanged.
// Included by engine_tests.cpp.

namespace kickmeter {

static void kickPattern(ps::Engine& engine) {
    engine.post({ps::CommandType::SetTempo, 120.0f});
    for (int step : {0, 4, 8, 12}) engine.post({ps::CommandType::SetDrumHit, 1.0f, 0, step});
    engine.post({ps::CommandType::SetDrumHit, 0.8f, 2, 2});  // another pad: never counted as the kick
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
}

static void theKickIsMeasuredOnItsHits() {
    ps::Engine engine(kRate);
    engine.setKickMeter(true);
    kickPattern(engine);
    (void)engine.takeKickPeak();
    render(engine, 6000 * 16, 256);  // one bar: four kicks
    const auto m = engine.kickMeter();
    const float peak = engine.takeKickPeak();
    CHECK(m.frames > 0);
    CHECK(m.sumSquares > 0.0);
    CHECK(peak > 0.05f && peak < 4.0f);
    const double rms = std::sqrt(m.sumSquares / static_cast<double>(m.frames));
    CHECK(rms > 0.005 && rms <= peak);
    // Taken: the peak starts again from nothing.
    CHECK(engine.takeKickPeak() == 0.0f);
}

static void theMeterOffMeasuresNothingAndKeepsTheSound() {
    ps::Engine off(kRate), on(kRate);
    on.setKickMeter(true);
    kickPattern(off);
    kickPattern(on);
    const auto a = render(off, 6000 * 16, 256);
    const auto b = render(on, 6000 * 16, 256);
    CHECK(off.kickMeter().frames == 0);
    CHECK(off.takeKickPeak() == 0.0f);
    float diff = 0.0f;
    for (size_t i = 0; i < a.size(); ++i) diff = std::max(diff, std::fabs(a[i] - b[i]));
    CHECK(diff < 1e-5f);
}

static void anotherPadAloneIsNotTheKick() {
    ps::Engine engine(kRate);
    engine.setKickMeter(true);
    engine.post({ps::CommandType::SetTempo, 120.0f});
    engine.post({ps::CommandType::SetDrumHit, 1.0f, 2, 0});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    render(engine, 6000 * 16, 256);
    CHECK(engine.kickMeter().frames == 0);
    CHECK(engine.takeKickPeak() == 0.0f);
}

}  // namespace kickmeter

#define PS_KICKMETER_TESTS \
    {"kickmeter_kick_measured_on_its_hits", kickmeter::theKickIsMeasuredOnItsHits}, \
    {"kickmeter_off_measures_nothing_keeps_sound", kickmeter::theMeterOffMeasuresNothingAndKeepsTheSound}, \
    {"kickmeter_other_pad_is_not_the_kick", kickmeter::anotherPadAloneIsNotTheKick},
