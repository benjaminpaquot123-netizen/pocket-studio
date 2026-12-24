// Lot C18T-21, C18-remix-209 (measure of CHERCHE-18, zone "remix"): « Piste par piste » renders the Remix once per
// stem, the three others muted. A passage in a Remix cell does not listen to those mutes, so the app gives its sound to
// one of the four renders only, the cell staying chosen in the others: added up, the files must give the mix.
#include <cstdint>

namespace c18t21 {

constexpr int kRate = 48000;
constexpr int kEverywhere = -1, kNowhere = -2;

std::vector<float> tone(int seconds, float hz, float level) {
    std::vector<float> s(size_t(kRate) * size_t(seconds) * 2);
    for (int i = 0; i < kRate * seconds; ++i)
        s[size_t(i) * 2] = s[size_t(i) * 2 + 1] = level * std::sin(2.0f * float(M_PI) * hz * float(i) / float(kRate));
    return s;
}

/** A second and a half of the Remix with only stem [alone] open (-1: the mix); the cell chosen, with its sound or not. */
std::vector<float> render(int alone, bool cell, bool sound) {
    ps::Engine engine;
    engine.prepare(kRate);
    ps::Command stems{ps::CommandType::InstallStems};
    stems.stems = ps::StemBundle::fromFloat(std::vector<std::vector<float>>(4, tone(8, 220.0f, 0.05f)), nullptr);
    engine.post(stems);
    if (cell && sound) {
        ps::Command c{ps::CommandType::InstallRemixCell, 0.0f, 1, 16};
        c.sample = ps::Sample::create(tone(2, 440.0f, 0.1f).data(), kRate * 2, 2, kRate, kRate);
        engine.post(c);
    }
    if (cell) engine.post({ps::CommandType::SetRemixCell, 0.0f, 1});
    for (int s = 0; s < 4; ++s)
        engine.post({ps::CommandType::SetStemParam, alone >= 0 && s != alone ? 1.0f : 0.0f, s, ps::StemPlayer::Mute});
    engine.post({ps::CommandType::SetTempo, 120.0f});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    std::vector<float> out(96 * 2), all;
    for (int done = 0; done < kRate / 4 + kRate * 3 / 2; done += 96) {
        engine.process(nullptr, 0, 0, out.data(), 96, 2);
        if (done >= kRate / 4) all.insert(all.end(), out.begin(), out.end());  // the mutes settle first
    }
    engine.post({ps::CommandType::SetTransport, 0.0f, 0});
    for (int i = 0; i < 100; ++i) engine.process(nullptr, 0, 0, out.data(), 96, 2);
    engine.collectGarbage();
    return all;
}

float peakOf(const std::vector<float>& v) {
    float p = 0.0f;
    for (float x : v) p = std::max(p, std::fabs(x));
    return p;
}

/** How far the four files added up are from the mix, in parts of the mix's peak; the passage's sound in file [carrier]. */
float missesTheMixBy(bool cell, int carrier) {
    const std::vector<float> mix = render(-1, cell, true);
    std::vector<float> diff = mix;
    for (int s = 0; s < 4; ++s) {
        const std::vector<float> one = render(s, cell, carrier == kEverywhere || carrier == s);
        for (size_t i = 0; i < diff.size(); ++i) diff[i] -= one[i];
    }
    const float loud = peakOf(mix);
    CHECK(loud > 0.05f);
    return peakOf(diff) / std::max(loud, 1e-6f);
}

/** Control: the song without a passage, its four files add up to the mix. */
void testStemFilesAddUpToTheSong() { CHECK(missesTheMixBy(false, kNowhere) < 0.01f); }

/** The passage's sound in one file, whichever: the files add up to the mix. */
void testRemixPassageInOneFileAddsUpToTheMix() {
    CHECK(missesTheMixBy(true, 0) < 0.01f);
    CHECK(missesTheMixBy(true, 3) < 0.01f);
}

/** What the app did before: the passage in each file; the sum is far from the mix (so the measure hears it). */
void testRemixPassageInEveryFileIsTooLoud() { CHECK(missesTheMixBy(true, kEverywhere) > 1.0f); }

/** A cell chosen without its sound: the song is silent there too, not back under the passage. */
void testRemixCellWithoutItsSoundKeepsTheSongOut() {
    CHECK(peakOf(render(0, true, false)) < 0.001f);
    CHECK(peakOf(render(0, false, false)) > 0.02f);
}

}  // namespace c18t21

#define PS_C18T21_TESTS \
    {"c18t21_stem_files_add_up_to_the_song", c18t21::testStemFilesAddUpToTheSong}, \
    {"c18t21_remix_passage_in_one_file_adds_up_to_the_mix", c18t21::testRemixPassageInOneFileAddsUpToTheMix}, \
    {"c18t21_remix_passage_in_every_file_is_too_loud", c18t21::testRemixPassageInEveryFileIsTooLoud}, \
    {"c18t21_remix_cell_without_its_sound_keeps_the_song_out", c18t21::testRemixCellWithoutItsSoundKeepsTheSongOut},
