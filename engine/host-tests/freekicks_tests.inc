// The free (CC0) recorded kicks built into the engine (docs/audits/ultra/KICKS-LIBRES.md): the
// files decode, the KickSample pad plays them without bounce, with at least the studio kick's punch
// in each style that switched to them, retriggers without a click and without allocating.
// Included by engine_tests.cpp (kept apart to ease merging).

namespace freekicks_tests {

using studio_tests::allFinite;
using studio_tests::peakOf;
using studio_tests::renderMonoKit;

// The styles that play a free kick (StudioDrums.FREE_KICKS): the file and its pad gain (linear).
struct StyleKick {
    const char* style;
    int id;
    float gain;
};
const StyleKick kStyles[] = {
    {"acid_techno", ps::freekicks::X0xProc1, 0.767f},   // -2.3 dB
    {"detroit", ps::freekicks::SdbKit, 0.767f},         // -2.3 dB
    {"dnb", ps::freekicks::X0xProc1, 0.822f},           // -1.7 dB
    {"dubstep", ps::freekicks::X0xProc1, 0.724f},       // -2.8 dB
    {"minimal", ps::freekicks::SdbKit, 0.822f},         // -1.7 dB
    {"retro_techno", ps::freekicks::SdbKit, 0.944f},    // -0.5 dB
    {"trance", ps::freekicks::X0xProc1, 0.851f},        // -1.4 dB
    {"jungle", ps::freekicks::BdAda, 1.33f},            // +2.5 dB (over 0 dBFS: the master limits it)
    {"jump_up", ps::freekicks::X0xProc1, 1.0f},         //  0 dB
};

std::vector<float> renderFree(int id, float gain, float pitch, int frames, const std::vector<std::tuple<int, int, float, float, int>>& hits) {
    ps::DrumKit kit;
    kit.prepare(kRate);
    kit.setVersion(3);
    kit.setKind(0, ps::DrumKit::KickSample);
    kit.setVoiceParam(0, ps::DrumKit::Sample, static_cast<float>(id));
    kit.setVoiceParam(0, ps::DrumKit::Pitch, pitch);
    kit.setVoiceParam(0, ps::DrumKit::Gain, gain);
    return renderMonoKit(kit, frames, hits);
}

// The kit v3's studio kick on the same pad (the kick these styles played before).
std::vector<float> renderStudio(int frames) {
    ps::DrumKit kit;
    kit.prepare(kRate);
    kit.setVersion(3);
    kit.setKind(0, ps::DrumKit::KickStudio);
    return renderMonoKit(kit, frames, {{0, 0, 1.0f, 0.0f, 0}});
}

// The « coup »: the level (dB RMS) of the 40 ms after the hit.
double punchDb(const std::vector<float>& x, size_t at = 0) {
    const size_t n = static_cast<size_t>(kRate) * 40 / 1000;
    double e = 0.0;
    for (size_t i = at; i < at + n && i < x.size(); ++i) e += static_cast<double>(x[i]) * x[i];
    return 10.0 * std::log10(std::max(e / static_cast<double>(n), 1e-30));
}

// The « rebond » (KICKS-LIBRES.md § 3): on the energy envelope in 40 ms windows from the loudest
// one on, the largest rise (dB) above the lowest window so far while within 30 dB of the peak.
double bounceDb(const std::vector<float>& x) {
    const size_t w = static_cast<size_t>(kRate) * 40 / 1000;
    std::vector<double> env;
    for (size_t at = 0; at + w <= x.size(); at += w / 4) {
        double e = 0.0;
        for (size_t i = at; i < at + w; ++i) e += static_cast<double>(x[i]) * x[i];
        env.push_back(10.0 * std::log10(std::max(e / static_cast<double>(w), 1e-30)));
    }
    size_t top = 0;
    for (size_t i = 1; i < env.size(); ++i) if (env[i] > env[top]) top = i;
    double low = env[top], rise = 0.0;
    for (size_t i = top + 1; i < env.size() && env[i] > env[top] - 30.0; ++i) {
        low = std::min(low, env[i]);
        rise = std::max(rise, env[i] - low);
    }
    return rise;
}

// The three files decode at 48 kHz mono, their lengths as on disk, peak at 0 dBFS.
void testFreeKicksDecode() {
    const int frames[ps::freekicks::kCount] = {16702, 9425, 4886};
    for (int id = 0; id < ps::freekicks::kCount; ++id) {
        const auto t = ps::freekicks::get(id);
        CHECK(t.data != nullptr);
        CHECK(t.frames == frames[id]);
        float peak = 0.0f;
        bool finite = true;
        for (int i = 0; i < t.frames; ++i) {
            peak = std::max(peak, std::fabs(t.data[i]));
            finite = finite && std::isfinite(t.data[i]);
        }
        CHECK(finite);
        CHECK(peak > 0.9f && peak <= 1.0f);
    }
    CHECK(ps::freekicks::get(-1).data == nullptr);
    CHECK(ps::freekicks::get(ps::freekicks::kCount).frames == 0);
}

// No kick the styles play rises again after its hit (< 1 dB), the studio kicks included.
void testStudioKickNoBounce() {
    for (int kind : {ps::DrumKit::KickStudio, ps::DrumKit::KickHard}) {
        ps::DrumKit kit;
        kit.prepare(kRate);
        kit.setKind(0, kind);
        const double b = bounceDb(renderMonoKit(kit, kRate, {{0, 0, 1.0f, 0.0f, 0}}));
        std::printf("  %s kick: bounce %.2f dB\n", kind == ps::DrumKit::KickStudio ? "studio" : "hard", b);
        CHECK(b < 1.0);
    }
    for (const auto& s : kStyles) {
        for (float pitch : {-3.0f, 0.0f, 3.0f}) {
            const auto x = renderFree(s.id, s.gain, pitch, kRate, {{0, 0, 1.0f, 0.0f, 0}});
            const double b = bounceDb(x);
            if (pitch == 0.0f) std::printf("  %s: bounce %.2f dB\n", s.style, b);
            CHECK(allFinite(x));
            CHECK(b < 1.0);
        }
    }
}

// Each switched style's free kick hits at least as hard as the studio kick it replaces at equal
// level (KICKS-LIBRES.md § 3: both kicks at the same RMS over 250 ms, the free one's 40 ms after the
// hit, within 0.5 dB: « de peu », not proven). Alone, the kick's shape; that it stands out more in
// the song is the song bench's punch criterion (ps_measure --punch). Peaks at its gain (the file at
// 0 dBFS; jungle's 1.33 over it, the master's limiter after), stops after its file.
double levelDb(const std::vector<float>& x, size_t ms) {
    const size_t n = static_cast<size_t>(kRate) * ms / 1000;
    double e = 0.0;
    for (size_t i = 0; i < n && i < x.size(); ++i) e += static_cast<double>(x[i]) * x[i];
    return 10.0 * std::log10(std::max(e / static_cast<double>(n), 1e-30));
}

void testFreeKickPunch() {
    const auto studio = renderStudio(kRate);
    const double before = punchDb(studio) - levelDb(studio, 250);
    for (const auto& s : kStyles) {
        const auto x = renderFree(s.id, s.gain, 0.0f, kRate, {{0, 0, 1.0f, 0.0f, 0}});
        const double after = punchDb(x) - levelDb(x, 250);
        std::printf("  %s: punch at equal level %+.1f -> %+.1f dB, peak %.2f\n", s.style, before, after, peakOf(x));
        CHECK(after >= before - 0.5);
        CHECK(peakOf(x) < s.gain + 1e-4f);
        const int frames = ps::freekicks::get(s.id).frames;
        CHECK(peakOf(x, static_cast<size_t>(frames) + 1) == 0.0f);
    }
    // The pad's settings: a softer hit is quieter, the gain scales it, the pitch shortens or lengthens it.
    const auto full = renderFree(ps::freekicks::X0xProc1, 1.0f, 0.0f, kRate, {{0, 0, 1.0f, 0.0f, 0}});
    const auto soft = renderFree(ps::freekicks::X0xProc1, 1.0f, 0.0f, kRate, {{0, 0, 0.3f, 0.0f, 0}});
    const auto half = renderFree(ps::freekicks::X0xProc1, 0.5f, 0.0f, kRate, {{0, 0, 1.0f, 0.0f, 0}});
    CHECK(peakOf(soft) < 0.7f * peakOf(full));
    CHECK(std::fabs(peakOf(half) - 0.5f * peakOf(full)) < 0.01f);
    const auto up = renderFree(ps::freekicks::X0xProc1, 1.0f, 12.0f, kRate, {{0, 0, 1.0f, 0.0f, 0}});
    CHECK(studio_tests::lengthTo(up, -60.0) < studio_tests::lengthTo(full, -60.0) * 0.6);
}

// A hit while the kick still sounds: the old one fades out over 2 ms (no step, no doubled peak),
// the new one starts from the file's start; no allocation while playing; a change of kind stops it.
void testFreeKickRetrigger() {
    const int at = kRate * 50 / 1000;
    const auto one = renderFree(ps::freekicks::X0xProc1, 1.0f, 0.0f, kRate / 2, {{0, 0, 1.0f, 0.0f, 0}});
    const auto two = renderFree(ps::freekicks::X0xProc1, 1.0f, 0.0f, kRate / 2, {{0, 0, 1.0f, 0.0f, 0}, {at, 0, 1.0f, 0.0f, 0}});
    CHECK(allFinite(two));
    CHECK(peakOf(two) < 1.2f * peakOf(one));
    float stepOne = 0.0f, stepTwo = 0.0f;
    for (size_t i = 1; i < 480; ++i) stepOne = std::max(stepOne, std::fabs(one[i] - one[i - 1]));
    for (size_t i = static_cast<size_t>(at); i < static_cast<size_t>(at) + 480; ++i) stepTwo = std::max(stepTwo, std::fabs(two[i] - two[i - 1]));
    std::printf("  retrigger: largest step %.3f (a lone hit's attack %.3f)\n", stepTwo, stepOne);
    CHECK(stepTwo < 1.5f * stepOne);
    // After the crossfade the second hit is the first one again.
    double diff = 0.0;
    for (size_t i = 200; i < 4800; ++i) diff = std::max(diff, static_cast<double>(std::fabs(two[static_cast<size_t>(at) + i] - one[i])));
    CHECK(diff < 1e-4);
#ifdef PS_COUNT_ALLOCATIONS
    {
        ps::DrumKit kit;
        kit.prepare(kRate);
        kit.setKind(0, ps::DrumKit::KickSample);
        std::vector<float> buf(192);
        g_allocations = 0;
        g_countAllocations = true;
        for (int b = 0; b < 500; ++b) {
            if (b % 7 == 0) kit.trigger(0, 1.0f, b % 192);
            if (b % 50 == 0) kit.setVoiceParam(0, ps::DrumKit::Sample, static_cast<float>((b / 50) % 3));
            kit.render(buf.data(), 192);
        }
        g_countAllocations = false;
        CHECK(g_allocations.load() == 0);
    }
#endif
    {
        ps::DrumKit kit;
        kit.prepare(kRate);
        kit.setKind(0, ps::DrumKit::KickSample);
        std::vector<float> buf(4800, 0.0f);
        kit.trigger(0, 1.0f, 0);
        kit.render(buf.data(), 192);
        kit.setKind(0, ps::DrumKit::KickStudio);
        std::fill(buf.begin(), buf.end(), 0.0f);
        kit.render(buf.data(), 4800);
        CHECK(peakOf(buf) == 0.0f);
    }
    // A change of kind resets the recorded kick's settings: a pad switched to it again plays the
    // defaults (x0xproc1, pitch 0, gain 1), never another style's file or gain; a second prepare()
    // keeps the decoded tables.
    {
        ps::DrumKit kit;
        kit.prepare(kRate);
        kit.setKind(0, ps::DrumKit::KickSample);
        kit.setVoiceParam(0, ps::DrumKit::Sample, 2.0f);
        kit.setVoiceParam(0, ps::DrumKit::Pitch, -3.0f);
        kit.setVoiceParam(0, ps::DrumKit::Gain, 1.33f);
        kit.setKind(0, ps::DrumKit::KickStudio);
        kit.setKind(0, ps::DrumKit::KickSample);
        CHECK(kit.voiceParam(0, ps::DrumKit::Sample) == 0.0f);
        CHECK(kit.voiceParam(0, ps::DrumKit::Pitch) == 0.0f);
        CHECK(kit.voiceParam(0, ps::DrumKit::Gain) == 1.0f);
        kit.prepare(kRate);
        std::vector<float> buf(4800, 0.0f);
        kit.trigger(0, 1.0f, 0);
        kit.render(buf.data(), 4800);
        CHECK(peakOf(buf) > 0.9f);
    }
    // Out-of-range settings are clamped: an unknown file plays the last one, never reads outside.
    {
        const auto x = renderFree(99, 9.0f, 99.0f, kRate / 2, {{0, 0, 1.0f, 0.0f, 0}});
        CHECK(allFinite(x));
        CHECK(peakOf(x) < 2.0f);
    }
}

}  // namespace freekicks_tests

#define PS_FREEKICKS_TESTS \
    {"free_kicks_decode", freekicks_tests::testFreeKicksDecode}, \
    {"studio_kick_no_bounce", freekicks_tests::testStudioKickNoBounce}, \
    {"free_kick_punch", freekicks_tests::testFreeKickPunch}, \
    {"free_kick_retrigger", freekicks_tests::testFreeKickRetrigger},
