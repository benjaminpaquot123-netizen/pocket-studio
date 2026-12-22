// CHERCHE-18, zone remix (red measure, nothing repaired): the song is over, the music plays on, and
// a piece of it is laid further on. Is it heard when the music gets there?
// Stand-alone (the lot that repairs it may move it to remixson_tests.inc). From the repository's root:
//   cmake -S engine/host-tests -B build/host-tests -DCMAKE_BUILD_TYPE=Release
//   cmake --build build/host-tests --target ps_core -j
//   T=engine/third_party; g++ -std=gnu++20 -O2 -include $T/daisysp_rand_override.h -I engine/src/main/cpp/core \
//     -I $T/DaisySP/Source -I $T/DaisySP/Source/Utility -I $T/hiir engine/host-tests/cherche18_remix_bout_apres_fin.cpp \
//     build/host-tests/libps_core.a -lpthread -o /tmp/piece && /tmp/piece
// Exit code 1 while the piece laid after the end stays silent.
#include <algorithm>
#include <cmath>
#include <cstdio>
#include <vector>

#include "Engine.h"

namespace {
constexpr int kRate = 48000;

ps::StemBundle* song(int seconds) {
    std::vector<std::vector<float>> stems(4, std::vector<float>(size_t(kRate) * size_t(seconds) * 2));
    for (auto& s : stems)
        for (int i = 0; i < kRate * seconds; ++i)
            s[size_t(i) * 2] = s[size_t(i) * 2 + 1] = 0.05f * std::sin(2.0f * float(M_PI) * 220.0f * float(i) / float(kRate));
    return ps::StemBundle::fromFloat(stems, nullptr);
}

float peak(ps::Engine& engine, int frames) {
    std::vector<float> out(96 * 2);
    float most = 0.0f;
    for (int done = 0; done < frames; done += 96) {
        engine.process(nullptr, 0, 0, out.data(), 96, 2);
        for (float v : out) most = std::max(most, std::fabs(v));
    }
    return most;
}

void field(ps::Engine& engine, int clip, int f, int64_t v) {
    ps::Command c{ps::CommandType::SetStemClip};
    c.a = (0 << 16) | (clip << 8) | f;
    c.b = static_cast<decltype(c.b)>(v);
    engine.post(c);
}

// The whole song (4 s) as one piece, and its first two seconds again at 8 s.
void layPieces(ps::Engine& engine) {
    field(engine, 0, 0, 0);
    field(engine, 0, 1, 0);
    field(engine, 0, 2, kRate * 4);
    field(engine, 1, 0, kRate * 8);
    field(engine, 1, 1, 0);
    field(engine, 1, 2, kRate * 2);
    ps::Command c{ps::CommandType::CommitStemClips};
    c.a = 0;
    c.b = 2;
    engine.post(c);
}

// Level heard from 8.2 s to 9.8 s, the piece laid `at` seconds into the music.
float heard(int at) {
    ps::Engine engine(kRate);
    ps::Command c{ps::CommandType::InstallStems};
    c.stems = song(4);
    engine.post(c);
    engine.post({ps::CommandType::SetTempo, 120.0f});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    peak(engine, kRate * at);
    layPieces(engine);
    peak(engine, kRate * (8 - at) + kRate / 5);
    const float level = peak(engine, kRate * 16 / 10);
    engine.post({ps::CommandType::SetTransport, 0.0f, 0});
    peak(engine, 9600);
    engine.collectGarbage();
    return level;
}
}  // namespace

int main() {
    const float before = heard(2), after = heard(5);
    std::printf("%-5s piece laid while the song plays: level %.3f\n", before > 0.03f ? "ok" : "BAD", double(before));
    std::printf("%-5s piece laid once the song is over: level %.3f\n", after > 0.03f ? "ok" : "RED", double(after));
    if (before <= 0.03f) return 2;  // the control: the measure itself is wrong
    return after > 0.03f ? 0 : 1;
}
