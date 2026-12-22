// CHERCHE-18, zone « moteur »: one red test per defect (docs/audits/ultra/cherche-18/moteur.md).
// Included by cherche18_moteur_main.cpp only: engine_tests.cpp is not touched.

namespace cherche18 {

constexpr int kRate = 48000;

/** Renders [frames] and returns the output, stereo interleaved. */
std::vector<float> renderOut(ps::Engine& engine, int frames, int block = 256) {
    std::vector<float> out(static_cast<size_t>(frames) * 2, 0.0f);
    for (int done = 0; done < frames; done += block) {
        engine.process(nullptr, 0, 0, out.data() + done * 2, std::min(block, frames - done), 2);
    }
    return out;
}

float peakOf(const std::vector<float>& v, size_t from = 0, size_t to = SIZE_MAX) {
    float p = 0.0f;
    for (size_t i = from; i < std::min(to, v.size()); ++i) p = std::max(p, std::fabs(v[i]));
    return p;
}

/** Biggest jump between two neighbouring samples of the left channel. */
float biggestStep(const std::vector<float>& v, size_t fromFrame, size_t toFrame) {
    float p = 0.0f;
    for (size_t i = std::max<size_t>(1, fromFrame); i < std::min(toFrame, v.size() / 2); ++i) {
        p = std::max(p, std::fabs(v[i * 2] - v[(i - 1) * 2]));
    }
    return p;
}

/** A track removed then given back (undo, another project) must not play the end of its old note. */
void testTrackGivenBackIsSilent() {
    ps::Engine engine;
    engine.prepare(kRate);
    engine.post({ps::CommandType::SetTrackOn, 1.0f, 1});
    engine.post({ps::CommandType::SynthNoteOn, 0.9f, 60 | (1 << 16)});
    const float playing = peakOf(renderOut(engine, kRate / 2));
    engine.post({ps::CommandType::SetTrackOn, 0.0f, 1});
    const auto cut = renderOut(engine, 5 * kRate);
    const float gone = peakOf(cut, static_cast<size_t>(4 * kRate * 2));
    engine.post({ps::CommandType::SetTrackOn, 1.0f, 1});
    const float ghost = peakOf(renderOut(engine, kRate));
    std::printf("  playing %.4f, removed %.5f, given back %.4f\n", playing, gone, ghost);
    CHECK(playing > 0.02f);
    CHECK(gone < 1e-4f);
    CHECK(ghost < 1e-3f);
}

/** A pump that « reacts to the grid's hits » starts with the kick heard, also when that kick is shifted by hand. */
void testPumpStartsWithTheShiftedKick() {
    // 120 BPM: step 8 is at 48000 frames. The level just before and just after the kick HEARD.
    auto duckingAround = [](float shiftMs, float& before, float& after) {
        ps::Engine engine(kRate);
        const int slot = 2 * ps::Mixer::kInserts;
        engine.post({ps::CommandType::SetDrumHit, 1.0f, 0, 8});
        engine.post({ps::CommandType::SetDrumStepOffset, shiftMs, 0, 8});
        engine.post({ps::CommandType::SetChannelMute, 1.0f, 0});
        engine.post({ps::CommandType::SetInsertType, 0.0f, slot, ps::InsertSlot::Pump});
        engine.post({ps::CommandType::SetInsertParam, 1.0f, slot, 0});
        engine.post({ps::CommandType::SynthNoteOn, 0.8f, 57});
        renderOut(engine, kRate / 2);
        engine.post({ps::CommandType::SetTransport, 1.0f, 0});
        const auto out = renderOut(engine, kRate * 2);
        const int kick = kRate + static_cast<int>(shiftMs * 48.0f);
        auto rms = [&](int from, int len) {
            double sum = 0.0;
            for (int i = from; i < from + len; ++i) sum += double(out[static_cast<size_t>(i) * 2]) * out[static_cast<size_t>(i) * 2];
            return static_cast<float>(std::sqrt(sum / len));
        };
        before = rms(kick - 1200, 960);  // 25..5 ms before the kick
        after = rms(kick + 240, 960);    // 5..25 ms after it
    };
    for (const float shift : {0.0f, 40.0f, -40.0f}) {
        float before = 0.0f, after = 0.0f;
        duckingAround(shift, before, after);
        std::printf("  kick shifted %+.0f ms: before it %.4f, on it %.4f\n", shift, before, after);
        CHECK(after < before * 0.4f);
    }
}

}  // namespace cherche18

#define PS_CHERCHE18_TESTS \
    {"track_given_back_is_silent", cherche18::testTrackGivenBackIsSilent}, \
    {"pump_starts_with_the_shifted_kick", cherche18::testPumpStartsWithTheShiftedKick},
