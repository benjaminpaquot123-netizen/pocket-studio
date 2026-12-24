// Lot C18T-86: the curves of a part that carries on (cut, or ended by a fill), a song curve over a long drum loop, and
// a frozen track at the song's end. Gestures copied from CHERCHE-18, zone « rythme » (C18-rythme-453, 454, 427, 377).

namespace c18t86 {

constexpr int kStep = kRate / 8;  // a sixteenth at 120 BPM
constexpr int kInst = 2;          // the first melody track's slot and strip
using C = ps::CommandType;

enum class End { Whole, Cut, Fill };

// The level of bars 1 to 4 of a held note whose volume curve closes on bar 4. The last bar is the part's own, or a
// new part where every track carries on at its fourth bar (Cut), or all of them but the drums, on a fill of one bar.
std::vector<double> partLevels(int drumSteps, int curveSteps, End end) {
    ps::Engine e(kRate);
    auto post = [&](C t, float v, int a = 0, int b = 0) { e.post({t, v, a, b}); };
    post(C::SetTempo, 120.0f);
    post(C::SetPatternSteps, 0.0f, drumSteps);
    post(C::SynthNoteOn, 0.8f, 57);
    post(C::SetAutomationTarget, 0.0f, 0, ps::Automation::pack(ps::Automation::Volume, kInst, 0, 0));
    post(C::SetAutomationMode, 0.0f, 0, ps::Automation::Loop | (curveSteps << 8));
    post(C::SetAutomationPoint, 0.8f, 0, 0);
    post(C::SetAutomationPoint, 0.0f, 0, 48);
    post(C::SetTransport, 1.0f, 0);
    std::vector<float> out(512);
    std::vector<double> sums(4, 0.0);
    bool armed = false;
    for (int f = 0; f < kStep * 63; f += 250) {
        if (end != End::Whole && !armed && f >= kStep * 40) {
            armed = true;
            const bool fill = end == End::Fill;
            post(C::SetStaging, 1.0f);
            post(C::SetPatternSteps, 0.0f, fill ? 16 : drumSteps);
            for (int s = 0; s < ps::kSlots; ++s) post(C::SetSlotOffset, 0.0f, s, fill && s == 0 ? 0 : 48);
            post(C::SetStaging, 0.0f);
            post(C::ArmSceneSwap, 0.0f, 48);
        }
        e.process(nullptr, 0, 0, out.data(), 250, 2);
        const int step = f / kStep;
        if (step % 16 >= 4) for (int i = 0; i < 500; ++i) sums[size_t(step / 16)] += double(out[size_t(i)]) * out[size_t(i)];
    }
    for (double& s : sums) s = std::sqrt(s / (12.0 * kStep * 2));
    return sums;
}

void heardThenClosed(int drumSteps, int curveSteps, End end) {
    const auto l = partLevels(drumSteps, curveSteps, end);
    std::printf("  bars 1 to 4: %.3f %.3f %.3f %.3f\n", l[0], l[1], l[2], l[3]);
    CHECK(l[0] > 0.05 && l[1] > 0.05 && l[2] > 0.05);
    CHECK(l[3] < 0.001);
}

void control_aCurveOfThePartsLengthInAWholePart() { heardThenClosed(16, 64, End::Whole); }
void control_aCurveOfTheDrumsLoopInAWholePart() { heardThenClosed(64, 0, End::Whole); }
void control_aCurveOfTheDrumsLoopInACutPart() { heardThenClosed(64, 0, End::Cut); }
void aCurveOfThePartsLengthCarriesOnOverTheCut() { heardThenClosed(16, 64, End::Cut); }
void aCurveOfThePartsLengthCarriesOnOverTheFill() { heardThenClosed(16, 64, End::Fill); }
void aMelodysCurveCarriesOnOverTheFill() { heardThenClosed(64, 0, End::Fill); }

constexpr int kBars = 16;
constexpr int64_t kBar = kRate * 2;  // 120 BPM

// The level heard bar by bar: a drone, and a song curve that cuts the whole mix from bar 11 on.
std::vector<double> songLevels(int drumSteps) {
    ps::OfflineRenderer r(kRate);
    r.post({ps::CommandType::SetTempo, 120.0f});
    r.post({ps::CommandType::SetPatternSteps, 0.0f, drumSteps});
    r.post({ps::CommandType::SynthNoteOn, 0.8f, 57});
    r.post({ps::CommandType::SetAutomationTarget, 0.0f, 0, ps::Automation::pack(ps::Automation::Volume, ps::Mixer::kMaster, 0, 0)});
    r.post({ps::CommandType::SetAutomationMode, float(kBars), 0, ps::Automation::Song});
    for (int b = 0; b < kBars; ++b) r.post({ps::CommandType::SetAutomationSong, b < 10 ? 0.8f : 0.0f, 0, b});
    const auto out = r.renderToBuffer(kBar * kBars, 0);
    std::vector<double> bars;
    for (int b = 0; b < kBars; ++b) {
        double sum = 0;
        const int64_t from = b * kBar + kBar / 4, to = b * kBar + kBar / 2;
        for (int64_t i = from; i < to; ++i) sum += double(out[size_t(i) * 2]) * out[size_t(i) * 2];
        bars.push_back(std::sqrt(sum / double(to - from)));
    }
    return bars;
}

void aSongCurveIsFollowedOverALoopOfSixteenBars() {
    const auto eight = songLevels(128), sixteen = songLevels(256);
    std::printf("  bars 6 and 13: loop of 8 bars %.4f %.4f, loop of 16 bars %.4f %.4f\n", eight[5], eight[12], sixteen[5], sixteen[12]);
    CHECK(eight[5] > 0.01 && eight[12] < 0.001 && sixteen[5] > 0.01);
    CHECK(sixteen[12] < 0.001);
}

}  // namespace c18t86

#define PS_C18T86_TESTS \
    {"c18t86_control_aCurveOfThePartsLengthInAWholePart", c18t86::control_aCurveOfThePartsLengthInAWholePart}, \
    {"c18t86_control_aCurveOfTheDrumsLoopInAWholePart", c18t86::control_aCurveOfTheDrumsLoopInAWholePart}, \
    {"c18t86_control_aCurveOfTheDrumsLoopInACutPart", c18t86::control_aCurveOfTheDrumsLoopInACutPart}, \
    {"c18t86_aCurveOfThePartsLengthCarriesOnOverTheCut", c18t86::aCurveOfThePartsLengthCarriesOnOverTheCut}, \
    {"c18t86_aCurveOfThePartsLengthCarriesOnOverTheFill", c18t86::aCurveOfThePartsLengthCarriesOnOverTheFill}, \
    {"c18t86_aMelodysCurveCarriesOnOverTheFill", c18t86::aMelodysCurveCarriesOnOverTheFill}, \
    {"c18t86_aSongCurveIsFollowedOverALoopOfSixteenBars", c18t86::aSongCurveIsFollowedOverALoopOfSixteenBars},
