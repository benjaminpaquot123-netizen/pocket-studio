// CHERCHE-18, zone « rythme »: a song aimed at -14 LUFS over the whole song that starts with the gain found for the
// style's own target. Red on the frozen code, so it stays out of CMakeLists.txt on purpose; the build command is in
// docs/audits/ultra/cherche-18/rythme.md.
#include <cmath>
#include <cstdio>
#include <vector>

#include "Engine.h"

namespace {
constexpr int kRate = 48000;
using C = ps::CommandType;

void loop(ps::Engine& e) {
    e.post({C::SetMixVersion, 4.0f});
    e.post({C::SetTempo, 128.0f});
    for (int st : {0, 4, 8, 12}) e.post({C::SetDrumHit, 1.0f, ps::DrumKit::Kick, st});
    for (int st : {4, 12}) e.post({C::SetDrumHit, 1.0f, ps::DrumKit::Snare, st});
    for (int st = 0; st < 16; st += 2) e.post({C::SetDrumHit, 1.0f, ps::DrumKit::ClosedHat, st});
    e.post({C::SetMaster, 0.5f, 0});
}

// Loudness of each 2 s, over 24 s.
std::vector<double> play(ps::Engine& e) {
    std::vector<double> lufs;
    std::vector<float> out(960);
    e.post({C::SetTransport, 1.0f, 0});
    for (int s = 0; s < 12; ++s) {
        ps::LoudnessMeter m;
        m.prepare(kRate);
        for (int b = 0; b < 200; ++b) {
            e.process(nullptr, 0, 0, out.data(), 480, 2);
            for (int i = 0; i < 480; ++i) m.add(out[size_t(2 * i)], out[size_t(2 * i + 1)]);
        }
        lufs.push_back(m.integratedLufs());
    }
    return lufs;
}

void print(const char* name, const std::vector<double>& l) {
    std::printf("%-34s", name);
    for (double v : l) std::printf(" %5.1f", v);
    std::printf("\n");
}
}  // namespace

int main() {
    // The gain of the style's target (-7.5 LUFS on the loud part), as the estimate finds it.
    ps::Engine a(kRate);
    loop(a);
    a.post({C::SetMaster, -7.5f, 4});
    print("aimed at -7.5 (its own gain)", play(a));
    const float known = a.mixer().masterChain().driveDb();
    std::printf("gain found: %.1f dB\n", known);

    double first[2] = {};
    for (int given = 0; given < 2; ++given) {
        ps::Engine e(kRate);
        loop(e);
        e.post({C::SetMasterPro, 1.0f, 2});
        e.post({C::SetMaster, -14.0f, 4});
        if (given) e.post({C::SetMaster, known, 8});
        const auto l = play(e);
        print(given ? "aimed at -14, that gain given" : "control: aimed at -14, none given", l);
        first[given] = l[1];
    }
    const bool ok = first[1] < -14.0 + 2.0;
    std::printf("%s the song aimed at -14 LUFS plays %.1f LUFS over its seconds 2 to 4\n", ok ? "ok  " : "RED ", first[1]);
    return ok ? 0 : 1;
}
