// LP-53 (audit tour 6, seats A/b #13-16 and G/b #4-16): « Quand une boucle joue déjà et que je touche un autre pad
// boucle, il attend la mesure suivante avec un anneau pâle. » A loop tapped while another loop plays (the transport
// stopped, the pads keeping time on their own) waits for the next bar line, silent, in the Waiting state the pad draws
// as its pale ring, then starts exactly on that line. Included by engine_tests.cpp.

namespace lp53 {

static void aSecondLoopWaitsForTheNextBar() {
    ps::Engine engine(kRate);  // 120 BPM, 4/4: a beat is 24000 frames, a bar 96000
    // Pad A1: a kick loop of 1 beat; pad A3: a loop of 2 bars.
    installClip(engine, 0, constantSample(100, 1, 0.25f));
    engine.post({ps::CommandType::SetClipParam, 1.0f, 0, ps::ClipLauncher::Beats});
    installClip(engine, 2, constantSample(8 * 24000, 1, 0.3f));
    engine.post({ps::CommandType::SetClipParam, 8.0f, 2, ps::ClipLauncher::Beats});
    engine.post({ps::CommandType::ToggleClip, 1.0f, 0});
    render(engine, 256, 256);
    CHECK(engine.clipState(0) == ps::ClipLauncher::Playing);
    render(engine, 30000, 256);  // into beat 1 of the first bar
    engine.post({ps::CommandType::ToggleClip, 1.0f, 2});
    render(engine, 256, 256);
    CHECK(engine.clipState(2) == ps::ClipLauncher::Waiting);  // the pale ring, not lit
    CHECK(engine.clipState(0) == ps::ClipLauncher::Playing);
    // Beats 2 and 3 go by: still waiting, its sound not heard (only the kick's clicks, 0.25).
    const int toBar = 96000 - 30512;
    auto before = render(engine, toBar - 512, 256);
    CHECK(engine.clipState(2) == ps::ClipLauncher::Waiting);
    float loudest = 0.0f;
    for (float v : before) loudest = std::max(loudest, std::fabs(v));
    CHECK(loudest < 0.26f);
    // The bar line: it starts there, the kick goes on.
    auto after = render(engine, 512 + 2048, 256);
    CHECK(engine.clipState(2) == ps::ClipLauncher::Playing);
    CHECK(engine.clipState(0) == ps::ClipLauncher::Playing);
    const size_t at = static_cast<size_t>(512 + kLate + 1000) * 2;
    CHECK(std::fabs(after[at] - 0.3f) < 1e-3f);
}

}  // namespace lp53

#define PS_LP53_TESTS {"lp53_second_loop_waits_for_the_next_bar", lp53::aSecondLoopWaitsForTheNextBar},
