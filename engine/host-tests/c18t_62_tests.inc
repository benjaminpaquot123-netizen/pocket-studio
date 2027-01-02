// Lot C18T-62 (docs/lots, C18-rythme-338): a layer added to a trimmed pad is another sound, heard whole.
// Included by studio_tests.inc; played by testPadLayers.

namespace studio_tests {

// The frames a hit of [velocity] sounds on pad 3, whose own sound is trimmed to a quarter.
int framesHeard(ps::Sampler& sampler, float velocity) {
    std::vector<float> l(256), r(256);
    int heard = 0;
    sampler.trigger(3, velocity, 0);
    for (int block = 0; block < 60; ++block) {
        std::fill(l.begin(), l.end(), 0.0f);
        std::fill(r.begin(), r.end(), 0.0f);
        sampler.render(l.data(), r.data(), 256);
        for (float x : l) heard += std::fabs(x) > 1e-7f ? 1 : 0;
    }
    return heard;
}

void testLayersOfATrimmedPad() {
    auto tone = [](int frames) {
        std::vector<float> x(static_cast<size_t>(frames), 0.5f);
        return ps::Sample::create(x.data(), static_cast<int64_t>(x.size()), 1, kRate, kRate);
    };
    auto near = [](int heard, int wanted) { return std::abs(heard - wanted) <= 16; };
    for (const bool reverse : {false, true}) {
        ps::Sampler sampler;
        sampler.prepare(kRate);
        ps::Sample* base = tone(4800);
        base->retain();  // the pad's sound again as layer 0, as the app installs it (PadSamples.pushPads)
        sampler.install(3, base);
        sampler.installLayer(3, 0, 0, 63, base);
        sampler.installLayer(3, 1, 64, 126, tone(2400));
        sampler.installLayer(3, 2, 127, 127, tone(9600));
        sampler.setParam(3, ps::Sampler::Reverse, reverse ? 1.0f : 0.0f);
        // Untrimmed: each sound whole.
        CHECK(near(framesHeard(sampler, 0.3f), 4800));
        CHECK(near(framesHeard(sampler, 0.8f), 2400));
        // Trimmed after the layers came: the marks cut the pad's own sound, never the layers.
        sampler.setParam(3, ps::Sampler::Start, 0.5f);
        sampler.setParam(3, ps::Sampler::End, 0.75f);
        CHECK(near(framesHeard(sampler, 0.3f), 1200));
        CHECK(near(framesHeard(sampler, 0.8f), 2400));
        CHECK(near(framesHeard(sampler, 1.0f), 9600));
    }
}

}  // namespace studio_tests
