// CHERCHE-18, zone « rythme »: a loop curve in a part whose tracks carry on inside their loops (cut, or « Fill à la
// fin »). Red on the frozen code, so it stays out of CMakeLists.txt on purpose; the build command is in
// docs/audits/ultra/cherche-18/rythme.md.
#include <cmath>
#include <cstdio>
#include <vector>

#include "Engine.h"

namespace {
constexpr int kRate = 48000;
constexpr int kStep = kRate / 8;  // a sixteenth at 120 BPM
constexpr int kInst = 2;          // the first melody track's slot and strip
using C = ps::CommandType;

enum class End { Whole, Cut, Fill };

// The level of bars 1 to 4 of a held note whose volume curve closes on bar 4. The last bar is the part's own, or a
// new part where every track carries on at its fourth bar (Cut), or all of them but the drums, on a fill of one bar.
std::vector<double> levels(int drumSteps, int curveSteps, End end) {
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

bool heardThenClosed(const char* name, const std::vector<double>& l) {
    const bool ok = l[0] > 0.05 && l[1] > 0.05 && l[2] > 0.05 && l[3] < 0.001;
    std::printf("%s %-62s bars 1 to 4: %.3f %.3f %.3f %.3f\n", ok ? "ok  " : "RED ", name, l[0], l[1], l[2], l[3]);
    return ok;
}
}  // namespace

int main() {
    bool ok = heardThenClosed("control_aCurveOfThePartsLengthInAWholePart", levels(16, 64, End::Whole));
    ok &= heardThenClosed("control_aCurveOfTheDrumsLoopInAWholePart", levels(64, 0, End::Whole));
    ok &= heardThenClosed("control_aCurveOfTheDrumsLoopInACutPart", levels(64, 0, End::Cut));
    ok &= heardThenClosed("aCurveOfThePartsLengthCarriesOnOverTheCut", levels(16, 64, End::Cut));
    ok &= heardThenClosed("aMelodysCurveCarriesOnOverTheFill", levels(64, 0, End::Fill));
    return ok ? 0 : 1;
}
