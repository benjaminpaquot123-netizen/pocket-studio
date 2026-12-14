// L10 MOTEUR-CHARGE-RESTES (docs/lots/L10.md): the tests the reviews asked for and never got.
// REV-141 (the master chain allocates nothing while its gain glides to a new target), REV-142 (the
// kit version table: v1, v2 and v3 set the hats and kicks they promise, whatever the order),
// REV-174 (the widener's spread turned off then on again starts from silence; a live render in mix
// version 3 keeps its fader after the chain, sample for sample, under unity).
// Included by engine_tests.cpp (kept apart to ease merging).

namespace l10 {

using studio_tests::lengthTo;
using studio_tests::airDb;
using studio_tests::renderMonoKit;

// REV-141: the master chain glides to a new loudness target (the gain ramp the panel shows) without
// a single allocation, block after block, whatever the mode and the block size.
void testMasterChainRampAllocatesNothing() {
    for (auto mode : {ps::MasterChain::Mode::Song, ps::MasterChain::Mode::Drop}) {
        ps::MasterChain chain;
        chain.prepare(kRate);
        chain.setMode(mode);
        chain.setLimiter(true);
        chain.setDriveAllowed(true);
        chain.setTarget(-14.0f);
        std::vector<float> l(1024), r(1024), click(1024, 0.0f);
        uint32_t seed = 777u;
        auto fill = [&](int n, float level) {
            for (int i = 0; i < n; ++i) {
                seed = seed * 1664525u + 1013904223u;
                const float noise = (static_cast<float>(seed >> 8) / 16777216.0f - 0.5f) * level;
                l[size_t(i)] = noise;
                r[size_t(i)] = -noise;
            }
        };
        // Warm-up: a second at the first target.
        for (int pos = 0; pos < kRate; pos += 192) {
            fill(192, 0.3f);
            chain.process(l.data(), r.data(), click.data(), 192);
        }
        const float before = chain.driveDb();
        g_allocations = 0;
        g_countAllocations = true;
        chain.setTarget(-8.0f);  // louder: the gain glides up
        int pos = 0;
        for (int block : {96, 192, 256, 1024, 480}) {
            for (int k = 0; k < kRate / 4; k += block, pos += block) {
                fill(block, 0.3f);
                chain.process(l.data(), r.data(), click.data(), block);
            }
        }
        chain.setTarget(-16.0f);  // quieter: the gain glides down
        for (int k = 0; k < kRate; k += 192) {
            fill(192, 0.3f);
            chain.process(l.data(), r.data(), nullptr, 192);
        }
        g_countAllocations = false;
        const float after = chain.driveDb();
        std::printf("  master chain ramp (mode %d): drive %+.2f dB -> %+.2f dB, %d allocations\n",
                    static_cast<int>(mode), before, after, static_cast<int>(g_allocations.load()));
        CHECK(g_allocations.load() == 0);
        CHECK(std::isfinite(after));
        CHECK(before != after);  // the gain did move: the test watched a ramp
    }
}

// REV-142: the kit version table. Kit v1's hats are the old ones (closed hat a short tick, both
// band-passed low), kit v2's ring and are bright, kit v3 keeps v2's hats and swaps its two kicks for
// the studio ones. Going through the versions in any order lands on the same kit as a fresh one.
void testKitVersionTable() {
    auto voiceOf = [](std::initializer_list<int> path, int voice) {
        ps::DrumKit kit;
        kit.prepare(kRate);
        for (int v : path) kit.setVersion(v);
        return renderMonoKit(kit, kRate / 2, {{0, voice, 1.0f, 0.0f, 0}});
    };
    const int voices[] = {ps::DrumKit::Kick, ps::DrumKit::Kick2, ps::DrumKit::ClosedHat, ps::DrumKit::OpenHat, ps::DrumKit::Clap};
    for (int target = 1; target <= 3; ++target) {
        for (int voice : voices) {
            const auto fresh = voiceOf({target}, voice);
            for (auto path : {std::vector<int>{3, 1, target}, std::vector<int>{2, 3, target}, std::vector<int>{1, 2, 3, 2, 1, target}}) {
                ps::DrumKit kit;
                kit.prepare(kRate);
                for (int v : path) kit.setVersion(v);
                const auto x = renderMonoKit(kit, kRate / 2, {{0, voice, 1.0f, 0.0f, 0}});
                double diff = 0.0;
                for (size_t i = 0; i < x.size(); ++i) diff = std::max(diff, std::fabs(double(x[i]) - fresh[i]));
                if (diff != 0.0) std::printf("  kit v%d voice %d through another version: diff %.6f\n", target, voice, diff);
                CHECK(diff == 0.0);
            }
        }
    }
    // The hats of the table.
    const auto closed1 = voiceOf({1}, ps::DrumKit::ClosedHat), closed2 = voiceOf({2}, ps::DrumKit::ClosedHat);
    const auto open1 = voiceOf({1}, ps::DrumKit::OpenHat), open2 = voiceOf({2}, ps::DrumKit::OpenHat);
    const int len1 = lengthTo(closed1, -40.0), len2 = lengthTo(closed2, -40.0);
    const double air1 = airDb(closed1, 6000.0f), air2 = airDb(closed2, 6000.0f);
    const double oair1 = airDb(open1, 6000.0f), oair2 = airDb(open2, 6000.0f);
    std::printf("  closed hat to -40 dB: v1 %.1f ms, v2 %.1f ms; air above 6 kHz: closed v1 %+.1f v2 %+.1f, open v1 %+.1f v2 %+.1f dB\n",
                1000.0 * len1 / kRate, 1000.0 * len2 / kRate, air1, air2, oair1, oair2);
    CHECK(len2 > len1 * 3 / 2);  // v2's closed hat rings (decay 0.55 against v1's 0.25)
    CHECK(air2 > air1 + 3.0);    // and is bright (tone 0.9 against 0.6)
    CHECK(oair2 > oair1 + 3.0);
    // Kit v3 keeps v2's ringing, bright hats (its own, brighter still: testKitV3) and changes its kicks.
    {
        const auto closed3 = voiceOf({3}, ps::DrumKit::ClosedHat);
        CHECK(lengthTo(closed3, -40.0) > len1 * 3 / 2);
        CHECK(airDb(closed3, 6000.0f) >= air2 - 0.5);
        const auto kick2 = voiceOf({2}, ps::DrumKit::Kick), kick3 = voiceOf({3}, ps::DrumKit::Kick);
        double kd = 0.0;
        for (size_t i = 0; i < kick3.size(); ++i) kd = std::max(kd, std::fabs(double(kick3[i]) - kick2[i]));
        CHECK(kd > 0.05);
        // Kick 1 and kick 2 of kit v3 are two different studio kicks (the hard one is the second).
        const auto hard3 = voiceOf({3}, ps::DrumKit::Kick2);
        double hd = 0.0;
        for (size_t i = 0; i < hard3.size(); ++i) hd = std::max(hd, std::fabs(double(hard3[i]) - kick3[i]));
        CHECK(hd > 0.05);
    }
}

// REV-174 (1): the widener's spread turned off, then on again (knob, automation), starts from
// silence: on a silent input it gives exact silence, nothing of the sound it spread before.
void testSpreadOffThenOn() {
    std::vector<float> l, r;
    s7_tests::monoSound(l, r, kRate / 2);
    ps::InsertSlot fx;
    fx.prepare(kRate);
    fx.setType(ps::InsertSlot::WidenerFx);
    fx.setParam(2, 1.0f);
    s7_tests::runSlot(fx, l, r, 192);  // spreading a sound: its line is full
    fx.setParam(2, 0.0f);
    std::vector<float> zl(4 * 192, 0.0f), zr(4 * 192, 0.0f);
    s7_tests::runSlot(fx, zl, zr, 192);  // off: one block fades it out, then it rests
    fx.setParam(2, 1.0f);
    std::vector<float> ql(4800, 0.0f), qr(4800, 0.0f);
    s7_tests::runSlot(fx, ql, qr, 192);  // on again, on silence
    double e = 0.0;
    for (size_t i = 0; i < ql.size(); ++i) e += std::fabs(double(ql[i])) + std::fabs(double(qr[i]));
    std::printf("  spread off then on again over silence: energy %.9f\n", e);
    CHECK(e == 0.0);
    // And on sound again, it spreads (the line refills).
    s7_tests::monoSound(l, r, kRate / 4);
    s7_tests::runSlot(fx, l, r, 192);
    double side = 0.0;
    for (size_t i = l.size() / 2; i < l.size(); ++i) side += std::fabs(double(l[i]) - r[i]);
    CHECK(side > 1.0);
}

// REV-174 (2): in mix version 3 (songs made before S7) the live master fader stays after the chain:
// under unity, the live render is the unity render times the fader, sample for sample (the chain sees
// the same music: its drive and limiter do not move with the fader).
void testV3FaderAfterChainBitExact() {
    float faderNow = 0.0f;
    auto run = [&faderNow](float faderSetting) {
        ps::Engine e(kRate);
        e.post({ps::CommandType::SetMixVersion, 3.0f});
        e.post({ps::CommandType::SetMaster, -14.0f, 4});  // a loudness target: the drive works
        e.post({ps::CommandType::SetTempo, 128.0f});
        for (int step = 0; step < 16; step += 4) e.post({ps::CommandType::SetDrumHit, 1.0f, ps::DrumKit::Kick, step});
        e.post({ps::CommandType::SetDrumHit, 1.0f, ps::DrumKit::Snare, 4});
        e.post({ps::CommandType::SetDrumHit, 1.0f, ps::DrumKit::Snare, 12});
        e.post({ps::CommandType::SetChannelVolume, faderSetting, ps::Mixer::kMaster});
        render(e, kRate / 2, 192);  // the fader glides to its target (10 ms) and settles
        faderNow = e.mixer().masterFaderNow();
        e.post({ps::CommandType::SetTransport, 1.0f, 0});
        auto out = render(e, kRate * 2, 192);
        CHECK(e.mixer().masterFaderNow() == faderNow);  // settled: the same gain all along
        return out;
    };
    const auto unity = run(0.8f);
    const auto under = run(0.4f);  // (0.4 / 0.8)^2: about 0.25 (the smoother settles within a few ulps of it)
    double peak = 0.0, diff = 0.0;
    for (size_t i = 0; i < unity.size(); ++i) {
        peak = std::max(peak, std::fabs(double(unity[i])));
        diff = std::max(diff, std::fabs(double(under[i]) - double(unity[i] * faderNow)));
    }
    std::printf("  mix v3, live fader %.7f: peak at unity %.3f, worst difference to unity x fader: %.9f\n", faderNow, peak, diff);
    CHECK(std::fabs(faderNow - 0.25f) < 1e-4f);
    CHECK(peak > 0.1);
    CHECK(diff == 0.0);
}

// REV-45 (measure): the original kit (v1) and the original acid line, as an old project plays them
// (the engine's defaults: no target, the limiter on). The review of 2026-10-20 measured the limiter
// at about 8 dB of work; the gain staging since then (strips, master chain) must keep it far under.
// The work is read as the limiter takes it: the same render with the limiter off, its RMS over the loud
// bars against the limited one. Measured 2026-12-04: 3.3 dB of RMS, the peaks at +6.9 dBFS before the
// limiter (about 8 dB on the hits, as the review said): still there. Lowering it changes the level of
// every old project (DECISIONS 2026-10-20): left to a decision; this guard keeps it from growing.
void testOriginalKitAcidLimiterWork() {
    auto run = [](bool limiter, float& lossOut) {
        ps::Engine e(kRate);
        e.post({ps::CommandType::SetMaster, limiter ? 1.0f : 0.0f, 1});
        e.post({ps::CommandType::SetTempo, 125.0f});
        for (int step = 0; step < 16; ++step) {
            if (step % 4 == 0) e.post({ps::CommandType::SetDrumHit, 1.0f, ps::DrumKit::Kick, step});
            if (step % 2 == 0) e.post({ps::CommandType::SetDrumHit, 0.8f, ps::DrumKit::ClosedHat, step});
            if (step % 8 == 4) e.post({ps::CommandType::SetDrumHit, 1.0f, ps::DrumKit::Snare, step});
            const int n = (step * 7) % 12;
            ps::AcidStep a{n, 0, step % 4 == 2, step % 5 == 0, true};
            e.post({ps::CommandType::SetAcidStep, 0.0f, step, a.pack()});
        }
        e.post({ps::CommandType::SetTransport, 1.0f, 0});
        const auto out = render(e, kRate * 8, 192);
        lossOut = e.mixer().masterChain().lossDb();
        return out;
    };
    float lossOn = 0.0f, lossOff = 0.0f;
    const auto on = run(true, lossOn), off = run(false, lossOff);
    double eOn = 0.0, eOff = 0.0, peakOff = 0.0, peakOn = 0.0;
    for (size_t i = on.size() / 4; i < on.size(); ++i) {
        eOn += double(on[i]) * on[i];
        eOff += double(off[i]) * off[i];
        peakOff = std::max(peakOff, std::fabs(double(off[i])));
        peakOn = std::max(peakOn, std::fabs(double(on[i])));
    }
    const double work = 10.0 * std::log10(eOff / eOn);
    std::printf("  original kit + acid: limiter work %.2f dB (RMS without / with), peak without %.2f (%+.1f dBFS), with %.2f; chain loss %.2f\n",
                work, peakOff, 20.0 * std::log10(peakOff), peakOn, double(lossOn));
    CHECK(work < 3.8);
}

}  // namespace l10

#define PS_L10_TESTS \
    {"l10_master_chain_ramp_allocates_nothing", l10::testMasterChainRampAllocatesNothing}, \
    {"l10_kit_version_table", l10::testKitVersionTable}, \
    {"l10_spread_off_then_on", l10::testSpreadOffThenOn}, \
    {"l10_v3_fader_after_chain_bit_exact", l10::testV3FaderAfterChainBitExact}, \
    {"l10_original_kit_acid_limiter_work", l10::testOriginalKitAcidLimiterWork},
