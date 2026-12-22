// CHERCHE-18, zone remix (red measure, nothing repaired): a song at 93.75 BPM and drums laid at the
// tempo the app reads for it. How far apart are they at the end of the song?
// Stand-alone (the lot that repairs it may move it to analysis_tests.inc). From the repository's root:
//   g++ -std=c++20 -O2 -I engine/src/main/cpp/core -I engine/third_party/signalsmith-stretch \
//     -I engine/third_party/signalsmith-linear/include \
//     engine/host-tests/cherche18_remix_tempo_precis.cpp engine/src/main/cpp/core/Analysis.cpp -o /tmp/tempo && /tmp/tempo
// Exit code 1 while a song drifts by 30 ms or more.
#include <cmath>
#include <cstdio>

#include "Analysis.h"
#include "analysis_corpus.h"

int main() {
    constexpr double kSeconds = 240.0;
    constexpr double kMaxDrift = 0.030;
    // The first two are the controls (whole tempos); the others are tempos a slowed or an old song has.
    const double tempos[] = {90.0, 124.0, 93.75, 101.25, 118.35, 127.55};
    int red = 0;
    for (const double bpm : tempos) {
        corpus::TempoCase c = corpus::tempoCases().front();  // "four_120": four on the floor, 48 kHz
        c.bpm = bpm;
        const auto x = corpus::renderGroove(c, kSeconds);
        const ps::TempoResult r = ps::detectTempo(x.data(), static_cast<int64_t>(x.size()), 48000);
        const double drift = r.bpm > 0 ? std::fabs(kSeconds * (bpm / r.bpm - 1.0)) : 1e9;
        const bool ok = drift < kMaxDrift;
        if (!ok) ++red;
        std::printf("%-5s song %.2f BPM, read %.4f: %.0f ms apart after %.0f s\n", ok ? "ok" : "RED", bpm, static_cast<double>(r.bpm), drift * 1000.0, kSeconds);
    }
    return red ? 1 : 0;
}
