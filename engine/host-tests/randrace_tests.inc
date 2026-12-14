// Report 0.22.1-7 (p1_export_lecture_3x): exporting while the song plays must give the same file each
// time. The export renders on its own thread (OfflineRenderer) while the audio thread renders the live
// engine; both drum kits draw their noise (hats, snares) from DaisySP's rand(). The noise of one kit must
// never depend on what another thread renders at the same time.
// Included by engine_tests.cpp (kept apart to ease merging).

namespace randrace_tests {

// Two seconds of hats, snares and claps from a fresh kit, in 64-frame blocks.
std::vector<float> renderNoisyKit() {
    auto owned = std::make_unique<ps::DrumKit>();
    ps::DrumKit& kit = *owned;
    kit.prepare(kRate);
    std::vector<float> out;
    std::vector<float> left(64), right(64);
    for (int block = 0; block < kRate * 2 / 64; ++block) {
        if (block % 40 == 0) {
            kit.trigger(ps::DrumKit::ClosedHat, 0.9f, 0);
            kit.trigger(ps::DrumKit::Snare, 0.8f, 3);
            kit.trigger(ps::DrumKit::Clap, 0.7f, 5);
            kit.trigger(ps::DrumKit::OpenHat, 0.6f, 9);
        }
        std::fill(left.begin(), left.end(), 0.0f);
        std::fill(right.begin(), right.end(), 0.0f);
        kit.render(left.data(), right.data(), 64);
        out.insert(out.end(), left.begin(), left.end());
    }
    return out;
}

void testExportNoiseIgnoresTheLivePlayback() {
    const auto alone = renderNoisyKit();
    std::atomic<bool> stop{false};
    std::thread live([&stop] {  // the audio thread playing the song meanwhile
        while (!stop.load()) (void)renderNoisyKit();
    });
    bool allSame = true;
    for (int run = 0; run < 6 && allSame; ++run) allSame = renderNoisyKit() == alone;
    stop.store(true);
    live.join();
    CHECK(allSame);
}

}  // namespace randrace_tests

#define PS_RANDRACE_TESTS \
    {"export_noise_ignores_the_live_playback", randrace_tests::testExportNoiseIgnoresTheLivePlayback},
