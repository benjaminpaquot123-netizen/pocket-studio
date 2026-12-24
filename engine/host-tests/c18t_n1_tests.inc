// Lot C18T-N1: the Live's effects and the takes. The tests of AIL-05, AIL-06 and AIL-29 are copied from the
// research on the lots' neighbours (c18t-ailleurs), with their controls; N1-04 is written here.

namespace c18tn1 {

using c18t37::biggestStep;
using c18t37::flatClip;
using c18t37::kRate;
using c18t37::peakOf;
using c18t37::renderOut;

/** Biggest jump between two neighbouring samples of one channel. */
float jumpIn(const std::vector<float>& l, int from, int to) {
    float p = 0.0f;
    for (int i = std::max(1, from); i < std::min(to, static_cast<int>(l.size())); ++i) {
        p = std::max(p, std::fabs(l[static_cast<size_t>(i)] - l[static_cast<size_t>(i - 1)]));
    }
    return p;
}

/**
 * How long (in beats, 120 BPM) an echo « throw » lasts. [again]: 0 no restart, 1 play given again while playing,
 * 2 stop and play in one block. [wait]: frames between the throw's start and the restart.
 */
float throwBeats(int again, int wait = 0, int block = 256) {
    ps::Engine engine(kRate);
    engine.post({ps::CommandType::SetTransport, 1.0f});
    renderOut(engine, kRate * 3 / 4, block);
    engine.post({ps::CommandType::SetMacro, 1.0f, 2, ps::Mixer::kThrowMacro});
    renderOut(engine, block, block);
    engine.post({ps::CommandType::SetMacro, 0.0f, 2, ps::Mixer::kThrowMacro});
    int late = 0;
    while (!engine.mixer().throwing(2, 0) && late < kRate * 2) { renderOut(engine, block, block); late += block; }
    CHECK(engine.mixer().throwing(2, 0));
    int on = 0;
    while (on < wait) { renderOut(engine, block, block); on += block; }
    if (again == 2) engine.post({ps::CommandType::SetTransport, 0.0f});
    if (again) engine.post({ps::CommandType::SetTransport, 1.0f});
    while (engine.mixer().throwing(2, 0) && on < kRate * 10) { renderOut(engine, block, block); on += block; }
    const float beats = static_cast<float>(on) / 24000.0f;
    std::printf("  restart %d after %d frames: the throw lasts %.2f beat(s)\n", again, wait, beats);
    return beats;
}
void controlThrowLastsABeat() { CHECK(throwBeats(0) < 1.2f); }
void testThrowOverPlayGivenAgain() { CHECK(throwBeats(1) < 1.6f); }
void testThrowOverStopAndPlay() { CHECK(throwBeats(2) < 1.6f); }

/** Wherever in its beat the restart falls, and whatever the blocks: still one beat, not cut short either. */
void testThrowKeepsItsBeatWhereverTheRestartFalls() {
    const float alone = throwBeats(0, 0, 64);
    for (const int wait : {1000, 7000, 13000, 17000}) {
        for (const int again : {1, 2}) CHECK(std::fabs(throwBeats(again, wait, 64) - alone) < 0.02f);
    }
}

/**
 * The brake let go, then touched again while the tape is starting up ([again]: with the second touch).
 * [restart] false: the tape without a restart, touched again while the music fades back in.
 */
float brakeJump(bool again, bool restart = true) {
    using P = ps::PerformanceFx;
    constexpr int step = 6000;
    const int retouch = restart ? step * 19 + 9000 : step * 2 + 250;
    float worst = 0.0f, tone = 0.0f;
    for (int k = 0; k < 8; ++k) {
        ps::PerformanceFx fx;
        fx.prepare(kRate);
        fx.setStepFrames(step);
        fx.setParam(P::BrakeLength, 5.5f / 6.0f);
        fx.setParam(P::BrakeRestart, restart ? 3.5f / 4.0f : 0.0f);
        fx.setParam(P::Grid, 0.0f);  // at once, as the default
        fx.setClock(true);
        std::vector<float> l(step * 32), r;
        const float hz = 220.0f + 3.0f * static_cast<float>(k);
        for (size_t i = 0; i < l.size(); ++i) l[i] = 0.5f * std::sin(6.2831853f * hz * static_cast<float>(i) / kRate);
        r = l;
        tone = std::max(tone, jumpIn(l, 0, 6000));
        for (int pos = 0; pos < step * 32; pos += 250) {
            if (pos == step + 250) fx.setParam(P::TapeStop, 1.0f);
            if (pos == (restart ? step * 19 : step * 2)) fx.setParam(P::TapeStop, 0.0f);
            if (again && pos == retouch) fx.setParam(P::TapeStop, 1.0f);
            if (pos % step == 0) fx.onStep(0, pos / step, 32);
            fx.process(l.data() + pos, r.data() + pos, 250);
        }
        worst = std::max(worst, jumpIn(l, retouch - 100, retouch + 3000));
    }
    std::printf("  second touch %d, restart %d: tone's own step %.4f, worst %.4f (x%.1f)\n", again, restart, tone, worst, worst / tone);
    return worst / tone;
}
void controlRestartAloneIsSmooth() { CHECK(brakeJump(false) < 4.0f); }
void testBrakeTouchedAgainDoesNotClick() { CHECK(brakeJump(true) < 4.0f); }
void testBrakeTouchedAgainWhileFadingBackDoesNotClick() { CHECK(brakeJump(true, false) < 4.0f); }

/** A take moved earlier starts in the middle of its sound: it must rise, not jump (a scene clip and a song clip). */
void testTakeMovedEarlierDoesNotClick() {
    for (const float song : {0.0f, 1.0f}) {
        ps::Engine engine(kRate);
        flatClip(engine, 0, kRate);
        engine.post({ps::CommandType::SetAudioClipParam, song, 0, ps::AudioTracks::Song});
        engine.post({ps::CommandType::SetAudioClipParam, 4.0f, 0, ps::AudioTracks::Start});
        engine.post({ps::CommandType::SetAudioClipParam, -2400.0f, 0, ps::AudioTracks::Offset});
        engine.post({ps::CommandType::SetTransport, 1.0f});
        const auto out = renderOut(engine, kRate);
        std::printf("  song %.0f: level %.4f, biggest step at the start %.4f\n", song, peakOf(out), biggestStep(out, 20000, 40000));
        CHECK(peakOf(out) > 0.05f);
        CHECK(biggestStep(out, 20000, 40000) < peakOf(out) * 0.1f);
    }
}

/**
 * A take whose sound begins with a hard attack: whole when it is not moved, and whole too when it is moved earlier
 * within the silence before its first sound (« Décaler la prise » making up for the latency).
 */
void testTakeKeepsItsAttackWhole() {
    const auto run = [](int silence, float offset) {
        ps::Engine engine(kRate);
        std::vector<float> d(static_cast<size_t>(kRate), 0.4f);
        std::fill(d.begin(), d.begin() + silence, 0.0f);
        ps::Command c{ps::CommandType::InstallAudioClip, 0.0f, 0};
        c.sample = ps::Sample::create(d.data(), kRate, 1, kRate, kRate);
        engine.post(c);
        engine.post({ps::CommandType::SetAudioClipParam, 4.0f, 0, ps::AudioTracks::Start});
        engine.post({ps::CommandType::SetAudioClipParam, offset, 0, ps::AudioTracks::Offset});
        engine.post({ps::CommandType::SetTransport, 1.0f});
        const auto out = renderOut(engine, 36000);
        std::printf("  silence %d, moved %.0f: level %.4f, first jump %.4f\n", silence, offset, peakOf(out), biggestStep(out, 20000, 36000));
        return out;
    };
    const auto whole = run(0, 0.0f);
    CHECK(biggestStep(whole, 20000, 36000) > peakOf(whole) * 0.9f);
    // The attack 2400 frames in, the take moved 2300 earlier: the same attack, 100 frames after the step.
    const auto moved = run(2400, -2300.0f);
    CHECK(biggestStep(moved, 20000, 36000) > peakOf(moved) * 0.9f);
}

/** A throw carried over a restart is still the play's: the real stop ends it, and it follows the tempo. */
int carriedThrow(bool stop) {
    ps::Engine engine(kRate);
    engine.post({ps::CommandType::SetTransport, 1.0f});
    renderOut(engine, kRate * 3 / 4, 64);
    engine.post({ps::CommandType::SetMacro, 1.0f, 2, ps::Mixer::kThrowMacro});
    int late = 0;
    while (!engine.mixer().throwing(2, 0) && late < kRate * 2) { renderOut(engine, 64, 64); late += 64; }
    engine.post({ps::CommandType::SetTransport, 1.0f});
    renderOut(engine, 2048, 64);
    CHECK(engine.mixer().throwing(2, 0));
    if (stop) engine.post({ps::CommandType::SetTransport, 0.0f});
    else engine.post({ps::CommandType::SetTempo, 240.0f});
    int on = 0;
    while (engine.mixer().throwing(2, 0) && on < kRate * 3) { renderOut(engine, 64, 64); on += 64; }
    std::printf("  %s: the throw goes on for %d frames\n", stop ? "stopped" : "twice the tempo", on);
    return on;
}
void testCarriedThrowEndsWithTheStop() { CHECK(carriedThrow(true) <= 128); }
void testCarriedThrowFollowsTheTempo() {
    // About 15950 frames were left at 120 BPM (the stop test, on the old code): half as many at 240.
    const int on = carriedThrow(false);
    CHECK(on > 7700 && on < 8300);
}

/**
 * The effects alone, a tone through them, steps of 6000 frames. [ev]: frame, parameter, value.
 * [again]: the frame where play is given again (the steps start over), -1 for never.
 */
struct FxEvent { int at; int param; float value; };
std::vector<float> throughFx(const std::vector<FxEvent>& ev, int frames, float hz, int again = -1) {
    constexpr int step = 6000, block = 100;
    ps::PerformanceFx fx;
    fx.prepare(kRate);
    fx.setStepFrames(step);
    fx.setClock(true);
    std::vector<float> l(static_cast<size_t>(frames));
    for (size_t i = 0; i < l.size(); ++i) l[i] = 0.5f * std::sin(6.2831853f * hz * static_cast<float>(i) / kRate);
    auto r = l;
    for (int pos = 0; pos < frames; pos += block) {
        for (const auto& e : ev) {
            if (e.at == pos) fx.setParam(e.param, e.value);
        }
        if (pos % step == 0) fx.onStep(0, (again >= 0 && pos >= again ? pos - again : pos) / step, 16);
        fx.process(l.data() + pos, r.data() + pos, block);
    }
    return l;
}

/** On the beat grid, a brake asked on the very line where another effect ends in a brake: on that line, not a beat late. */
void testBrakeOnTheGridIsNotALineLate() {
    using P = ps::PerformanceFx;
    const auto l = throughFx({{0, P::BrakeRestart, 0.9f}, {0, P::BrakeLength, 2.5f / 6.0f}, {0, P::Grid, 1.0f}, {0, P::ReleaseMode, 0.6f},
                              {12000, P::TapeStop, 1.0f}, {36000, P::Reverse, 1.0f}, {40000, P::TapeStop, 0.0f},
                              {72000, P::Reverse, 0.0f}, {72000, P::TapeStop, 1.0f}}, 110000, 100.0f);
    float after = 0.0f;
    for (size_t i = 97000; i < 100000; ++i) after = std::max(after, std::fabs(l[i]));
    std::printf("  a beat after the line, the tape at rest: %.4f\n", after);
    CHECK(after < 0.02f);
}

/** Play given again while an effect let go plays its end (echo, brake, spin): the music comes back, not minutes later. */
void testMusicComesBackAfterPlayGivenAgain() {
    using P = ps::PerformanceFx;
    for (const float mode : {0.3f, 0.6f, 0.9f}) {
        for (const int again : {-1, 246000}) {
            const auto l = throughFx({{0, P::ReleaseMode, mode}, {216000, P::Repeat, 1.0f}, {240000, P::Repeat, 0.0f}}, 420000, 220.0f, again);
            float after = 0.0f;
            for (size_t i = 400000; i < l.size(); ++i) after = std::max(after, std::fabs(l[i]));
            std::printf("  end %.1f, play again at %d: level %.4f\n", mode, again, after);
            CHECK(after > 0.45f);
        }
    }
}

/** « Tout remettre » while the tape is starting up: it fades, it does not click. */
void testResetWhileTheTapeRestartsDoesNotClick() {
    using P = ps::PerformanceFx;
    float worst = 0.0f, tone = 0.0f;
    for (int k = 0; k < 8; ++k) {
        const auto l = throughFx({{0, P::BrakeRestart, 0.9f}, {9000, P::TapeStop, 1.0f}, {20000, P::TapeStop, 0.0f}, {30000, P::ResetAll, 1.0f}},
                                 48000, 220.0f + 3.0f * static_cast<float>(k));
        tone = std::max(tone, jumpIn(l, 0, 6000));
        worst = std::max(worst, jumpIn(l, 29900, 33000));
    }
    std::printf("  tone's own step %.4f, worst %.4f (x%.1f)\n", tone, worst, worst / tone);
    CHECK(worst < tone * 4.0f);
}

/** The room's noise before the first sound of a real take: its attack is still whole, the take moved within that noise. */
void testTakeKeepsItsAttackWholeOverRoomNoise() {
    for (const int gap : {10, 30, 60, 100, 200}) {
        ps::Engine engine(kRate);
        std::vector<float> d(static_cast<size_t>(kRate), 0.4f);
        uint32_t seed = 1;
        for (int i = 0; i < 2400 + gap; ++i) {
            seed = seed * 1664525u + 1013904223u;
            d[static_cast<size_t>(i)] = 0.003f * (static_cast<float>(seed >> 16) / 32768.0f - 1.0f);
        }
        ps::Command c{ps::CommandType::InstallAudioClip, 0.0f, 0};
        c.sample = ps::Sample::create(d.data(), kRate, 1, kRate, kRate);
        engine.post(c);
        engine.post({ps::CommandType::SetAudioClipParam, 4.0f, 0, ps::AudioTracks::Start});
        engine.post({ps::CommandType::SetAudioClipParam, -2400.0f, 0, ps::AudioTracks::Offset});
        engine.post({ps::CommandType::SetTransport, 1.0f});
        const auto out = renderOut(engine, 36000);
        std::printf("  attack %d frames after the start: %.2f of it at once\n", gap, biggestStep(out, 20000, 36000) / peakOf(out));
        CHECK(biggestStep(out, 20000, 36000) > peakOf(out) * 0.9f);
    }
}

}  // namespace c18tn1

#define PS_C18TN1_TESTS \
    {"c18tn1_control_throw_lasts_a_beat", c18tn1::controlThrowLastsABeat}, \
    {"c18tn1_throw_over_play_given_again", c18tn1::testThrowOverPlayGivenAgain}, \
    {"c18tn1_throw_over_stop_and_play", c18tn1::testThrowOverStopAndPlay}, \
    {"c18tn1_throw_keeps_its_beat_wherever_the_restart_falls", c18tn1::testThrowKeepsItsBeatWhereverTheRestartFalls}, \
    {"c18tn1_control_restart_alone_is_smooth", c18tn1::controlRestartAloneIsSmooth}, \
    {"c18tn1_brake_touched_again_does_not_click", c18tn1::testBrakeTouchedAgainDoesNotClick}, \
    {"c18tn1_brake_touched_again_while_fading_back_does_not_click", c18tn1::testBrakeTouchedAgainWhileFadingBackDoesNotClick}, \
    {"c18tn1_take_moved_earlier_does_not_click", c18tn1::testTakeMovedEarlierDoesNotClick}, \
    {"c18tn1_take_keeps_its_attack_whole", c18tn1::testTakeKeepsItsAttackWhole}, \
    {"c18tn1_take_keeps_its_attack_whole_over_room_noise", c18tn1::testTakeKeepsItsAttackWholeOverRoomNoise}, \
    {"c18tn1_carried_throw_ends_with_the_stop", c18tn1::testCarriedThrowEndsWithTheStop}, \
    {"c18tn1_carried_throw_follows_the_tempo", c18tn1::testCarriedThrowFollowsTheTempo}, \
    {"c18tn1_brake_on_the_grid_is_not_a_line_late", c18tn1::testBrakeOnTheGridIsNotALineLate}, \
    {"c18tn1_music_comes_back_after_play_given_again", c18tn1::testMusicComesBackAfterPlayGivenAgain}, \
    {"c18tn1_reset_while_the_tape_restarts_does_not_click", c18tn1::testResetWhileTheTapeRestartsDoesNotClick},
