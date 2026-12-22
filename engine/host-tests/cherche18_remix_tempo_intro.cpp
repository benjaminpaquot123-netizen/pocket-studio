// CHERCHE-18, zone remix (red measure, nothing repaired): the song comes in on bar 3 (4 s at 120 BPM); the tempo
// goes to 60 BPM one second after ▶, during the wait (« Caler au tempo » off: the same stems stay). Bar 3 is then
// 7 s after ▶; the wait, counted in frames at the first tempo, lets the song in at 4 s, a bar and a half early.
// Stand-alone. From the repository's root:
//   cmake -S engine/host-tests -B build/host-tests -DCMAKE_BUILD_TYPE=Release
//   cmake --build build/host-tests --target ps_core -j
//   T=engine/third_party; g++ -std=gnu++20 -O2 -include $T/daisysp_rand_override.h -I engine/src/main/cpp/core \
//     -I $T/DaisySP/Source -I $T/DaisySP/Source/Utility -I $T/hiir engine/host-tests/cherche18_remix_tempo_intro.cpp \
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

float peak(ps::Engine& engine, float seconds) {
    std::vector<float> out(96 * 2);
    float most = 0.0f;
    for (int done = 0; done < int(seconds * kRate); done += 96) {
        engine.process(nullptr, 0, 0, out.data(), 96, 2);
        for (float v : out) most = std::max(most, std::fabs(v));
    }
    return most;
}

struct Heard { float wait, early, due; };

// Levels from 0 to 3.8 s after ▶, from 4.5 to 6.5 s, from 7.5 to 8.5 s.
Heard play(float laterTempo) {
    ps::Engine engine(kRate);
    installSong(engine, 12);
    engine.post({ps::CommandType::SetStemStart, 0.0f, -4 * kRate});
    engine.post({ps::CommandType::SetTempo, 120.0f});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    Heard h{};
    h.wait = peak(engine, 1.0f);
    engine.post({ps::CommandType::SetTempo, laterTempo});
    h.wait = std::max(h.wait, peak(engine, 2.8f));
    peak(engine, 0.7f);
    h.early = peak(engine, 2.0f);
    peak(engine, 1.0f);
    h.due = peak(engine, 1.0f);
    engine.post({ps::CommandType::SetTransport, 0.0f, 0});
    peak(engine, 0.2f);
    engine.collectGarbage();
    return h;
}
}  // namespace

int main() {
    const Heard same = play(120.0f), slower = play(60.0f);
    const bool control = same.wait < 0.001f && same.early > 0.03f && slower.wait < 0.001f && slower.due > 0.03f;
    std::printf("%-5s tempo kept: silence before bar 3 (%.3f), the song from there (%.3f)\n", control ? "ok" : "BAD", double(same.wait), double(same.early));
    const bool ok = slower.early < 0.001f;
    std::printf("%-5s 60 BPM during the wait: bar 3 is at 7 s, level from 4.5 to 6.5 s %.3f\n", ok ? "ok" : "RED", double(slower.early));
    return !control ? 2 : ok ? 0 : 1;
}
