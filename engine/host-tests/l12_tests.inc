// L12 MOTEUR-COEUR-B (docs/lots/L12.md): the sequencer and the rest of the engine's core.
// Included by engine_tests.cpp (kept apart to ease merging).

namespace l12 {

// REV-43: a note held across the bar line of a two-bar line (steps 12 to 20 of 32) sounds to its
// end, not cut at the bar (step 16).
void testHeldNoteCrossesTheBar() {
    ps::Engine engine(kRate);
    const int t = 2;
    engine.post({ps::CommandType::SetTempo, 120.0f});
    engine.post({ps::CommandType::SetTrackOn, 1.0f, t});
    engine.post({ps::CommandType::SetSynthSteps, 0.0f, 32 | (t << 16)});
    engine.post({ps::CommandType::SetSynthNote, 0.9f, 0 | (t << 16), ps::NoteTrack::pack(12 * 24, 8 * 24, 57)});
    engine.post({ps::CommandType::SetSynthNoteCount, 0.0f, 1 | (t << 16)});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    render(engine, 6000 * 13, 256);
    const int during = engine.synthActiveVoices(t);
    render(engine, 6000 * 4 + 3000, 256);  // step 17.5: past the bar, before the note's end
    const int pastBar = engine.notesPending(t);
    std::printf("  voices in the note %d; at step 17.5 the note-off still waits: %d\n", during, pastBar);
    CHECK(during == 1);
    CHECK(pastBar == 1);
}


// L11 rest: a tempo change and the loop refitted to it reach the engine in the same block. The new
// copy picks up where the beat clock is in its pass, counted at the new tempo: the same place as
// when the tempo came one block before (a ramp loop: its value says where it plays).
static float refitHeard(bool sameBlock) {
    ps::Engine engine(kRate);
    const int bar120 = 4 * 24000;
    const int bar100 = 4 * 28800;
    auto ramp = [](int frames) {
        std::vector<float> d(size_t(frames) * 2);
        for (int i = 0; i < frames; ++i) d[size_t(i) * 2] = d[size_t(i) * 2 + 1] = 0.5f * float(i) / float(frames);
        return ps::Sample::create(d.data(), frames, 2, kRate, kRate);
    };
    ps::Command pad{ps::CommandType::InstallClip, 0.0f, 0};
    pad.sample = ramp(bar120);
    engine.post(pad);
    engine.post({ps::CommandType::SetClipParam, 4.0f, 0, ps::ClipLauncher::Beats});
    engine.post({ps::CommandType::SetTempo, 120.0f});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    engine.post({ps::CommandType::ToggleClip, 0.0f, 0});
    render(engine, bar120 + bar120 / 2, 96);
    engine.post({ps::CommandType::SetTempo, 100.0f});
    if (!sameBlock) render(engine, 96, 96);
    ps::Command refit{ps::CommandType::InstallClip, 0.0f, 0 | ps::kRefit};
    refit.sample = ramp(bar100);
    engine.post(refit);
    render(engine, sameBlock ? 96 * 11 : 96 * 10, 96);
    std::vector<float> out(96 * 2);
    engine.process(nullptr, 0, 0, out.data(), 96, 2);
    return out[0];
}

void testTempoAndRefitInOneBlock() {
    const float apart = refitHeard(false), together = refitHeard(true);
    std::printf("  ramp heard, tempo a block before: %.4f; in the same block: %.4f\n", double(apart), double(together));
    CHECK(apart > 0.01f);
    CHECK(std::fabs(apart - together) < 0.01f);
}

// REV-111 (engine part): the commands a full queue refused are counted, for the app to read.
void testRefusedCommandsCounted() {
    ps::Engine engine(kRate);
    int refused = 0;
    for (int i = 0; i < 5000; ++i) if (!engine.post({ps::CommandType::SetGain, 0.5f})) ++refused;
    std::printf("  refused %d, counted %u\n", refused, engine.commandsDropped());
    CHECK(refused > 0);
    CHECK(engine.commandsDropped() == static_cast<uint32_t>(refused));
}

// REV-145 (m6): a kick left on « the kit's voice » keeps a setting the app gave it when the kit's
// version comes again, or when the other kick goes back to the kit's voice.
void testKitVersionKeepsKickSettings() {
    ps::Engine engine(kRate);
    engine.post({ps::CommandType::SetKitVersion, 3.0f});
    engine.post({ps::CommandType::SetPadVoiceParam, 80.0f, ps::DrumKit::Kick, ps::DrumKit::Tune});
    engine.post({ps::CommandType::SetPadVoiceParam, 0.9f, ps::DrumKit::Kick2, ps::DrumKit::Drive});
    render(engine, 256, 256);
    engine.post({ps::CommandType::SetKitVersion, 3.0f});
    render(engine, 256, 256);
    const float afterVersion = engine.drums().voiceParam(ps::DrumKit::Kick, ps::DrumKit::Tune);
    engine.post({ps::CommandType::SetPadVoice, float(ps::DrumKit::KickStudio), ps::DrumKit::Kick2});
    engine.post({ps::CommandType::SetPadVoice, float(ps::DrumKit::KitVoice), ps::DrumKit::Kick2});
    engine.post({ps::CommandType::SetPadVoiceParam, 0.9f, ps::DrumKit::Kick2, ps::DrumKit::Drive});
    render(engine, 256, 256);
    const float afterOther = engine.drums().voiceParam(ps::DrumKit::Kick, ps::DrumKit::Tune);
    std::printf("  kick tune 80 Hz: after the version again %.1f, after the other kick's switch %.1f\n",
                double(afterVersion), double(afterOther));
    CHECK(std::fabs(afterVersion - 80.0f) < 0.01f);
    CHECK(std::fabs(afterOther - 80.0f) < 0.01f);
    // The next project: the app sets every pad to the kit's voice first; the old tune goes.
    engine.post({ps::CommandType::SetKitVersion, 3.0f});
    engine.post({ps::CommandType::SetPadVoice, float(ps::DrumKit::KitVoice), ps::DrumKit::Kick});
    render(engine, 256, 256);
    const float nextProject = engine.drums().voiceParam(ps::DrumKit::Kick, ps::DrumKit::Tune);
    std::printf("  next project's kick tune %.1f\n", double(nextProject));
    CHECK(std::fabs(nextProject - 80.0f) > 0.5f);
}

// REV-71: a beat that lands while a strip plays nothing (no sound in this block) is not left
// waiting: the chopper on it stays on the song's beat when the strip plays again.
std::vector<float> chopperAfter(bool silentStrip) {
    ps::Mixer mixer;
    mixer.prepare(kRate);
    mixer.setLimiter(false);
    mixer.setStepFrames(200.0);  // a beat of 800 frames, a sixteenth of 200
    mixer.setInsertType(2, 0, ps::InsertSlot::ChopperFx);
    const int n = 256;
    std::vector<float> zero(n, 0.0f), ones(1024, 0.5f), out(2048 * 2);
    const float* first[ps::Mixer::kChannels] = {};
    first[2] = silentStrip ? nullptr : zero.data();
    mixer.sidechainEvent(100, false, true);
    mixer.process(first, nullptr, out.data(), n, 2);
    const float* second[ps::Mixer::kChannels] = {};
    second[2] = ones.data();
    mixer.process(second, nullptr, out.data(), 1024, 2);
    return std::vector<float>(out.begin(), out.begin() + 2048);
}

void testBeatNotLeftWaiting() {
    const auto heard = chopperAfter(false), silent = chopperAfter(true);
    float worst = 0.0f;
    for (size_t i = 2 * 400; i < heard.size(); ++i) worst = std::max(worst, std::fabs(heard[i] - silent[i]));
    std::printf("  chopper after a beat on a silent strip: worst gap %.4f\n", double(worst));
    CHECK(worst < 0.02f);
}

// REV-101: a unit never used since prepare() is already silent: borrowing it in the audio callback
// clears nothing (only a unit given back and borrowed again is cleared).
void testPoolTakesCleanUnitsFirst() {
    auto pool = std::make_unique<ps::LongFxPool>();
    pool->prepare(kRate);
    std::array<ps::InsertReverb*, ps::LongFxPool::kReverbs> taken{};
    for (auto& t : taken) t = pool->reverbs.take();
    std::printf("  clears on first borrow: %d\n", pool->reverbs.clears());
    CHECK(pool->reverbs.clears() == 0);
    pool->reverbs.give(taken[3]);
    CHECK(pool->reverbs.take() == taken[3]);
    CHECK(pool->reverbs.clears() == 1);  // a used unit still comes back silent
    // A stream restart prepares the pool again while a slot still holds a unit: given back later, it
    // is cleared before the next borrow (its tail must not play on another track).
    pool->prepare(kRate);
    pool->reverbs.give(taken[5]);
    CHECK(pool->reverbs.take() == taken[5]);
    CHECK(pool->reverbs.clears() == 2);
}
}  // namespace l12

#define PS_L12_TESTS \
    {"l12_held_note_crosses_the_bar", l12::testHeldNoteCrossesTheBar}, \
    {"l12_tempo_and_refit_in_one_block", l12::testTempoAndRefitInOneBlock}, \
    {"l12_refused_commands_counted", l12::testRefusedCommandsCounted}, \
    {"l12_kit_version_keeps_kick_settings", l12::testKitVersionKeepsKickSettings}, \
    {"l12_beat_not_left_waiting", l12::testBeatNotLeftWaiting}, \
    {"l12_pool_takes_clean_units_first", l12::testPoolTakesCleanUnitsFirst},
