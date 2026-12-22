// CHERCHE-18, zone remix (red measure, nothing repaired): the song of the Remix while the arrangement
// starts over (« Boucler », « Boucle » over some parts) or jumps to the part chosen. Does it follow, as
// a song audio clip does (Engine.cpp, « a jump moves it, and song clips pick up there »)?
// Stand-alone (the lot that repairs it may move it to remixson_tests.inc). From the repository's root:
//   cmake -S engine/host-tests -B build/host-tests -DCMAKE_BUILD_TYPE=Release
//   cmake --build build/host-tests --target ps_core -j
//   T=engine/third_party; g++ -std=gnu++20 -O2 -include $T/daisysp_rand_override.h -I engine/src/main/cpp/core \
//     -I $T/DaisySP/Source -I $T/DaisySP/Source/Utility -I $T/hiir engine/host-tests/cherche18_remix_morceau_boucle.cpp \
//     build/host-tests/libps_core.a -lpthread -o /tmp/loop && /tmp/loop
// Exit code 1 while the song does not follow the arrangement.
#include <algorithm>
#include <cmath>
#include <cstdio>
#include <vector>

#include "Engine.h"

namespace {
constexpr int kRate = 48000;

// A tone from `from` to `to` seconds of `seconds`, silence around it.
std::vector<float> tone(int seconds, int from, int to, float level) {
    std::vector<float> s(size_t(kRate) * size_t(seconds) * 2, 0.0f);
    for (int i = kRate * from; i < kRate * to; ++i)
        s[size_t(i) * 2] = s[size_t(i) * 2 + 1] = level * std::sin(2.0f * float(M_PI) * 220.0f * float(i) / float(kRate));
    return s;
}

// The same music as the Remix's song, or as an audio track laid along the song (the control).
void install(ps::Engine& engine, bool remix, int seconds, int from, int to) {
    if (remix) {
        ps::Command c{ps::CommandType::InstallStems};
        c.stems = ps::StemBundle::fromFloat(std::vector<std::vector<float>>(4, tone(seconds, from, to, 0.05f)), nullptr);
        engine.post(c);
        return;
    }
    ps::Command c{ps::CommandType::InstallAudioClip, 0.0f, 0};
    c.sample = ps::Sample::create(tone(seconds, from, to, 0.2f).data(), kRate * seconds, 2, kRate, kRate);
    engine.post(c);
    engine.post({ps::CommandType::SetAudioClipParam, 1.0f, 0, ps::AudioTracks::Song});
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

struct Heard { float first, second; };

// 120 BPM, a bar is 2 s. After `after` steps the arrangement goes to its step `to` (what the app's
// « stageSongPart » arms); the level from 1 to 3 s after ▶, then from 1 to 3 s after that move.
Heard play(bool remix, int seconds, int toneFrom, int toneTo, int after, int to) {
    ps::Engine engine(kRate);
    install(engine, remix, seconds, toneFrom, toneTo);
    engine.post({ps::CommandType::SetTempo, 120.0f});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    engine.post({ps::CommandType::ArmSceneSwap, static_cast<float>(to), after, 1});
    Heard h{};
    peak(engine, kRate);
    h.first = peak(engine, kRate * 2);
    peak(engine, after * 6000 - kRate * 2);
    h.second = peak(engine, kRate * 2);
    engine.post({ps::CommandType::SetTransport, 0.0f, 0});
    peak(engine, 9600);
    engine.collectGarbage();
    return h;
}

bool said(const char* what, bool ok, float level, bool control) {
    std::printf("%-5s %s: level %.3f\n", ok ? "ok" : control ? "BAD" : "RED", what, double(level));
    return ok;
}
}  // namespace

int main() {
    // An arrangement of 4 bars (8 s) that starts over, music of 4 s laid at its start.
    const Heard clip = play(false, 4, 0, 4, 64, 0), song = play(true, 4, 0, 4, 64, 0);
    // An arrangement whose bars 5 to 8 (8 to 16 s) hold the only sound, reached after one bar.
    const Heard clipJump = play(false, 16, 8, 16, 16, 64), songJump = play(true, 16, 8, 16, 16, 64);
    bool controls = said("first round, audio track", clip.first > 0.03f, clip.first, true);
    controls &= said("second round, audio track", clip.second > 0.03f, clip.second, true);
    controls &= said("first round, Remix song", song.first > 0.03f, song.first, true);
    controls &= said("jump to bar 5, audio track", clipJump.second > 0.03f, clipJump.second, true);
    bool ok = said("second round, Remix song", song.second > 0.03f, song.second, false);
    ok &= said("jump to bar 5, Remix song", songJump.second > 0.03f, songJump.second, false);
    if (!controls) return 2;
    return ok ? 0 : 1;
}
