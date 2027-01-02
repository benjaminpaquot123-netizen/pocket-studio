// Lot KICK-1 (« un kick bien pur qui tape très fort », Benjamin): the studio kick's version 1, the
// pure kick of techno, tech house, deep house and acid techno. Measured on the kick alone:
//  K1 « le son bizarre »: no step in the waveform after its attack, no pitch still sweeping once
//     the hit has landed (v0's slow stage: 61 -> 49 Hz over 30-150 ms), no click on a hit that
//     falls into the previous one's tail;
//  K2 « tape fort »: a peak at least v0's, a sharp attack (its high « tac » 2 to 5 ms), its
//     fundamental within 45-55 Hz from 30 ms on, a true peak under -1 dBTP;
//  K3 « pur »: no fizz over 8 kHz (v0's beater was band-passed noise into the clip).
// Version 0 (every other style) is checked unchanged on its fingerprint.
// Included by engine_tests.cpp (kept apart to ease merging).

namespace purekick_tests {

using studio_tests::peakOf;

constexpr int kSecond = 48000;

// The kick pad (a KickStudio at `tune`), hit at full velocity at each frame of `hits`.
std::vector<float> renderKick(float version, const std::vector<int>& hits, int frames = kSecond, float tune = 49.0f,
                              float click = -1.0f, float gain = -1.0f) {
    ps::DrumKit kit;
    kit.prepare(kSecond);
    kit.setVersion(3);
    kit.setKind(0, ps::DrumKit::KickStudio);
    kit.setVoiceParam(0, ps::DrumKit::Tune, tune);
    if (click >= 0.0f) kit.setVoiceParam(0, ps::DrumKit::Click, click);
    if (gain >= 0.0f) kit.setVoiceParam(0, ps::DrumKit::Gain, gain);
    kit.setVoiceParam(0, ps::DrumKit::Version, version);
    std::vector<float> out(static_cast<size_t>(frames), 0.0f);
    constexpr int kBlock = 96;
    size_t next = 0;
    for (int at = 0; at < frames; at += kBlock) {
        const int n = std::min(kBlock, frames - at);
        while (next < hits.size() && hits[next] < at + n) {
            kit.trigger(0, 1.0f, hits[next] - at);
            ++next;
        }
        kit.render(out.data() + at, n);
    }
    return out;
}

// The largest |second difference| over [from, to): a step or a kink in the waveform.
double maxStep(const std::vector<float>& x, int from, int to) {
    double m = 0.0;
    for (int i = std::max(from, 1); i < to && i + 1 < static_cast<int>(x.size()); ++i)
        m = std::max(m, std::fabs(static_cast<double>(x[i + 1]) - 2.0 * x[i] + x[i - 1]));
    return m;
}

// The upward zero crossings (interpolated frame) over [from, to).
std::vector<double> upCrossings(const std::vector<float>& x, int from, int to) {
    std::vector<double> c;
    for (int i = std::max(from, 1); i < to && i < static_cast<int>(x.size()); ++i)
        if (x[i - 1] < 0.0f && x[i] >= 0.0f) c.push_back(i - 1 + (-x[i - 1]) / (x[i] - x[i - 1]));
    return c;
}

// Each period's frequency (Hz) from 30 ms to 250 ms: lowest and highest.
void periodRange(const std::vector<float>& x, double& lo, double& hi) {
    const auto c = upCrossings(x, kSecond * 30 / 1000, kSecond / 4);
    lo = 1e9;
    hi = 0.0;
    for (size_t i = 1; i < c.size(); ++i) {
        const double hz = kSecond / (c[i] - c[i - 1]);
        lo = std::min(lo, hz);
        hi = std::max(hi, hz);
    }
}

// How long the attack's high « tac » lasts (ms): from the hit to the end of the last half-period shorter
// than that of twice the tune.
double attackMs(const std::vector<float>& x, float tune) {
    double last = 0.0, prev = 0.0;  // the sine starts at the hit, rising from zero
    for (int i = 1; i < kSecond / 10; ++i) {
        if ((x[i - 1] < 0.0f) != (x[i] < 0.0f)) {
            const double at = i - 1 + x[i - 1] / (x[i - 1] - x[i]);
            if (prev >= 0.0 && (at - prev) < kSecond / (4.0 * tune)) last = at;
            prev = at;
        }
    }
    return last * 1000.0 / kSecond;
}

// 8 x windowed-sinc true peak.
double truePeak(const std::vector<float>& x) {
    double m = 0.0;
    constexpr int K = 16;
    for (size_t n = K; n + K < x.size(); ++n) {
        for (int ph = 0; ph < 8; ++ph) {
            const double t = ph / 8.0;
            double s = 0.0;
            for (int k = -K + 1; k <= K; ++k) {
                const double d = k - t;
                const double w = 0.5 + 0.5 * std::cos(3.14159265358979 * d / K);
                s += x[n + static_cast<size_t>(k)] * (d == 0.0 ? 1.0 : std::sin(3.14159265358979 * d) / (3.14159265358979 * d)) * w;
            }
            m = std::max(m, std::fabs(s));
        }
    }
    return m;
}

// The energy over 8 kHz against the whole (dB): an 8th-order Butterworth high-pass.
double airDb(const std::vector<float>& x) {
    const double qs[4] = {0.5098, 0.6013, 0.9000, 2.5629};
    std::vector<double> y(x.begin(), x.end());
    const double w = 2.0 * 3.14159265358979 * 8000.0 / kSecond, c = std::cos(w), s = std::sin(w);
    for (double q : qs) {
        const double a = s / (2.0 * q), n = 1.0 + a;
        const double b0 = (1 + c) / 2 / n, b1 = -(1 + c) / n, b2 = b0, a1 = -2 * c / n, a2 = (1 - a) / n;
        double z1 = 0.0, z2 = 0.0;
        for (double& v : y) {
            const double o = b0 * v + z1;
            z1 = b1 * v - a1 * o + z2;
            z2 = b2 * v - a2 * o;
            v = o;
        }
    }
    double eh = 0.0, et = 0.0;
    for (size_t i = 0; i < x.size(); ++i) {
        eh += y[i] * y[i];
        et += static_cast<double>(x[i]) * x[i];
    }
    return 10.0 * std::log10(std::max(eh, 1e-30) / std::max(et, 1e-30));
}

// K1: no step after the attack, no pitch still sweeping, no click on a retrigger.
void testPureKickNoOddSound() {
    const auto v0 = renderKick(0.0f, {0});
    const auto v1 = renderKick(1.0f, {0});
    const double step0 = maxStep(v0, kSecond * 3 / 1000, kSecond * 4 / 10) / peakOf(v0);
    const double step1 = maxStep(v1, kSecond * 3 / 1000, kSecond * 4 / 10) / peakOf(v1);
    double lo0, hi0, lo1, hi1;
    periodRange(v0, lo0, hi0);
    periodRange(v1, lo1, hi1);
    // A hit into the previous one's tail (117 ms later), against the same hit alone.
    const int t2 = 5625;
    const auto twice = renderKick(1.0f, {0, t2});
    const auto alone = renderKick(1.0f, {t2});
    const double re = maxStep(twice, t2 - 2, t2 + kSecond * 3 / 1000), ra = maxStep(alone, t2 - 2, t2 + kSecond * 3 / 1000);
    std::printf("  step v0 %.3f v1 %.4f | 30-250 ms v0 %.1f-%.1f Hz v1 %.1f-%.1f Hz | retrigger %.4f alone %.4f\n", step0, step1, lo0,
                hi0, lo1, hi1, re, ra);
    CHECK(step1 < 0.02);         // v0: 0.38 (its half-body attack layer dropped at once)
    CHECK(hi1 - lo1 < 1.0);      // v0: 61 -> 49 Hz
    CHECK(re <= ra * 1.05);      // v0: 1.22 x
}

// K2: as loud as v0 or more, a sharp attack, its fundamental in 45-55 Hz, a true peak under -1 dBTP.
void testPureKickHitsHard() {
    const auto v0 = renderKick(0.0f, {0});
    const auto v1 = renderKick(1.0f, {0});
    const double tp = 20.0 * std::log10(truePeak(v1));
    const double att = attackMs(v1, 49.0f);
    double lo, hi;
    periodRange(v1, lo, hi);
    std::printf("  peak v0 %.3f v1 %.3f | true peak %.2f dBTP | attack %.2f ms | %.1f-%.1f Hz\n", peakOf(v0), peakOf(v1), tp, att, lo, hi);
    CHECK(peakOf(v1) >= peakOf(v0));
    CHECK(tp <= -1.0);
    CHECK(att >= 2.0 && att <= 5.0);
    CHECK(lo >= 45.0 && hi <= 55.0);
    // The pad's Gain scales it (deep house plays it louder), at most twice.
    const auto loud = renderKick(1.0f, {0}, kSecond, 49.0f, -1.0f, 1.5f);
    CHECK(std::fabs(peakOf(loud) / peakOf(v1) - 1.5) < 1e-3);
}

// K3: no fizz over 8 kHz.
void testPureKickNoFizz() {
    const double a0 = airDb(renderKick(0.0f, {0})), a1 = airDb(renderKick(1.0f, {0}));
    const double hot = airDb(renderKick(1.0f, {0}, kSecond, 55.0f, 1.0f));
    std::printf("  over 8 kHz: v0 %.1f dB, v1 %.1f dB (click 1, 55 Hz: %.1f dB)\n", a0, a1, hot);
    CHECK(a1 <= -55.0);   // v0: -33.5 dB
    CHECK(hot <= -50.0);
}

// Version 0 unchanged: the other styles keep their kick (its fingerprint before lot KICK-1).
void testStudioKickV0Unchanged() {
    const auto x = renderKick(0.0f, {0, 5625}, kSecond / 2);
    double e = 0.0, w = 0.0;
    for (size_t i = 0; i < x.size(); ++i) {
        e += static_cast<double>(x[i]) * x[i];
        w += static_cast<double>(x[i]) * static_cast<double>(i % 97);
    }
    std::printf("  v0 fingerprint: energy %.6f weighted %.6f\n", e, w);
    // Recorded after lot KICK-3 (K3-4: the beater's 1 ms rise and the 3 ms tail on a re-hit; before
    // it, energy 3401.742201, weighted -29522.406247: 0.05 % of the energy moved, the same kick;
    // kick3_same_character holds its pitch and tail). Relative, so a last-bit rounding passes.
    CHECK(std::fabs(e / 3400.147627 - 1.0) < 1e-5);
    CHECK(std::fabs(w / -29536.017056 - 1.0) < 1e-4);
}

}  // namespace purekick_tests

#define PS_PUREKICK_TESTS \
    {"purekick_no_odd_sound", purekick_tests::testPureKickNoOddSound}, \
    {"purekick_hits_hard", purekick_tests::testPureKickHitsHard}, \
    {"purekick_no_fizz", purekick_tests::testPureKickNoFizz}, \
    {"purekick_v0_unchanged", purekick_tests::testStudioKickV0Unchanged},
