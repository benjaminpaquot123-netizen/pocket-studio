// C18T-12: loop launching, mixer and effects (docs/audits/ultra/c18t-12-rapport.md). One test per defect.
// Included by engine_tests.cpp.

namespace c18t12 {

constexpr int kRate = 48000;

/** Renders [frames] and returns the output, stereo interleaved. */
std::vector<float> renderOut(ps::Engine& engine, int frames, int block = 256) {
    std::vector<float> out(static_cast<size_t>(frames) * 2, 0.0f);
    for (int done = 0; done < frames; done += block) {
        engine.process(nullptr, 0, 0, out.data() + done * 2, std::min(block, frames - done), 2);
    }
    return out;
}

float peakOf(const std::vector<float>& v, size_t from = 0, size_t to = size_t{1} << 40) {
    float p = 0.0f;
    const size_t end = std::min(to, v.size());
    for (size_t i = from; i < end; ++i) p = std::max(p, std::fabs(v[i]));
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

/** A plain held sine on the first synth: no filter move, no noise, full sustain, quick release. */
void plainSine(ps::Engine& engine) {
    using S = ps::Synth;
    const std::pair<int, float> set[] = {{S::Osc1Wave, 0.0f}, {S::Osc2Wave, 0.0f}, {S::OscMix, 0.0f}, {S::SubLevel, 0.0f}, {S::NoiseLevel, 0.0f},
        {S::Cutoff, 1.0f}, {S::Resonance, 0.0f}, {S::FilterEnvAmount, 0.0f}, {S::AmpAttack, 0.0f}, {S::AmpSustain, 1.0f}, {S::AmpRelease, 0.0f},
        {S::Lfo1ToPitch, 0.0f}, {S::Lfo2ToCutoff, 0.0f}};
    for (const auto& [param, value] : set) engine.post({ps::CommandType::SynthParam, value, param});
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

/** Turning « Type » of the distortion while it plays gives no burst: every turn, soft and loud, low and high drives. */
void testDistortionTypeTurnedHasNoBurst() {
    float worst = 0.0f;
    for (const float drive : {0.2f, 0.45f, 0.7f, 1.0f}) {
        for (const float level : {0.15f, 0.5f}) {
            for (int turn = 0; turn < 16; ++turn) {
                const int a = turn / 4, b = turn % 4;
                if (a == b) continue;
                float still = 0.0f, loudest = 0.0f;
                for (int k = 0; k < 8; ++k) {
                    ps::Distortion fx;
                    fx.prepare(kRate);
                    fx.setParam(0, drive);
                    fx.setParam(1, 0.6f);
                    fx.setParam(2, 0.125f + 0.25f * static_cast<float>(a));
                    fx.setParam(3, 1.0f);
                    const int at = 24000 + k * 60;
                    const auto out = toneThrough(fx, 100.0f, level, at, 48000, [&] { fx.setParam(2, 0.125f + 0.25f * static_cast<float>(b)); });
                    still = std::max({still, loudestIn(out, 12000, at), loudestIn(out, 40000, 48000)});
                    loudest = std::max(loudest, loudestIn(out, at, at + 14400));
                }
                if (loudest > 1.3f * still) std::printf("  type %d to %d, drive %.2f, tone at %.2f: held %.3f, turned %.3f\n", a, b, drive, level, still, loudest);
                worst = std::max(worst, loudest / still);
            }
        }
    }
    std::printf("  loudest just after a turn, over the loudest with a type held: %.2f\n", worst);
    CHECK(worst < 1.3f);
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
        worst = std::max(worst, jumpIn(out, at - 2, at + 2400));
    }
    std::printf("  biggest step on either side %.4f, at the change %.4f\n", tone, worst);
    CHECK(worst < std::max(tone, 0.0066f) * 4.0f);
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

/** « Arrêt de bande » asked again just after it was let go (a curve): no click either. */
void testTapeStopAskedAgainAtOnceDoesNotClick() {
    float worst = 0.0f, tone = 0.0f;
    for (const int gap : {64, 256, 512, 960, 2400}) {
        for (int k = 0; k < 8; ++k) {
            ps::TapeStop fx;
            fx.prepare(kRate);
            fx.setParam(1, 1.0f);
            fx.setParam(2, 0.5f);
            const int off = 48000 + k * 27;
            std::vector<float> l(72000), r;
            for (size_t i = 0; i < l.size(); ++i) l[i] = 0.5f * std::sin(6.2831853f * 220.0f * static_cast<float>(i) / kRate);
            r = l;
            tone = std::max(tone, jumpIn(l, 0, 24000));
            const int cuts[] = {0, 24000, off, off + gap, 72000};
            for (int c = 0; c < 4; ++c) {
                if (c > 0) fx.setParam(0, c == 2 ? 0.0f : 1.0f);
                for (int pos = cuts[c]; pos < cuts[c + 1];) {
                    const int n = std::min(64, cuts[c + 1] - pos);
                    fx.process(l.data() + pos, r.data() + pos, n);
                    pos += n;
                }
            }
            worst = std::max(worst, jumpIn(l, off - 10, off + gap + 4800));
        }
    }
    std::printf("  the tone's own step %.4f, let go and asked again %.4f\n", tone, worst);
    CHECK(worst < tone * 3.0f);
}

/** Live « Frein » let go before the halt, with a restart or without: no click where the music comes back. */
void testBrakeLetGoEarlyDoesNotClick() {
    using P = ps::PerformanceFx;
    constexpr int step = 6000;
    float worst = 0.0f, tone = 0.0f;
    for (int turn = 0; turn < 16; ++turn) {
        const int k = turn % 8;
        const bool restart = turn < 8;
        ps::PerformanceFx fx;
        fx.prepare(kRate);
        fx.setStepFrames(step);
        fx.setParam(P::BrakeLength, 5.5f / 6.0f);   // 8 beats
        fx.setParam(P::BrakeRestart, restart ? 3.5f / 4.0f : 0.0f);  // over a beat, or none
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
        worst = std::max(worst, restart ? jumpIn(l, step * 8 - 50, step * 8 + 50) : jumpIn(l, step * 7 - 50, step * 7 + 4800));
    }
    std::printf("  the tone's own step %.4f, where it comes back %.4f\n", tone, worst);
    CHECK(worst < tone * 4.0f);
}

/** « Grave en mono sous … Hz » and a return's « coupe-aigu », touched while playing: no click. */
void testMixerSwitchesDoNotClick() {
    using C = ps::CommandType;
    // The biggest step around the switch over the sound's own on either side of it, worst of 12 instants.
    const auto worst = [&](const char* name, auto prepare, auto turn) {
        float own = 0.0f, jump = 0.0f;
        for (int k = 0; k < 12; ++k) {
            ps::Engine engine(kRate);
            prepare(engine);
            renderOut(engine, kRate);
            const auto before = renderOut(engine, kRate / 5 + k * 64);
            turn(engine);
            const auto after = renderOut(engine, kRate / 20);
            const auto settled = renderOut(engine, kRate / 5);
            // The sound's own step on either side: the low note is louder once it is wide again.
            own = std::max({own, biggestStep(before, 0, before.size() / 2), biggestStep(settled, kRate / 10, settled.size() / 2)});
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
    const float open = worst(
        "reverb high cut, open again", [&](ps::Engine& e) { wet(e); e.post({C::SetBusParam, 0.95f, 0, ps::Mixer::kBusHighCut}); },
        [&](ps::Engine& e) { e.post({C::SetBusParam, 1.0f, 0, ps::Mixer::kBusHighCut}); });
    CHECK(open < 3.0f);
    CHECK(on < 3.0f);
    CHECK(off < 3.0f);
    CHECK(cut < 3.0f);
    CHECK(low < 3.0f);
}

}  // namespace c18t12

#define PS_C18T12_TESTS \
    {"c18t12_stop_all_silences_a_retapped_one_shot", c18t12::testStopAllSilencesARetappedOneShot}, \
    {"c18t12_throw_pressed_before_play_lasts_one_beat", c18t12::testThrowPressedBeforePlayLastsOneBeat}, \
    {"c18t12_distortion_type_turned_has_no_burst", c18t12::testDistortionTypeTurnedHasNoBurst}, \
    {"c18t12_clipper_softness_turned_has_no_burst", c18t12::testClipperSoftnessTurnedHasNoBurst}, \
    {"c18t12_colour_macro_across_the_middle_does_not_click", c18t12::testColourMacroAcrossTheMiddleDoesNotClick}, \
    {"c18t12_slow_auto_pan_starts_on_the_same_side", c18t12::testSlowAutoPanStartsOnTheSameSide}, \
    {"c18t12_tape_stop_asked_again_at_once_does_not_click", c18t12::testTapeStopAskedAgainAtOnceDoesNotClick}, \
    {"c18t12_tape_stop_let_go_early_does_not_click", c18t12::testTapeStopLetGoEarlyDoesNotClick}, \
    {"c18t12_brake_let_go_early_does_not_click", c18t12::testBrakeLetGoEarlyDoesNotClick}, \
    {"c18t12_mixer_switches_do_not_click", c18t12::testMixerSwitchesDoNotClick},
