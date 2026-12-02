// Lot KICK-CORRIGE (K2): the « Club » output keeps the kick's punch. The master pushed about 10 dB
// into its clipper and its limiter (a new project going to -8 LUFS) took 4 dB of the kick's lift over
// the music (6.48 dB before the master, 2.50 after: docs/son/KICK-PUNCH-2026-12-02.md). The lift is
// ps_measure --punch's « rise »: the power of the 40 ms after each kick over the 100 ms ending 20 ms
// before it.
// Included by engine_tests.cpp (kept apart to ease merging).

namespace clubpunch_tests {

// The loudness the chain gave this piece before the lot (pushed 14 dB, about where « Club » takes a quiet new project).
constexpr double kClubLufsBefore = -8.17;

// The mean lift (dB) of the kicks at multiples of `beat` frames in `x` (mono), the first two skipped.
double rise(const std::vector<float>& x, int beat, int delay) {
    const int after = kRate * 40 / 1000, gap = kRate * 20 / 1000, before = kRate * 100 / 1000;
    double sum = 0.0;
    int n = 0;
    for (int at = 2 * beat + delay; at + after <= int(x.size()); at += beat) {
        double a = 0.0, b = 0.0;
        for (int i = at; i < at + after; ++i) a += double(x[size_t(i)]) * x[size_t(i)];
        for (int i = at - gap - before; i < at - gap; ++i) b += double(x[size_t(i)]) * x[size_t(i)];
        sum += 10.0 * std::log10((a / after) / (b / before + 1e-20) + 1e-20);
        ++n;
    }
    return n > 0 ? sum / n : 0.0;
}

double lufsOf(const std::vector<float>& l, const std::vector<float>& r) {
    ps::LoudnessMeter m;
    m.prepare(kRate);
    for (size_t i = 0; i < l.size(); ++i) m.add(l[i], r[i]);
    return m.integratedLufs();
}

struct Out {
    double rise;
    double lufs;
    double truePeak;
};

// `x` through a master chain pushed by `driveDb` (what « Club » does to a quiet new project), or left
// alone (no target: the « normal » output).
Out throughChain(const std::vector<float>& x, float driveDb, bool club) {
    ps::MasterChain chain;
    chain.prepare(kRate);
    if (club) chain.holdDrive(driveDb);
    std::vector<float> l(x), r(x);
    for (size_t pos = 0; pos < l.size(); pos += 256) {
        const int n = int(std::min<size_t>(256, l.size() - pos));
        chain.process(l.data() + pos, r.data() + pos, nullptr, n);
    }
    std::vector<float> both(l.size() * 2);
    for (size_t i = 0; i < l.size(); ++i) both[2 * i] = l[i], both[2 * i + 1] = r[i];
    const int beat = kRate * 60 / 128;
    return {rise(l, beat, ps::MasterChain::latencyFor(kRate)), lufsOf(l, r), independentTruePeak(both)};
}

// « En sortie Club, mon kick tape autant qu'en sortie normale, et le morceau reste aussi fort. »
// A kick-and-bass piece pushed 14 dB (it lost 3.2 dB of lift before the lot): the kick's lift
// stays within 1 dB of the normal output's, the loudness stays where the chain took it before
// (-8.17 LUFS, ±0.5 LU), the true peak under the ceiling.
void testClubKeepsTheKickPunch() {
    const auto x = loudMaterial(kRate * 12, 0.3f);
    const Out normal = throughChain(x, 0.0f, false);
    const Out club = throughChain(x, 14.0f, true);
    std::printf("  kick lift: normal %.2f dB, club %.2f dB; club %.2f LUFS, true peak %.2f dBTP\n", normal.rise, club.rise, club.lufs,
                toDb(club.truePeak));
    CHECK(club.rise >= normal.rise - 1.0);
    CHECK(std::fabs(club.lufs - kClubLufsBefore) <= 0.5);
    CHECK(toDb(club.truePeak) <= -0.95);  // the ceiling, with the meters' margin
}

}  // namespace clubpunch_tests

#define PS_CLUBPUNCH_TESTS \
    {"club_keeps_the_kick_punch", clubpunch_tests::testClubKeepsTheKickPunch},
