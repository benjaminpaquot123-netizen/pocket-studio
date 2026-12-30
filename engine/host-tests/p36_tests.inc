// Lot P-36: throws, brakes, swing, tempo changes and effect knobs of the engine. One test per defect of the card.

namespace p36 {

constexpr int kRate = 48000;
using C = ps::CommandType;

/** Renders [frames] and returns the output, stereo interleaved. */
std::vector<float> renderOut(ps::Engine& engine, int frames, int block = 256) {
    std::vector<float> out(static_cast<size_t>(frames) * 2, 0.0f);
    for (int done = 0; done < frames; done += block) {
        engine.process(nullptr, 0, 0, out.data() + done * 2, std::min(block, frames - done), 2);
    }
    return out;
}

/** The loudest sample of [v] between two samples. */
float peakOf(const std::vector<float>& v, size_t from = 0, size_t to = SIZE_MAX) {
    float p = 0.0f;
    for (size_t i = from; i < std::min(to, v.size()); ++i) p = std::max(p, std::fabs(v[i]));
    return p;
}

/** The biggest difference between two neighbours of a mono sound, between two frames. */
float jumpIn(const std::vector<float>& l, int from, int to) {
    float p = 0.0f;
    for (int i = std::max(1, from); i < std::min(to, static_cast<int>(l.size())); ++i) {
        p = std::max(p, std::fabs(l[static_cast<size_t>(i)] - l[static_cast<size_t>(i) - 1]));
    }
    return p;
}

/** The left channel of [v]. */
std::vector<float> leftOf(const std::vector<float>& v) {
    std::vector<float> l(v.size() / 2);
    for (size_t i = 0; i < l.size(); ++i) l[i] = v[i * 2];
    return l;
}

void softTone(ps::Engine& engine) {
    using P = ps::Synth;
    const std::pair<int, float> set[] = {{P::Osc1Wave, 0.0f}, {P::Osc2Wave, 0.0f}, {P::OscMix, 0.0f}, {P::SubLevel, 0.0f}, {P::NoiseLevel, 0.0f},
        {P::Cutoff, 1.0f}, {P::Resonance, 0.0f}, {P::FilterEnvAmount, 0.0f}, {P::AmpAttack, 0.0f}, {P::AmpSustain, 1.0f}, {P::AmpRelease, 0.0f},
        {P::Lfo1ToPitch, 0.0f}, {P::Lfo2ToCutoff, 0.0f}};
    for (const auto& [param, value] : set) engine.post({C::SynthParam, value, param});
}

/** S-82-2. A held note keeps its pitch while the sample's root note is changed; the next note takes it. */
void testHeldNoteKeepsItsPitchWhenTheRootMoves() {
    std::vector<float> d(static_cast<size_t>(kRate) * 4);
    for (size_t i = 0; i < d.size(); ++i) d[i] = 0.5f * std::sin(6.2831853f * 220.0f * static_cast<float>(i) / kRate);
    ps::SampleInstrument s;
    s.prepare(kRate);
    s.install(ps::Sample::create(d.data(), static_cast<int>(d.size()), 1, kRate, kRate));
    const auto hertz = [&] {
        std::vector<float> out(9600);
        for (int i = 0; i < 9600; i += 64) s.render(out.data() + i, 64);
        int up = 0;
        for (size_t i = 1; i < out.size(); ++i) up += out[i - 1] <= 0.0f && out[i] > 0.0f;
        return up * 5;
    };
    s.setParam(ps::SampleInstrument::Root, 60.0f);
    s.noteOn(60, 1.0f, 0);
    const int before = hertz();
    s.setParam(ps::SampleInstrument::Root, 48.0f);
    const int held = hertz();
    s.noteOff(60, 0);
    hertz();
    s.noteOn(60, 1.0f, 0);
    const int next = hertz();
    std::printf("  root 60: %d Hz; root moved to 48: held note %d Hz, next note %d Hz\n", before, held, next);
    // Glide: the note held, the root moved, then another key slides to its own pitch with the new root.
    s.noteOff(60, 0);
    hertz();
    s.setParam(ps::SampleInstrument::Root, 60.0f);
    s.setParam(ps::SampleInstrument::Glide, 0.02f);
    s.noteOn(60, 1.0f, 0);
    hertz();
    s.setParam(ps::SampleInstrument::Root, 48.0f);
    const int slid = hertz();
    s.noteOn(48, 1.0f, 0);
    hertz();
    const int down = hertz();
    std::printf("  glide: held note %d Hz, the next key slides to %d Hz\n", slid, down);
    CHECK(std::abs(slid - 220) <= 5);
    CHECK(std::abs(down - 220) <= 5);
    CHECK(std::abs(before - 220) <= 5);
    CHECK(std::abs(held - before) <= 5);
    CHECK(std::abs(next - 440) <= 5);
}

/**
 * How long a « throw » lasts, in frames. The grid off: it starts [press] frames after the first step, and play is
 * given again [wait] frames later, at a new tempo when [bpm] > 0.
 */
int throwFrames(float swing, int press, int wait, float bpm = 0.0f, int countIn = 0, int stopFor = -1) {
    ps::Engine engine(kRate);
    engine.post({C::SetSwing, swing});
    engine.post({C::SetPerformance, 0.0f, ps::PerformanceFx::Grid});
    engine.post({C::SetTransport, 1.0f});
    renderOut(engine, press, 32);
    engine.post({C::SetMacro, 1.0f, 2, ps::Mixer::kThrowMacro});
    int on = 0;
    const auto run = [&](int until) {
        while (on < until) {
            renderOut(engine, 32, 32);
            if (!engine.mixer().throwing(2, 0)) return;
            on += 32;
        }
    };
    renderOut(engine, 32, 32);
    CHECK(engine.mixer().throwing(2, 0));
    on = 32;
    if (wait > 0) {
        run(wait);
        if (countIn > 0 || stopFor >= 0) engine.post({C::SetTransport, 0.0f});
        if (stopFor > 0) {
            renderOut(engine, stopFor, 32);
            on += stopFor;
        }
        engine.post({C::SetTransport, 1.0f, countIn});
        if (bpm > 0.0f) engine.post({C::SetTempo, bpm});
        renderOut(engine, 64, 32);
        on += 64;
    }
    run(kRate * 4);
    return on;
}

/** S-n1-4. A throw restarted with swing lasts as long as the one left alone, whatever the step it was pressed on. */
void testThrowGivenPlayAgainWithSwingLastsItsBeat() {
    for (const int press : {1600, 6400, 9728, 13600, 22400}) {
        const int alone = throwFrames(0.6f, press, 0);
        for (const int wait : {1600, 4800, 8000, 12800}) {
            const int again = throwFrames(0.6f, press, wait);
            std::printf("  pressed at %d, play again after %d: %.3f beat, alone %.3f\n", press, wait, again / 24000.0, alone / 24000.0);
            CHECK(std::abs(again - alone) <= 64);
        }
    }
}

/** S-n1-4. The tempo changed at the restart itself: what was played counts at the old tempo, the rest at the new one. */
void testThrowRestartedAtANewTempoLastsItsBeat() {
    const int alone = throwFrames(0.0f, 1600, 0);
    for (const float bpm : {60.0f, 240.0f}) {
        for (const int wait : {1600, 8000, 12800}) {
            const int again = throwFrames(0.0f, 1600, wait, bpm);
            // Its beat is counted from the step it was pressed on, as without a restart.
            const double due = wait + (alone - wait) * 120.0 / bpm;
            std::printf("  %.0f BPM after %d frames: %d frames, due %.0f\n", bpm, wait, again, due);
            CHECK(std::fabs(again - due) <= 96.0);
        }
    }
}

/** S-n1-3. Stop then play with a count-in: the throw going on ends on time, not at the stop. Stopped for good, it ends. */
void testThrowGoesOnOverStopAndACountIn() {
    const int alone = throwFrames(0.0f, 1600, 0);
    for (const int stopFor : {0, 320, 4800}) {
        for (const int countIn : {0, 1, 2}) {
            const int again = throwFrames(0.0f, 1600, 4800, 0.0f, countIn, stopFor);
            std::printf("  stopped %d frames, %d bar(s) counted in: %d frames, alone %d\n", stopFor, countIn, again, alone);
            CHECK(std::abs(again - alone) <= 96);
        }
    }
}

/** S-12-3. The tape stop let go with the shortest return: the sound never comes back louder than it was. */
void testTapeStopLetGoIsNeverLouder() {
    float worst = 0.0f;
    for (const float back : {0.0f, 0.02f, 0.1f, 0.5f}) {
        float here = 0.0f;
        for (const int wait : {1, 240, 2400, 9600, 24000}) {
            for (int k = 0; k < 24; ++k) {
                ps::TapeStop fx;
                fx.prepare(kRate);
                fx.setParam(1, 1.0f);
                fx.setParam(2, back);
                const int at = 24000 + wait + k * 14;
                std::vector<float> l(72000), r;
                for (size_t i = 0; i < l.size(); ++i) l[i] = 0.5f * std::sin(6.2831853f * 220.0f * static_cast<float>(i) / kRate);
                r = l;
                const int cuts[] = {0, 24000, at, 72000};
                for (int c = 0; c < 3; ++c) {
                    if (c > 0) fx.setParam(0, c == 1 ? 1.0f : 0.0f);
                    for (int pos = cuts[c]; pos < cuts[c + 1];) {
                        const int n = std::min(64, cuts[c + 1] - pos);
                        fx.process(l.data() + pos, r.data() + pos, n);
                        pos += n;
                    }
                }
                here = std::max(here, peakOf(l, static_cast<size_t>(at)) / 0.5f);
            }
        }
        std::printf("  return %.2f: peak x%.3f\n", back, here);
        worst = std::max(worst, here);
    }
    CHECK(worst < 1.02f);
}

/**
 * Two notes that touch on step [meets], swung, and the tempo moving at frame [at]: how far the first one's end is
 * from the second one's start, in frames (> 0: they overlap, < 0: a hole).
 */
int64_t touchGap(int meets, int at, double from, double to, double swing) {
    constexpr int kBlock = 32, kStep = ps::NoteTrack::kTicksPerStep;
    ps::Sequencer sequencer;
    sequencer.prepare(kRate);
    sequencer.setTempo(from);
    sequencer.setSwing(swing);
    auto notes = std::make_unique<ps::NoteTrack>();
    notes->setSteps(64);
    notes->setNote(0, ps::NoteTrack::pack(0, meets * kStep, 57), 0.9f);
    notes->setNote(1, ps::NoteTrack::pack(meets * kStep, 4 * kStep, 64), 0.9f);
    notes->setCount(2);
    struct Sink {
        int64_t off = -1, on = -1;
        int frame = 0;
        void noteOn(int pitch, float, int offset) { if (pitch == 64) on = frame + offset; }
        void noteOff(int pitch, int offset) { if (pitch == 57) off = frame + offset; }
    } heard;
    sequencer.start(0);
    for (int frame = 0; frame < 6 * kRate && (heard.off < 0 || heard.on < 0); frame += kBlock) {
        if (frame == at) sequencer.setTempo(to);
        sequencer.advance(kBlock, [&](int offset, int step) { notes->onStep(offset, step, sequencer.samplesPerStep(), sequencer.swing()); });
        heard.frame = frame;
        notes->advance(kBlock, heard);
    }
    CHECK(heard.off >= 0 && heard.on >= 0);
    return heard.off - heard.on;
}

/** S-19-3. The tempo moves while playing, with swing: two notes that touch neither overlap nor leave a hole. */
void testTouchingNotesStayTogetherWhenASwungTempoMoves() {
    for (const auto& [from, to] : {std::pair{120.0, 140.0}, {120.0, 240.0}, {140.0, 120.0}, {120.0, 60.0}, {60.0, 240.0}}) {
        for (const double swing : {0.3, 0.6, 0.75}) {
            int64_t over = 0, hole = 0;
            int bad = 0, all = 0;
            for (const int meets : {3, 4, 5}) {
                for (int at = 0; at < 6 * 12000; at += 160) {
                    const int64_t gap = touchGap(meets, at, from, to, swing);
                    over = std::max(over, gap);
                    hole = std::min(hole, gap);
                    bad += std::abs(gap) > 2;
                    ++all;
                }
            }
            std::printf("  %.0f to %.0f BPM, swing %.2f: overlap %.1f ms, hole %.1f ms, %d places of %d\n", from, to, swing, static_cast<double>(over) / 48.0,
                static_cast<double>(-hole) / 48.0, bad, all);
            CHECK(bad == 0);
        }
    }
}

}  // namespace p36

#define PS_P36_TESTS \
    {"p36_held_note_keeps_its_pitch_when_the_root_moves", p36::testHeldNoteKeepsItsPitchWhenTheRootMoves}, \
    {"p36_throw_given_play_again_with_swing_lasts_its_beat", p36::testThrowGivenPlayAgainWithSwingLastsItsBeat}, \
    {"p36_throw_restarted_at_a_new_tempo_lasts_its_beat", p36::testThrowRestartedAtANewTempoLastsItsBeat}, \
    {"p36_throw_goes_on_over_stop_and_a_count_in", p36::testThrowGoesOnOverStopAndACountIn}, \
    {"p36_tape_stop_let_go_is_never_louder", p36::testTapeStopLetGoIsNeverLouder}, \
    {"p36_touching_notes_stay_together_when_a_swung_tempo_moves", p36::testTouchingNotesStayTogetherWhenASwungTempoMoves}, \

