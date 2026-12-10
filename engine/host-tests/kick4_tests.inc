// Lot KICK-4 (the kicks kick-dry still found « suspect » after lot KICK-3). Measured as
// scripts/bench/kick_dry.py measures them (the kick alone, full velocity, no effect):
//  - K4-2: a recorded kick whose sound stops abruptly inside its file (drum and bass' pack kick: -37 dB
//    then silence 200 ms in) no longer stops dead: its end fades;
//  - K4-3: a recorded kick whose file ends loud (-24 dB: hard techno's pack kick) fades to silence
//    (the 30 ms fade of lot KICK-3 still left a -43 dB step);
//  - K4-4: the hard kick (hard techno, industrial techno, acidcore) gets the same 1 ms rise as the
//    other modes: no click on its very first sample;
//  - the kicks already clean do not change: fingerprints taken before this lot (the hard kick after
//    its first millisecond, the only part K4-4 changes).
// K4-1 (the free kicks' and deep house's levels) is project-model's (DrumFeelTest).
// Included by engine_tests.cpp after kick3_tests.inc (uses its helpers).

namespace kick4_tests {

using kick3_tests::kRate;

std::vector<float> renderKit(int kind, float tune, float drive, float version, float click,
                             const std::vector<int>& hits, int frames) {
    ps::DrumKit kit;
    kit.prepare(kRate);
    kit.setVersion(3);
    kit.setKind(0, kind);
    kit.setVoiceParam(0, ps::DrumKit::Tune, tune);
    if (drive >= 0.0f) kit.setVoiceParam(0, ps::DrumKit::Drive, drive);
    if (version >= 0.0f) kit.setVoiceParam(0, ps::DrumKit::Version, version);
    if (click >= 0.0f) kit.setVoiceParam(0, ps::DrumKit::Click, click);
    std::vector<float> out(static_cast<size_t>(frames), 0.0f);
    size_t next = 0;
    for (int at = 0; at < frames; at += 96) {
        const int n = std::min(96, frames - at);
        while (next < hits.size() && hits[next] < at + n) { kit.trigger(0, 1.0f, hits[next] - at); ++next; }
        kit.render(out.data() + at, n);
    }
    return out;
}

// A recorded sound played alone on a pad, as the meter plays a pack kick (release 3 ms as the app sends).
std::vector<float> renderSample(const std::vector<float>& in, int frames) {
    ps::Sample* s = ps::Sample::create(in.data(), static_cast<int>(in.size()), 1, kRate, kRate);
    CHECK(s != nullptr);
    std::vector<float> l(static_cast<size_t>(frames), 0.0f), r(static_cast<size_t>(frames), 0.0f);
    if (!s) return l;
    auto sampler = std::make_unique<ps::Sampler>();
    sampler->prepare(kRate);
    sampler->install(0, s);
    sampler->setParam(0, ps::Sampler::Release, 0.003f);
    for (int at = 0; at < frames; at += 96) {
        if (at == 0) sampler->trigger(0, 1.0f, 0);
        sampler->render(l.data() + at, r.data() + at, std::min(96, frames - at));
    }
    return l;
}

// A 55 Hz kick body decaying from 0.9 to [endDb] at frame [cutAt], then [afterDb] until [len].
std::vector<float> decaying(int len, int cutAt, double endDb, double afterDb) {
    std::vector<float> in(static_cast<size_t>(len), 0.0f);
    const double k = std::log(std::pow(10.0, endDb / 20.0)) / cutAt;
    const double after = 0.9 * std::pow(10.0, afterDb / 20.0);
    for (int i = 0; i < len; ++i) {
        const double a = i < cutAt ? 0.9 * std::exp(k * i) : after;
        in[i] = static_cast<float>(a * std::sin(2.0 * M_PI * 55.0 * i / kRate));
    }
    return in;
}

// A fingerprint as purekick_v0_unchanged's: the energy, a weighted sum and the energy of the last
// quarter (where an end fade would show), compared relatively so that a last-bit rounding passes.
struct Print { double e = 0.0, w = 0.0, late = 0.0; };
Print print(const std::vector<float>& x, int from, int to) {
    Print p;
    const int lateFrom = from + (to - from) * 3 / 4;
    for (int i = from; i < to; ++i) {
        const double v = x[i];
        p.e += v * v;
        p.w += v * static_cast<double>(i % 97);
        if (i >= lateFrom) p.late += v * v;
    }
    return p;
}

// K4-4: the hard kick's beater rises over 1 ms as in the other modes. Measured on every hit: the
// largest kink (second difference over the hit's peak) in its first 0.25 ms against the one at 1 ms,
// once the beater is fully up (before: 0.10 against 0.12, the noise at full level from the first sample).
void testHardAttackRises() {
    const struct { const char* name; float tune, drive; } cases[] = {
        {"hard techno (kick_06)", 46.249302f, 0.7f},
        {"industrial (kick_09)", 48.999428f, 0.7f},
        {"acidcore (kick_14)", 46.249302f, 0.9f},
    };
    const int q = kRate / 4000;  // 0.25 ms
    for (const auto& c : cases) {
        const auto hits = kick3_tests::meterHits(150);
        const int frames = hits.back() + kRate;
        const auto x = renderKit(ps::DrumKit::KickHard, c.tune, c.drive, -1.0f, -1.0f, hits, frames);
        double worst = 0.0, step = 0.0;
        for (size_t i = 0; i < hits.size(); ++i) {
            const int h = hits[i], end = i + 1 < hits.size() ? hits[i + 1] : frames;
            const double pk = kick3_tests::peakIn(x, h, end);
            const double early = kick3_tests::maxD2(x, h, h + q) / pk;
            const double up = kick3_tests::maxD2(x, h + 4 * q, h + 5 * q) / pk;
            worst = std::max(worst, early / up);
            step = std::max(step, kick3_tests::startStep(x, h, end));
        }
        std::printf("  %-22s first 0.25 ms / at 1 ms %.3f (limit 0.50) | start step %.3f (limit 0.20)\n", c.name,
                    worst, step);
        CHECK(worst < 0.50);
        CHECK(step < 0.20);
    }
}

// K4-2: a sound that stops abruptly inside its file (-37 dB, then -94 dB): its end fades.
void testInternalCutFades() {
    const int len = kRate;  // a 1 s file, its sound gone after 200 ms
    const auto in = decaying(len, kRate / 5, -37.0, -94.0);
    const auto l = renderSample(in, kRate * 3 / 2);
    const double drop = kick3_tests::tailDropDb(l, 0, static_cast<int>(l.size()));
    const double tail = kick3_tests::tailMs(l, 0, static_cast<int>(l.size()));
    std::printf("  internal cut: drop %.1f dB (limit 30) | -40 dB at %.1f ms\n", drop, tail);
    CHECK(drop < 30.0);
    CHECK(tail > 150.0);  // the body is kept: the fade is only its last moment
}

// K4-3: a file that ends loud (-24 dB, 400 ms): it fades to silence, no step left.
void testLoudEndFades() {
    const int len = kRate * 2 / 5;
    const auto in = decaying(len, len, -24.0, -24.0);
    const auto l = renderSample(in, kRate);
    const double drop = kick3_tests::tailDropDb(l, 0, kRate);
    const double tail = kick3_tests::tailMs(l, 0, kRate);
    std::printf("  loud end: drop %.1f dB (limit 30) | -40 dB at %.1f ms\n", drop, tail);
    CHECK(drop < 30.0);
    CHECK(tail > 300.0);
}

// The kicks already clean keep their sound (fingerprints taken before this lot).
void testCleanUnchanged() {
    const auto hits = kick3_tests::meterHits(132);
    const int frames = hits.back() + kRate;
    const auto hard = renderKit(ps::DrumKit::KickHard, 46.249302f, 0.7f, -1.0f, -1.0f, hits, frames);
    const auto pure = renderKit(ps::DrumKit::KickStudio, 51.913086f, -1.0f, 1.0f, -1.0f, hits, frames);
    const auto v0 = renderKit(ps::DrumKit::KickStudio, 55.0f, -1.0f, -1.0f, -1.0f, hits, frames);
    // A recorded kick that dies out inside its file (-80 dB) and one that ends at -60 dB.
    const auto quiet = renderSample(decaying(kRate / 2, kRate / 2, -80.0, -80.0), kRate);
    const auto soft = renderSample(decaying(kRate / 2, kRate * 2 / 5, -60.0, -120.0), kRate);
    // The hard kick from its second millisecond on, hit by hit (K4-4 changes only the first one).
    std::vector<float> hardLater(hard);
    for (int h : hits)
        for (int i = h; i < h + kRate / 1000; ++i) hardLater[i] = 0.0f;
    const struct { const char* name; Print got, want; } cases[] = {
        {"hard kick after 1 ms", print(hardLater, 0, frames), {9351.786799, -4331.348745, 1216.04676}},
        {"pure kick", print(pure, 0, frames), {13950.494782, 17274.970757, 1808.17733}},
        {"studio kick v0", print(v0, 0, frames), {14054.747455, -131612.308560, 1889.69996}},
        {"sample to -80 dB", print(quiet, 0, kRate / 2), {526.172647, 5985.245136, 0.000544568715}},
        {"sample ending -60 dB", print(soft, 0, kRate / 2), {561.442903, 5981.475338, 0.000840287846}},
    };
    for (const auto& c : cases) {
        std::printf("  %-22s energy %.6f weighted %.6f late %.9g\n", c.name, c.got.e, c.got.w, c.got.late);
        CHECK(std::fabs(c.got.e / c.want.e - 1.0) < 1e-5);
        CHECK(std::fabs(c.got.w / c.want.w - 1.0) < 1e-4);
        CHECK(std::fabs(c.got.late / c.want.late - 1.0) < 1e-4);
    }
}

}  // namespace kick4_tests

#define PS_KICK4_TESTS \
    {"kick4_hard_attack_rises", kick4_tests::testHardAttackRises}, \
    {"kick4_internal_cut_fades", kick4_tests::testInternalCutFades}, \
    {"kick4_loud_end_fades", kick4_tests::testLoudEndFades}, \
    {"kick4_clean_unchanged", kick4_tests::testCleanUnchanged},
