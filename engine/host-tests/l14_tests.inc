// L14 SON-DSP-B (docs/lots/L14.md): the engine's DSP, second batch.
// Included by engine_tests.cpp (kept apart to ease merging).

namespace l14 {

// REV-32: a voice struck again while it still rings at another pan glides there (about 2 ms), its
// tail does not jump from one side to the other.
void testRetriggerGlidesPan() {
    ps::DrumKit kit;
    kit.prepare(kRate);
    constexpr int frames = 9600, again = 4800;
    std::vector<float> l(frames, 0.0f), r(frames, 0.0f);
    for (int pos = 0; pos < frames; pos += 256) {
        const int n = std::min(256, frames - pos);
        if (pos == 0) kit.trigger(ps::DrumKit::Snare, 1.0f, 0, -1.0f);
        if (again >= pos && again < pos + n) kit.trigger(ps::DrumKit::Snare, 1.0f, again - pos, 1.0f);
        kit.render(l.data() + pos, r.data() + pos, n);
    }
    float before = 0.0f, glide = 0.0f, after = 0.0f;
    for (int i = again - 48; i < again; ++i) before = std::max(before, std::fabs(l[size_t(i)]));
    for (int i = again; i < again + 24; ++i) glide = std::max(glide, std::fabs(l[size_t(i)]));
    for (int i = again + 480; i < frames; ++i) after = std::max(after, std::fabs(l[size_t(i)]));
    std::printf("  snare tail on the left %.4f, left during the pan glide %.4f, left 10 ms on %.6f\n",
                double(before), double(glide), double(after));
    CHECK(before > 1e-3f);        // it still rang on the left
    CHECK(glide > 0.05f * before); // no jump to silence on that side
    CHECK(after < 1e-6f);         // then on the right only
}

// REV-64: two hits of one voice in one render (a roll with swing, MIDI notes grouped in a block)
// both play, at their own frames, in either order: the same as when they fall in separate renders.
std::vector<float> twoHits(bool oneBlock, bool reversed) {
    ps::DrumKit kit;
    kit.prepare(kRate);
    std::vector<float> out(4096, 0.0f);
    if (oneBlock) {
        if (reversed) {
            kit.trigger(ps::DrumKit::Kick, 0.5f, 100);
            kit.trigger(ps::DrumKit::Kick, 1.0f, 10);
        } else {
            kit.trigger(ps::DrumKit::Kick, 1.0f, 10);
            kit.trigger(ps::DrumKit::Kick, 0.5f, 100);
        }
        kit.render(out.data(), 256);
    } else {
        kit.trigger(ps::DrumKit::Kick, 1.0f, 10);
        kit.render(out.data(), 100);
        kit.trigger(ps::DrumKit::Kick, 0.5f, 0);
        kit.render(out.data() + 100, 156);
    }
    kit.render(out.data() + 256, 4096 - 256);
    return out;
}

void testTwoHitsInOneBlock() {
    const auto ref = twoHits(false, false);
    for (bool reversed : {false, true}) {
        const auto got = twoHits(true, reversed);
        float worst = 0.0f;
        for (size_t i = 0; i < ref.size(); ++i) worst = std::max(worst, std::fabs(got[i] - ref[i]));
        std::printf("  two kicks in one block (%s): worst gap to separate blocks %.6f\n", reversed ? "reversed" : "in order",
                    double(worst));
        CHECK(worst < 1e-5f);
    }
}

// REV-70: the chopper's sixteenths follow the song's swing (the second of each pair starts late).
void testChopperFollowsSwing() {
    ps::Chopper c;
    c.prepare(float(kRate));
    c.setParam(0, 0.0f);  // x.x.
    c.setParam(1, 1.0f);  // full depth
    c.setParam(2, 0.0f);  // 1 ms smoothing
    c.setStepFrames(1000.0);
    c.setSwing(0.5);      // the off sixteenth starts at 1500 instead of 1000
    c.beat(0);
    std::vector<float> l(4000, 1.0f), r(4000, 1.0f);
    c.process(l.data(), r.data(), 4000);
    std::printf("  chopper with swing: 1400 %.3f, 1900 %.3f, 3400 %.3f, 3900 %.3f\n", double(l[1400]), double(l[1900]),
                double(l[3400]), double(l[3900]));
    CHECK(l[1400] > 0.9f);  // still the first sixteenth (on)
    CHECK(l[1900] < 0.1f);  // the swung one (off)
    CHECK(l[3400] > 0.9f);
    CHECK(l[3900] < 0.1f);

    // Through the mixer: the song's swing reaches the slot's chopper.
    ps::Mixer mixer;
    mixer.prepare(kRate);
    mixer.setLimiter(false);
    mixer.setStepFrames(1000.0);
    mixer.setSwing(0.5);
    mixer.setInsertType(2, 0, ps::InsertSlot::ChopperFx);
    mixer.setInsertParam(2, 0, 1, 1.0f);
    mixer.setInsertParam(2, 0, 2, 0.0f);
    std::vector<float> ones(2000, 0.5f), out(4000);
    const float* chans[ps::Mixer::kChannels] = {};
    chans[2] = ones.data();
    mixer.sidechainEvent(0, false, true);
    mixer.process(chans, nullptr, out.data(), 2000, 2);
    const float on = std::fabs(out[2 * 1400]), off = std::fabs(out[2 * 1900]);
    std::printf("  mixer chopper with swing: 1400 %.3f, 1900 %.3f\n", double(on), double(off));
    CHECK(on > 0.05f);
    CHECK(off < 0.2f * on);
}

// REV-78: a jump from the low-pass side to the high-pass side of the XY filter fades the low-pass
// out at its own cutoff (10 ms), not at the high-pass's: a tone both pass does not dip.
void testXyFilterKeepsCutoffWhileFading() {
    ps::PerformanceFx fx;
    fx.prepare(kRate);
    constexpr float hz = 8000.0f;
    std::vector<float> l(48), r(48);
    int64_t frame = 0;
    auto block = [&]() {
        for (int i = 0; i < 48; ++i) l[size_t(i)] = r[size_t(i)] = 0.5f * float(std::sin(2 * M_PI * hz * double(frame + i) / kRate));
        fx.process(l.data(), r.data(), 48);
        frame += 48;
        double s = 0.0;
        for (float v : l) s += double(v) * v;
        return std::sqrt(s / 48.0);
    };
    fx.setParam(ps::PerformanceFx::Filter, 0.45f);  // low-pass around 11 kHz: the tone passes
    double steady = 0.0;
    for (int b = 0; b < 100; ++b) steady = block();
    fx.setParam(ps::PerformanceFx::Filter, 0.95f);  // high-pass around 3.6 kHz: it passes too
    double lowest = steady;
    for (int b = 0; b < 40; ++b) lowest = std::min(lowest, block());
    std::printf("  8 kHz through the XY filter: steady %.3f, lowest 1 ms during the side switch %.3f\n", steady, lowest);
    CHECK(lowest > 0.7 * steady);
}

// REV-160 (engine part): a track's layers count in the sidechain key set on that track.
void testSidechainKeyHearsLayers() {
    ps::Mixer mixer;
    mixer.prepare(kRate);
    mixer.setLimiter(false);
    mixer.setSidechainKey(2);  // track 1's strip
    mixer.setGroupMember(1, true);
    mixer.setGroupDuck(0, 1.0f);
    std::vector<float> pad(256, 0.3f), layer(256, 0.0f), out(512);
    for (size_t i = 0; i < layer.size(); ++i) layer[i] = (i / 24) % 2 ? 0.9f : -0.9f;
    float lowest = 1.0f;
    for (int b = 0; b < 40; ++b) {
        const float* chans[ps::Mixer::kChannels] = {};
        chans[1] = pad.data();
        chans[ps::Mixer::layerChannel(0, 0)] = layer.data();
        mixer.process(chans, nullptr, out.data(), 256, 2);
        lowest = std::min(lowest, mixer.groupDucker().gain());
    }
    std::printf("  group duck keyed by a track that only plays on a layer: lowest gain %.3f\n", double(lowest));
    CHECK(lowest < 0.5f);
}

// REV-33: the sweep filter has no internal drive: it stays linear at any level and resonance
// (ten times the input, ten times the output) and finite.
void testSweepFilterLinear() {
    auto run = [](float amp) {
        ps::SweepFilter f;
        f.prepare(float(kRate));
        f.setParam(0, 0.4f);
        f.setParam(1, 0.95f);
        std::vector<float> l(4800), r(4800);
        uint32_t s = 12345u;
        for (size_t i = 0; i < l.size(); ++i) {
            s = s * 1664525u + 1013904223u;
            l[i] = r[i] = amp * (float(s >> 8) / float(1u << 24) * 2.0f - 1.0f);
        }
        f.process(l.data(), r.data(), int(l.size()));
        return l;
    };
    const auto low = run(0.1f), high = run(1.0f);
    float worst = 0.0f;
    bool finite = true;
    for (size_t i = 0; i < low.size(); ++i) {
        finite = finite && std::isfinite(high[i]);
        worst = std::max(worst, std::fabs(high[i] - 10.0f * low[i]));
    }
    std::printf("  sweep filter at 1.0 vs 10 x at 0.1: worst gap %.6f\n", double(worst));
    CHECK(finite);
    CHECK(worst < 1e-3f);
}

}  // namespace l14

#define PS_L14_TESTS \
    {"l14_retrigger_glides_pan", l14::testRetriggerGlidesPan}, \
    {"l14_two_hits_in_one_block", l14::testTwoHitsInOneBlock}, \
    {"l14_chopper_follows_swing", l14::testChopperFollowsSwing}, \
    {"l14_xy_filter_keeps_cutoff_while_fading", l14::testXyFilterKeepsCutoffWhileFading}, \
    {"l14_sidechain_key_hears_layers", l14::testSidechainKeyHearsLayers}, \
    {"l14_sweep_filter_linear", l14::testSweepFilterLinear},
