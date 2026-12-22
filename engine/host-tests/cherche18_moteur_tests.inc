// CHERCHE-18, zone « moteur »: one red test per defect (docs/audits/ultra/cherche-18/moteur.md).
// Included by cherche18_moteur_main.cpp only: engine_tests.cpp is not touched.

namespace cherche18 {

constexpr int kRate = 48000;

/** Renders [frames] and returns the output, stereo interleaved. */
std::vector<float> renderOut(ps::Engine& engine, int frames, int block = 256) {
    std::vector<float> out(static_cast<size_t>(frames) * 2, 0.0f);
    for (int done = 0; done < frames; done += block) {
        engine.process(nullptr, 0, 0, out.data() + done * 2, std::min(block, frames - done), 2);
    }
    return out;
}

float peakOf(const std::vector<float>& v, size_t from = 0, size_t to = SIZE_MAX) {
    float p = 0.0f;
    for (size_t i = from; i < std::min(to, v.size()); ++i) p = std::max(p, std::fabs(v[i]));
    return p;
}

/** Biggest jump between two neighbouring samples of the left channel. */
float biggestStep(const std::vector<float>& v, size_t fromFrame, size_t toFrame) {
    float p = 0.0f;
    for (size_t i = std::max<size_t>(1, fromFrame); i < std::min(toFrame, v.size() / 2); ++i) {
        p = std::max(p, std::fabs(v[i * 2] - v[(i - 1) * 2]));
    }
    return p;
}

/** A track removed then given back (undo, another project) must not play the end of its old note. */
void testTrackGivenBackIsSilent() {
    ps::Engine engine;
    engine.prepare(kRate);
    engine.post({ps::CommandType::SetTrackOn, 1.0f, 1});
    engine.post({ps::CommandType::SynthNoteOn, 0.9f, 60 | (1 << 16)});
    const float playing = peakOf(renderOut(engine, kRate / 2));
    engine.post({ps::CommandType::SetTrackOn, 0.0f, 1});
    const auto cut = renderOut(engine, 5 * kRate);
    const float gone = peakOf(cut, static_cast<size_t>(4 * kRate * 2));
    engine.post({ps::CommandType::SetTrackOn, 1.0f, 1});
    const float ghost = peakOf(renderOut(engine, kRate));
    std::printf("  playing %.4f, removed %.5f, given back %.4f\n", playing, gone, ghost);
    CHECK(playing > 0.02f);
    CHECK(gone < 1e-4f);
    CHECK(ghost < 1e-3f);
}

/** A pump that « reacts to the grid's hits » starts with the kick heard, also when that kick is shifted by hand. */
void testPumpStartsWithTheShiftedKick() {
    // 120 BPM: step 8 is at 48000 frames. The level just before and just after the kick HEARD.
    auto duckingAround = [](float shiftMs, float& before, float& after) {
        ps::Engine engine(kRate);
        const int slot = 2 * ps::Mixer::kInserts;
        engine.post({ps::CommandType::SetDrumHit, 1.0f, 0, 8});
        engine.post({ps::CommandType::SetDrumStepOffset, shiftMs, 0, 8});
        engine.post({ps::CommandType::SetChannelMute, 1.0f, 0});
        engine.post({ps::CommandType::SetInsertType, 0.0f, slot, ps::InsertSlot::Pump});
        engine.post({ps::CommandType::SetInsertParam, 1.0f, slot, 0});
        engine.post({ps::CommandType::SynthNoteOn, 0.8f, 57});
        renderOut(engine, kRate / 2);
        engine.post({ps::CommandType::SetTransport, 1.0f, 0});
        const auto out = renderOut(engine, kRate * 2);
        const int kick = kRate + static_cast<int>(shiftMs * 48.0f);
        auto rms = [&](int from, int len) {
            double sum = 0.0;
            for (int i = from; i < from + len; ++i) sum += double(out[static_cast<size_t>(i) * 2]) * out[static_cast<size_t>(i) * 2];
            return static_cast<float>(std::sqrt(sum / len));
        };
        before = rms(kick - 1200, 960);  // 25..5 ms before the kick
        after = rms(kick + 240, 960);    // 5..25 ms after it
    };
    for (const float shift : {0.0f, 40.0f, -40.0f}) {
        float before = 0.0f, after = 0.0f;
        duckingAround(shift, before, after);
        std::printf("  kick shifted %+.0f ms: before it %.4f, on it %.4f\n", shift, before, after);
        CHECK(after < before * 0.4f);
    }
}

/** Loudest value of the left channel over [ms] from [at] seconds. */
float levelAt(const std::vector<float>& v, double at, double ms = 20.0) {
    const auto from = static_cast<size_t>(at * kRate);
    return peakOf(v, from * 2, (from + static_cast<size_t>(ms * 0.001 * kRate)) * 2);
}

/** Frequency over [seconds] from [at], by the upward zero crossings of the left channel. */
float hertzAt(const std::vector<float>& v, double at, double seconds) {
    double first = -1.0, last = -1.0;
    int count = 0;
    const auto from = static_cast<size_t>(at * kRate), to = static_cast<size_t>((at + seconds) * kRate);
    for (size_t i = from + 1; i < std::min(to, v.size() / 2); ++i) {
        const float a = v[(i - 1) * 2], b = v[i * 2];
        if (a < 0.0f && b >= 0.0f) {
            last = static_cast<double>(i - 1) + a / (a - b);
            if (first < 0.0) first = last;
            else ++count;
        }
    }
    return count > 0 ? static_cast<float>(count * kRate / (last - first)) : 0.0f;
}

/** A plain held sine on the first synth: no filter move, no noise, full sustain, quick release. */
void plainSine(ps::Engine& engine) {
    using S = ps::Synth;
    const std::pair<int, float> set[] = {{S::Osc1Wave, 0.0f}, {S::Osc2Wave, 0.0f}, {S::OscMix, 0.0f}, {S::SubLevel, 0.0f}, {S::NoiseLevel, 0.0f},
        {S::Cutoff, 1.0f}, {S::Resonance, 0.0f}, {S::FilterEnvAmount, 0.0f}, {S::AmpAttack, 0.0f}, {S::AmpSustain, 1.0f}, {S::AmpRelease, 0.0f},
        {S::Lfo1ToPitch, 0.0f}, {S::Lfo2ToCutoff, 0.0f}};
    for (const auto& [param, value] : set) engine.post({ps::CommandType::SynthParam, value, param});
}

/** A long piano-roll note ends on its written step when the tempo changes while it sounds. */
void testLongNoteFollowsTheNewTempo() {
    ps::Engine engine(kRate);
    plainSine(engine);
    engine.post({ps::CommandType::SetTempo, 120.0f});
    engine.post({ps::CommandType::SetSynthSteps, 0.0f, 64});
    engine.post({ps::CommandType::SetSynthNote, 0.9f, 0, ps::NoteTrack::pack(0, 16 * ps::NoteTrack::kTicksPerStep, 57)});
    engine.post({ps::CommandType::SetSynthNoteCount, 0.0f, 1});
    engine.post({ps::CommandType::SetTransport, 1.0f});
    const float before = levelAt(renderOut(engine, kRate / 4), 0.2);  // two steps at 120
    engine.post({ps::CommandType::SetTempo, 240.0f});
    const auto out = renderOut(engine, 2 * kRate);  // the 14 steps left last 0.875 s at 240
    const float held = levelAt(out, 0.7), late = levelAt(out, 1.2);
    std::printf("  sounding %.4f, before its end %.4f, 0.3 s after its written end %.4f\n", before, held, late);
    CHECK(before > 0.02f);
    CHECK(held > 0.02f);
    CHECK(late < 1e-3f);
}

/** The arpeggio keeps falling on the beats when the song swings (no extra note, no lasting delay). */
void testArpeggioStaysOnTheBeatWithSwing() {
    for (const float swing : {0.0f, 0.6f}) {
        ps::Engine engine(kRate);
        plainSine(engine);
        engine.post({ps::CommandType::SetSwing, swing});
        engine.post({ps::CommandType::SetExpression, 1.0f, ps::InstrumentTrack::ArpRate});
        engine.post({ps::CommandType::SetExpression, 0.25f, ps::InstrumentTrack::ArpGate});
        engine.post({ps::CommandType::SetExpression, 1.0f, ps::InstrumentTrack::ArpOn});
        engine.post({ps::CommandType::SynthNoteOn, 0.9f, 69});
        engine.post({ps::CommandType::SetTransport, 1.0f});
        const auto out = renderOut(engine, 2 * kRate, 64);
        std::vector<double> hits;  // in steps (6000 frames)
        int quiet = 1 << 20;
        for (size_t i = 0; i < out.size() / 2; ++i) {
            if (std::fabs(out[i * 2]) < 0.01f) { ++quiet; continue; }
            if (quiet > 480) hits.push_back(static_cast<double>(i) / 6000.0);
            quiet = 0;
        }
        std::printf("  swing %.1f:", swing);
        for (size_t i = 0; i < std::min<size_t>(9, hits.size()); ++i) std::printf(" %.2f", hits[i]);
        std::printf("\n");
        for (const int beat : {4, 8, 12}) {
            const bool on = std::any_of(hits.begin(), hits.end(), [&](double h) { return std::fabs(h - beat) < 0.08; });
            CHECK(on);
        }
    }
}

void use808(ps::Engine& engine) {
    using T = ps::Track808;
    engine.post({ps::CommandType::SetSynthEngine, 0.0f, 4});
    for (const auto& [param, value] : {std::pair<int, float>{T::Decay, 2.5f}, {T::Drive, 0.0f}, {T::Click, 0.0f}, {T::Glide, 0.0f}, {T::Sub, 0.0f}, {T::DropTime, 0.005f}}) {
        engine.post({ps::CommandType::SetTrack808Param, value, param});
    }
}

/** The pitch wheel bends an 808 note while it is held, as it does on every other sound. */
void testPitchWheelBendsAHeld808() {
    ps::Engine engine(kRate);
    use808(engine);
    engine.post({ps::CommandType::SynthNoteOn, 0.9f, 45});
    const float straight = hertzAt(renderOut(engine, kRate / 2), 0.2, 0.3);
    engine.post({ps::CommandType::SetExpression, 2.0f, ps::InstrumentTrack::Bend});
    const float bent = hertzAt(renderOut(engine, kRate / 2), 0.1, 0.4);
    std::printf("  A2 held %.1f Hz, wheel at +2 semitones %.1f Hz\n", straight, bent);
    CHECK(std::fabs(straight - 110.0f) < 2.0f);
    CHECK(std::fabs(bent - 123.5f) < 2.0f);
}

/** A high melody on the 808 plays its notes, not the same one again and again. */
void testHigh808NotesAreInTune() {
    for (const int note : {64, 67, 69, 72, 76}) {
        ps::Engine engine(kRate);
        use808(engine);
        engine.post({ps::CommandType::SynthNoteOn, 0.9f, note});
        const float hz = hertzAt(renderOut(engine, kRate / 2), 0.2, 0.3);
        const float want = 440.0f * std::exp2(static_cast<float>(note - 69) / 12.0f);
        std::printf("  note %d: %.1f Hz, written %.1f Hz\n", note, hz, want);
        CHECK(std::fabs(hz - want) < want * 0.01f);
    }
}

/** An 808 struck again while it sounds does not click (same length of block, any point of the wave). */
void testRestruck808DoesNotClick() {
    float worst = 0.0f, usual = 0.0f;
    for (int k = 0; k < 8; ++k) {
        ps::Engine engine(kRate);
        use808(engine);
        engine.post({ps::CommandType::SynthNoteOn, 0.9f, 33});
        const auto first = renderOut(engine, 14400 + k * 109, 109);  // 55 Hz: 873 frames a turn, eight places in it
        engine.post({ps::CommandType::SynthNoteOn, 0.9f, 33});
        const auto again = renderOut(engine, 4800);
        usual = std::max(usual, biggestStep(first, 0, first.size() / 2));
        usual = std::max(usual, biggestStep(again, 64, 4800));
        worst = std::max(worst, std::fabs(again[0] - first[first.size() - 2]));
        worst = std::max(worst, biggestStep(again, 1, 64));
    }
    std::printf("  biggest step of the wave %.4f, at the second strike %.4f\n", usual, worst);
    CHECK(worst < usual * 2.0f);
}

/** A key struck again softly while it sounds does not click (the level glides to the new force). */
void testSofterSameNoteDoesNotClick() {
    float worst = 0.0f, usual = 0.0f;
    for (int k = 0; k < 8; ++k) {
        ps::Engine engine(kRate);
        plainSine(engine);
        engine.post({ps::CommandType::SynthParam, 0.6f, ps::Synth::AmpRelease});
        engine.post({ps::CommandType::SynthNoteOn, 1.0f, 45});
        renderOut(engine, 24000 + k * 55, 55);
        engine.post({ps::CommandType::SynthNoteOff, 0.0f, 45});
        const auto first = renderOut(engine, 1024);
        engine.post({ps::CommandType::SynthNoteOn, 0.1f, 45});
        const auto again = renderOut(engine, 9600);
        usual = std::max(usual, biggestStep(first, 0, 1024));
        worst = std::max(worst, std::fabs(again[0] - first[first.size() - 2]));
        worst = std::max(worst, biggestStep(again, 1, 256));
    }
    std::printf("  biggest step of the wave %.4f, at the second strike %.4f\n", usual, worst);
    CHECK(worst < usual * 2.0f);
}

/** With Glide, letting go of the second key goes back to the first one, still held (as the 808 does). */
void testGlideGoesBackToTheKeyStillHeld() {
    ps::Engine engine(kRate);
    plainSine(engine);
    engine.post({ps::CommandType::SynthParam, 0.3f, ps::Synth::Glide});
    engine.post({ps::CommandType::SynthNoteOn, 0.9f, 45});
    renderOut(engine, kRate / 2);
    engine.post({ps::CommandType::SynthNoteOn, 0.9f, 52});
    renderOut(engine, kRate / 2);
    engine.post({ps::CommandType::SynthNoteOff, 0.0f, 52});
    const auto out = renderOut(engine, kRate);
    std::printf("  first key still held: level %.4f, %.1f Hz\n", levelAt(out, 0.6), hertzAt(out, 0.6, 0.3));
    CHECK(levelAt(out, 0.6) > 0.02f);
    CHECK(std::fabs(hertzAt(out, 0.6, 0.3) - 110.0f) < 2.0f);
}

/** A very short tap on the 303's keyboard (down and up in the same block) lets go of the note. */
void testShortTapOnThe303LetsGo() {
    float level[2];
    for (const int gap : {0, 1024}) {
        ps::Engine engine(kRate);
        engine.post({ps::CommandType::AcidLiveNote, 0.7f, 45});
        if (gap > 0) renderOut(engine, gap);
        engine.post({ps::CommandType::AcidLiveNote, 0.0f, -1});
        const auto out = renderOut(engine, 3 * kRate);
        level[gap > 0] = levelAt(out, 0.4, 100.0);
    }
    std::printf("  0.4 s after a 21 ms tap %.4f, after a tap within a block %.4f\n", level[1], level[0]);
    CHECK(level[0] < std::max(1e-3f, level[1] * 2.0f));
}

}  // namespace cherche18

#define PS_CHERCHE18_TESTS \
    {"track_given_back_is_silent", cherche18::testTrackGivenBackIsSilent}, \
    {"pump_starts_with_the_shifted_kick", cherche18::testPumpStartsWithTheShiftedKick}, \
    {"long_note_follows_the_new_tempo", cherche18::testLongNoteFollowsTheNewTempo}, \
    {"arpeggio_stays_on_the_beat_with_swing", cherche18::testArpeggioStaysOnTheBeatWithSwing}, \
    {"pitch_wheel_bends_a_held_808", cherche18::testPitchWheelBendsAHeld808}, \
    {"high_808_notes_are_in_tune", cherche18::testHigh808NotesAreInTune}, \
    {"restruck_808_does_not_click", cherche18::testRestruck808DoesNotClick}, \
    {"softer_same_note_does_not_click", cherche18::testSofterSameNoteDoesNotClick}, \
    {"glide_goes_back_to_the_key_still_held", cherche18::testGlideGoesBackToTheKeyStillHeld}, \
    {"short_tap_on_the_303_lets_go", cherche18::testShortTapOnThe303LetsGo},
