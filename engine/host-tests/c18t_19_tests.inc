// Lot C18T-19: separate tracks, the general engine, the synth. One test per defect of the sheet, from
// the measures of CHERCHE-18 (zones "moteur" and "remix"), each with its control.
#include <cstdint>

namespace c18t19 {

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

/**
 * Two piano-roll notes that touch stay two notes when the tempo moves under the first one: with Glide,
 * the second starts on its own pitch. [moves]: {frame, BPM}, on the blocks' edges. Returns its pitch.
 */
float secondNoteAfter(const std::vector<std::pair<int, float>>& moves, float swing, int rate, double& startAt) {
    constexpr int kBlock = 64, kStep = ps::NoteTrack::kTicksPerStep, kMeets = 9;  // the step where they touch
    ps::Engine engine(rate);
    plainSine(engine);
    engine.post({ps::CommandType::SynthParam, 0.3f, ps::Synth::Glide});
    engine.post({ps::CommandType::SetTempo, 120.0f});
    engine.post({ps::CommandType::SetSwing, swing});
    engine.post({ps::CommandType::SetSynthSteps, 0.0f, 64});
    engine.post({ps::CommandType::SetSynthNote, 0.9f, 0, ps::NoteTrack::pack(0, kMeets * kStep, 57)});
    engine.post({ps::CommandType::SetSynthNote, 0.9f, 1, ps::NoteTrack::pack(kMeets * kStep, 8 * kStep, 64)});
    engine.post({ps::CommandType::SetSynthNoteCount, 0.0f, 2});
    engine.post({ps::CommandType::SetTransport, 1.0f});
    // The grid as the sequencer counts it: a step keeps the length it started with.
    double grid = 0.0, length = rate * 15.0 / 120.0;
    int step = 0;
    size_t next = 0;
    std::vector<float> out;
    startAt = -1.0;
    for (int frame = 0; startAt < 0.0 || frame < startAt + rate / 5; frame += kBlock) {
        for (; next < moves.size() && moves[next].first <= frame; ++next) {
            engine.post({ps::CommandType::SetTempo, moves[next].second});
            length = rate * 15.0 / static_cast<double>(moves[next].second);
        }
        for (;;) {
            const double at = grid + (step % 2 != 0 ? static_cast<double>(swing) * length : 0.0);
            if (at >= frame + kBlock) break;
            if (step == kMeets) startAt = at;
            grid += length;
            ++step;
        }
        const auto block = renderOut(engine, kBlock, kBlock);
        out.insert(out.end(), block.begin(), block.end());
    }
    return hertzAt(out, (startAt + 0.02 * rate) / kRate, 0.05 * rate / kRate) * static_cast<float>(rate) / kRate;
}

/** The tempo moves under a long note, once or all along: the note it touches never slides from it. */
void testTouchingNotesStayApartThroughTempoChanges() {
    std::vector<std::pair<int, float>> slower, faster, shaken;
    for (int i = 0; i < 60; ++i) {
        slower.emplace_back(64 * 12 * i, 120.0f - 0.5f * static_cast<float>(i));
        faster.emplace_back(64 * 8 * i, 80.0f + 0.7f * static_cast<float>(i));
        shaken.emplace_back(64 * 10 * i, i % 2 != 0 ? 119.0f : 121.0f);
    }
    const std::pair<const char*, std::vector<std::pair<int, float>>> all[] = {
        {"120 to 119.9", {{6144, 119.9f}}}, {"120 to 119", {{6144, 119.0f}}}, {"120 to 121", {{6144, 121.0f}}}, {"120 to 60", {{9088, 60.0f}}},
        {"there and back in a step", {{6144, 60.0f}, {9088, 120.0f}}}, {"slower and slower", slower}, {"faster and faster", faster}, {"to and fro", shaken}};
    for (const auto& [name, moves] : all) {
        for (const float swing : {0.0f, 0.3f}) {
            for (const int rate : {44100, 48000}) {
                double at = 0.0;
                const float heard = secondNoteAfter(moves, swing, rate, at);
                const bool own = std::fabs(heard - 329.6f) < 2.5f;
                if (!own) std::printf("  %s, swing %.1f, %d Hz: the second note starts at %.1f Hz, not 329.6\n", name, static_cast<double>(swing), rate, heard);
                CHECK(own);
            }
        }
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

/** A stereo tone from [from] to [to] seconds of [seconds], silence around it. */
std::vector<float> toneSong(int seconds, int from, int to, float level) {
    std::vector<float> s(static_cast<size_t>(kRate) * static_cast<size_t>(seconds) * 2, 0.0f);
    for (int i = kRate * from; i < kRate * to; ++i) {
        s[static_cast<size_t>(i) * 2] = s[static_cast<size_t>(i) * 2 + 1] =
            level * std::sin(2.0f * static_cast<float>(M_PI) * 220.0f * static_cast<float>(i) / static_cast<float>(kRate));
    }
    return s;
}

/** The same music as the Remix's song, or as an audio track laid along the song (the control). */
void installSong(ps::Engine& engine, bool remix, int seconds, int from, int to) {
    if (remix) {
        ps::Command c{ps::CommandType::InstallStems};
        c.stems = ps::StemBundle::fromFloat(std::vector<std::vector<float>>(4, toneSong(seconds, from, to, 0.05f)), nullptr);
        engine.post(c);
        return;
    }
    ps::Command c{ps::CommandType::InstallAudioClip, 0.0f, 0};
    c.sample = ps::Sample::create(toneSong(seconds, from, to, 0.2f).data(), kRate * seconds, 2, kRate, kRate);
    engine.post(c);
    engine.post({ps::CommandType::SetAudioClipParam, 1.0f, 0, ps::AudioTracks::Song});
}

/**
 * 120 BPM, a bar is 2 s. After [after] steps the arrangement goes to its step [to] (what the app's
 * "stageSongPart" arms): the level from 1 to 3 s after play, then from 1 to 3 s after that move.
 */
std::pair<float, float> playArrangement(bool remix, int seconds, int toneFrom, int toneTo, int after, int to) {
    ps::Engine engine(kRate);
    installSong(engine, remix, seconds, toneFrom, toneTo);
    engine.post({ps::CommandType::SetTempo, 120.0f});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    engine.post({ps::CommandType::ArmSceneSwap, static_cast<float>(to), after, 1});
    renderOut(engine, kRate, 96);
    const float first = peakOf(renderOut(engine, kRate * 2, 96));
    renderOut(engine, after * 6000 - kRate * 2, 96);
    const float second = peakOf(renderOut(engine, kRate * 2, 96));
    engine.post({ps::CommandType::SetTransport, 0.0f, 0});
    renderOut(engine, 9600);
    engine.collectGarbage();
    return {first, second};
}

/** The Remix's song goes where the arrangement goes, as an audio track does: over again, or to a part. */
void testRemixSongFollowsTheArrangement() {
    const auto clip = playArrangement(false, 4, 0, 4, 64, 0), song = playArrangement(true, 4, 0, 4, 64, 0);
    const auto clipJump = playArrangement(false, 16, 8, 16, 16, 64), songJump = playArrangement(true, 16, 8, 16, 16, 64);
    std::printf("  audio track: rounds %.3f %.3f, jump %.3f\n", clip.first, clip.second, clipJump.second);
    std::printf("  Remix song : rounds %.3f %.3f, jump %.3f\n", song.first, song.second, songJump.second);
    CHECK(clip.first > 0.03f);
    CHECK(clip.second > 0.03f);
    CHECK(clipJump.second > 0.03f);
    CHECK(song.first > 0.03f);
    CHECK(song.second > 0.03f);
    CHECK(songJump.second > 0.03f);
}

/** A song of 4 s, laid whole then its first two seconds again at 8 s; laid [at] seconds into the music. */
float laidFurtherOn(int at) {
    ps::Engine engine(kRate);
    installSong(engine, true, 4, 0, 4);
    engine.post({ps::CommandType::SetTempo, 120.0f});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    renderOut(engine, kRate * at, 96);
    const int64_t pieces[2][3] = {{0, 0, kRate * 4}, {kRate * 8, 0, kRate * 2}};
    for (int i = 0; i < 2; ++i) {
        for (int f = 0; f < 3; ++f) engine.post({ps::CommandType::SetStemClip, 0.0f, (i << 8) | f, static_cast<int32_t>(pieces[i][f])});
    }
    engine.post({ps::CommandType::CommitStemClips, 0.0f, 0, 2});
    renderOut(engine, kRate * (8 - at) + kRate / 5, 96);
    const float level = peakOf(renderOut(engine, kRate * 16 / 10, 96));
    engine.post({ps::CommandType::SetTransport, 0.0f, 0});
    renderOut(engine, 9600);
    engine.collectGarbage();
    return level;
}

/** A piece of the song laid further on is heard when the music gets there, the song over or not. */
void testSongPieceLaidAfterTheEndIsHeard() {
    const float during = laidFurtherOn(2), over = laidFurtherOn(5);
    std::printf("  laid while the song plays %.3f, laid once it is over %.3f\n", during, over);
    CHECK(during > 0.03f);
    CHECK(over > 0.03f);
}

}  // namespace c18t19

#define PS_C18T19_TESTS \
    {"c18t19_remix_song_follows_the_arrangement", c18t19::testRemixSongFollowsTheArrangement}, \
    {"c18t19_song_piece_laid_after_the_end_is_heard", c18t19::testSongPieceLaidAfterTheEndIsHeard}, \
    {"c18t19_muted_song_track_is_silent_from_the_start", c18t19::testMutedSongTrackIsSilentFromTheStart}, \
    {"c18t19_song_piece_over_another_does_not_click", c18t19::testSongPieceOverAnotherDoesNotClick}, \
    {"c18t19_song_piece_removed_while_playing_does_not_click", c18t19::testSongPieceRemovedWhilePlayingDoesNotClick}, \
    {"c18t19_track_given_back_is_silent", c18t19::testTrackGivenBackIsSilent}, \
    {"c18t19_track_removed_while_it_sounds_does_not_click", c18t19::testTrackRemovedWhileItSoundsDoesNotClick}, \
    {"c18t19_pump_starts_with_the_shifted_kick", c18t19::testPumpStartsWithTheShiftedKick}, \
    {"c18t19_synth_knob_curves_have_no_steps", c18t19::testSynthKnobCurvesHaveNoSteps}, \
    {"c18t19_glide_goes_back_to_the_key_still_held", c18t19::testGlideGoesBackToTheKeyStillHeld}, \
    {"c18t19_long_note_follows_the_new_tempo", c18t19::testLongNoteFollowsTheNewTempo}, \
    {"c18t19_touching_notes_stay_apart_through_tempo_changes", c18t19::testTouchingNotesStayApartThroughTempoChanges},
