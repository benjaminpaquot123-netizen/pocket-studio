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

/** One effect of its own class on a held tone, [change] at frame [at] (blocks of 64): the left channel. */
template <typename Fx, typename Change>
std::vector<float> toneThrough(Fx& fx, float hz, float level, int at, int frames, Change change) {
    std::vector<float> l(static_cast<size_t>(frames)), r;
    for (int i = 0; i < frames; ++i) l[static_cast<size_t>(i)] = level * std::sin(6.2831853f * hz * static_cast<float>(i) / kRate);
    r = l;
    for (int pos = 0; pos < frames;) {
        if (pos == at) change();
        int n = std::min(64, frames - pos);
        if (pos < at) n = std::min(n, at - pos);
        fx.process(l.data() + pos, r.data() + pos, n);
        pos += n;
    }
    return l;
}

float jumpIn(const std::vector<float>& v, int from, int to) {
    float p = 0.0f;
    for (int i = std::max(1, from); i < to; ++i) p = std::max(p, std::fabs(v[static_cast<size_t>(i)] - v[static_cast<size_t>(i - 1)]));
    return p;
}

float loudestIn(const std::vector<float>& v, int from, int to) {
    float p = 0.0f;
    for (int i = from; i < to; ++i) p = std::max(p, std::fabs(v[static_cast<size_t>(i)]));
    return p;
}

/** Turning « Type » of the distortion while it plays gives no burst. */
void testDistortionTypeTurnedHasNoBurst() {
    float still = 0.0f, worst = 0.0f;
    for (int k = 0; k < 24; ++k) {
        for (const float to : {0.3f, 0.6f, 0.9f}) {
            ps::Distortion fx;
            fx.prepare(kRate);
            fx.setParam(0, 0.45f);
            fx.setParam(1, 0.6f);
            fx.setParam(2, 0.0f);
            fx.setParam(3, 1.0f);
            const int at = 24000 + k * 20;
            const auto out = toneThrough(fx, 100.0f, 0.5f, at, 48000, [&] { fx.setParam(2, to); });
            still = std::max({still, loudestIn(out, 12000, at), loudestIn(out, 40000, 48000)});
            worst = std::max(worst, loudestIn(out, at, at + 960));
        }
    }
    std::printf("  loudest with a type held %.3f, just after a turn %.3f\n", still, worst);
    CHECK(worst < still * 1.5f);
}

/** Moving « Douceur » of the soft clipper while it plays gives no burst. */
void testClipperSoftnessTurnedHasNoBurst() {
    float still = 0.0f, worst = 0.0f;
    for (int k = 0; k < 24; ++k) {
        for (const auto& [from, to] : {std::pair<float, float>{0.0f, 1.0f}, {1.0f, 0.0f}, {0.5f, 0.55f}}) {
            ps::SoftClipper fx;
            fx.prepare(kRate);
            fx.setParam(0, 0.5f);
            fx.setParam(1, from);
            const int at = 24000 + k * 20;
            const auto out = toneThrough(fx, 100.0f, 0.9f, at, 48000, [&] { fx.setParam(1, to); });
            still = std::max({still, loudestIn(out, 12000, at), loudestIn(out, 40000, 48000)});
            worst = std::max(worst, loudestIn(out, at, at + 960));
        }
    }
    std::printf("  loudest with the knob held %.3f, just after a move %.3f\n", still, worst);
    CHECK(worst < still * 1.5f);
}

/** « Arrêt de bande » let go before the tape has stopped: back to the music without a click. */
void testTapeStopLetGoEarlyDoesNotClick() {
    float worst = 0.0f, tone = 0.0f;
    for (int k = 0; k < 16; ++k) {
        ps::TapeStop fx;
        fx.prepare(kRate);
        fx.setParam(1, 1.0f);
        fx.setParam(2, 0.5f);
        const int at = 48000 + k * 14;
        std::vector<float> l(72000), r;
        for (size_t i = 0; i < l.size(); ++i) l[i] = 0.5f * std::sin(6.2831853f * 220.0f * static_cast<float>(i) / kRate);
        r = l;
        tone = jumpIn(l, 0, 48000);
        for (int pos = 0; pos < 72000;) {
            if (pos == 24000) fx.setParam(0, 1.0f);
            if (pos == at) fx.setParam(0, 0.0f);
            int n = std::min(64, 72000 - pos);
            if (pos < 24000) n = std::min(n, 24000 - pos);
            else if (pos < at) n = std::min(n, at - pos);
            fx.process(l.data() + pos, r.data() + pos, n);
            pos += n;
        }
        worst = std::max(worst, jumpIn(l, at - 10, at + 200));
    }
    std::printf("  the tone's own step %.4f, when it is let go %.4f\n", tone, worst);
    CHECK(worst < tone * 4.0f);
}

/** Live « Frein » with a restart, let go before the halt: no click where it restarts. */
void testBrakeLetGoEarlyDoesNotClick() {
    using P = ps::PerformanceFx;
    constexpr int step = 6000;
    float worst = 0.0f, tone = 0.0f;
    for (int k = 0; k < 8; ++k) {
        ps::PerformanceFx fx;
        fx.prepare(kRate);
        fx.setStepFrames(step);
        fx.setParam(P::BrakeLength, 5.5f / 6.0f);   // 8 beats
        fx.setParam(P::BrakeRestart, 3.5f / 4.0f);  // restart over a beat
        fx.setParam(P::Grid, 0.9f);
        fx.setClock(true);
        std::vector<float> l(step * 16), r;
        const float hz = 220.0f + 3.0f * static_cast<float>(k);
        for (size_t i = 0; i < l.size(); ++i) l[i] = 0.5f * std::sin(6.2831853f * hz * static_cast<float>(i) / kRate);
        r = l;
        tone = std::max(tone, jumpIn(l, 0, 6000));
        for (int pos = 0; pos < step * 16; pos += 250) {
            if (pos == step + 250) fx.setParam(P::TapeStop, 1.0f);
            if (pos == step * 7) fx.setParam(P::TapeStop, 0.0f);
            if (pos % step == 0) fx.onStep(0, pos / step, 16);
            fx.process(l.data() + pos, r.data() + pos, 250);
        }
        worst = std::max(worst, jumpIn(l, step * 8 - 50, step * 8 + 50));
    }
    std::printf("  the tone's own step %.4f, at the restart line %.4f\n", tone, worst);
    CHECK(worst < tone * 4.0f);
}

/** Auto-pan over a bar: the same side at every start of the song, whatever was heard before. */
void testSlowAutoPanStartsOnTheSameSide() {
    std::vector<float> side;
    for (const int idle : {0, 36000, 72000}) {
        ps::Engine engine(kRate);
        plainSine(engine);
        const int slot = 2 * ps::Mixer::kInserts;
        engine.post({ps::CommandType::SetInsertType, 0.0f, slot, ps::InsertSlot::AutoPanFx});
        engine.post({ps::CommandType::SetInsertParam, 0.25f, slot, 0});  // a bar
        engine.post({ps::CommandType::SetInsertParam, 1.0f, slot, 1});
        engine.post({ps::CommandType::SynthNoteOn, 0.9f, 69});
        renderOut(engine, 4800 + idle);
        engine.post({ps::CommandType::SetTransport, 1.0f});
        const auto out = renderOut(engine, 48000);
        float l = 0.0f, r = 0.0f;
        for (size_t i = 22000; i < 26000; ++i) {
            l = std::max(l, std::fabs(out[i * 2]));
            r = std::max(r, std::fabs(out[i * 2 + 1]));
        }
        side.push_back(20.0f * std::log10((r + 1e-6f) / (l + 1e-6f)));
        std::printf("  play pressed after %d frames: a beat in, right over left %.1f dB\n", idle, side.back());
    }
    CHECK(std::fabs(side[1] - side[0]) < 1.0f);
    CHECK(std::fabs(side[2] - side[0]) < 1.0f);
}

/** The « Couleur » macro sent from one side to the other (a curve): no click. */
void testColourMacroAcrossTheMiddleDoesNotClick() {
    float worst = 0.0f, tone = 0.0f;
    for (int k = 0; k < 16; ++k) {
        ps::TrackMacros fx;
        fx.prepare(kRate);
        fx.set(ps::TrackMacros::Color, 0.1f);
        const int at = 24000 + k * 30;
        const auto out = toneThrough(fx, 100.0f, 0.5f, at, 48000, [&] { fx.set(ps::TrackMacros::Color, 0.9f); });
        tone = std::max({tone, jumpIn(out, 12000, at), jumpIn(out, 40000, 48000)});
        worst = std::max(worst, jumpIn(out, at - 2, at + 100));
    }
    std::printf("  biggest step on either side %.4f, at the change %.4f\n", tone, worst);
    CHECK(worst < std::max(tone, 0.0066f) * 4.0f);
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

/** An effect's plain amount knobs moved by a curve: no buzz of steps (the volume's own curve is the measure). */
void testEffectKnobCurvesHaveNoSteps() {
    using C = ps::CommandType;
    // param -1: the strip's volume. still < 0: the curve 0 -> 1 -> 0 over 16 steps, else the knob held there.
    const auto run = [&](int type, int param, float still) {
        ps::Engine engine(kRate);
        const int slot = 2 * ps::Mixer::kInserts;
        // A soft tone with nothing of its own up there.
        const std::pair<int, float> soft[] = {{ps::Synth::Osc1Wave, 0.0f}, {ps::Synth::OscMix, 0.0f}, {ps::Synth::Cutoff, 0.35f},
                                              {ps::Synth::Resonance, 0.0f}, {ps::Synth::FilterEnvAmount, 0.0f},
                                              {ps::Synth::AmpSustain, 1.0f}, {ps::Synth::NoiseLevel, 0.0f}};
        for (const auto& [param, value] : soft) engine.post({C::SynthParam, value, param});
        engine.post({C::SetInsertType, 0.0f, slot, type});
        if (still >= 0.0f) {
            engine.post({C::SetInsertParam, still, slot, param});
        } else {
            engine.post({C::SetAutomationTarget, 0.0f, 0,
                         param < 0 ? ps::Automation::pack(ps::Automation::Volume, 2, 0, 0) : ps::Automation::pack(ps::Automation::InsertParam, 2, 0, param)});
            for (int i = 0; i < 16; ++i) engine.post({C::SetAutomationPoint, static_cast<float>(i < 8 ? i : 16 - i) / 8.0f, 0, i});
        }
        engine.post({C::SynthNoteOn, 0.9f, 45});
        renderOut(engine, kRate);
        engine.post({C::SetTransport, 1.0f});
        renderOut(engine, 2 * kRate);
        return hiss(renderOut(engine, 2 * kRate));
    };
    using I = ps::InsertSlot;
    std::printf("  volume curve: %.1f dB above 8 kHz\n", run(0, -1, -1.0f));
    CHECK(run(0, -1, -1.0f) < -60.0);
    const struct { const char* name; int type, param; } knobs[] = {
        {"saturation, volume", I::Saturation, 3}, {"saturation, mix", I::Saturation, 2}, {"chorus, mix", I::Chorus, 2},
        {"flanger, mix", I::FlangerFx, 3}, {"phaser, mix", I::PhaserFx, 3}, {"robot, mix", I::RobotFx, 1}, {"distortion, mix", I::DistortionFx, 3},
        {"echo, mix", I::EchoFx, 3}, {"ping-pong, mix", I::PingPongFx, 3}, {"reverb, mix", I::ReverbFx, 3}, {"clipper, level", I::ClipperFx, 0},
        {"equaliser, high", I::Eq, 2}, {"filter, resonance", I::Filter, 1}};
    for (const auto& k : knobs) {
        const double moved = run(k.type, k.param, -1.0f);
        const double held = std::max({run(k.type, k.param, 0.0f), run(k.type, k.param, 0.5f), run(k.type, k.param, 1.0f)});
        std::printf("  %-20s moved %6.1f dB, held %6.1f dB\n", k.name, moved, held);
        CHECK(moved < std::max(-60.0, held + 12.0));
    }
}

ps::StemBundle* flatSong(int frames, int sounding) {
    std::vector<std::vector<float>> stems(4, std::vector<float>(static_cast<size_t>(frames) * 2, 0.0f));
    std::fill(stems[static_cast<size_t>(sounding)].begin(), stems[static_cast<size_t>(sounding)].end(), 0.5f);
    return ps::StemBundle::fromFloat(stems);
}

/** A song track muted while stopped is not heard when ▶ is pressed. */
void testMutedSongTrackIsSilentFromTheStart() {
    ps::Engine engine(kRate);
    ps::Command c{ps::CommandType::InstallStems};
    c.stems = flatSong(kRate * 4, 3);
    engine.post(c);
    renderOut(engine, 4800);
    engine.post({ps::CommandType::SetStemParam, 1.0f, 3, ps::StemPlayer::Mute});
    renderOut(engine, kRate);  // a whole second stopped: time enough
    engine.post({ps::CommandType::SetTransport, 1.0f});
    const auto out = renderOut(engine, kRate);
    std::printf("  muted track: first 100 ms %.4f, later %.6f\n", peakOf(out, 0, 9600), peakOf(out, 48000));
    CHECK(peakOf(out, 48000) < 1e-3f);
    CHECK(peakOf(out, 0, 9600) < 1e-3f);
}

/** A piece moved over another one: no click where it starts and ends. */
void testSongPieceOverAnotherDoesNotClick() {
    ps::StemPlayer p;
    p.prepare(kRate);
    p.install(flatSong(kRate, 0));
    using F = ps::StemPlayer;
    const int64_t pieces[2][3] = {{0, 0, 24000}, {8000, 24000, 8000}};
    for (int i = 0; i < 2; ++i) {
        p.setClipField(0, i, F::ClipAt, pieces[i][0]);
        p.setClipField(0, i, F::ClipFrom, pieces[i][1]);
        p.setClipField(0, i, F::ClipLength, pieces[i][2]);
    }
    p.commitClips(0, 2);
    p.start(0);
    std::vector<float> l(22000, 0.0f), r(22000, 0.0f);
    for (int pos = 0; pos < 22000; pos += 250) p.render(l.data() + pos, r.data() + pos, 250);
    std::printf("  level %.3f, jump where the piece starts %.4f, where it ends %.4f\n", loudestIn(l, 1000, 7000), jumpIn(l, 7800, 8200), jumpIn(l, 15800, 16200));
    CHECK(loudestIn(l, 1000, 7000) > 0.1f);
    CHECK(jumpIn(l, 7800, 8200) < 0.02f);
    CHECK(jumpIn(l, 15800, 16200) < 0.02f);
}

/** A one-shot pad tapped again then « Tout couper »: silence. */
void testStopAllSilencesARetappedOneShot() {
    ps::Engine engine(kRate);
    std::vector<float> d(static_cast<size_t>(kRate) * 6, 0.4f);
    ps::Command c{ps::CommandType::InstallClip, 0.0f, 0};
    c.sample = ps::Sample::create(d.data(), kRate * 6, 1, kRate, kRate);
    engine.post(c);
    engine.post({ps::CommandType::SetClipParam, 1.0f, 0, ps::ClipLauncher::OneShot});
    engine.post({ps::CommandType::SetClipParam, 1.0f, 0, ps::ClipLauncher::Beats});
    engine.post({ps::CommandType::SetTransport, 1.0f});
    engine.post({ps::CommandType::ToggleClip, 1.0f, 0});
    const float sounding = peakOf(renderOut(engine, 24000 + 6000), 40000);
    engine.post({ps::CommandType::ToggleClip, 1.0f, 0});
    renderOut(engine, 2400);
    engine.post({ps::CommandType::ToggleClip, 1.0f, -1});
    engine.post({ps::CommandType::SetTransport, 0.0f});
    renderOut(engine, 24000);
    const float after = peakOf(renderOut(engine, 24000));
    std::printf("  sounding %.4f, half a second after « Tout couper » and stop %.4f\n", sounding, after);
    CHECK(sounding > 0.05f);
    CHECK(after < 1e-3f);
}

void flatClip(ps::Engine& engine, int track, int frames) {
    std::vector<float> d(static_cast<size_t>(frames), 0.4f);
    ps::Command c{ps::CommandType::InstallAudioClip, 0.0f, track};
    c.sample = ps::Sample::create(d.data(), frames, 1, kRate, kRate);
    engine.post(c);
}

/** A take shifted later, stopped before its shifted start: nothing is heard after the stop. */
void testShiftedClipStaysSilentAfterStop() {
    ps::Engine engine(kRate);
    flatClip(engine, 0, kRate * 2);
    engine.post({ps::CommandType::SetAudioClipParam, 14400.0f, 0, ps::AudioTracks::Offset});
    engine.post({ps::CommandType::SetTransport, 1.0f});
    renderOut(engine, 1024);
    engine.post({ps::CommandType::SetTransport, 0.0f});
    const auto out = renderOut(engine, kRate);
    std::printf("  after the stop: %.4f\n", peakOf(out));
    CHECK(peakOf(out) < 1e-3f);
}

/** A song clip picked up in its middle (▶ from a part) comes in without a click. */
void testClipPickedUpInItsMiddleDoesNotClick() {
    ps::Engine engine(kRate);
    flatClip(engine, 0, 6000 * 40);
    engine.post({ps::CommandType::SetAudioClipParam, 1.0f, 0, ps::AudioTracks::Song});
    engine.post({ps::CommandType::SetAudioClipParam, 4.0f, 0, ps::AudioTracks::Start});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0, 12});
    const auto out = renderOut(engine, 24000);
    std::printf("  level %.4f, biggest step %.4f\n", peakOf(out, 24000), biggestStep(out, 0, 24000));
    CHECK(peakOf(out, 24000) > 0.05f);
    CHECK(biggestStep(out, 0, 24000) < peakOf(out, 24000) * 0.1f);
}

/** The tempo lowered under a loop on an audio track: it does not end in a click. */
void testLoopUnderALowerTempoDoesNotClick() {
    ps::Engine engine(kRate);
    flatClip(engine, 0, 6000 * 16);
    engine.post({ps::CommandType::SetAudioClipParam, 16.0f, 0, ps::AudioTracks::LoopSteps});
    engine.post({ps::CommandType::SetTransport, 1.0f});
    renderOut(engine, 6000 * 12);
    engine.post({ps::CommandType::SetTempo, 90.0f});
    const auto out = renderOut(engine, 8000 * 4 - 1000);  // to just before the next pass
    std::printf("  level %.4f, biggest step %.4f\n", peakOf(out), biggestStep(out, 0, out.size() / 2));
    CHECK(biggestStep(out, 0, out.size() / 2) < peakOf(out) * 0.1f);
}

/** The volume of an audio track's clip moved while it plays: a glide, not a step. */
void testClipVolumeGlides() {
    ps::Engine engine(kRate);
    flatClip(engine, 0, kRate * 4);
    engine.post({ps::CommandType::SetTransport, 1.0f});
    const float level = peakOf(renderOut(engine, 24000), 24000);
    engine.post({ps::CommandType::SetAudioClipParam, 0.5f, 0, ps::AudioTracks::Gain});
    const auto out = renderOut(engine, 12000);
    std::printf("  level %.4f, biggest step when the volume is halved %.4f\n", level, biggestStep(out, 0, 12000));
    CHECK(biggestStep(out, 0, 12000) < level * 0.1f);
}

/** Every piece of a song track taken away while it plays: it goes without a click. */
void testSongPieceRemovedWhilePlayingDoesNotClick() {
    ps::Engine engine(kRate);
    ps::Command c{ps::CommandType::InstallStems};
    c.stems = flatSong(kRate * 4, 3);
    engine.post(c);
    engine.post({ps::CommandType::SetTransport, 1.0f});
    renderOut(engine, kRate);
    engine.post({ps::CommandType::CommitStemClips, 0.0f, 3, 0});
    const auto out = renderOut(engine, 12000);
    std::printf("  level %.4f before, %.4f after, biggest step %.4f\n", peakOf(out, 0, 8), peakOf(out, 12000), biggestStep(out, 0, 12000));
    CHECK(peakOf(out, 12000) < 1e-3f);
    CHECK(biggestStep(out, 0, 12000) < 0.05f);
}

/** Without glide, the end of a note written over a longer one on the 808 is not a new hit. */
void testEndOfAnOverlapped808NoteIsNotAHit() {
    ps::Engine engine(kRate);
    use808(engine);
    engine.post({ps::CommandType::SetTrack808Param, 0.2f, ps::Track808::Decay});
    engine.post({ps::CommandType::SetSynthNote, 0.9f, 0, ps::NoteTrack::pack(0, 16 * 24, 45)});
    engine.post({ps::CommandType::SetSynthNote, 0.9f, 1, ps::NoteTrack::pack(4 * 24, 8 * 24, 57)});
    engine.post({ps::CommandType::SetSynthNoteCount, 0.0f, 2});
    engine.post({ps::CommandType::SetTransport, 1.0f});
    const auto out = renderOut(engine, 6000 * 16);
    std::printf("  hits: step 1 %.4f, step 5 %.4f; just before step 13 %.4f, on it (nothing written) %.4f\n", levelAt(out, 0.02), levelAt(out, 0.52),
                levelAt(out, 1.47), levelAt(out, 1.52, 60.0));
    CHECK(levelAt(out, 1.52, 60.0) < 0.1f * levelAt(out, 0.52));
}

/** A track taken away while its note sounds goes without a click. */
void testTrackRemovedWhileItSoundsDoesNotClick() {
    ps::Engine engine(kRate);
    engine.post({ps::CommandType::SetTrackOn, 1.0f, 1});
    using S = ps::Synth;
    const std::pair<int, float> set[] = {{S::Osc1Wave, 0.0f}, {S::OscMix, 0.0f}, {S::SubLevel, 0.0f}, {S::NoiseLevel, 0.0f}, {S::Cutoff, 0.6f},
                                         {S::Resonance, 0.0f}, {S::FilterEnvAmount, 0.0f}, {S::AmpSustain, 1.0f}};
    for (const auto& [param, value] : set) engine.post({ps::CommandType::SynthParam, value, param | (1 << 16)});
    engine.post({ps::CommandType::SynthNoteOn, 0.9f, 45 | (1 << 16)});
    float worst = 0.0f, natural = 0.0f;
    const auto held = renderOut(engine, kRate / 2 + 37);
    natural = biggestStep(held, kRate / 4, kRate / 2);
    engine.post({ps::CommandType::SetTrackOn, 0.0f, 1});
    auto out = renderOut(engine, 4800);
    out.insert(out.begin(), held.end() - 2, held.end());
    worst = biggestStep(out, 0, 4800);
    std::printf("  biggest step %.4f (the note's own %.4f)\n", worst, natural);
    CHECK(natural > 1e-4f);
    CHECK(worst < natural * 4.0f);
}

/** The sampled instrument's settings turned under a held note: no click. */
void testSampledSettingsTurnedDoNotClick() {
    std::vector<float> wave(static_cast<size_t>(kRate) * 2);
    for (size_t i = 0; i < wave.size(); ++i) wave[i] = 0.5f * static_cast<float>(std::sin(6.283185307 * 110.0 * static_cast<double>(i) / kRate));
    using P = ps::SampleInstrument;
    const struct { const char* name; int param; float value, sustain; } moves[] = {
        {"end lowered under the head", P::End, 0.1f, 1.0f}, {"decay opened", P::Decay, 0.5f, 0.3f}, {"sustain lowered", P::Sustain, 0.3f, 1.0f}, {"gain halved", P::Gain, 0.5f, 1.0f}};
    for (const auto& m : moves) {
        P inst;
        inst.prepare(kRate);
        inst.install(ps::Sample::create(wave.data(), static_cast<int>(wave.size()), 1, kRate, kRate));
        inst.setParam(P::Root, 60.0f);
        inst.setParam(P::Sustain, m.sustain);
        if (m.param == P::Sustain) inst.setParam(P::Decay, 0.01f);
        inst.noteOn(60, 1.0f, 0);
        std::vector<float> out(48000, 0.0f);
        for (int at = 0; at < 48000; at += 100) {
            if (at == 24100) inst.setParam(static_cast<P::Param>(m.param), m.value);
            inst.render(out.data() + at, 100);
        }
        float before = 0.0f, after = 0.0f;
        for (int i = 12000; i < 24100; ++i) before = std::max(before, std::fabs(out[static_cast<size_t>(i)] - out[static_cast<size_t>(i - 1)]));
        for (int i = 24100; i < 48000; ++i) after = std::max(after, std::fabs(out[static_cast<size_t>(i)] - out[static_cast<size_t>(i - 1)]));
        std::printf("  %-28s biggest step %.4f (the note's own %.4f)\n", m.name, after, before);
        CHECK(after < before * 4.0f);
    }
}

/** A curve on a synth's knob glides, as the strip's volume does: no crackle at each step. */
void testSynthKnobCurvesHaveNoSteps() {
    using C = ps::CommandType;
    using Y = ps::Synth;
    const auto run = [&](int param, float still) {
        ps::Engine engine(kRate);
        const std::pair<int, float> soft[] = {{Y::Osc1Wave, 0.0f}, {Y::OscMix, 0.0f}, {Y::Cutoff, 0.35f}, {Y::Resonance, 0.0f},
                                              {Y::FilterEnvAmount, 0.0f}, {Y::AmpSustain, 1.0f}, {Y::NoiseLevel, 0.0f}, {Y::Lfo1ToPitch, 0.0f}, {Y::Lfo2ToCutoff, 0.0f}};
        for (const auto& [p, value] : soft) engine.post({C::SynthParam, value, p});
        if (still >= 0.0f) {
            engine.post({C::SynthParam, still, param});
        } else {
            engine.post({C::SetAutomationTarget, 0.0f, 0, ps::Automation::pack(ps::Automation::Synth, 2, 0, param)});
            for (int i = 0; i < 16; ++i) engine.post({C::SetAutomationPoint, static_cast<float>(i < 8 ? i : 16 - i) / 8.0f, 0, i});
        }
        engine.post({C::SynthNoteOn, 0.9f, 45});
        renderOut(engine, kRate);
        engine.post({C::SetTransport, 1.0f});
        renderOut(engine, 2 * kRate);
        return hiss(renderOut(engine, 2 * kRate));
    };
    const struct { const char* name; int param; } knobs[] = {
        {"level", Y::Level}, {"cutoff", Y::Cutoff}, {"resonance", Y::Resonance}, {"sub", Y::SubLevel}, {"mix of the oscillators", Y::OscMix},
        {"width", Y::Width}, {"octave below", Y::OctaveDown}, {"drive", Y::Drive}, {"vowel filter", Y::Formant}, {"mid layer", Y::MidLayer},
        {"drive before the filter", Y::PreDrive}, {"sustain", Y::AmpSustain}, {"filter type", Y::FilterType}, {"unison", Y::Unison}};
    for (const auto& k : knobs) {
        const double moved = run(k.param, -1.0f);
        double held = -200.0;
        for (const float at : {0.0f, 0.25f, 0.5f, 0.75f, 1.0f}) held = std::max(held, run(k.param, at));
        std::printf("  %-24s moved %6.1f dB, held %6.1f dB\n", k.name, moved, held);
        CHECK(moved < std::max(-60.0, held + 12.0));
    }
}

/** « Lancer réverbe » lasts one beat, also when it is pressed just before ▶ or written on a take's first step. */
void testThrowPressedBeforePlayLastsOneBeat() {
    using C = ps::CommandType;
    const int macro = ps::Mixer::kThrowMacro;
    // Pressed [ahead] frames before ▶ (−1: never pressed): the sound of a synth note at 4 s, dry strip.
    auto tailAt4s = [&](int ahead, bool& stuck) {
        ps::Engine engine(kRate);
        if (ahead >= 0) {
            engine.post({C::SetMacro, 1.0f, 2, macro});
            engine.post({C::SetMacro, 0.0f, 2, macro});
            renderOut(engine, ahead);
        }
        engine.post({C::SetTransport, 1.0f, 0});
        renderOut(engine, 4 * kRate);
        stuck = engine.mixer().throwing(2, 0);
        engine.post({C::SynthNoteOn, 0.9f, 60});
        renderOut(engine, kRate / 2);
        engine.post({C::SynthNoteOff, 0.0f, 60});
        renderOut(engine, kRate / 2);
        return peakOf(renderOut(engine, kRate / 4));
    };
    bool never = false, justBefore = false, longBefore = false;
    const float dry = tailAt4s(-1, never), wet = tailAt4s(kRate / 5, justBefore), early = tailAt4s(kRate, longBefore);
    std::printf("  tail of a note at 4 s: no throw %.5f, thrown 1 s before play %.5f (open %d), 0.2 s before %.5f (open %d)\n", dry, early,
                longBefore, wet, justBefore);
    // Written on step 0, played, stopped at 5 s and played again.
    ps::Engine engine(kRate);
    engine.post({C::SetAutomationTarget, 0.0f, 0, ps::Automation::pack(ps::Automation::Macro, 2, 0, macro)});
    engine.post({C::SetAutomationPoint, 1.0f, 0, 0});
    for (int step = 1; step < 128; ++step) engine.post({C::SetAutomationPoint, 0.0f, 0, step});
    bool open[2] = {};
    for (bool& o : open) {
        engine.post({C::SetTransport, 1.0f, 0});
        renderOut(engine, 15 * 6000 - 1000);
        o = engine.mixer().throwing(2, 0);
        renderOut(engine, 5 * kRate);
        engine.post({C::SetTransport, 0.0f, 0});
        renderOut(engine, kRate);
    }
    std::printf("  written on step 0, open at step 14: first play %d, second %d\n", open[0], open[1]);
    CHECK(!never && !longBefore);
    CHECK(!open[0]);
    CHECK(!justBefore);
    CHECK(wet < 1.5f * dry + 1e-4f);
    CHECK(!open[1]);
}

/** « Grave en mono sous … Hz » and a return's « coupe-aigu », touched while playing: no click. */
void testMixerSwitchesDoNotClick() {
    using C = ps::CommandType;
    // The biggest step around the switch over the biggest just before it, worst of 12 instants.
    const auto worst = [&](const char* name, auto prepare, auto turn) {
        float own = 0.0f, jump = 0.0f;
        for (int k = 0; k < 12; ++k) {
            ps::Engine engine(kRate);
            prepare(engine);
            renderOut(engine, kRate);
            const auto before = renderOut(engine, kRate / 5 + k * 64);
            turn(engine);
            const auto after = renderOut(engine, kRate / 20);
            own = std::max(own, biggestStep(before, 0, before.size() / 2));
            const float seam = std::fabs(after[0] - before[before.size() - 2]);
            jump = std::max({jump, seam, biggestStep(after, 0, after.size() / 2)});
        }
        std::printf("  %-34s own %.4f, at the switch %.4f\n", name, own, jump);
        return jump / own;
    };
    // A low sine-like synth note, hard left.
    const auto bass = [&](ps::Engine& e) {
        e.post({C::SynthParam, 0.0f, ps::Synth::Osc1Wave});
        e.post({C::SynthParam, 0.25f, ps::Synth::Cutoff});
        e.post({C::SetChannelPan, -1.0f, 2});
        e.post({C::SynthNoteOn, 0.9f, 33});
    };
    const float on = worst("mono bass on, 160 Hz", bass, [&](ps::Engine& e) { e.post({C::SetMaster, 160.0f, 7}); });
    const float off = worst(
        "mono bass off", [&](ps::Engine& e) { bass(e); e.post({C::SetMaster, 160.0f, 7}); },
        [&](ps::Engine& e) { e.post({C::SetMaster, 0.0f, 7}); });
    // The reverb alone: its « coupe-aigu » brought down a touch from fully open.
    const auto wet = [&](ps::Engine& e) {
        bass(e);
        e.post({C::SetSend, 1.0f, 2, 0});
        e.post({C::SetBusParam, 1.0f, 0, 0});
    };
    const float cut = worst("reverb high cut, first notch", wet, [&](ps::Engine& e) { e.post({C::SetBusParam, 0.95f, 0, ps::Mixer::kBusHighCut}); });
    const float low = worst("reverb low cut, first notch", wet, [&](ps::Engine& e) { e.post({C::SetBusParam, 0.05f, 0, ps::Mixer::kBusLowCut}); });
    CHECK(on < 3.0f);
    CHECK(off < 3.0f);
    CHECK(cut < 3.0f);
    CHECK(low < 3.0f);
}

}  // namespace cherche18

#define PS_CHERCHE18_TESTS \
    {"track_given_back_is_silent", cherche18::testTrackGivenBackIsSilent}, \
    {"pump_starts_with_the_shifted_kick", cherche18::testPumpStartsWithTheShiftedKick}, \
    {"long_note_follows_the_new_tempo", cherche18::testLongNoteFollowsTheNewTempo}, \
    {"arpeggio_stays_on_the_beat_with_swing", cherche18::testArpeggioStaysOnTheBeatWithSwing}, \
    {"pitch_wheel_bends_a_held_808", cherche18::testPitchWheelBendsAHeld808}, \
    {"high_808_notes_are_in_tune", cherche18::testHigh808NotesAreInTune}, \
    {"glide_goes_back_to_the_key_still_held", cherche18::testGlideGoesBackToTheKeyStillHeld}, \
    {"short_tap_on_the_303_lets_go", cherche18::testShortTapOnThe303LetsGo}, \
    {"distortion_type_turned_has_no_burst", cherche18::testDistortionTypeTurnedHasNoBurst}, \
    {"clipper_softness_turned_has_no_burst", cherche18::testClipperSoftnessTurnedHasNoBurst}, \
    {"tape_stop_let_go_early_does_not_click", cherche18::testTapeStopLetGoEarlyDoesNotClick}, \
    {"brake_let_go_early_does_not_click", cherche18::testBrakeLetGoEarlyDoesNotClick}, \
    {"slow_auto_pan_starts_on_the_same_side", cherche18::testSlowAutoPanStartsOnTheSameSide}, \
    {"colour_macro_across_the_middle_does_not_click", cherche18::testColourMacroAcrossTheMiddleDoesNotClick}, \
    {"effect_knob_curves_have_no_steps", cherche18::testEffectKnobCurvesHaveNoSteps}, \
    {"muted_song_track_is_silent_from_the_start", cherche18::testMutedSongTrackIsSilentFromTheStart}, \
    {"song_piece_over_another_does_not_click", cherche18::testSongPieceOverAnotherDoesNotClick}, \
    {"stop_all_silences_a_retapped_one_shot", cherche18::testStopAllSilencesARetappedOneShot}, \
    {"shifted_clip_stays_silent_after_stop", cherche18::testShiftedClipStaysSilentAfterStop}, \
    {"clip_picked_up_in_its_middle_does_not_click", cherche18::testClipPickedUpInItsMiddleDoesNotClick}, \
    {"loop_under_a_lower_tempo_does_not_click", cherche18::testLoopUnderALowerTempoDoesNotClick}, \
    {"clip_volume_glides", cherche18::testClipVolumeGlides}, \
    {"song_piece_removed_while_playing_does_not_click", cherche18::testSongPieceRemovedWhilePlayingDoesNotClick}, \
    {"end_of_an_overlapped_808_note_is_not_a_hit", cherche18::testEndOfAnOverlapped808NoteIsNotAHit}, \
    {"track_removed_while_it_sounds_does_not_click", cherche18::testTrackRemovedWhileItSoundsDoesNotClick}, \
    {"sampled_settings_turned_do_not_click", cherche18::testSampledSettingsTurnedDoNotClick}, \
    {"synth_knob_curves_have_no_steps", cherche18::testSynthKnobCurvesHaveNoSteps}, \
    {"throw_pressed_before_play_lasts_one_beat", cherche18::testThrowPressedBeforePlayLastsOneBeat}, \
    {"mixer_switches_do_not_click", cherche18::testMixerSwitchesDoNotClick},
