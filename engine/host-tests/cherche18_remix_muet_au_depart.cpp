// CHERCHE-18, zone remix (red measure, nothing repaired): the four stems of the song switched off while the
// transport is stopped (what every export does too, RhythmViewModel.describe). ▶ then lets them through while
// their level comes down (StemPlayer's smoothers only move while the song plays): a stem's file of
// « Piste par piste » starts with a bit of the three others.
// Stand-alone. From the repository's root:
//   cmake -S engine/host-tests -B build/host-tests -DCMAKE_BUILD_TYPE=Release
//   cmake --build build/host-tests --target ps_core -j
//   T=engine/third_party; g++ -std=gnu++20 -O2 -include $T/daisysp_rand_override.h -I engine/src/main/cpp/core \
//     -I $T/DaisySP/Source -I $T/DaisySP/Source/Utility -I $T/hiir engine/host-tests/cherche18_remix_muet_au_depart.cpp \
//     build/host-tests/libps_core.a -lpthread -o /tmp/m && /tmp/m
// Exit code 1 while the defect is there, 2 when a control fails.
#include <algorithm>
#include <cmath>
#include <cstdio>
#include <vector>

#include "Engine.h"

namespace {
constexpr int kRate = 48000;

std::vector<float> tone(int seconds, float hz, float level) {
    std::vector<float> s(size_t(kRate) * size_t(seconds) * 2);
    for (int i = 0; i < kRate * seconds; ++i)
        s[size_t(i) * 2] = s[size_t(i) * 2 + 1] = level * std::sin(2.0f * float(M_PI) * hz * float(i) / float(kRate));
    return s;
}

void installSong(ps::Engine& engine, int seconds) {
    ps::Command c{ps::CommandType::InstallStems};
    c.stems = ps::StemBundle::fromFloat(std::vector<std::vector<float>>(4, tone(seconds, 220.0f, 0.05f)), nullptr);
    engine.post(c);
}

void run(ps::Engine& engine, float seconds, float* most, float* lasted) {
    std::vector<float> out(96 * 2);
    for (int done = 0; done < int(seconds * kRate); done += 96) {
        engine.process(nullptr, 0, 0, out.data(), 96, 2);
        for (size_t i = 0; i < out.size(); ++i) {
            const float v = std::fabs(out[i]);
            if (most) *most = std::max(*most, v);
            if (lasted && v > 0.002f) *lasted = float(done + int(i) / 2) / kRate * 1000.0f;  // -54 dB
        }
    }
}

void mute(ps::Engine& engine) {
    for (int s = 0; s < 4; ++s) engine.post({ps::CommandType::SetStemParam, 1.0f, s, ps::StemPlayer::Mute});
}
}  // namespace

int main() {
    ps::Engine engine(kRate);
    installSong(engine, 8);
    engine.post({ps::CommandType::SetTempo, 120.0f});
    mute(engine);
    run(engine, 1.0f, nullptr, nullptr);  // a full second stopped, already off
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    float first = 0.0f, ms = 0.0f, later = 0.0f, second = 0.0f;
    run(engine, 0.5f, &first, &ms);
    run(engine, 0.5f, &later, nullptr);
    engine.post({ps::CommandType::SetTransport, 0.0f, 0});
    run(engine, 0.5f, nullptr, nullptr);
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    run(engine, 0.5f, &second, nullptr);  // nothing touched since: silent from the start
    engine.post({ps::CommandType::SetTransport, 0.0f, 0});
    run(engine, 0.2f, nullptr, nullptr);
    engine.collectGarbage();
    const bool control = later < 0.001f && second < 0.001f, ok = first < 0.001f;
    std::printf("%-5s half a second after \u25b6: %.3f; the next \u25b6: %.3f\n", control ? "ok" : "BAD", double(later), double(second));
    std::printf("%-5s the first \u25b6 after switching them off: %.3f (all on: 0.200), heard for %.0f ms\n", ok ? "ok" : "RED", double(first), double(ms));
    return !control ? 2 : ok ? 0 : 1;
}
