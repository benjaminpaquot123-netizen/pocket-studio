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

/** The loudest sample of [v]. */
float peakOf(const std::vector<float>& v) {
    float p = 0.0f;
    for (const float x : v) p = std::max(p, std::fabs(x));
    return p;
}

/** The loudest sample of [v] between two samples. */
float peakOf(const std::vector<float>& v, size_t from, size_t to) {
    float p = 0.0f;
    const auto size = static_cast<int>(std::min(to, v.size()));
    for (int i = static_cast<int>(from); i < size; ++i) p = std::max(p, std::fabs(v[static_cast<size_t>(i)]));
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
                here = std::max(here, peakOf(l, static_cast<size_t>(at), l.size()) / 0.5f);
            }
        }
        std::printf("  return %.2f: peak x%.3f\n", back, here);
        worst = std::max(worst, here);
    }
    CHECK(worst < 1.02f);
}

/** What the engine does in every block before its steps (an engine from before has nothing to do there). */
template <typename Notes, typename Clock>
void beforeSteps(Notes& notes, Clock& clock) {
    if constexpr (requires { notes.onOddStepWaiting(clock.toGrid(), clock.samplesPerStep()); }) {
        if (clock.oddStepWaits()) notes.onOddStepWaiting(clock.toGrid(), clock.samplesPerStep());
    }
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
        beforeSteps(*notes, sequencer);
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

/**
 * S-19-3, in the whole engine: the tempo moves while a swung step waits. Its note starts late by the swing of the
 * tempo of the moment, and the note that ends there ends with it.
 */
void testSwungStepThatWaitsMovesWithTheTempoAndTheNoteEndingOnIt() {
    constexpr int kStep = ps::NoteTrack::kTicksPerStep, kBlock = 64;
    // The first (or, for the end of a sound, the last) frame heard of one note, the tempo moving on the way.
    const auto edge = [](int32_t note, bool end, const std::vector<std::pair<int, float>>& moves) {
        ps::Engine engine(kRate);
        softTone(engine);
        engine.post({C::SetTempo, 120.0f});
        engine.post({C::SetSwing, 0.3f});
        engine.post({C::SetSynthSteps, 0.0f, 16});
        engine.post({C::SetSynthNote, 0.9f, 0, note});
        engine.post({C::SetSynthNoteCount, 0.0f, 1});
        engine.post({C::SetTransport, 1.0f, 0});
        int found = -1;
        for (int frame = 0; frame < 32000; frame += kBlock) {
            for (const auto& [at, bpm] : moves) if (at == frame) engine.post({C::SetTempo, bpm});
            const auto out = renderOut(engine, kBlock, kBlock);
            for (int i = 0; i < kBlock; ++i) {
                if (std::fabs(out[static_cast<size_t>(i) * 2]) > 1e-3f && (end || found < 0)) found = frame + i;
            }
        }
        return found;
    };
    // Step 3 is due at 18000 + 0.3 of a step: 6000 frames at 120 BPM, 12000 at 60, 3000 at 240.
    const std::tuple<const char*, std::vector<std::pair<int, float>>, int> all[] = {
        {"120", {}, 19800}, {"120 to 60", {{14400, 60.0f}}, 21600}, {"120 to 240", {{14400, 240.0f}}, 18900},
        {"120 to 60 and back", {{14400, 60.0f}, {17024, 120.0f}}, 19800}};
    const int32_t first = ps::NoteTrack::pack(0, 3 * kStep, 57), second = ps::NoteTrack::pack(3 * kStep, 2 * kStep, 57);
    int startLate = 0, endLate = 0;  // what the output and the sound's own ramps add, the tempo still
    for (const auto& [name, moves, due] : all) {
        const int start = edge(second, false, moves), end = edge(first, true, moves);
        if (moves.empty()) {
            startLate = start - due;
            endLate = end - due;
        }
        std::printf("  %s BPM: the second note starts %.1f ms off, the first one ends %.1f ms off\n", name, (start - due - startLate) / 48.0,
            (end - due - endLate) / 48.0);
        CHECK(std::abs(start - due - startLate) < 48);
        CHECK(std::abs(end - due - endLate) < 120);  // a sound dies out over a period of its wave
    }
}

ps::StemBundle* toneSong(double seconds, const ps::StemBundle* song = nullptr) {
    std::vector<float> s(static_cast<size_t>(seconds * kRate) * 2);
    for (size_t i = 0; i < s.size() / 2; ++i) s[i * 2] = s[i * 2 + 1] = 0.05f * std::cos(6.2831853f * 220.0f * static_cast<float>(i) / kRate);
    return ps::StemBundle::fromFloat(std::vector<std::vector<float>>(4, s), song);
}

void installSong(ps::Engine& engine, ps::StemBundle* b) {
    ps::Command c{C::InstallStems};
    c.stems = b;
    engine.post(c);
}

/** What happens to a song, or to a clip, laid on [step]: the frame each is first heard at, after play. */
struct Entry {
    float swing = 0.0f;
    int step = 33, countIn = 0;
    int tempoAt = -1;  // the frame where the tempo becomes [bpm]
    float bpm = 120.0f;
    int copyAt = -1;   // the frame where the copy for the new tempo comes (or the song itself, when [late])
    bool late = false;
    int swingAt = -1;  // the frame where the swing becomes 0.6
};

int heardAt(const Entry& e, bool clip) {
    constexpr int kBlock = 32;
    ps::Engine engine(kRate);
    ps::StemBundle* song = nullptr;
    if (clip) {
        std::vector<float> d(static_cast<size_t>(kRate), 0.4f);
        ps::Command c{C::InstallAudioClip, 0.0f, 0};
        c.sample = ps::Sample::create(d.data(), kRate, 1, kRate, kRate);
        engine.post(c);
        engine.post({C::SetAudioClipParam, static_cast<float>(e.step), 0, ps::AudioTracks::Start});
    } else {
        song = toneSong(12.0);
        if (!e.late) installSong(engine, song);
        engine.post({C::SetStemStart, 0.0f, -6000 * e.step});
    }
    engine.post({C::SetSwing, e.swing});
    engine.post({C::SetTempo, 120.0f});
    engine.post({C::SetTransport, 1.0f, e.countIn});
    int heard = -1;
    for (int at = 0; at < kRate * 30 && heard < 0; at += kBlock) {
        if (at == e.tempoAt) engine.post({C::SetTempo, e.bpm});
        if (at == e.swingAt) engine.post({C::SetSwing, 0.6f});
        if (at == e.copyAt && !clip) installSong(engine, e.late ? song : toneSong(12.0 * 120.0 / e.bpm, song));
        const auto out = renderOut(engine, kBlock, kBlock);
        // The count-in's clicks are over a step before the song at the latest.
        const int first = e.countIn * 96000 * (e.tempoAt >= 0 && e.tempoAt < e.countIn * 96000 ? 0 : 1);
        for (size_t i = 0; i < out.size() && heard < 0; i += 2) {
            if (at >= first + 4096 && std::fabs(out[i]) > 0.01f) heard = at + static_cast<int>(i / 2);
        }
    }
    engine.post({C::SetTransport, 0.0f});
    renderOut(engine, kRate / 5, 96);
    engine.collectGarbage();
    return heard;
}

float entryGap(const char* name, const Entry& e) {
    const int song = heardAt(e, false), clip = heardAt(e, true);
    std::printf("  %-44s song %d, beat %d: %.1f ms\n", name, song, clip, (song - clip) / 48.0);
    CHECK(song > 0 && clip > 0);
    return std::fabs(static_cast<float>(song - clip)) / 48.0f;
}

/** S-28a-1. With swing, a song laid on an odd step comes in with the beat's hits of that step. */
void testSongOnAnOddStepSwingsWithTheBeat() {
    CHECK(entryGap("swing 0.6, step 33", {.swing = 0.6f}) < 4.0f);
    CHECK(entryGap("swing 0.6, step 32", {.swing = 0.6f, .step = 32}) < 4.0f);
    CHECK(entryGap("swing 0.6, step 1", {.swing = 0.6f, .step = 1}) < 4.0f);
    CHECK(entryGap("swing 0.6, 60 BPM on the way", {.swing = 0.6f, .tempoAt = 51200, .bpm = 60.0f}) < 4.0f);
    CHECK(entryGap("swing 0.6 set on the way", {.swingAt = 51200}) < 4.0f);
    CHECK(entryGap("swing 0.6, the song late", {.swing = 0.6f, .copyAt = 51200, .late = true}) < 4.0f);
}

/** S-28a-2. The copy for a new tempo, or the song itself, arrives in the step where the tempo moved. */
void testSongComesInOnTimeWithItsCopyJustBefore() {
    // The step before the song's (31) starts at 186000: the tempo moves there, the copy comes at once.
    CHECK(entryGap("60 BPM and its copy just before", {.step = 32, .tempoAt = 187200, .bpm = 60.0f, .copyAt = 187232}) < 4.0f);
    CHECK(entryGap("240 BPM and its copy just before", {.step = 32, .tempoAt = 187200, .bpm = 240.0f, .copyAt = 187232}) < 4.0f);
    CHECK(entryGap("60 BPM, the song late", {.step = 32, .tempoAt = 187200, .bpm = 60.0f, .copyAt = 187232, .late = true}) < 4.0f);
}

/** S-28a-2. The tempo moved during the count-in: the song still comes in on its step. */
void testSongComesInOnTimeAfterATempoMovedInTheCountIn() {
    const Entry slow{.step = 16, .countIn = 1, .tempoAt = 48000, .bpm = 60.0f};
    // The count-in's clicks hide the first sounds: the song's own place, counted from the first step.
    ps::Engine engine(kRate);
    installSong(engine, toneSong(12.0));
    engine.post({C::SetStemStart, 0.0f, -6000 * slow.step});
    engine.post({C::SetTempo, 120.0f});
    engine.post({C::SetTransport, 1.0f, slow.countIn});
    renderOut(engine, slow.tempoAt, 32);
    engine.post({C::SetTempo, slow.bpm});
    int first = -1, heard = -1;
    for (int at = slow.tempoAt; at < kRate * 20 && heard < 0; at += 32) {
        const auto out = renderOut(engine, 32, 32);
        if (first < 0) {
            if (engine.transportStep() >= 0) first = at;
        } else if (at > first + 9600 && peakOf(out) > 0.01f) {
            heard = at;
        }
    }
    std::printf("  step 0 at %d, the song %d frames later, due %d\n", first, heard - first, 12000 * slow.step);
    CHECK(first > 0 && std::abs(heard - first - 12000 * slow.step) < 200);
    engine.post({C::SetTransport, 0.0f});
    renderOut(engine, kRate / 5);
    engine.collectGarbage();
}

struct Move { int at; int param; float value; };

/** A low tone through the live effects alone (steps of 6000 frames), [moves] made on their frames: the biggest jump from [from] on. */
float jumpThroughFx(const std::vector<Move>& moves, int from, int frames, float hz = 100.0f) {
    constexpr int kStep = 6000, kBlock = 50;
    ps::PerformanceFx fx;
    fx.prepare(kRate);
    fx.setStepFrames(kStep);
    fx.setClock(true);
    std::vector<float> l(static_cast<size_t>(frames));
    for (size_t i = 0; i < l.size(); ++i) l[i] = 0.5f * std::sin(6.2831853f * hz * static_cast<float>(i) / kRate);
    auto r = l;
    for (int pos = 0; pos < frames; pos += kBlock) {
        for (const auto& m : moves) {
            if (m.at == pos) fx.setParam(m.param, m.value);
        }
        if (pos % kStep == 0) fx.onStep(0, pos / kStep, 16);
        fx.process(l.data() + pos, r.data() + pos, kBlock);
    }
    return jumpIn(l, from, frames);
}

/** S-12-1. The brake let go and pressed again at once, twice: no jump, with the tape's restart or without, on the grid or not. */
void testBrakePressedAgainRightAfterLettingGoDoesNotClick() {
    using P = ps::PerformanceFx;
    for (const float restart : {0.0f, 0.3f, 0.9f}) {
        for (const float grid : {0.0f, 0.3f}) {
            float worst = 0.0f;
            int at = 0;
            for (int gap = 50; gap <= 800; gap += 50) {
                for (const int held : {300, 5950, 9050, 11900}) {
                    for (const int press : {50, 150, 400}) {
                        const int start = 24000, let = start + held, again = let + gap;
                        const float j = jumpThroughFx({{0, P::BrakeLength, 0.6f}, {0, P::BrakeRestart, restart}, {0, P::Grid, grid}, {start, P::TapeStop, 1.0f},
                            {let, P::TapeStop, 0.0f}, {again, P::TapeStop, 1.0f}, {again + press, P::TapeStop, 0.0f}, {again + 2 * press, P::TapeStop, 1.0f}}, start - 100, start + 24000);
                        if (j > worst) worst = j, at = gap;
                    }
                }
            }
            std::printf("  restart %.1f, grid %.1f: worst jump %.4f, %d frames after\n", restart, grid, worst, at);
            CHECK(worst < 0.03f);
        }
    }
}

/** S-n1-2. Two brakes that end an effect, « reset all » right after a brake, « reverse » as the tape catches up: no jump. */
void testBrakesTooCloseToEachOtherDoNotClick() {
    using P = ps::PerformanceFx;
    float ends = 0.0f, all = 0.0f, back = 0.0f;
    uint32_t seed = 12345;
    const auto draw = [&](int below) {
        seed = seed * 1664525u + 1013904223u;
        return static_cast<int>((seed >> 8) % static_cast<uint32_t>(below)) * 50;
    };
    for (int k = 0; k < 300; ++k) {
        const float hz = 80.0f + static_cast<float>(k % 40);
        // Two short holds of the chopper, each ending in a brake.
        std::vector<Move> m{{0, P::ReleaseMode, 0.6f}, {0, P::BrakeLength, 0.6f}, {0, P::BrakeRestart, k % 2 != 0 ? 0.9f : 0.0f}, {0, P::Grid, 0.0f}};
        int at = 24000 + draw(60);
        m.push_back({at, P::TapeStop, 1.0f});  // a tape well slowed down first
        at += 3000 + draw(200);
        m.push_back({at, P::TapeStop, 0.0f});
        for (const int p : {+P::Chop, +P::Reverse, +P::HalfTime}) {
            m.push_back({at, p, 1.0f});
            at += 50 + draw(8);
            m.push_back({at, p, 0.0f});
            at += 50 + draw(8);
        }
        ends = std::max(ends, jumpThroughFx(m, 23000, 60000, hz));
        // Brakes, then everything put back.
        m.resize(4);
        m[0].value = 0.0f;
        m[1].value = k % 3 != 0 ? 0.9f : 0.6f;
        at = 24000 + draw(60);
        for (int i = 0; i < 2 + k % 2; ++i) {
            m.push_back({at, P::TapeStop, 1.0f});
            at += i == 0 ? 3000 + draw(200) : 50 + draw(4);
            m.push_back({at, P::TapeStop, 0.0f});
            at += 50 + draw(4);
        }
        if (k % 4 < 2) m.push_back({at, P::TapeStop, 1.0f});
        at += 50 + draw(4);
        m.push_back({at, P::ResetAll, 1.0f});
        all = std::max(all, jumpThroughFx(m, 23000, 60000, hz));
    }
    // The tape let go, starting up again over a beat (24000 frames): « reverse » as it gets back to the music.
    for (int let = 45050; let <= 48000; let += 350) {
        for (int before = -100; before <= 1000; before += 50) {
            back = std::max(back, jumpThroughFx({{0, P::BrakeLength, 0.9f}, {0, P::BrakeRestart, 0.9f}, {0, P::Grid, 0.0f}, {24000, P::TapeStop, 1.0f},
                {let, P::TapeStop, 0.0f}, {let + 24000 - before, P::Reverse, 1.0f}}, let + 20000, let + 28000, 107.0f));
        }
    }
    std::printf("  worst jump: brakes that end an effect %.4f, reset all %.4f, reverse as the tape gets back %.4f\n", ends, all, back);
    CHECK(ends < 0.03f);
    CHECK(all < 0.03f);
    CHECK(back < 0.015f);
}

/** S-19-4. A curve on « Unison » changes the number of voices on its step, whatever the phone's audio block. */
void testUnisonCurveIsTheSameWhateverTheBlock() {
    using P = ps::Synth;
    std::vector<float> first;
    for (const int block : {64, 96, 192, 256, 480}) {
        const auto held = std::make_unique<ps::Engine>(kRate);
        ps::Engine& engine = *held;
        softTone(engine);
        engine.post({C::SynthParam, 1.0f / 3.0f, P::Osc1Wave});
        engine.post({C::SynthParam, 0.4f, P::UnisonDetune});
        engine.post({C::SetTempo, 133.0f});
        engine.post({C::SetAutomationTarget, 0.0f, 0, ps::Automation::pack(ps::Automation::Synth, 2, 0, P::Unison)});
        for (int i = 0; i < 16; ++i) engine.post({C::SetAutomationPoint, static_cast<float>(i * 5 % 7) / 6.0f, 0, i});
        engine.post({C::SynthNoteOn, 0.9f, 45});
        renderOut(engine, 960 * 10, block);
        engine.post({C::SetTransport, 1.0f});
        const auto out = renderOut(engine, 5760 * 12, block);
        if (first.empty()) {
            first = out;
            continue;
        }
        double gap = 0.0, all = 0.0;
        for (size_t i = 0; i < out.size(); ++i) gap += std::pow(out[i] - first[i], 2.0), all += std::pow(first[i], 2.0);
        const double db = 10.0 * std::log10(std::max(1e-12, gap / all));
        std::printf("  blocks of %d against 64: difference %.1f dB\n", block, db);
        CHECK(db < -50.0);
    }
}

/** A soft held note through the effect [type] of its track. */
std::unique_ptr<ps::Engine> heldThroughEffect(int type) {
    using P = ps::Synth;
    auto engine = std::make_unique<ps::Engine>(kRate);
    const std::pair<int, float> soft[] = {{P::Osc1Wave, 0.0f}, {P::OscMix, 0.0f}, {P::Cutoff, 0.35f}, {P::Resonance, 0.0f}, {P::FilterEnvAmount, 0.0f},
        {P::AmpSustain, 1.0f}, {P::NoiseLevel, 0.0f}, {P::Lfo1ToPitch, 0.0f}, {P::Lfo2ToCutoff, 0.0f}};
    for (const auto& [knob, value] : soft) engine->post({C::SynthParam, value, knob});
    engine->post({C::SetInsertType, 0.0f, 2 * ps::Mixer::kInserts, type});
    return engine;
}

/** The biggest bend of the wave (its second difference) over its peak: a click stands out there. */
float bendOf(const std::vector<float>& out) {
    float worst = 0.0f;
    for (size_t i = 4; i < out.size(); i += 2) worst = std::max(worst, std::fabs(out[i] - 2.0f * out[i - 2] + out[i - 4]));
    return worst / std::max(1e-6f, peakOf(out));
}

struct Knob { const char* name; int type, param; };
const Knob kKnobs[] = {{"equaliser, low cut", ps::InsertSlot::ParamEqFx, 3}, {"equaliser, highs", ps::InsertSlot::ParamEqFx, 2},
    {"compressor, mix", ps::InsertSlot::Comp, 8}, {"filter, cutoff", ps::InsertSlot::Filter, 0}, {"saturation, mix", ps::InsertSlot::Saturation, 1},
    {"distortion, level", ps::InsertSlot::DistortionFx, 3}, {"clipper, drive", ps::InsertSlot::ClipperFx, 0}, {"chorus, mix", ps::InsertSlot::Chorus, 3}};

/** S-37-3. Play given under a held note, a curve's first point far from where the knob was: no click. */
void testCurveThatStartsWithPlayDoesNotClick() {
    for (const auto& k : kKnobs) {
        float worst = 0.0f;
        for (const float was : {0.0f, 1.0f}) {
            const auto engine = heldThroughEffect(k.type);
            const int slot = 2 * ps::Mixer::kInserts;
            engine->post({C::SetInsertParam, was, slot, k.param});
            engine->post({C::SetAutomationTarget, 0.0f, 0, ps::Automation::pack(ps::Automation::InsertParam, 2, 0, k.param)});
            for (int i = 0; i < 16; ++i) engine->post({C::SetAutomationPoint, 1.0f - was, 0, i});
            engine->post({C::SynthNoteOn, 0.9f, 45});
            renderOut(*engine, kRate + 77);
            engine->post({C::SetTransport, 1.0f});
            worst = std::max(worst, bendOf(renderOut(*engine, 4800)));
        }
        std::printf("  %-20s bend at the start %.4f\n", k.name, worst);
        CHECK(worst < 0.03f);
    }
}

/** S-37-1. The same knobs turned by a finger, without any curve, in a few wide moves: no click. */
void testKnobTurnedByAFingerDoesNotClick() {
    for (const auto& k : kKnobs) {
        const auto engine = heldThroughEffect(k.type);
        const int slot = 2 * ps::Mixer::kInserts;
        engine->post({C::SetInsertParam, 0.0f, slot, k.param});
        engine->post({C::SynthNoteOn, 0.9f, 45});
        renderOut(*engine, kRate + 77);
        float worst = 0.0f;
        for (const float v : {0.25f, 0.5f, 0.8f, 1.0f, 0.6f, 0.3f, 0.0f}) {
            engine->post({C::SetInsertParam, v, slot, k.param});
            worst = std::max(worst, bendOf(renderOut(*engine, 1024)));
        }
        std::printf("  %-20s bend under the finger %.4f\n", k.name, worst);
        CHECK(worst < 0.03f);
    }
}

/** Peak above 8 kHz, dB: two second-order high-passes in a row. */
double hiss(const std::vector<float>& v) {
    const double w0 = 6.283185307 * 8000.0 / kRate, c = std::cos(w0), al = std::sin(w0) / 1.41421356, a0 = 1.0 + al;
    const double b0 = (1.0 + c) / 2.0 / a0, b1 = -(1.0 + c) / a0, a1 = -2.0 * c / a0, a2 = (1.0 - al) / a0;
    double z[4] = {}, peak = 0.0;
    for (size_t i = 0; i < v.size() / 2; ++i) {
        double x = v[i * 2];
        for (int k = 0; k < 2; ++k) {
            const double y = b0 * x + z[k * 2];
            z[k * 2] = b1 * x - a1 * y + z[k * 2 + 1];
            z[k * 2 + 1] = b0 * x - a2 * y;
            x = y;
        }
        if (i > 2000) peak = std::max(peak, std::fabs(x));
    }
    return 20.0 * std::log10(peak + 1e-9);
}

/** S-37-1. The pre-delay under a curve or a finger, and the shared effects' own knobs: no tick. */
void testPreDelayAndSharedKnobsDoNotTick() {
    const struct { const char* name; int bus, param; } knobs[] = {{"shared reverb, pre-delay", 0, 3}, {"shared reverb, width", 0, 2},
        {"shared echo, feedback", 1, 1}, {"shared echo, ping-pong", 1, 2}, {"insert reverb, pre-delay", -1, 2}};
    for (const auto& k : knobs) {
        for (const bool curve : {true, false}) {
            const auto engine = heldThroughEffect(k.bus < 0 ? +ps::InsertSlot::ReverbFx : +ps::InsertSlot::None);
            const int slot = 2 * ps::Mixer::kInserts;
            const auto turn = [&](float v) {
                if (k.bus < 0) engine->post({C::SetInsertParam, v, slot, k.param});
                else engine->post({C::SetBusParam, v, k.bus, k.param});
            };
            if (k.bus >= 0) engine->post({C::SetSend, 1.0f, 2, k.bus});
            else engine->post({C::SetInsertParam, 1.0f, slot, 3});
            turn(0.0f);
            if (curve) {
                engine->post({C::SetAutomationTarget, 0.0f, 0, k.bus < 0 ? ps::Automation::pack(ps::Automation::InsertParam, 2, 0, k.param)
                                                                        : ps::Automation::pack(ps::Automation::BusParam, 0, k.bus, k.param)});
                for (int i = 0; i < 16; ++i) engine->post({C::SetAutomationPoint, static_cast<float>(i < 8 ? i : 16 - i) / 8.0f, 0, i});
            }
            engine->post({C::SynthNoteOn, 0.9f, 45});
            renderOut(*engine, 2 * kRate);
            if (curve) engine->post({C::SetTransport, 1.0f});
            std::vector<float> out;
            for (int i = 0; i < 16; ++i) {
                if (!curve) turn(static_cast<float>(i < 8 ? i : 16 - i) / 8.0f);
                const auto part = renderOut(*engine, 6016);
                out.insert(out.end(), part.begin(), part.end());
            }
            const double db = hiss(out);
            std::printf("  %-25s %s: %.1f dB of ticks\n", k.name, curve ? "curve " : "finger", db);
            CHECK(db < -55.0);
        }
    }
}

/** The loudest place of [l] between two times, in milliseconds. */
float levelBetween(const std::vector<float>& l, int fromMs, int toMs) {
    return peakOf(l, static_cast<size_t>(fromMs) * 48, static_cast<size_t>(toMs) * 48);
}

/** What the app sends when a track is removed: the track off, its strip emptied, its mute and solo let go. */
void removeTrack(ps::Engine& engine, int track) {
    const int ch = ps::trackChannel(track);
    engine.post({C::SetTrackOn, 0.0f, track});
    engine.post({C::ClearInserts, 0.0f, ch});
    engine.post({C::SetChannelMute, 0.0f, ch});
    engine.post({C::SetChannelSolo, 0.0f, ch});
}

/** S-19-2. A track is removed: the tail of its reverb or its echo dies away softly instead of being cut. */
void testTailOfARemovedTrackDiesAwaySoftly() {
    const int slot = ps::trackChannel(1) * ps::Mixer::kInserts;
    for (const auto& [name, type] : {std::pair{"reverb", int{ps::InsertSlot::ReverbFx}}, {"echo", int{ps::InsertSlot::EchoFx}}}) {
        ps::Engine engine(kRate);
        engine.post({C::SetTrackOn, 1.0f, 1});
        engine.post({C::SetInsertType, 0.0f, slot, type});
        engine.post({C::SetInsertParam, 1.0f, slot, type == ps::InsertSlot::ReverbFx ? 2 : 3});  // all effect or nearly
        engine.post({C::SynthNoteOn, 0.9f, 57 | (1 << 16)});
        const auto before = leftOf(renderOut(engine, 2 * kRate));
        removeTrack(engine, 1);
        auto after = leftOf(renderOut(engine, 2 * kRate));
        const float playing = levelBetween(before, 1950, 2000);
        const float at40 = levelBetween(after, 30, 50), at150 = levelBetween(after, 140, 160), end = levelBetween(after, 1000, 2000);
        after.insert(after.begin(), before.back());
        const float natural = jumpIn(before, kRate, 2 * kRate), jump = jumpIn(after, 0, 2 * kRate);
        // Given back with the same effect: nothing of the old tail.
        engine.post({C::SetTrackOn, 1.0f, 1});
        engine.post({C::SetInsertType, 0.0f, slot, type});
        const float ghost = peakOf(renderOut(engine, kRate));
        // Removed again while it sounds and given back 30 ms later, in the middle of the fade.
        engine.post({C::SynthNoteOn, 0.9f, 57 | (1 << 16)});
        const float again = peakOf(renderOut(engine, kRate));
        removeTrack(engine, 1);
        renderOut(engine, 1440, 48);
        engine.post({C::SetTrackOn, 1.0f, 1});
        engine.post({C::SetInsertType, 0.0f, slot, type});
        const float quick = levelBetween(leftOf(renderOut(engine, 2 * kRate)), 30, 2000);
        std::printf("  %s: %.4f playing, %.4f 40 ms after, %.4f 150 ms after, %.5f a second after, jump %.4f (its own %.4f), given back %.5f, 30 ms later %.5f\n",
            name, playing, at40, at150, end, jump, natural, ghost, quick);
        CHECK(playing > 0.02f);
        CHECK(again > 0.02f);
        CHECK(at40 > playing * 0.1f);  // -20 dB
        CHECK(at150 < at40);
        CHECK(end < 1e-4f);
        CHECK(jump < natural * 2.0f);
        CHECK(ghost < 1e-3f);
        CHECK(quick < 1e-3f);
    }
}

/** S-19-2. A muted track is removed: its mute goes with it, its tail stays unheard. */
void testTailOfARemovedMutedTrackStaysUnheard() {
    const int ch = ps::trackChannel(1), slot = ch * ps::Mixer::kInserts;
    for (const bool soloed : {false, true}) {  // or another track alone, let go in the same breath
        ps::Engine engine(kRate);
        engine.post({C::SetTrackOn, 1.0f, 1});
        engine.post({C::SetInsertType, 0.0f, slot, ps::InsertSlot::EchoFx});
        engine.post({C::SetInsertParam, 1.0f, slot, 3});
        if (soloed) engine.post({C::SetChannelSolo, 1.0f, 0});
        else engine.post({C::SetChannelMute, 1.0f, ch});
        engine.post({C::SynthNoteOn, 0.9f, 57 | (1 << 16)});
        const float before = levelBetween(leftOf(renderOut(engine, 2 * kRate)), 500, 2000);
        removeTrack(engine, 1);
        if (soloed) engine.post({C::SetChannelSolo, 0.0f, 0});
        const float after = peakOf(renderOut(engine, 2 * kRate));
        std::printf("  %s: %.5f playing, %.5f once removed\n", soloed ? "another one alone" : "muted", before, after);
        CHECK(before < 1e-3f);
        CHECK(after < 1e-3f);
    }
}

/** S-19-2. A layer with an echo is removed, alone or with its track: its tail dies away softly too. */
void testTailOfARemovedLayerDiesAwaySoftly() {
    const int ch = ps::Mixer::layerChannel(1, 0), slot = ch * ps::Mixer::kInserts;
    for (const bool withTrack : {false, true}) {
        ps::Engine engine(kRate);
        engine.post({C::SetTrackOn, 1.0f, 1});
        engine.post({C::SetLayer, 1.0f, ps::InstrumentTrack::LayerOn | (1 << 16)});
        engine.post({C::SetLayerListen, 2.0f, 1});  // the layer alone
        engine.post({C::SetInsertType, 0.0f, slot, ps::InsertSlot::EchoFx});
        engine.post({C::SetInsertParam, 1.0f, slot, 3});
        engine.post({C::SynthNoteOn, 0.9f, 57 | (1 << 16)});
        const auto before = leftOf(renderOut(engine, 2 * kRate));
        engine.post({C::SetLayer, 0.0f, ps::InstrumentTrack::LayerOn | (1 << 16)});
        engine.post({C::ClearInserts, 0.0f, ch});
        if (withTrack) removeTrack(engine, 1);
        else engine.post({C::SynthNoteOff, 0.0f, 57 | (1 << 16)});
        auto after = leftOf(renderOut(engine, 2 * kRate));
        const float playing = levelBetween(before, 1950, 2000), at40 = levelBetween(after, 30, 50), at150 = levelBetween(after, 140, 160);
        const float end = levelBetween(after, 1000, 2000);
        after.insert(after.begin(), before.back());
        const float natural = jumpIn(before, kRate, 2 * kRate), jump = jumpIn(after, 0, 2 * kRate);
        std::printf("  layer removed %s: %.4f playing, %.4f 40 ms after, %.4f 150 ms after, %.5f a second after, jump %.4f (its own %.4f)\n",
            withTrack ? "with its track" : "alone", playing, at40, at150, end, jump, natural);
        CHECK(playing > 0.02f);
        CHECK(at40 > playing * 0.1f);
        CHECK(at150 < at40);
        CHECK(end < 1e-4f);
        CHECK(jump < natural * 2.0f);
    }
}

/** S-19-2. A track removed and given back at once: no rest of its old note, whatever its sound. */
void testTrackGivenBackAtOncePlaysNoRestOfItsNote() {
    // The tests' sine, without its loop and with a release of 4 s.
    auto bytes = tinySoundFont();
    const std::vector<uint8_t> loop{54, 0, 1, 0, 53, 0, 0, 0}, release{38, 0, 0x60, 0x09, 53, 0, 0, 0};
    const auto place = std::search(bytes.begin(), bytes.end(), loop.begin(), loop.end());
    CHECK(place != bytes.end());
    if (place == bytes.end()) return;
    std::copy(release.begin(), release.end(), place);
    const std::string path = (std::filesystem::temp_directory_path() / "ps_p36_release.sf2").string();
    std::ofstream(path, std::ios::binary).write(reinterpret_cast<const char*>(bytes.data()), static_cast<std::streamsize>(bytes.size()));
    tsf* master = ps::SoundFontPlayer::loadFile(path.c_str());
    CHECK(master != nullptr);
    if (!master) return;
    for (const bool midi : {false, true}) {
        for (const int waitMs : {10, 30, 200}) {
            ps::Engine engine(kRate);
            engine.post({C::SetTrackOn, 1.0f, 1});
            if (midi) {
                ps::Command install{C::SetInstrument, 0.0f, 1 << 16};
                install.font = ps::SoundFontPlayer::makeInstance(master, kRate);
                engine.post(install);
            } else {
                engine.post({C::SetSynthEngine, 0.0f, (1 << 16) | ps::InstrumentTrack::PlaitsSource});
                engine.post({C::SetPlaitsParam, 1.0f, ps::PlaitsSynth::Release | (1 << 16)});
            }
            engine.post({C::SynthNoteOn, 0.9f, 69 | (1 << 16)});
            const float playing = peakOf(renderOut(engine, kRate / 4));
            removeTrack(engine, 1);
            renderOut(engine, waitMs * 48, 48);
            engine.post({C::SetTrackOn, 1.0f, 1});
            // The output is 68 frames late (1.4 ms): what was already on its way out comes first.
            const float ghost = levelBetween(leftOf(renderOut(engine, kRate)), 2, 1000);
            engine.post({C::SynthNoteOn, 0.9f, 69 | (1 << 16)});
            const float next = peakOf(renderOut(engine, kRate / 4));
            std::printf("  %s, back after %d ms: %.4f playing, %.5f given back, next note %.4f\n", midi ? "General MIDI" : "Plaits", waitMs, playing, ghost, next);
            CHECK(playing > 0.02f);
            CHECK(ghost < 1e-3f);
            CHECK(next > playing * 0.5f);
            engine.collectGarbage();
        }
    }
    ps::SoundFontPlayer::close(master);
    std::filesystem::remove(path);
}

/** S-19-2. A strip emptied that still gets sound (another song in its place) is not left under its old effect. */
void testStripEmptiedInUseLetsItsEffectGoAtOnce() {
    ps::Engine engine(kRate);
    const int ch = ps::trackChannel(1), slot = ch * ps::Mixer::kInserts;
    engine.post({C::SetTrackOn, 1.0f, 1});
    engine.post({C::SetInsertType, 0.0f, slot, ps::InsertSlot::Filter});
    for (int p = 0; p < 4; ++p) engine.post({C::SetInsertParam, p == 3 ? 1.0f : 0.0f, slot, p});  // shut: near silence
    engine.post({C::SynthNoteOn, 0.9f, 57 | (1 << 16)});
    renderOut(engine, kRate);
    engine.post({C::ClearInserts, 0.0f, ch});
    const auto l = leftOf(renderOut(engine, kRate));
    const float soon = levelBetween(l, 40, 60), settled = levelBetween(l, 900, 1000);
    std::printf("  %.4f 40 ms after its filter is taken out, %.4f settled\n", soon, settled);
    CHECK(settled > 0.02f);
    CHECK(soon > settled * 0.8f);
}

/** S-37-1. The tremolo's shape under a curve or a finger: it bends on its way, no tick at each step. */
void testTremoloShapeDoesNotTick() {
    for (const bool curve : {true, false}) {
        const auto engine = heldThroughEffect(ps::InsertSlot::TremoloFx);
        const int slot = 2 * ps::Mixer::kInserts;
        const auto shape = [](int i) { return static_cast<float>(i < 8 ? i : 16 - i) / 8.0f; };
        engine->post({C::SetInsertParam, 0.0f, slot, 2});
        if (curve) {
            engine->post({C::SetAutomationTarget, 0.0f, 0, ps::Automation::pack(ps::Automation::InsertParam, 2, 0, 2)});
            for (int i = 0; i < 16; ++i) engine->post({C::SetAutomationPoint, shape(i), 0, i});
        }
        engine->post({C::SynthNoteOn, 0.9f, 45});
        renderOut(*engine, 2 * kRate);
        if (curve) engine->post({C::SetTransport, 1.0f});
        std::vector<float> out;
        for (int i = 0; i < 16; ++i) {
            if (!curve) engine->post({C::SetInsertParam, shape(i), slot, 2});
            const auto part = renderOut(*engine, 6016);
            out.insert(out.end(), part.begin(), part.end());
        }
        const double db = hiss(out);
        std::printf("  tremolo, shape %s: %.1f dB of ticks\n", curve ? "curve " : "finger", db);
        CHECK(db < -70.0);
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
    {"p36_swung_step_that_waits_moves_with_the_tempo_and_the_note_ending_on_it", p36::testSwungStepThatWaitsMovesWithTheTempoAndTheNoteEndingOnIt}, \
    {"p36_song_on_an_odd_step_swings_with_the_beat", p36::testSongOnAnOddStepSwingsWithTheBeat}, \
    {"p36_song_comes_in_on_time_with_its_copy_just_before", p36::testSongComesInOnTimeWithItsCopyJustBefore}, \
    {"p36_song_comes_in_on_time_after_a_tempo_moved_in_the_count_in", p36::testSongComesInOnTimeAfterATempoMovedInTheCountIn}, \
    {"p36_brake_pressed_again_right_after_letting_go_does_not_click", p36::testBrakePressedAgainRightAfterLettingGoDoesNotClick}, \
    {"p36_brakes_too_close_to_each_other_do_not_click", p36::testBrakesTooCloseToEachOtherDoNotClick}, \
    {"p36_unison_curve_is_the_same_whatever_the_block", p36::testUnisonCurveIsTheSameWhateverTheBlock}, \
    {"p36_curve_that_starts_with_play_does_not_click", p36::testCurveThatStartsWithPlayDoesNotClick}, \
    {"p36_knob_turned_by_a_finger_does_not_click", p36::testKnobTurnedByAFingerDoesNotClick}, \
    {"p36_pre_delay_and_shared_knobs_do_not_tick", p36::testPreDelayAndSharedKnobsDoNotTick}, \
    {"p36_tail_of_a_removed_track_dies_away_softly", p36::testTailOfARemovedTrackDiesAwaySoftly}, \
    {"p36_tail_of_a_removed_muted_track_stays_unheard", p36::testTailOfARemovedMutedTrackStaysUnheard}, \
    {"p36_tail_of_a_removed_layer_dies_away_softly", p36::testTailOfARemovedLayerDiesAwaySoftly}, \
    {"p36_track_given_back_at_once_plays_no_rest_of_its_note", p36::testTrackGivenBackAtOncePlaysNoRestOfItsNote}, \
    {"p36_strip_emptied_in_use_lets_its_effect_go_at_once", p36::testStripEmptiedInUseLetsItsEffectGoAtOnce}, \
    {"p36_tremolo_shape_does_not_tick", p36::testTremoloShapeDoesNotTick}, \

