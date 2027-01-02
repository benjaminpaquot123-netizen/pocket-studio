// Lot C18T-86: the curves of a part that carries on (cut, or ended by a fill), a song curve over a long drum loop, and
// a frozen track at the song's end. Gestures copied from CHERCHE-18, zone « rythme » (C18-rythme-453, 454, 427, 377).

namespace c18t86 {

constexpr int kStep = kRate / 8;  // a sixteenth at 120 BPM
constexpr int kInst = 2;          // the first melody track's slot and strip
using C = ps::CommandType;

enum class End { Whole, Cut, Fill };

// The level of bars 1 to 4 of a held note whose volume curve closes on bar 4. The last bar is the part's own, or a
// new part where every track carries on at its fourth bar (Cut), or all of them but the drums, on a fill of one bar.
std::vector<double> partLevels(int drumSteps, int curveSteps, End end) {
    ps::Engine e(kRate);
    auto post = [&](C t, float v, int a = 0, int b = 0) { e.post({t, v, a, b}); };
    post(C::SetTempo, 120.0f);
    post(C::SetPatternSteps, 0.0f, drumSteps);
    post(C::SynthNoteOn, 0.8f, 57);
    post(C::SetAutomationTarget, 0.0f, 0, ps::Automation::pack(ps::Automation::Volume, kInst, 0, 0));
    post(C::SetAutomationMode, 0.0f, 0, ps::Automation::Loop | (curveSteps << 8));
    post(C::SetAutomationPoint, 0.8f, 0, 0);
    post(C::SetAutomationPoint, 0.0f, 0, 48);
    post(C::SetTransport, 1.0f, 0);
    std::vector<float> out(512);
    std::vector<double> sums(4, 0.0);
    bool armed = false;
    for (int f = 0; f < kStep * 63; f += 250) {
        if (end != End::Whole && !armed && f >= kStep * 40) {
            armed = true;
            const bool fill = end == End::Fill;
            post(C::SetStaging, 1.0f);
            post(C::SetPatternSteps, 0.0f, fill ? 16 : drumSteps);
            for (int s = 0; s < ps::kSlots; ++s) post(C::SetSlotOffset, 0.0f, s, fill && s == 0 ? 0 : 48);
            post(C::SetStaging, 0.0f);
            post(C::ArmSceneSwap, 0.0f, 48);
        }
        e.process(nullptr, 0, 0, out.data(), 250, 2);
        const int step = f / kStep;
        if (step % 16 >= 4) for (int i = 0; i < 500; ++i) sums[size_t(step / 16)] += double(out[size_t(i)]) * out[size_t(i)];
    }
    for (double& s : sums) s = std::sqrt(s / (12.0 * kStep * 2));
    return sums;
}

void heardThenClosed(int drumSteps, int curveSteps, End end) {
    const auto l = partLevels(drumSteps, curveSteps, end);
    std::printf("  bars 1 to 4: %.3f %.3f %.3f %.3f\n", l[0], l[1], l[2], l[3]);
    CHECK(l[0] > 0.05 && l[1] > 0.05 && l[2] > 0.05);
    CHECK(l[3] < 0.001);
}

void control_aCurveOfThePartsLengthInAWholePart() { heardThenClosed(16, 64, End::Whole); }
void control_aCurveOfTheDrumsLoopInAWholePart() { heardThenClosed(64, 0, End::Whole); }
void control_aCurveOfTheDrumsLoopInACutPart() { heardThenClosed(64, 0, End::Cut); }
void aCurveOfThePartsLengthCarriesOnOverTheCut() { heardThenClosed(16, 64, End::Cut); }
void aCurveOfThePartsLengthCarriesOnOverTheFill() { heardThenClosed(16, 64, End::Fill); }
void aMelodysCurveCarriesOnOverTheFill() { heardThenClosed(64, 0, End::Fill); }

constexpr int kBars = 16;
constexpr int64_t kBar = kRate * 2;  // 120 BPM

// The level heard bar by bar: a drone, and a song curve that cuts the whole mix from bar 11 on.
std::vector<double> songLevels(int drumSteps) {
    ps::OfflineRenderer r(kRate);
    r.post({ps::CommandType::SetTempo, 120.0f});
    r.post({ps::CommandType::SetPatternSteps, 0.0f, drumSteps});
    r.post({ps::CommandType::SynthNoteOn, 0.8f, 57});
    r.post({ps::CommandType::SetAutomationTarget, 0.0f, 0, ps::Automation::pack(ps::Automation::Volume, ps::Mixer::kMaster, 0, 0)});
    r.post({ps::CommandType::SetAutomationMode, float(kBars), 0, ps::Automation::Song});
    for (int b = 0; b < kBars; ++b) r.post({ps::CommandType::SetAutomationSong, b < 10 ? 0.8f : 0.0f, 0, b});
    const auto out = r.renderToBuffer(kBar * kBars, 0);
    std::vector<double> bars;
    for (int b = 0; b < kBars; ++b) {
        double sum = 0;
        const int64_t from = b * kBar + kBar / 4, to = b * kBar + kBar / 2;
        for (int64_t i = from; i < to; ++i) sum += double(out[size_t(i) * 2]) * out[size_t(i) * 2];
        bars.push_back(std::sqrt(sum / double(to - from)));
    }
    return bars;
}

void aSongCurveIsFollowedOverALoopOfSixteenBars() {
    const auto eight = songLevels(128), sixteen = songLevels(256);
    std::printf("  bars 6 and 13: loop of 8 bars %.4f %.4f, loop of 16 bars %.4f %.4f\n", eight[5], eight[12], sixteen[5], sixteen[12]);
    CHECK(eight[5] > 0.01 && eight[12] < 0.001 && sixteen[5] > 0.01);
    CHECK(sixteen[12] < 0.001);
}

// --- C18-rythme-377: a frozen track at the song's end.

constexpr int64_t kSong = kRate * 2;  // one bar at 120 BPM

// The loudest sample from `from` to `to` seconds after the song's end.
float after(const std::vector<float>& out, double from, double to) {
    float peak = 0.0f;
    const auto at = [](double s) { return size_t(kSong + int64_t(s * kRate)) * 2; };
    for (size_t i = at(from); i < std::min(at(to), out.size()); ++i) peak = std::max(peak, std::fabs(out[i]));
    return peak;
}

// A synth pad whose last note is held up to the song's end, with a long release; one second of tail,
// as « Geler la piste » renders it.
std::vector<float> pad() {
    ps::OfflineRenderer r(kRate);
    const int t = 1 << 16;
    r.post({ps::CommandType::SetTempo, 120.0f});
    r.post({ps::CommandType::SetTrackOn, 1.0f, 1});
    r.post({ps::CommandType::SynthParam, 0.8f, ps::Synth::AmpRelease | t});
    r.post({ps::CommandType::SetSynthSteps, 0.0f, 16 | t});
    r.post({ps::CommandType::SetSynthNote, 0.9f, 0 | t, ps::NoteTrack::pack(12 * ps::NoteTrack::kTicksPerStep, 4 * ps::NoteTrack::kTicksPerStep, 69)});
    r.post({ps::CommandType::SetSynthNoteCount, 0.0f, 1 | t});
    return r.renderToBuffer(kSong, kRate);
}

ps::Command clipOf(const std::vector<float>& stereo) {
    ps::Command c{ps::CommandType::InstallAudioClip, 0.0f, 0};
    c.sample = ps::Sample::create(stereo.data(), int64_t(stereo.size() / 2), 2, kRate, kRate);
    return c;
}

// The song playing `sound` as a song clip, exported with a second of tail.
std::vector<float> songOf(const std::vector<float>& sound) {
    ps::OfflineRenderer r(kRate);
    r.post({ps::CommandType::SetTempo, 120.0f});
    r.post(clipOf(sound));
    r.post({ps::CommandType::SetAudioClipParam, 1.0f, 0, ps::AudioTracks::Song});
    return r.renderToBuffer(kSong, kRate);
}

void aFrozenTrackRingsOnAfterTheSongLikeTheTrack() {
    const auto live = pad(), ice = songOf(live);
    const float a = after(live, 0.05, 0.3), b = after(ice, 0.05, 0.3);
    std::printf("  50 to 300 ms after the song: track %.4f, frozen track %.4f\n", a, b);
    CHECK(a > 0.01f && after(ice, -0.4, 0.0) > 0.01f);
    CHECK(b > a * 0.5f);
}

// Control: a long recording that runs past the song is cut there, as ever.
void control_aLongRecordingIsStillCutAtTheSongsEnd() {
    const auto out = songOf(std::vector<float>(size_t(kSong + 4 * kRate) * 2, 0.3f));
    CHECK(after(out, -0.4, 0.0) > 0.1f);
    CHECK(after(out, 0.05, 0.9) < 0.001f);
}

// The live engine: a frozen sound playing, the song's end armed (`ends`) or not, up to just past that end.
void playSong(ps::Engine& e, bool ends) {
    std::vector<float> d(size_t(kSong + kRate) * 2, 0.3f);
    e.post({ps::CommandType::SetTempo, 120.0f});
    e.post(clipOf(d));
    e.post({ps::CommandType::SetAudioClipParam, 1.0f, 0, ps::AudioTracks::Song});
    e.post({ps::CommandType::SetTransport, 1.0f, 0});
    render(e, 6000 * 4, 256);
    if (ends) e.post({ps::CommandType::ArmSceneSwap, 0.0f, 0, 2});
    render(e, int(kSong) - 6000 * 4 + 1024, 256);
}

// On the phone the engine stops by itself at the song's end, then the app says « stop » in its turn.
void theSongsEndLetsAFrozenTrackRingLive() {
    ps::Engine e(kRate);
    playSong(e, true);
    render(e, 2048, 256);
    CHECK(e.audioClipPlaying(0));
    e.post({ps::CommandType::SetTransport, 0.0f, 0});
    // Then what it sends with it: a song clip is off, outside the song (RvmAudioTracks pushAudio).
    e.post({ps::CommandType::SetAudioOn, 0.0f, 0});
    render(e, 2048, 256);
    const auto out = render(e, 2048, 256);
    CHECK(e.audioClipPlaying(0));
    CHECK(std::fabs(out[out.size() - 2]) > 0.05f);
    e.post({ps::CommandType::SetTransport, 0.0f, 0});  // asked again: silence
    render(e, 2048, 256);
    CHECK(!e.audioClipPlaying(0));
}

// ■ by hand, even right by the song's end, cuts at once.
void control_stopByHandCutsAFrozenTrackAtOnce() {
    ps::Engine e(kRate);
    playSong(e, false);
    CHECK(e.audioClipPlaying(0));
    e.post({ps::CommandType::SetTransport, 0.0f, 0});
    render(e, 2048, 256);
    CHECK(!e.audioClipPlaying(0));
}

}  // namespace c18t86

#define PS_C18T86_TESTS \
    {"c18t86_control_aCurveOfThePartsLengthInAWholePart", c18t86::control_aCurveOfThePartsLengthInAWholePart}, \
    {"c18t86_control_aCurveOfTheDrumsLoopInAWholePart", c18t86::control_aCurveOfTheDrumsLoopInAWholePart}, \
    {"c18t86_control_aCurveOfTheDrumsLoopInACutPart", c18t86::control_aCurveOfTheDrumsLoopInACutPart}, \
    {"c18t86_aCurveOfThePartsLengthCarriesOnOverTheCut", c18t86::aCurveOfThePartsLengthCarriesOnOverTheCut}, \
    {"c18t86_aCurveOfThePartsLengthCarriesOnOverTheFill", c18t86::aCurveOfThePartsLengthCarriesOnOverTheFill}, \
    {"c18t86_aMelodysCurveCarriesOnOverTheFill", c18t86::aMelodysCurveCarriesOnOverTheFill}, \
    {"c18t86_aSongCurveIsFollowedOverALoopOfSixteenBars", c18t86::aSongCurveIsFollowedOverALoopOfSixteenBars}, \
    {"c18t86_aFrozenTrackRingsOnAfterTheSongLikeTheTrack", c18t86::aFrozenTrackRingsOnAfterTheSongLikeTheTrack}, \
    {"c18t86_control_aLongRecordingIsStillCutAtTheSongsEnd", c18t86::control_aLongRecordingIsStillCutAtTheSongsEnd}, \
    {"c18t86_theSongsEndLetsAFrozenTrackRingLive", c18t86::theSongsEndLetsAFrozenTrackRingLive}, \
    {"c18t86_control_stopByHandCutsAFrozenTrackAtOnce", c18t86::control_stopByHandCutsAFrozenTrackAtOnce},
