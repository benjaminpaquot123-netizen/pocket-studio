// Crackles of 2026-12-02 (docs/audits/ultra/rapports/craq.md): Benjamin, BenStudio Test v13,
// « Lo-fi hip hop 2 et boom bap 2, ça craque à fond ». Those two styles alone put « Vieux vinyle »
// (Vinyl) on their chords, at its defaults. Its crackles were full-band steps up to -20 dBFS, about
// nine a second, whatever the music's level: the mix bus and the live gain then pushed them over
// the chords. A record's crackle sits under the music: soft, rounded pops, a few a second.
// Included by engine_tests.cpp (kept apart to ease merging).

namespace craq_tests {

constexpr float kRate = 48000.0f;

struct CrackleStats {
    float peak = 0.0f;
    float step = 0.0f;   // the biggest sample-to-sample jump
    int pops = 0;        // pops heard (rises above -60 dBFS after 5 ms of quiet)
};

// The record at the styles' settings (the effect's defaults) on silence: only its crackle and hiss.
CrackleStats crackleOnSilence(float crackle, float seconds) {
    ps::Vinyl vinyl;
    vinyl.prepare(kRate);
    vinyl.setParam(0, 0.4f);
    vinyl.setParam(1, crackle);
    vinyl.setParam(2, 0.5f);
    vinyl.setParam(3, 1.0f);
    vinyl.restartLfo();
    const int block = 96;
    std::vector<float> l(block), r(block);
    CrackleStats s;
    float prev = 0.0f;
    int quiet = 0;
    const int total = static_cast<int>(seconds * kRate) / block;
    for (int b = 0; b < total; ++b) {
        std::fill(l.begin(), l.end(), 0.0f);
        std::fill(r.begin(), r.end(), 0.0f);
        vinyl.process(l.data(), r.data(), block);
        for (int i = 0; i < block; ++i) {
            const float x = l[size_t(i)];
            s.peak = std::max(s.peak, std::fabs(x));
            s.step = std::max(s.step, std::fabs(x - prev));
            prev = x;
            // Hiss stays under 0.004 · age: a pop is anything well above it.
            if (std::fabs(x) > 0.004f) {
                if (quiet > 240) ++s.pops;
                quiet = 0;
            } else {
                ++quiet;
            }
        }
    }
    return s;
}

// At the styles' settings the crackle stays under the music: peaks under -34 dBFS, no sample
// jumping by more than -40 dBFS (a rounded pop, not a full-band edge), a few pops a second.
void testVinylCrackleStaysUnderTheMusic() {
    const auto s = crackleOnSilence(0.4f, 10.0f);
    std::printf("    vinyl crackle at 0.4: peak %.4f, biggest step %.4f, %d pops in 10 s\n", s.peak, s.step, s.pops);
    CHECK(s.peak < 0.02f);
    CHECK(s.step < 0.01f);
    CHECK(s.pops >= 10);   // still a record: the crackle is heard
    CHECK(s.pops <= 50);
}

// Crackle turned all the way up is a worn record, never a burst over the music.
void testVinylCrackleFullUpStaysSoft() {
    const auto s = crackleOnSilence(1.0f, 10.0f);
    std::printf("    vinyl crackle at 1.0: peak %.4f, biggest step %.4f, %d pops in 10 s\n", s.peak, s.step, s.pops);
    CHECK(s.peak > 0.01f);
    CHECK(s.peak < 0.06f);
    CHECK(s.step < 0.025f);
}

}  // namespace craq_tests

#define PS_CRAQ_TESTS \
    {"vinyl_crackle_stays_under_the_music", craq_tests::testVinylCrackleStaysUnderTheMusic}, \
    {"vinyl_crackle_full_up_stays_soft", craq_tests::testVinylCrackleFullUpStaysSoft},
