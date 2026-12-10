// Lot KICK-3, K3-4 (the kicks Benjamin kept as « suspects » on the page « Kicks par style »): they
// become clean without changing their character. Measured as scripts/bench/kick_dry.py measures them
// (the kick alone, at full velocity, no effect):
//  - the studio kick v0 (house, acid house, UK garage, disco, minimal, speed garage, trap, drill,
//    phonk, jersey club): no click on its very first sample (its beater noise started at full level);
//  - afro house's studio kick (click 0.25): no click when it is hit again into its own tail (v0
//    restarted its phase and level at once);
//  - a recorded kick whose file ends while still audible (drum and bass, jump up, hard techno): its
//    end fades instead of being cut;
//  - each of them keeps its pitch and its tail length within 5 % of what it was before this lot.
// Replaces purekick_v0_unchanged's fingerprint (the v0 kick's exact samples before lot KICK-1): the
// declicks change samples by design; the character checks below take its place.
// Included by engine_tests.cpp (kept apart to ease merging).

namespace kick3_tests {

constexpr int kRate = 48000;

struct KickCase {
    const char* name;
    float tune, decay, click;  // decay / click < 0: the kit's default
    int bpm;
    double f0Before, tailMsBefore;  // measured on the code before lot KICK-3
};

// The meter's hits: four slow ones (every 0.5 s), then four at the style's tempo from 3 s.
std::vector<int> meterHits(int bpm) {
    std::vector<int> hits;
    for (int i = 0; i < 4; ++i) hits.push_back(i * kRate / 2);
    const double step = 60.0 / bpm * kRate;
    for (int i = 0; i < 4; ++i) hits.push_back(3 * kRate + static_cast<int>(i * step + 0.5));
    return hits;
}

std::vector<float> renderStudio(const KickCase& c, const std::vector<int>& hits, int frames) {
    ps::DrumKit kit;
    kit.prepare(kRate);
    kit.setVersion(3);
    kit.setKind(0, ps::DrumKit::KickStudio);
    kit.setVoiceParam(0, ps::DrumKit::Tune, c.tune);
    if (c.decay >= 0.0f) kit.setVoiceParam(0, ps::DrumKit::Decay, c.decay);
    if (c.click >= 0.0f) kit.setVoiceParam(0, ps::DrumKit::Click, c.click);
    std::vector<float> out(static_cast<size_t>(frames), 0.0f);
    size_t next = 0;
    for (int at = 0; at < frames; at += 96) {
        const int n = std::min(96, frames - at);
        while (next < hits.size() && hits[next] < at + n) { kit.trigger(0, 1.0f, hits[next] - at); ++next; }
        kit.render(out.data() + at, n);
    }
    return out;
}

double peakIn(const std::vector<float>& x, int from, int to) {
    double m = 0.0;
    for (int i = from; i < to; ++i) m = std::max(m, std::fabs(static_cast<double>(x[i])));
    return m + 1e-12;
}

double maxD2(const std::vector<float>& x, int from, int to) {
    double m = 0.0;
    for (int i = std::max(from, 1); i < to && i + 1 < static_cast<int>(x.size()); ++i)
        m = std::max(m, std::fabs(static_cast<double>(x[i + 1]) - 2.0 * x[i] + x[i - 1]));
    return m;
}

// The meter's « start_click »: the very first sample's jump, over the hit's peak.
double startStep(const std::vector<float>& x, int h, int end) {
    const double before = h > 0 ? x[h - 1] : 0.0;
    return std::fabs(x[h] - before) / peakIn(x, h, end);
}

// The meter's « onset »: the largest kink from 2 frames before the hit to 3 ms after it.
double onset(const std::vector<float>& x, int h, int end) {
    return maxD2(x, h - 1, h + kRate * 3 / 1000) / peakIn(x, h, end);
}

// The fundamental from 60 to 100 ms (upward zero crossings), as the meter's f0.
double f0Of(const std::vector<float>& x, int h) {
    std::vector<double> c;
    for (int i = h + kRate * 60 / 1000; i < h + kRate / 10; ++i)
        if (x[i - 1] < 0.0f && x[i] >= 0.0f) c.push_back(i - 1 + (-x[i - 1]) / (x[i] - x[i - 1]));
    if (c.size() < 2) return 0.0;
    return kRate * (c.size() - 1) / (c.back() - c.front());
}

// The tail's length (ms): the last frame of the hit at or above -40 dB of its peak.
double tailMs(const std::vector<float>& x, int h, int end) {
    const double floor = peakIn(x, h, end) * 0.01;
    int last = h;
    for (int i = h; i < end; ++i)
        if (std::fabs(x[i]) >= floor) last = i;
    return (last - h) * 1000.0 / kRate;
}

// The meter's « tail_cut »: the largest drop (dB) between neighbouring 5 ms windows, from a level
// above -45 dB of the hit's peak.
double tailDropDb(const std::vector<float>& x, int h, int end) {
    const int w = kRate / 200;
    const double pk = peakIn(x, h, end);
    double worst = 0.0, prev = -1.0;
    for (int at = h + kRate / 50; at < end - w; at += w) {
        double e = 0.0;
        for (int i = at; i < at + w; ++i) e += static_cast<double>(x[i]) * x[i];
        const double rms = std::sqrt(e / w) + 1e-12;
        if (prev > pk * std::pow(10.0, -45.0 / 20.0)) worst = std::max(worst, 20.0 * std::log10(prev / rms));
        prev = rms;
    }
    return worst;
}

const KickCase kCases[] = {
    {"house (kick_16)", 55.0f, -1.0f, -1.0f, 132, 58.905, 330.4},
    {"minimal (kick_25)", 48.999428f, -1.0f, -1.0f, 130, 52.783, 327.2},
    {"afro house (kick_27)", 61.735413f, -1.0f, 0.25f, 122, 66.953, 328.8},
    {"trap (kick_31)", 43.65353f, 0.2f, -1.0f, 140, 47.609, 260.1},
    {"drill (kick_32)", 48.999428f, 0.2f, -1.0f, 142, 52.783, 265.5},
};

// No click on the very first sample (the meter's limit: 0.30; before: 0.30 to 0.34). What is left
// after the beater's 1 ms rise (0.11 to 0.16) is the driven body's own first rise, the attack itself.
void testNoStartClick() {
    for (const auto& c : kCases) {
        const auto hits = meterHits(c.bpm);
        const int frames = hits.back() + kRate * 3 / 2;
        const auto x = renderStudio(c, hits, frames);
        const double s = startStep(x, 0, hits[1]);
        std::printf("  %-22s start step %.3f\n", c.name, s);
        CHECK(s < 0.20);
    }
}

// No click on a hit into the previous one's tail (the meter: a re-hit's onset over 2 x the first's).
void testNoRehitClick() {
    for (const auto& c : kCases) {
        const auto hits = meterHits(c.bpm);
        const int frames = hits.back() + kRate * 3 / 2;
        const auto x = renderStudio(c, hits, frames);
        const double first = onset(x, hits[0], hits[1]);
        double worst = 0.0;
        for (size_t i = 1; i < hits.size(); ++i) {
            const int end = i + 1 < hits.size() ? hits[i + 1] : frames;
            worst = std::max(worst, onset(x, hits[i], end));
        }
        std::printf("  %-22s onset first %.3f re-hit %.3f\n", c.name, first, worst);
        CHECK(worst <= 0.08 || worst <= 2.0 * first);
    }
}

// Same character: the pitch and the tail length within 5 % of before.
void testSameCharacter() {
    for (const auto& c : kCases) {
        const auto hits = meterHits(c.bpm);
        const int frames = hits.back() + kRate * 3 / 2;
        const auto x = renderStudio(c, hits, frames);
        const double f0 = f0Of(x, hits[0]);
        const double tail = tailMs(x, hits[0], hits[1]);
        std::printf("  %-22s f0 %.3f Hz (before %.3f) tail %.1f ms (before %.1f)\n", c.name, f0, c.f0Before, tail,
                    c.tailMsBefore);
        CHECK(std::fabs(f0 / c.f0Before - 1.0) < 0.05);
        CHECK(c.tailMsBefore <= 0.0 || std::fabs(tail / c.tailMsBefore - 1.0) < 0.05);
    }
}

// A recorded kick whose file ends while still audible (-25 dB): its end fades instead of being cut.
void testSampleEndFades() {
    const int len = kRate * 3 / 10;  // 300 ms, falling to -25 dB at its last frame
    std::vector<float> in(static_cast<size_t>(len));
    const double k = std::log(std::pow(10.0, -25.0 / 20.0)) / len;
    for (int i = 0; i < len; ++i) in[i] = static_cast<float>(0.9 * std::exp(k * i) * std::sin(2.0 * M_PI * 55.0 * i / kRate));
    ps::Sample* s = ps::Sample::create(in.data(), len, 1, kRate, kRate);
    CHECK(s != nullptr);
    if (!s) return;
    auto sampler = std::make_unique<ps::Sampler>();
    sampler->prepare(kRate);
    sampler->install(0, s);
    // The app sends every pad its release, the default one included (PadSample.release = 0.003).
    sampler->setParam(0, ps::Sampler::Release, 0.003f);
    const int frames = kRate;
    std::vector<float> l(static_cast<size_t>(frames), 0.0f), r(static_cast<size_t>(frames), 0.0f);
    for (int at = 0; at < frames; at += 96) {
        if (at == 0) sampler->trigger(0, 1.0f, 0);
        sampler->render(l.data() + at, r.data() + at, std::min(96, frames - at));
    }
    const double drop = tailDropDb(l, 0, frames);
    const double tail = tailMs(l, 0, frames);
    std::printf("  sample end: drop %.1f dB (limit 30) | -40 dB at %.1f ms\n", drop, tail);
    CHECK(drop < 30.0);
    CHECK(tail > 300.0 * 0.95 - 50.0);  // the fade stays at the very end of the file
}

}  // namespace kick3_tests

#define PS_KICK3_TESTS \
    {"kick3_no_start_click", kick3_tests::testNoStartClick}, \
    {"kick3_no_rehit_click", kick3_tests::testNoRehitClick}, \
    {"kick3_same_character", kick3_tests::testSameCharacter}, \
    {"kick3_sample_end_fades", kick3_tests::testSampleEndFades},
