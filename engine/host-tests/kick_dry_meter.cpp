// Lot KICK-2: renders one kick dry, through the engine's own voices, for scripts/bench/kick-dry.sh.
// No effect, no filter, no automation, no master: the DrumKit voice (or the Sampler pad) alone.
// Hit layout: 4 hits at 120 BPM (500 ms apart), a 1 s gap, then 4 hits at the style's tempo,
// then a 1.5 s tail. Writes stereo interleaved float32 at 48 kHz and prints the hit frames.
//
//   kick_dry_meter synth  <out.f32> <bpm> <kind> [v=voice] [param=value ...]   (DrumKit, kit v3)
//   kick_dry_meter sample <out.f32> <bpm> <in.f32> <channels> <rate>  (Sampler slot 0, as a pad)
//
// Not part of the host-tests suite (measurement only): scripts/bench/kick-dry.sh builds it.
#include "DrumKit.h"
#include "Sample.h"
#include "Sampler.h"

#include <algorithm>
#include <cstdio>
#include <cstdlib>
#include <cstring>
#include <memory>
#include <vector>

using namespace ps;

namespace {
constexpr int kRate = 48000;
constexpr int kBlock = 96;  // the phone's burst

std::vector<int> hitFrames(double bpm) {
    std::vector<int> hits;
    for (int i = 0; i < 4; ++i) hits.push_back(i * kRate / 2);
    const int fast0 = 3 * kRate;  // 1.5 s after the 4th slow hit starts
    const double step = 60.0 / bpm * kRate;
    for (int i = 0; i < 4; ++i) hits.push_back(fast0 + static_cast<int>(i * step + 0.5));
    return hits;
}

int totalFrames(const std::vector<int>& hits) { return hits.back() + kRate * 3 / 2; }

bool writeOut(const char* path, const std::vector<float>& l, const std::vector<float>& r) {
    FILE* f = std::fopen(path, "wb");
    if (!f) return false;
    std::vector<float> inter(l.size() * 2);
    for (size_t i = 0; i < l.size(); ++i) { inter[2 * i] = l[i]; inter[2 * i + 1] = r[i]; }
    const bool ok = std::fwrite(inter.data(), sizeof(float), inter.size(), f) == inter.size();
    std::fclose(f);
    return ok;
}

void printHits(const std::vector<int>& hits) {
    std::printf("hits");
    for (int h : hits) std::printf(" %d", h);
    std::printf("\n");
}
}  // namespace

int main(int argc, char** argv) {
    if (argc < 5) {
        std::fprintf(stderr, "usage: kick_dry_meter synth <out.f32> <bpm> <kind> [p=v ...]\n"
                             "       kick_dry_meter sample <out.f32> <bpm> <in.f32> <channels> <rate>\n");
        return 1;
    }
    const std::string mode = argv[1];
    const char* out = argv[2];
    const double bpm = std::atof(argv[3]);
    if (bpm < 40.0 || bpm > 300.0) { std::fprintf(stderr, "bad bpm\n"); return 1; }
    const auto hits = hitFrames(bpm);
    const int frames = totalFrames(hits);
    std::vector<float> l(static_cast<size_t>(frames), 0.0f), r(static_cast<size_t>(frames), 0.0f);

    if (mode == "synth") {
        auto kit = std::make_unique<DrumKit>();
        kit->prepare(kRate);
        kit->setVersion(3);
        // "v=N" picks the kit voice (default 0, the kick); the kind applies to that voice.
        int voice = 0;
        for (int i = 5; i < argc; ++i) {
            if (std::strncmp(argv[i], "v=", 2) == 0) voice = std::atoi(argv[i] + 2);
        }
        if (voice < 0 || voice > 15) { std::fprintf(stderr, "bad voice\n"); return 1; }
        kit->setKind(voice, std::atoi(argv[4]));
        for (int i = 5; i < argc; ++i) {
            if (std::strncmp(argv[i], "v=", 2) == 0) continue;
            const char* eq = std::strchr(argv[i], '=');
            if (!eq) { std::fprintf(stderr, "bad param %s\n", argv[i]); return 1; }
            kit->setVoiceParam(voice, std::atoi(argv[i]), static_cast<float>(std::atof(eq + 1)));
        }
        size_t hi = 0;
        for (int at = 0; at < frames; at += kBlock) {
            const int n = std::min(kBlock, frames - at);
            while (hi < hits.size() && hits[hi] < at + n) { kit->trigger(voice, 1.0f, hits[hi] - at); ++hi; }
            kit->render(l.data() + at, n);
        }
        r = l;
    } else if (mode == "sample") {
        if (argc < 7) { std::fprintf(stderr, "sample needs <in.f32> <channels> <rate>\n"); return 1; }
        const int ch = std::atoi(argv[5]), rate = std::atoi(argv[6]);
        FILE* f = std::fopen(argv[4], "rb");
        if (!f || ch < 1 || ch > 2 || rate < 8000) { std::fprintf(stderr, "bad sample\n"); return 1; }
        std::vector<float> in;
        float buf[4096];
        size_t got;
        while ((got = std::fread(buf, sizeof(float), 4096, f)) > 0) in.insert(in.end(), buf, buf + got);
        std::fclose(f);
        const int64_t inFrames = static_cast<int64_t>(in.size()) / ch;
        Sample* s = Sample::create(in.data(), inFrames, ch, rate, kRate);
        if (!s) { std::fprintf(stderr, "Sample::create failed\n"); return 1; }
        auto sampler = std::make_unique<Sampler>();
        sampler->prepare(kRate);
        sampler->install(0, s);  // the sampler takes over the reference (freed with the process)
        size_t hi = 0;
        for (int at = 0; at < frames; at += kBlock) {
            const int n = std::min(kBlock, frames - at);
            while (hi < hits.size() && hits[hi] < at + n) { sampler->trigger(0, 1.0f, hits[hi] - at); ++hi; }
            sampler->render(l.data() + at, r.data() + at, n);
        }
    } else {
        std::fprintf(stderr, "unknown mode %s\n", mode.c_str());
        return 1;
    }
    if (!writeOut(out, l, r)) { std::fprintf(stderr, "cannot write %s\n", out); return 1; }
    printHits(hits);
    return 0;
}
