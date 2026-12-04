// L13 SON-DSP-A (docs/lots/L13.md): the instruments' and inserts' DSP.
// Included by engine_tests.cpp (kept apart to ease merging).

namespace l13 {

// REV-146 (m7): the kit puts its 808 to sleep 3 s after its last hit (DrumKit kKindMaxSeconds).
// A glide hit after that strikes a new note (full level from its first frame, its click and its
// drop), as a first hit does: it no longer slides up from the level the voice fell asleep at.
void test808WakesFresh() {
    auto render = [](bool slept) {
        ps::DrumKit kit;
        kit.prepare(kRate);
        kit.setKind(0, ps::DrumKit::Bass808);
        kit.setVoiceParam(0, ps::DrumKit::Decay, 2.5f);
        kit.setVoiceParam(0, ps::DrumKit::Glide, 0.08f);
        const int at = slept ? kRate * 4 : 0;
        std::vector<std::tuple<int, int, float, float, int>> hits;
        if (slept) hits.push_back({0, 0, 1.0f, 0.0f, 0});
        hits.push_back({at, 0, 1.0f, 0.0f, slept ? 3840 : 0});
        const auto out = studio_tests::renderMonoKit(kit, at + kRate / 10, hits);
        return std::vector<float>(out.begin() + at, out.end());
    };
    const auto fresh = render(false), woken = render(true);
    auto rms = [](const std::vector<float>& v, int from, int to) {
        double s = 0.0;
        for (int i = from; i < to; ++i) s += static_cast<double>(v[static_cast<size_t>(i)]) * v[static_cast<size_t>(i)];
        return std::sqrt(s / (to - from));
    };
    const double first = rms(woken, 0, 48) / std::max(1e-9, rms(fresh, 0, 48));
    const double body = rms(woken, 0, 4800) / std::max(1e-9, rms(fresh, 0, 4800));
    std::printf("  808 woken after 4 s / first hit: first ms %.3f, first 100 ms %.3f\n", first, body);
    CHECK(first > 0.9 && first < 1.1);
    CHECK(body > 0.95 && body < 1.05);
}

// REV-138 (m1, m2): with « Volume constant », turning the drive up no longer dips the level first
// (the compensation glides with the drive, it used to jump to its end at once).
void testSaturatorCompensationGlides() {
    ps::Saturator sat;
    sat.prepare(static_cast<float>(kRate));
    sat.setParam(1, 1.0f);   // tone open
    sat.setParam(2, 1.0f);   // all wet
    sat.setParam(3, 0.7f);   // level 1
    sat.setParam(4, 1.0f);   // compensation on
    sat.setParam(0, 0.05f);  // a light drive
    constexpr int kWin = 48;  // one period of 1 kHz
    std::vector<float> l(kWin), r(kWin);
    int t = 0;
    auto window = [&]() {
        for (int i = 0; i < kWin; ++i, ++t) l[static_cast<size_t>(i)] = r[static_cast<size_t>(i)] = 0.25f * std::sin(2.0f * 3.14159265f * 1000.0f * t / kRate);
        sat.process(l.data(), r.data(), kWin);
        double s = 0.0;
        for (float v : l) s += static_cast<double>(v) * v;
        return 10.0 * std::log10(s / kWin + 1e-20);
    };
    for (int k = 0; k < 200; ++k) window();
    double prev = window(), worst = 0.0;
    sat.setParam(0, 1.0f);  // the drive up
    for (int k = 0; k < 200; ++k) {
        const double db = window();
        worst = std::max(worst, std::fabs(db - prev));
        prev = db;
    }
    std::printf("  largest level step between 1 ms windows while the drive glides: %.3f dB\n", worst);
    CHECK(worst < 0.25);
}


// Review of REV-146: a track never puts its 808 to sleep, so a key pressed while another has been
// held for 3.2 s still slides (legato), quietly from where the note was: no new strike.
void testTrack808HeldKeyStillSlides() {
    ps::Track808 t;
    t.prepare(kRate);
    const int at = kRate * 32 / 10;
    std::vector<float> out(static_cast<size_t>(at + kRate / 10), 0.0f);
    t.noteOn(36, 1.0f, 0);
    t.render(out.data(), at);
    t.noteOn(43, 1.0f, 0);
    t.render(out.data() + at, kRate / 10);
    ps::Track808 f;
    f.prepare(kRate);
    std::vector<float> fresh(static_cast<size_t>(kRate / 10), 0.0f);
    f.noteOn(43, 1.0f, 0);
    f.render(fresh.data(), kRate / 10);
    double a = 0.0, b = 0.0;
    for (int i = 0; i < 48; ++i) {
        a += static_cast<double>(out[static_cast<size_t>(at + i)]) * out[static_cast<size_t>(at + i)];
        b += static_cast<double>(fresh[static_cast<size_t>(i)]) * fresh[static_cast<size_t>(i)];
    }
    const double ratio = std::sqrt(a / std::max(1e-20, b));
    std::printf("  track 808, key pressed after 3.2 s held / a fresh strike, first ms: %.3f\n", ratio);
    CHECK(ratio < 0.5);
}

}  // namespace l13

#define PS_L13_TESTS \
    {"l13_808_wakes_fresh", l13::test808WakesFresh}, \
    {"l13_saturator_compensation_glides", l13::testSaturatorCompensationGlides}, \
    {"l13_track808_held_key_still_slides", l13::testTrack808HeldKeyStillSlides},
