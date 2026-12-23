// CHERCHE-18, zone « rythme »: a song curve over a drum loop longer than 128 steps. Red on the frozen code, so it
// stays out of CMakeLists.txt on purpose; the build command is in docs/audits/ultra/cherche-18/rythme.md.
#include <cmath>
#include <cstdio>
#include <vector>

#include "Engine.h"
#include "OfflineRenderer.h"

namespace {
constexpr int kRate = 48000;
constexpr int kBars = 16;
constexpr int64_t kBar = kRate * 2;  // 120 BPM

// The level heard bar by bar: a drone, and a song curve that cuts the whole mix from bar 11 on.
std::vector<double> levels(int drumSteps) {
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
}  // namespace

int main() {
    const auto eight = levels(128), sixteen = levels(256);
    std::printf("level of bars 6 and 13: loop of 8 bars %.4f %.4f, loop of 16 bars %.4f %.4f\n", eight[5], eight[12], sixteen[5], sixteen[12]);
    const bool control = eight[5] > 0.01 && eight[12] < 0.001 && sixteen[5] > 0.01;
    const bool green = sixteen[12] < 0.001;
    std::printf("[%s] control: with a loop of 8 bars the curve cuts the mix from bar 11 on\n", control ? " OK " : "FAIL");
    std::printf("[%s] aSongCurveIsFollowedOverALoopOfSixteenBars\n", green ? " OK " : "FAIL");
    return control && green ? 0 : 1;
}
