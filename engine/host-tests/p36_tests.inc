// Lot P-36: throws, brakes, swing, tempo changes and effect knobs of the engine. One test per defect of the card.

namespace p36 {

constexpr int kRate = 48000;
using C = ps::CommandType;

/** Renders [frames] and returns the output, stereo interleaved. */
std::vector<float> renderOut(ps::Engine& engine, int frames, int block = 256) {
    std::vector<float> out(static_cast<size_t>(frames) * 2, 0.0f);
    for (int done = 0; done < frames; done += block) {
        engine.process(nullptr, 0, 0, out.data() + done * 2, std::min(block, frames - done), 2);
    }
    return out;
}

/** The loudest sample of [v] between two samples. */
float peakOf(const std::vector<float>& v, size_t from = 0, size_t to = SIZE_MAX) {
    float p = 0.0f;
    for (size_t i = from; i < std::min(to, v.size()); ++i) p = std::max(p, std::fabs(v[i]));
    return p;
}

/** The biggest difference between two neighbours of a mono sound, between two frames. */
float jumpIn(const std::vector<float>& l, int from, int to) {
    float p = 0.0f;
    for (int i = std::max(1, from); i < std::min(to, static_cast<int>(l.size())); ++i) {
        p = std::max(p, std::fabs(l[static_cast<size_t>(i)] - l[static_cast<size_t>(i) - 1]));
    }
    return p;
}

/** The left channel of [v]. */
std::vector<float> leftOf(const std::vector<float>& v) {
    std::vector<float> l(v.size() / 2);
    for (size_t i = 0; i < l.size(); ++i) l[i] = v[i * 2];
    return l;
}

void softTone(ps::Engine& engine) {
    using P = ps::Synth;
    const std::pair<int, float> set[] = {{P::Osc1Wave, 0.0f}, {P::Osc2Wave, 0.0f}, {P::OscMix, 0.0f}, {P::SubLevel, 0.0f}, {P::NoiseLevel, 0.0f},
        {P::Cutoff, 1.0f}, {P::Resonance, 0.0f}, {P::FilterEnvAmount, 0.0f}, {P::AmpAttack, 0.0f}, {P::AmpSustain, 1.0f}, {P::AmpRelease, 0.0f},
        {P::Lfo1ToPitch, 0.0f}, {P::Lfo2ToCutoff, 0.0f}};
    for (const auto& [param, value] : set) engine.post({C::SynthParam, value, param});
}

/** S-82-2. A held note keeps its pitch while the sample's root note is changed; the next note takes it. */
void testHeldNoteKeepsItsPitchWhenTheRootMoves() {
    std::vector<float> d(static_cast<size_t>(kRate) * 4);
    for (size_t i = 0; i < d.size(); ++i) d[i] = 0.5f * std::sin(6.2831853f * 220.0f * static_cast<float>(i) / kRate);
    ps::SampleInstrument s;
    s.prepare(kRate);
    s.install(ps::Sample::create(d.data(), static_cast<int>(d.size()), 1, kRate, kRate));
    const auto hertz = [&] {
        std::vector<float> out(9600);
        for (int i = 0; i < 9600; i += 64) s.render(out.data() + i, 64);
        int up = 0;
        for (size_t i = 1; i < out.size(); ++i) up += out[i - 1] <= 0.0f && out[i] > 0.0f;
        return up * 5;
    };
    s.setParam(ps::SampleInstrument::Root, 60.0f);
    s.noteOn(60, 1.0f, 0);
    const int before = hertz();
    s.setParam(ps::SampleInstrument::Root, 48.0f);
    const int held = hertz();
    s.noteOff(60, 0);
    hertz();
    s.noteOn(60, 1.0f, 0);
    const int next = hertz();
    std::printf("  root 60: %d Hz; root moved to 48: held note %d Hz, next note %d Hz\n", before, held, next);
    // Glide: the note held, the root moved, then another key slides to its own pitch with the new root.
    s.noteOff(60, 0);
    hertz();
    s.setParam(ps::SampleInstrument::Root, 60.0f);
    s.setParam(ps::SampleInstrument::Glide, 0.02f);
    s.noteOn(60, 1.0f, 0);
    hertz();
    s.setParam(ps::SampleInstrument::Root, 48.0f);
    const int slid = hertz();
    s.noteOn(48, 1.0f, 0);
    hertz();
    const int down = hertz();
    std::printf("  glide: held note %d Hz, the next key slides to %d Hz\n", slid, down);
    CHECK(std::abs(slid - 220) <= 5);
    CHECK(std::abs(down - 220) <= 5);
    CHECK(std::abs(before - 220) <= 5);
    CHECK(std::abs(held - before) <= 5);
    CHECK(std::abs(next - 440) <= 5);
}

}  // namespace p36

#define PS_P36_TESTS \
    {"p36_held_note_keeps_its_pitch_when_the_root_moves", p36::testHeldNoteKeepsItsPitchWhenTheRootMoves}, \

