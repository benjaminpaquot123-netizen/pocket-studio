// Lot REMIX-SON-V377: the separated song of the Remix must be heard for as long as the transport
// runs. The app hands the song over when its loading ends (seconds after the project opens or
// after the other song was picked) and its stretched copy when the stretch ends: both can land
// after "play". A song handed over while the transport runs starts right away, where the music
// is. Included by engine_tests.cpp.

namespace remixson {

// A song of `seconds` s: four stems of steady tones (a dropout shows in the level).
// `copyOf`: the same song at another tempo (another length).
static ps::StemBundle* song(int seconds, float hz, const ps::StemBundle* copyOf = nullptr) {
    std::vector<std::vector<float>> stems(4, std::vector<float>(size_t(kRate) * size_t(seconds) * 2));
    for (int st = 0; st < 4; ++st)
        for (int i = 0; i < kRate * seconds; ++i)
            stems[size_t(st)][size_t(i) * 2] = stems[size_t(st)][size_t(i) * 2 + 1] = 0.05f * std::sin(2.0f * float(M_PI) * hz * float(st + 1) * float(i) / float(kRate));
    return ps::StemBundle::fromFloat(stems, copyOf);
}

// Renders `frames` frames in 96-frame callbacks; returns the quietest 50 ms (RMS, left).
static float quietest(ps::Engine& engine, int frames) {
    const int block = 96, win = kRate / 20;
    std::vector<float> out(size_t(block) * 2);
    float least = 1e9f;
    double sum = 0.0;
    int n = 0;
    for (int done = 0; done < frames; done += block) {
        engine.process(nullptr, 0, 0, out.data(), block, 2);
        for (int i = 0; i < block; ++i) {
            sum += double(out[size_t(i) * 2]) * double(out[size_t(i) * 2]);
            if (++n == win) {
                least = std::min(least, float(std::sqrt(sum / win)));
                sum = 0.0;
                n = 0;
            }
        }
    }
    return least;
}

static void install(ps::Engine& engine, ps::StemBundle* b) {
    ps::Command c{ps::CommandType::InstallStems};
    c.stems = b;  // the engine owns this reference
    engine.post(c);
}

// "Play" while the song still loads: it comes in half a second later and is heard from there on,
// at the place of the music (not from its start, not at the next "play").
void songHandedOverWhilePlayingIsHeard() {
    ps::Engine engine(kRate);
    engine.post({ps::CommandType::SetTempo, 120.0f});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    quietest(engine, kRate / 2);
    install(engine, song(60, 110.0f));
    quietest(engine, kRate / 10);  // the fade-in
    const float level = quietest(engine, kRate * 5);
    std::printf("  song handed over 0.5 s after play: quietest 50 ms %.3f, position %lld\n", double(level), static_cast<long long>(engine.stemPosition()));
    CHECK(level > 0.05f);
    // 5.6 s of music gone by: the song is there (within a callback).
    CHECK(std::llabs(engine.stemPosition() - int64_t(kRate) * 56 / 10) <= 192);
    // "Stop", "play" again: the song from its start, heard at once.
    engine.post({ps::CommandType::SetTransport, 0.0f, 0});
    quietest(engine, kRate / 2);
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    quietest(engine, kRate / 10);
    CHECK(quietest(engine, kRate * 2) > 0.05f);
    engine.post({ps::CommandType::SetTransport, 0.0f, 0});
    quietest(engine, 960);
    engine.collectGarbage();
}

// The other song picked while the transport runs: the app closes the first one, loads the second
// and hands it over. It is heard, not silent until the next "play".
void otherSongPickedWhilePlayingIsHeard() {
    ps::Engine engine(kRate);
    install(engine, song(60, 110.0f));
    engine.post({ps::CommandType::SetTempo, 120.0f});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    quietest(engine, kRate / 10);
    CHECK(quietest(engine, kRate) > 0.05f);
    install(engine, nullptr);
    quietest(engine, kRate / 2);
    install(engine, song(60, 165.0f));
    quietest(engine, kRate / 10);
    const float level = quietest(engine, kRate * 5);
    std::printf("  other song handed over while playing: quietest 50 ms %.3f\n", double(level));
    CHECK(level > 0.05f);
    engine.post({ps::CommandType::SetTransport, 0.0f, 0});
    quietest(engine, 960);
    engine.collectGarbage();
}

// A song of 60 s plays to its end without a hole, twice in a row (level second by second).
void wholeSongTwiceWithoutAHole() {
    ps::Engine engine(kRate);
    install(engine, song(60, 110.0f));
    engine.post({ps::CommandType::SetTempo, 120.0f});
    for (int run = 0; run < 2; ++run) {
        engine.post({ps::CommandType::SetTransport, 1.0f, 0});
        quietest(engine, kRate / 10);
        const float level = quietest(engine, kRate * 59);
        std::printf("  whole song, run %d: quietest 50 ms over 59 s %.3f\n", run + 1, double(level));
        CHECK(level > 0.05f);
        engine.post({ps::CommandType::SetTransport, 0.0f, 0});
        quietest(engine, kRate / 2);
    }
    engine.collectGarbage();
}

// The loudest 50 ms (RMS, left) of `frames` frames.
static float loudest(ps::Engine& engine, int frames) {
    const int block = 96, win = kRate / 20;
    std::vector<float> out(size_t(block) * 2);
    float most = 0.0f;
    double sum = 0.0;
    int n = 0;
    for (int done = 0; done < frames; done += block) {
        engine.process(nullptr, 0, 0, out.data(), block, 2);
        for (int i = 0; i < block; ++i) {
            sum += double(out[size_t(i) * 2]) * double(out[size_t(i) * 2]);
            if (++n == win) {
                most = std::max(most, float(std::sqrt(sum / win)));
                sum = 0.0;
                n = 0;
            }
        }
    }
    return most;
}

// L-R1: the tempo slowed down near the song's end. The old copy plays on at its own speed while
// the longer one is made, and reaches its end first: the new copy, handed over at a place before
// its own end, must not bring the finished song back. The next "play" plays it.
void finishedSongStaysOverAcrossATempoChange() {
    ps::Engine engine(kRate);
    ps::StemBundle* first = song(4, 110.0f);
    ps::StemBundle* slower = song(8, 110.0f, first);
    install(engine, first);
    engine.post({ps::CommandType::SetTempo, 120.0f});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    quietest(engine, kRate / 10);
    CHECK(quietest(engine, kRate * 19 / 10) > 0.05f);
    engine.post({ps::CommandType::SetTempo, 60.0f});
    CHECK(quietest(engine, kRate * 19 / 10) > 0.05f);
    quietest(engine, kRate / 2);  // 4.4 s: over; the music is 6.4 s into the slower copy's 8 s
    CHECK(loudest(engine, kRate / 5) < 0.001f);
    install(engine, slower);
    const float level = loudest(engine, kRate * 2);
    std::printf("  finished song, tempo slowed: loudest 50 ms %.3f, position %lld\n", double(level), static_cast<long long>(engine.stemPosition()));
    CHECK(level < 0.001f);
    CHECK(engine.stemPosition() < 0);
    engine.post({ps::CommandType::SetTransport, 0.0f, 0});
    quietest(engine, kRate / 2);
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    quietest(engine, kRate / 10);
    CHECK(quietest(engine, kRate * 7) > 0.05f);
    engine.post({ps::CommandType::SetTransport, 0.0f, 0});
    quietest(engine, 960);
    engine.collectGarbage();
}

// T18-STEM: the player stopped, then given the same song at another tempo with the place of a
// running transport: it stays stopped. Another song still starts there (the song just picked).
void stoppedSongStaysStoppedAcrossATempoChange() {
    ps::StemPlayer player;
    player.prepare(kRate);
    std::vector<float> l(96), r(96);
    auto level = [&](int frames) {
        float most = 0.0f;
        for (int done = 0; done < frames; done += 96) {
            std::fill(l.begin(), l.end(), 0.0f);
            std::fill(r.begin(), r.end(), 0.0f);
            player.render(l.data(), r.data(), 96);
            for (float v : l) most = std::max(most, std::fabs(v));
        }
        return most;
    };
    ps::StemBundle* first = song(10, 110.0f);
    ps::StemBundle* slower = song(20, 110.0f, first);
    player.install(first);
    player.start(0, 0.0, 6000.0);
    CHECK(level(kRate) > 0.05f);
    player.stop();
    level(kRate / 10);
    CHECK(level(kRate / 10) == 0.0f);
    player.install(slower, 10.0, 12000.0);
    const float after = level(kRate);
    std::printf("  stopped song, tempo slowed: peak %.3f\n", double(after));
    CHECK(after == 0.0f);
    player.install(song(10, 165.0f), 10.0, 12000.0);
    CHECK(level(kRate) > 0.05f);
    player.collectGarbage();
}

// A song picked while the music is already past its end (projects slower than the song: the app sends
// the song as it is, then its longer copy): the copy still has music there, so it is heard.
void unheardSongsLongerCopyIsHeard() {
    ps::Engine engine(kRate);
    ps::StemBundle* first = song(4, 110.0f);
    ps::StemBundle* slower = song(8, 110.0f, first);
    engine.post({ps::CommandType::SetTempo, 60.0f});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    quietest(engine, kRate * 5);
    install(engine, first);
    CHECK(loudest(engine, kRate / 2) < 0.001f);
    install(engine, slower);
    quietest(engine, kRate / 10);
    const float level = quietest(engine, kRate * 2);
    std::printf("  song picked past its end, then its longer copy: quietest 50 ms %.3f\n", double(level));
    CHECK(level > 0.05f);
    engine.post({ps::CommandType::SetTransport, 0.0f, 0});
    quietest(engine, 960);
    engine.collectGarbage();
}

// T18-STEM as the app stops a stem: cut (Mute) while the music plays, or everything stopped.
void cutStemStaysCutAcrossATempoChange() {
    ps::Engine engine(kRate);
    ps::StemBundle* first = song(10, 110.0f);
    ps::StemBundle* slower = song(20, 110.0f, first);
    ps::StemBundle* slowest = song(30, 110.0f, first);
    install(engine, first);
    engine.post({ps::CommandType::SetTempo, 120.0f});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    quietest(engine, kRate / 10);
    CHECK(quietest(engine, kRate) > 0.05f);
    for (int stem = 0; stem < ps::StemBundle::kStems; ++stem) engine.post({ps::CommandType::SetStemParam, 1.0f, stem, ps::StemPlayer::Mute});
    quietest(engine, kRate / 2);
    engine.post({ps::CommandType::SetTempo, 60.0f});
    install(engine, slower);
    CHECK(loudest(engine, kRate) < 0.001f);
    for (int stem = 0; stem < ps::StemBundle::kStems; ++stem) engine.post({ps::CommandType::SetStemParam, 0.0f, stem, ps::StemPlayer::Mute});
    quietest(engine, kRate / 5);
    CHECK(quietest(engine, kRate) > 0.05f);
    engine.post({ps::CommandType::SetTransport, 0.0f, 0});
    quietest(engine, kRate / 2);
    engine.post({ps::CommandType::SetTempo, 40.0f});
    install(engine, slowest);
    CHECK(loudest(engine, kRate) < 0.001f);
    engine.collectGarbage();
}

// ECOUTE-COPIE: "play" on step 64 of a project at 90 while the copy of a song at 120 is still being
// made. The app sends the place in the song as it is (8 s, `remixStemStart`); the copy that lands
// 2 s later plays from the same musical place (10.67 s into it at "play").
void copyLandsAtThePlaceStartedFrom() {
    ps::Engine engine(kRate);
    ps::StemBundle* first = song(30, 110.0f);
    ps::StemBundle* slower = song(40, 110.0f, first);
    install(engine, first);
    engine.post({ps::CommandType::SetTempo, 90.0f});
    engine.post({ps::CommandType::SetStemStart, 0.0f, 384000});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    quietest(engine, kRate / 10);
    CHECK(std::llabs(engine.stemPosition() - (384000 + int64_t(kRate) / 10)) <= 192);
    CHECK(quietest(engine, kRate * 19 / 10) > 0.05f);
    install(engine, slower);
    CHECK(quietest(engine, kRate) > 0.05f);
    const long long at = static_cast<long long>(engine.stemPosition());
    std::printf("  copy landed 2 s after play: position %lld, music at %lld\n", at, 512000LL + 3LL * kRate);
    CHECK(std::llabs(at - (512000LL + 3LL * kRate)) <= 192);
    engine.post({ps::CommandType::SetTransport, 0.0f, 0});
    quietest(engine, 960);
    engine.collectGarbage();
}

}  // namespace remixson

#define PS_REMIXSON_TESTS \
    {"remixson_song_handed_over_while_playing_is_heard", remixson::songHandedOverWhilePlayingIsHeard}, \
    {"remixson_other_song_picked_while_playing_is_heard", remixson::otherSongPickedWhilePlayingIsHeard}, \
    {"remixson_whole_song_twice_without_a_hole", remixson::wholeSongTwiceWithoutAHole}, \
    {"remixson_finished_song_stays_over_across_tempo", remixson::finishedSongStaysOverAcrossATempoChange}, \
    {"remixson_stopped_song_stays_stopped_across_tempo", remixson::stoppedSongStaysStoppedAcrossATempoChange}, \
    {"remixson_unheard_songs_longer_copy_is_heard", remixson::unheardSongsLongerCopyIsHeard}, \
    {"remixson_cut_stem_stays_cut_across_tempo", remixson::cutStemStaysCutAcrossATempoChange}, \
    {"remixson_copy_lands_at_the_place_started_from", remixson::copyLandsAtThePlaceStartedFrom},
