// Lot C18T-28A: the separated song. Its tempo read finely enough to stay with the drums (C18-remix-193), its entry
// kept on its bar when the tempo moves during the wait (211), the frame it comes in at after that wait (76, the
// engine's part), and a take whose soft attack begins just after its new start (what N1 had left).

namespace c18t28a {

using c18t37::kRate;
using c18t37::renderOut;

/** Whole tempos (the controls), then the ones of a slowed or an old song: 30 ms apart at most after 4 minutes. */
void testTempoReadStaysWithTheSong() {
    constexpr double kSeconds = 240.0;
    for (const double bpm : {90.0, 124.0, 93.75, 101.25, 118.35, 127.55}) {
        corpus::TempoCase c = corpus::tempoCases().front();
        c.bpm = bpm;
        const auto x = corpus::renderGroove(c, kSeconds);
        const ps::TempoResult r = ps::detectTempo(x.data(), static_cast<int64_t>(x.size()), kRate);
        const double drift = r.bpm > 0 ? std::fabs(kSeconds * (bpm / r.bpm - 1.0)) : 1e9;
        std::printf("  song %.2f BPM, read %.4f: %.0f ms apart after %.0f s\n", bpm, static_cast<double>(r.bpm), drift * 1000.0, kSeconds);
        CHECK(drift < 0.030);
    }
}

/** A song of [seconds] at 220 Hz, silent before [from] seconds. [song]: the one it is a copy of (nullptr: itself). */
ps::StemBundle* toneSong(double seconds, double from = 0.0, const ps::StemBundle* song = nullptr) {
    std::vector<float> s(static_cast<size_t>(seconds * kRate) * 2);
    for (size_t i = static_cast<size_t>(from * kRate); i < s.size() / 2; ++i) {
        s[i * 2] = s[i * 2 + 1] = 0.05f * std::cos(2.0f * static_cast<float>(M_PI) * 220.0f * static_cast<float>(i) / kRate);
    }
    return ps::StemBundle::fromFloat(std::vector<std::vector<float>>(4, s), song);
}

void installSong(ps::Engine& engine, ps::StemBundle* b) {
    ps::Command c{ps::CommandType::InstallStems};
    c.stems = b;
    engine.post(c);
}

/** The first frame over 0.01 in `frames` frames (-1: none). */
int firstHeard(ps::Engine& engine, int frames) {
    const auto l = renderOut(engine, frames, 96);
    for (size_t i = 0; i < l.size(); ++i) {
        if (std::fabs(l[i]) > 0.01f) return static_cast<int>(i / 2);
    }
    return -1;
}

struct Change { double at, bpm; };  // seconds after play, tempo from there on

/** The song on bar 3 (4 s after play at 120 BPM), the tempo moved on the way: where it is first heard, in seconds. */
double entryAfter(const std::vector<Change>& changes) {
    ps::Engine engine(kRate);
    installSong(engine, toneSong(12.0));
    engine.post({ps::CommandType::SetStemStart, 0.0f, -4 * kRate});
    engine.post({ps::CommandType::SetTempo, 120.0f});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    int done = 0;
    for (const auto& c : changes) {
        const int until = static_cast<int>(c.at * kRate);
        CHECK(firstHeard(engine, until - done) < 0);
        done = until;
        engine.post({ps::CommandType::SetTempo, static_cast<float>(c.bpm)});
    }
    const int heard = firstHeard(engine, 9 * kRate);
    CHECK(heard >= 0);
    engine.post({ps::CommandType::SetTransport, 0.0f, 0});
    renderOut(engine, kRate / 5, 96);
    engine.collectGarbage();
    return (done + heard) / static_cast<double>(kRate);
}

void testEntryKeepsItsBarWhenTheTempoMoves() {
    const auto near = [](double heard, double due) {
        std::printf("  heard at %.4f s, bar 3 at %.4f s\n", heard, due);
        return std::fabs(heard - due) < 0.004;  // the fade in reaches the level looked for in 3 ms
    };
    CHECK(near(entryAfter({}), 4.0));                          // the control: the tempo kept
    CHECK(near(entryAfter({{1.0, 60.0}}), 7.0));               // 24 sixteenths left, 250 ms each
    CHECK(near(entryAfter({{1.0, 60.0}, {2.0, 120.0}}), 4.5)); // back again: 20 left at 125 ms
    CHECK(near(entryAfter({{1.0, 240.0}}), 2.5));              // faster: sooner
}

/** The tempo moved in the middle of a sixteenth: the song still comes in with the step the sequencer plays there. */
void testEntryIsOnTheSequencersStep() {
    // A click on bar 3 (step 32) from a clip track, against the song's entry, both under the same tempo change.
    const double at = 1.0 + 0.0625;
    const double song = entryAfter({{at, 75.0}});
    ps::Engine engine(kRate);
    std::vector<float> d(static_cast<size_t>(kRate), 0.4f);
    ps::Command c{ps::CommandType::InstallAudioClip, 0.0f, 0};
    c.sample = ps::Sample::create(d.data(), kRate, 1, kRate, kRate);
    engine.post(c);
    engine.post({ps::CommandType::SetAudioClipParam, 32.0f, 0, ps::AudioTracks::Start});
    engine.post({ps::CommandType::SetTempo, 120.0f});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    const int before = static_cast<int>(at * kRate);
    CHECK(firstHeard(engine, before) < 0);
    engine.post({ps::CommandType::SetTempo, 75.0f});
    const int heard = firstHeard(engine, 8 * kRate);
    CHECK(heard >= 0);
    const double step = (before + heard) / static_cast<double>(kRate);
    std::printf("  the song at %.4f s, step 32 at %.4f s\n", song, step);
    CHECK(std::fabs(song - step) < 0.004);
}

/** After its wait the song comes in at the frame asked for, not at its first one: nothing before its place. */
void testSongComesInFurtherInAfterItsWait() {
    ps::Engine engine(kRate);
    installSong(engine, toneSong(12.0, 3.0));  // heard from 3 s on only
    engine.post({ps::CommandType::SetStemStart, 0.0f, -kRate, 3 * kRate});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    const int heard = firstHeard(engine, 6 * kRate);
    std::printf("  heard %d frames after play, due at %d\n", heard, kRate);
    CHECK(heard >= kRate && heard < kRate + 200);
}

/** The same with the copy for the tempo arriving during the wait: the frame asked for moves with the copy. */
void testEntryFollowsTheCopyMadeDuringTheWait() {
    ps::Engine engine(kRate);
    ps::StemBundle* song = toneSong(12.0, 3.0);
    ps::StemBundle* copy = toneSong(18.0, 4.5, song);
    installSong(engine, song);
    engine.post({ps::CommandType::SetStemStart, 0.0f, -kRate, 3 * kRate});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    CHECK(firstHeard(engine, kRate / 2) < 0);
    installSong(engine, copy);
    const int heard = firstHeard(engine, 6 * kRate);
    std::printf("  heard %d frames after the copy, due at %d\n", heard, kRate / 2);
    CHECK(heard >= kRate / 2 && heard < kRate / 2 + 200);
    // Once in, a copy goes on from the same place of the song: still heard, no jump back to its start.
    installSong(engine, toneSong(24.0, 6.0, song));
    renderOut(engine, 960, 96);
    CHECK(firstHeard(engine, 960) >= 0);
    engine.collectGarbage();
}

/** The first 5 ms (rms) of an attack rising in 1 ms, `after` frames past the take's new start; moved or not. */
float softAttack(int after, bool moved) {
    ps::Engine engine(kRate);
    constexpr int kAttack = 2400;
    std::vector<float> d(static_cast<size_t>(kRate), 0.0f);
    for (int i = kAttack; i < kRate; ++i) {
        d[static_cast<size_t>(i)] = 0.4f * std::min(1.0f, static_cast<float>(i - kAttack) / 48.0f) *
            std::cos(2.0f * static_cast<float>(M_PI) * 200.0f * static_cast<float>(i - kAttack) / kRate);
    }
    ps::Command c{ps::CommandType::InstallAudioClip, 0.0f, 0};
    c.sample = ps::Sample::create(d.data(), kRate, 1, kRate, kRate);
    engine.post(c);
    engine.post({ps::CommandType::SetAudioClipParam, 4.0f, 0, ps::AudioTracks::Start});
    engine.post({ps::CommandType::SetAudioClipParam, moved ? static_cast<float>(after - kAttack) : 0.0f, 0, ps::AudioTracks::Offset});
    engine.post({ps::CommandType::SetTransport, 1.0f});
    const auto out = renderOut(engine, 36000);
    const int from = 24000 + (moved ? after : kAttack);
    double sum = 0.0;
    for (int i = from; i < from + 240; ++i) sum += static_cast<double>(out[static_cast<size_t>(i) * 2]) * out[static_cast<size_t>(i) * 2];
    return static_cast<float>(std::sqrt(sum / 240.0));
}

void testSoftAttackJustAfterTheNewStartIsWhole() {
    const float whole = softAttack(0, false);
    CHECK(whole > 0.01f);
    for (const int after : {0, 8, 24, 40, 47, 60, 200}) {
        const float db = 20.0f * std::log10(softAttack(after, true) / whole);
        std::printf("  attack %d frames after the new start: %.2f dB\n", after, db);
        CHECK(std::fabs(db) < 0.5f);
    }
}

}  // namespace c18t28a

#define PS_C18T28A_TESTS \
    {"c18t28a_tempo_read_stays_with_the_song", c18t28a::testTempoReadStaysWithTheSong}, \
    {"c18t28a_entry_keeps_its_bar_when_the_tempo_moves", c18t28a::testEntryKeepsItsBarWhenTheTempoMoves}, \
    {"c18t28a_entry_is_on_the_sequencers_step", c18t28a::testEntryIsOnTheSequencersStep}, \
    {"c18t28a_song_comes_in_further_in_after_its_wait", c18t28a::testSongComesInFurtherInAfterItsWait}, \
    {"c18t28a_entry_follows_the_copy_made_during_the_wait", c18t28a::testEntryFollowsTheCopyMadeDuringTheWait}, \
    {"c18t28a_soft_attack_just_after_the_new_start_is_whole", c18t28a::testSoftAttackJustAfterTheNewStartIsWhole},
