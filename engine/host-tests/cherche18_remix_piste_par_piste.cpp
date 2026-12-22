// CHERCHE-18, zone remix (red measure, nothing repaired): « Piste par piste » renders the Remix once per stem,
// the three others muted (RhythmViewModel.describe). A passage in the brick's Remix cell ignores those mutes:
// it is whole in each of the four files, which then no longer add up to the mix.
// Stand-alone. From the repository's root:
//   cmake -S engine/host-tests -B build/host-tests -DCMAKE_BUILD_TYPE=Release
//   cmake --build build/host-tests --target ps_core -j
//   T=engine/third_party; g++ -std=gnu++20 -O2 -include $T/daisysp_rand_override.h -I engine/src/main/cpp/core \
//     -I $T/DaisySP/Source -I $T/DaisySP/Source/Utility -I $T/hiir engine/host-tests/cherche18_remix_piste_par_piste.cpp \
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

// A second and a half of the Remix, with only stem `alone` open (-1: all four, the mix).
std::vector<float> render(bool cell, int alone) {
    ps::Engine engine(kRate);
    installSong(engine, 8);
    if (cell) {
        ps::Command c{ps::CommandType::InstallRemixCell, 0.0f, 1, 16};
        c.sample = ps::Sample::create(tone(2, 440.0f, 0.1f).data(), kRate * 2, 2, kRate, kRate);
        engine.post(c);
        engine.post({ps::CommandType::SetRemixCell, 0.0f, 1});
    }
    for (int s = 0; s < 4; ++s)
        engine.post({ps::CommandType::SetStemParam, alone >= 0 && s != alone ? 1.0f : 0.0f, s, ps::StemPlayer::Mute});
    engine.post({ps::CommandType::SetTempo, 120.0f});
    std::vector<float> out(96 * 2), all;
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    // The first quarter of a second is left out: the mutes settle there (cherche18_remix_muet_au_depart.cpp).
    for (int done = 0; done < kRate / 4; done += 96) engine.process(nullptr, 0, 0, out.data(), 96, 2);
    for (int done = 0; done < kRate * 3 / 2; done += 96) {
        engine.process(nullptr, 0, 0, out.data(), 96, 2);
        all.insert(all.end(), out.begin(), out.end());
    }
    engine.post({ps::CommandType::SetTransport, 0.0f, 0});
    for (int i = 0; i < 100; ++i) engine.process(nullptr, 0, 0, out.data(), 96, 2);
    engine.collectGarbage();
    return all;
}

float peak(const std::vector<float>& v) {
    float most = 0.0f;
    for (float x : v) most = std::max(most, std::fabs(x));
    return most;
}

// The four files added up, as loud as the mix how many times.
float sumOverMix(bool cell) {
    std::vector<float> sum = render(cell, 0);
    for (int s = 1; s < 4; ++s) {
        const std::vector<float> one = render(cell, s);
        for (size_t i = 0; i < sum.size(); ++i) sum[i] += one[i];
    }
    const float mix = peak(render(cell, -1));
    std::printf("      mix %.3f, file of one stem %.3f, the four added %.3f\n", double(mix), double(peak(render(cell, 0))), double(peak(sum)));
    return mix > 0.001f ? peak(sum) / mix : 0.0f;
}
}  // namespace

int main() {
    const float song = sumOverMix(false), passage = sumOverMix(true);
    const bool control = std::fabs(song - 1.0f) < 0.1f, ok = std::fabs(passage - 1.0f) < 0.1f;
    std::printf("%-5s the song: the four files give %.2f times the mix\n", control ? "ok" : "BAD", double(song));
    std::printf("%-5s a passage in the Remix cell: the four files give %.2f times the mix\n", ok ? "ok" : "RED", double(passage));
    return !control ? 2 : ok ? 0 : 1;
}
