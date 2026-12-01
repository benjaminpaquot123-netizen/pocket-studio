// Crackles of 2026-11-30 (docs/audits/son/craquements-2026-11-30.md): Benjamin hears a pop when the
// app opens or closes the sound (« c'est toujours à la sortie ou avant d'enclencher un son »). The
// stream was started on whatever the engine rendered and closed in the middle of a sound: a step
// from silence to the music, or from the music to silence. OutputFade ramps both ends.
// Included by engine_tests.cpp (kept apart to ease merging).

namespace outputfade_tests {

constexpr int kBlock = 96;
constexpr int kChannels = 2;

// A held sound at -6 dBFS (a reverb tail, a note still ringing) through the fade, block after block.
std::vector<float> run(ps::OutputFade& fade, int blocks) {
    std::vector<float> out;
    std::vector<float> block(kBlock * kChannels);
    for (int b = 0; b < blocks; ++b) {
        std::fill(block.begin(), block.end(), 0.5f);
        fade.apply(block.data(), kBlock, kChannels);
        out.insert(out.end(), block.begin(), block.end());
    }
    return out;
}

float biggestStep(const std::vector<float>& s, float from) {
    float worst = 0.0f;
    float prev = from;
    for (size_t i = 0; i < s.size(); i += kChannels) {
        worst = std::max(worst, std::fabs(s[i] - prev));
        prev = s[i];
    }
    return worst;
}

void testTheStreamStartsWithoutAStep() {
    ps::OutputFade fade(480);
    fade.reset();
    const auto out = run(fade, 10);
    CHECK(std::fabs(out[0]) < 0.01f);               // the first sample out is near silence
    CHECK(biggestStep(out, 0.0f) < 0.01f);          // then a ramp, never a jump
    CHECK(std::fabs(out.back() - 0.5f) < 1e-6f);    // the music itself after 10 ms
    CHECK(out[1] == out[0]);                        // both channels alike
}

void testTheStreamStopsWithoutAStep() {
    ps::OutputFade fade(480);
    fade.reset();
    auto out = run(fade, 10);
    CHECK(!fade.silent());
    fade.requestSilence(true);
    int blocks = 0;
    while (!fade.silent() && blocks < 100) {
        const auto more = run(fade, 1);
        out.insert(out.end(), more.begin(), more.end());
        ++blocks;
    }
    CHECK(fade.silent());
    CHECK(blocks >= 4 && blocks <= 6);              // 10 ms: the app waits that long, no more
    CHECK(biggestStep(out, 0.0f) < 0.01f);          // down by a ramp
    CHECK(std::fabs(out.back()) < 1e-6f);           // what the stream holds when it closes: silence
    const auto after = run(fade, 3);
    CHECK(*std::max_element(after.begin(), after.end()) == 0.0f);
    // Sound wanted again (the stop was cancelled): back up by a ramp.
    fade.requestSilence(false);
    const auto back = run(fade, 10);
    CHECK(!fade.silent());
    CHECK(biggestStep(back, 0.0f) < 0.01f);
    CHECK(std::fabs(back.back() - 0.5f) < 1e-6f);
}

// Tour 10, SON-1: the stream opened, closed and resumed ten times in a row, sometimes closed while
// still ramping in (a quick start-stop): every open ramps in, every close ramps out to silence,
// every resume ramps in again, never a step.
void testEveryOpenCloseAndResumeRamps() {
    ps::OutputFade fade(480);
    for (int cycle = 0; cycle < 10; ++cycle) {
        fade.reset();                                       // open (or resume): callback not running yet
        auto out = run(fade, cycle % 2 == 0 ? 10 : 2);      // odd cycles close mid-ramp
        CHECK(std::fabs(out[0]) < 0.01f);
        fade.requestSilence(true);                          // close
        int blocks = 0;
        while (!fade.silent() && blocks < 100) {
            const auto more = run(fade, 1);
            out.insert(out.end(), more.begin(), more.end());
            ++blocks;
        }
        CHECK(fade.silent());
        CHECK(blocks <= 6);
        CHECK(biggestStep(out, 0.0f) < 0.01f);
        CHECK(std::fabs(out.back()) < 1e-6f);
    }
}

}  // namespace outputfade_tests

#define PS_OUTPUTFADE_TESTS \
    {"the_stream_starts_without_a_step", outputfade_tests::testTheStreamStartsWithoutAStep}, \
    {"the_stream_stops_without_a_step", outputfade_tests::testTheStreamStopsWithoutAStep}, \
    {"every_open_close_and_resume_ramps", outputfade_tests::testEveryOpenCloseAndResumeRamps},
