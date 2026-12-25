// L11 MOTEUR-COEUR-A (docs/lots/L11.md): the live pads' launcher and the engine's queues.
// REV-46 (a pad looping to the tempo, the tempo changed while it plays: no click, and the refitted
// copy picks the loop up instead of leaving it silent until its next pass), REV-22 (more than 64
// sounds replaced between two collections: none is lost), REV-24 (the command queue full: post()
// says so, the JNI retries on that), REV-111 (the launch events lost to a full queue are counted).
// Included by engine_tests.cpp (kept apart to ease merging).

namespace l11 {

// A mono loop of `frames` frames: a cosine of a whole number of cycles (it wraps without a jump, as
// a loop made for its length does), loud at its ends (cut there before its pass ends, it clicks).
ps::Sample* loopSound(int frames) {
    std::vector<float> d(static_cast<size_t>(frames));
    const double cycles = std::floor(225.0 * frames / kRate);
    for (int i = 0; i < frames; ++i) d[static_cast<size_t>(i)] = 0.5f * static_cast<float>(std::cos(2.0 * 3.141592653589793 * cycles * i / frames));
    return ps::Sample::create(d.data(), frames, 1, kRate, kRate);
}

struct PadRun {
    std::vector<float> out;
    void render(ps::ClipLauncher& clips, int frames) {
        std::vector<float> l(static_cast<size_t>(frames), 0.0f), r(static_cast<size_t>(frames), 0.0f);
        for (int done = 0; done < frames; done += 128) {
            const int n = std::min(128, frames - done);
            clips.render(l.data() + done, r.data() + done, n);
        }
        out.insert(out.end(), l.begin(), l.end());
    }
    float maxStep(size_t from) const {
        float m = 0.0f;
        size_t at = 0;
        for (size_t i = std::max<size_t>(from, 1); i < out.size(); ++i) {
            const float d = std::fabs(out[i] - out[i - 1]);
            if (d > m) { m = d; at = i; }
        }
        if (m > 0.06f) std::printf("  largest step at frame %zu\n", at);
        return m;
    }
    float rms(size_t from, size_t to) const {
        double s = 0.0;
        for (size_t i = from; i < to && i < out.size(); ++i) s += double(out[i]) * out[i];
        return float(std::sqrt(s / double(std::max<size_t>(1, to - from))));
    }
};

// REV-46: a 1-beat loop at 120 BPM; the tempo changes while it plays and the copy refitted to the
// new tempo arrives a little later (the app stretches it meanwhile). Slower: the old copy runs out
// before its pass ends (it fades, no click) and the refit picks the loop up at once (it is not
// silent until the next pass). Faster: the refit crossfades in, no click.
void testTempoChangeRefitNoClickNoSilence() {
    for (const int newFrames : {26000, 22000}) {
        ps::ClipLauncher clips;
        clips.prepare(kRate);
        clips.setBeatFrames(24000.0);
        clips.setParam(0, ps::ClipLauncher::Beats, 1.0f);
        clips.install(0, loopSound(24000));
        clips.toggle(0, true);
        PadRun run;
        run.render(clips, 24000 * 2 + 3000);  // playing, mid-pass
        CHECK(clips.state(0) == ps::ClipLauncher::Playing);
        clips.setBeatFrames(double(newFrames));
        // The copy refitted to the new tempo arrives: slower, after the old one ran out (72000)
        // and before the next pass (73750); faster, a little before the next pass.
        run.render(clips, newFrames > 24000 ? 22000 : 4400);
        const size_t refitAt = run.out.size();
        clips.install(0, loopSound(newFrames), true);
        run.render(clips, newFrames * 3);
        const float step = run.maxStep(2000);
        const float after = run.rms(refitAt + 300, refitAt + 3000);
        std::printf("  tempo %d -> %d frames a beat: largest step %.4f, level after the refit %.3f\n", 24000, newFrames, step, after);
        CHECK(step < 0.06f);   // a sine of 0.5 moves 0.015 a frame; a cut end jumps 0.4
        CHECK(after > 0.2f);   // the loop sounds again right after the refit
        clips.collectGarbage();
    }
}

// REV-46, review: at a steady tempo a looping pad plays its sound exactly as before (the end fade
// never runs), a fitted loop and a pitched one alike.
void testSteadyTempoLoopUntouched() {
    for (const float pitch : {0.0f, 12.0f}) {
        ps::ClipLauncher clips;
        clips.prepare(kRate);
        clips.setBeatFrames(24000.0);
        clips.setParam(0, ps::ClipLauncher::Beats, 1.0f);
        clips.setParam(0, ps::ClipLauncher::Pitch, pitch);
        ps::Sample* sound = loopSound(pitch > 0.0f ? 48000 : 24000);
        sound->retain();
        clips.install(0, sound);
        clips.toggle(0, true);
        PadRun run;
        run.render(clips, 24000 * 3);
        float worst = 0.0f;
        for (size_t i = 0; i < run.out.size(); ++i) {
            const size_t k = (i % 24000) * (pitch > 0.0f ? 2 : 1);
            worst = std::max(worst, std::fabs(run.out[i] - sound->data()[k]));
        }
        std::printf("  steady tempo, pitch %.0f: largest difference from the sound %.6f\n", pitch, worst);
        CHECK(worst < 1e-6f);
        clips.install(0, nullptr);
        clips.render(run.out.data(), run.out.data(), 1);
        clips.collectGarbage();
        if (sound->release()) delete sound;
    }
}

// REV-22: 300 sounds replaced on one pad in a burst (a resync of a big project) before the UI
// collects: none is lost (the queue of 64 spills into a reserve the audio thread drains).
void testRetiredBurstLosesNothing() {
    ps::ClipLauncher clips;
    clips.prepare(kRate);
    std::vector<float> d(64, 0.1f);
    for (int i = 0; i < 300; ++i) clips.install(i % ps::ClipLauncher::kSlots, ps::Sample::create(d.data(), 64, 1, kRate, kRate));
    std::vector<float> l(128), r(128);
    for (int k = 0; k < 8; ++k) {
        clips.render(l.data(), r.data(), 128);
        clips.collectGarbage();
    }
    std::printf("  sounds lost to a full retire queue: %d (left to collect: %d)\n", clips.lost(), clips.spilled());
    CHECK(clips.lost() == 0);
    CHECK(clips.spilled() == 0);
}

// REV-24: the command queue full (4096 waiting, the audio thread not running): post() returns
// false (the JNI retries for 100 ms on it, the app counts what is still refused); one read frees a place.
void testCommandQueueFullSaysSo() {
    ps::Engine engine(kRate);
    int accepted = 0;
    for (int i = 0; i < 5000; ++i) accepted += engine.post({ps::CommandType::SetTempo, 120.0f}) ? 1 : 0;
    std::printf("  commands accepted before the queue said full: %d\n", accepted);
    CHECK(accepted == 4095 || accepted == 4096);
    CHECK(!engine.post({ps::CommandType::SetTempo, 120.0f}));
    render(engine, 256, 256);
    CHECK(engine.post({ps::CommandType::SetTempo, 120.0f}));
}

// REV-111: a push refused by a full queue is counted (the launch events: the app learns it lost
// some and reads the slots' state instead).
void testFullQueueCountsDrops() {
    ps::SpscQueue<int, 8> q;
    int pushed = 0;
    for (int i = 0; i < 20; ++i) pushed += q.push(i) ? 1 : 0;
    std::printf("  pushed %d of 20, dropped %u\n", pushed, q.dropped());
    CHECK(q.dropped() == static_cast<uint32_t>(20 - pushed));
    ps::Engine engine(kRate);
    CHECK(engine.launchEventsDropped() == 0);
}

}  // namespace l11

#define PS_L11_TESTS \
    {"l11_tempo_change_refit_no_click_no_silence", l11::testTempoChangeRefitNoClickNoSilence}, \
    {"l11_steady_tempo_loop_untouched", l11::testSteadyTempoLoopUntouched}, \
    {"l11_retired_burst_loses_nothing", l11::testRetiredBurstLosesNothing}, \
    {"l11_command_queue_full_says_so", l11::testCommandQueueFullSaysSo}, \
    {"l11_full_queue_counts_drops", l11::testFullQueueCountsDrops},
