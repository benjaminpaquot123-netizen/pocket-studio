// Lot C18T-37: the voices of the instruments and the audio tracks. One test per defect, copied from the measures of
// CHERCHE-18, zone « moteur » (C18-moteur-05, 06, 07, 09, 10, 19, 26, 27, 28).

namespace c18t37 {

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

/** A plain held sine on the first synth: no filter move, no noise, full sustain, quick release. */
void plainSine(ps::Engine& engine) {
    using S = ps::Synth;
    const std::pair<int, float> set[] = {{S::Osc1Wave, 0.0f}, {S::Osc2Wave, 0.0f}, {S::OscMix, 0.0f}, {S::SubLevel, 0.0f}, {S::NoiseLevel, 0.0f},
        {S::Cutoff, 1.0f}, {S::Resonance, 0.0f}, {S::FilterEnvAmount, 0.0f}, {S::AmpAttack, 0.0f}, {S::AmpSustain, 1.0f}, {S::AmpRelease, 0.0f},
        {S::Lfo1ToPitch, 0.0f}, {S::Lfo2ToCutoff, 0.0f}};
    for (const auto& [param, value] : set) engine.post({ps::CommandType::SynthParam, value, param});
}

void use808(ps::Engine& engine) {
    using T = ps::Track808;
    engine.post({ps::CommandType::SetSynthEngine, 0.0f, 4});
    for (const auto& [param, value] : {std::pair<int, float>{T::Decay, 2.5f}, {T::Drive, 0.0f}, {T::Click, 0.0f}, {T::Glide, 0.0f}, {T::Sub, 0.0f}, {T::DropTime, 0.005f}}) {
        engine.post({ps::CommandType::SetTrack808Param, value, param});
    }
}

void flatClip(ps::Engine& engine, int track, int frames) {
    std::vector<float> d(static_cast<size_t>(frames), 0.4f);
    ps::Command c{ps::CommandType::InstallAudioClip, 0.0f, track};
    c.sample = ps::Sample::create(d.data(), frames, 1, kRate, kRate);
    engine.post(c);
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

/** The equaliser's low cut and the compressor's mix under a curve, back to 0 slowly or at once: no click. */
void testLowCutAndCompressorMixCurvesDoNotClick() {
    using C = ps::CommandType;
    using I = ps::InsertSlot;
    // The biggest bend of the wave (its second difference), over the peak: a click stands out there.
    const auto bend = [](int type, int param, int shape) {
        const auto held = std::make_unique<ps::Engine>(kRate);
        ps::Engine& engine = *held;
        const int slot = 2 * ps::Mixer::kInserts;
        const std::pair<int, float> soft[] = {{ps::Synth::Osc1Wave, 0.0f}, {ps::Synth::OscMix, 0.0f}, {ps::Synth::Cutoff, 0.35f},
                                              {ps::Synth::Resonance, 0.0f}, {ps::Synth::FilterEnvAmount, 0.0f},
                                              {ps::Synth::AmpSustain, 1.0f}, {ps::Synth::NoiseLevel, 0.0f}};
        for (const auto& [knob, value] : soft) engine.post({C::SynthParam, value, knob});
        engine.post({C::SetInsertType, 0.0f, slot, type});
        if (type == I::Comp) {
            engine.post({C::SetInsertParam, 0.2f, slot, 0});
            engine.post({C::SetInsertParam, 0.8f, slot, 1});
        }
        engine.post({C::SetAutomationTarget, 0.0f, 0, ps::Automation::pack(ps::Automation::InsertParam, 2, 0, param)});
        for (int i = 0; i < 16; ++i) {
            const float triangle = static_cast<float>(i < 8 ? i : 16 - i) / 8.0f;
            engine.post({C::SetAutomationPoint, shape == 0 ? triangle : shape == 1 ? static_cast<float>(i) / 15.0f : i < 8 ? 0.0f : 1.0f, 0, i});
        }
        engine.post({C::SynthNoteOn, 0.9f, 45});
        renderOut(engine, kRate);
        engine.post({C::SetTransport, 1.0f});
        renderOut(engine, 2 * kRate);
        const auto out = renderOut(engine, 4 * kRate);
        float worst = 0.0f;
        for (size_t i = 4; i < out.size(); i += 2) worst = std::max(worst, std::fabs(out[i] - 2.0f * out[i - 2] + out[i - 4]));
        return worst / peakOf(out);
    };
    for (const auto& [name, type, param] : {std::tuple<const char*, int, int>{"low cut", I::ParamEqFx, 3}, {"compressor, mix", I::Comp, 8}}) {
        const float slow = bend(type, param, 0), sudden = bend(type, param, 1), onOff = bend(type, param, 2);
        std::printf("  %-16s bend: up and down %.4f, back to 0 at once %.4f, on and off at once %.4f\n", name, slow, sudden, onOff);
        CHECK(slow < 0.01f);
        CHECK(sudden < 0.03f);
        CHECK(onOff < 0.03f);
    }
}

/** The echo and the reverb every track shares: a curve on their knobs moves without steps either. */
void testSharedEffectCurvesHaveNoSteps() {
    using C = ps::CommandType;
    const auto run = [](int bus, int param, float still) {
        const auto held = std::make_unique<ps::Engine>(kRate);
        ps::Engine& engine = *held;
        const std::pair<int, float> soft[] = {{ps::Synth::Osc1Wave, 0.0f}, {ps::Synth::OscMix, 0.0f}, {ps::Synth::Cutoff, 0.35f},
                                              {ps::Synth::Resonance, 0.0f}, {ps::Synth::FilterEnvAmount, 0.0f},
                                              {ps::Synth::AmpSustain, 1.0f}, {ps::Synth::NoiseLevel, 0.0f}};
        for (const auto& [knob, value] : soft) engine.post({C::SynthParam, value, knob});
        engine.post({C::SetSend, 1.0f, 2, bus});
        if (still >= 0.0f) {
            engine.post({C::SetBusParam, still, bus, param});
        } else {
            engine.post({C::SetAutomationTarget, 0.0f, 0, ps::Automation::pack(ps::Automation::BusParam, 0, bus, param)});
            for (int i = 0; i < 16; ++i) engine.post({C::SetAutomationPoint, static_cast<float>(i < 8 ? i : 16 - i) / 8.0f, 0, i});
        }
        engine.post({C::SynthNoteOn, 0.9f, 45});
        renderOut(engine, kRate);
        engine.post({C::SetTransport, 1.0f});
        renderOut(engine, 2 * kRate);
        return hiss(renderOut(engine, 2 * kRate));
    };
    const struct { const char* name; int bus, param; } knobs[] = {
        {"reverb, size", 0, 0}, {"reverb, damping", 0, 1}, {"reverb, width", 0, 2},
        {"echo, feedback", 1, 1}, {"echo, ping-pong", 1, 2}, {"echo, tone", 1, 3}};
    for (const auto& k : knobs) {
        const double moved = run(k.bus, k.param, -1.0f), held = run(k.bus, k.param, 0.5f);
        std::printf("  shared %-16s moved %6.1f dB, held %6.1f dB\n", k.name, moved, held);
        CHECK(moved < -60.0);
    }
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

/** The sampled instrument's volume turned under a held note: no click. */
void testSampledSettingsTurnedDoNotClick() {
    std::vector<float> wave(static_cast<size_t>(kRate) * 2);
    for (size_t i = 0; i < wave.size(); ++i) wave[i] = 0.5f * static_cast<float>(std::sin(6.283185307 * 110.0 * static_cast<double>(i) / kRate));
    using P = ps::SampleInstrument;
    const struct { const char* name; int param; float value, sustain; } moves[] = {
        {"gain halved", P::Gain, 0.5f, 1.0f}};
    for (const auto& m : moves) {
        P inst;
        inst.prepare(kRate);
        inst.install(ps::Sample::create(wave.data(), static_cast<int>(wave.size()), 1, kRate, kRate));
        inst.setParam(P::Root, 60.0f);
        inst.setParam(P::Sustain, m.sustain);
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

}  // namespace c18t37

#define PS_C18T37_TESTS \
    {"c18t37_arpeggio_stays_on_the_beat_with_swing", c18t37::testArpeggioStaysOnTheBeatWithSwing}, \
    {"c18t37_pitch_wheel_bends_a_held_808", c18t37::testPitchWheelBendsAHeld808}, \
    {"c18t37_high_808_notes_are_in_tune", c18t37::testHigh808NotesAreInTune}, \
    {"c18t37_clip_picked_up_in_its_middle_does_not_click", c18t37::testClipPickedUpInItsMiddleDoesNotClick}, \
    {"c18t37_effect_knob_curves_have_no_steps", c18t37::testEffectKnobCurvesHaveNoSteps}, \
    {"c18t37_low_cut_and_compressor_mix_curves_do_not_click", c18t37::testLowCutAndCompressorMixCurvesDoNotClick}, \
    {"c18t37_shared_effect_curves_have_no_steps", c18t37::testSharedEffectCurvesHaveNoSteps}, \
    {"c18t37_short_tap_on_the_303_lets_go", c18t37::testShortTapOnThe303LetsGo}, \
    {"c18t37_sampled_settings_turned_do_not_click", c18t37::testSampledSettingsTurnedDoNotClick}, \
    {"c18t37_shifted_clip_stays_silent_after_stop", c18t37::testShiftedClipStaysSilentAfterStop}, \
    {"c18t37_clip_volume_glides", c18t37::testClipVolumeGlides},
