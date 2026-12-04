// CHARGE-MOTEUR (docs/lots/CHARGE-MOTEUR.md): the heavy styles (Jump up, Dubstep, Techno...) went
// over the phone's callback budget. Most of their effects sit on strips that are silent most of the
// time (a pad between its hits, a layer, a part that waits for its scene) and the engine ran every one
// of them on silence anyway. This test holds the budget: a song whose silent strips carry heavy
// effects (driven, oversampled) and whose idle synths have their drive on costs about what the same
// song costs without them, block by block. Machine-independent: the two are timed side by side.
// Included by engine_tests.cpp (kept apart to ease merging).

namespace charge {

constexpr int kBlock = 192;

void setUpSong(ps::Engine& engine, bool heavy) {
    engine.post({ps::CommandType::SetTempo, 174.0f});
    for (int step = 0; step < 16; step += 4) engine.post({ps::CommandType::SetDrumHit, 1.0f, ps::DrumKit::Kick, step});
    engine.post({ps::CommandType::SetDrumHit, 1.0f, ps::DrumKit::Snare, 4});
    engine.post({ps::CommandType::SetDrumHit, 1.0f, ps::DrumKit::Snare, 12});
    if (heavy) {
        using S = ps::InsertSlot;
        // Every strip but the drums' and the pads' (they carry the beat): 4 heavy effects each, all silent.
        for (int ch = 1; ch < ps::Mixer::kChannels; ++ch) {
            if (ch == ps::Mixer::kMaster || ps::Mixer::isPad(ch)) continue;
            const int types[4] = {S::Saturation, S::DistortionFx, S::ClipperFx, S::Comp};
            for (int k = 0; k < 4; ++k) {
                const int slot = ch * ps::Mixer::kInserts + k;
                engine.post({ps::CommandType::SetInsertType, 0.0f, slot, types[k]});
                engine.post({ps::CommandType::SetInsertParam, 0.8f, slot, 0});
            }
        }
        // Every synth with its drive and its mid layer on, no note played.
        for (int s = 0; s < ps::kSounds; ++s) {
            engine.post({ps::CommandType::SynthParam, 1.0f, (s << 16) | ps::Synth::Drive});
            engine.post({ps::CommandType::SynthParam, 0.5f, (s << 16) | ps::Synth::MidLayer});
        }
    }
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
}

// Seconds per block of `blocks` blocks (the engine already playing).
std::vector<double> timeBlocks(ps::Engine& engine, int blocks) {
    std::vector<float> out(kBlock * kChannels);
    std::vector<double> t(static_cast<size_t>(blocks));
    for (int i = 0; i < blocks; ++i) {
        const auto t0 = std::chrono::steady_clock::now();
        engine.process(nullptr, 0, 0, out.data(), kBlock, kChannels);
        t[static_cast<size_t>(i)] = std::chrono::duration<double>(std::chrono::steady_clock::now() - t0).count();
    }
    return t;
}

void testSilentStripsStayInBudget() {
    ps::Engine light(kRate), heavy(kRate);
    setUpSong(light, false);
    setUpSong(heavy, true);
    // Past the first seconds (the effects' tails settle on silence).
    const int warm = static_cast<int>(3 * kRate) / kBlock, blocks = static_cast<int>(kRate) / kBlock;
    timeBlocks(light, warm);
    timeBlocks(heavy, warm);
    // Three windows, alternated; for each block the quickest of the three (another process only ever
    // slows a block down), as scripts/cpu-bench.sh does.
    std::vector<double> l(static_cast<size_t>(blocks), 1e9), h(static_cast<size_t>(blocks), 1e9);
    for (int run = 0; run < 3; ++run) {
        const auto a = timeBlocks(light, blocks), b = timeBlocks(heavy, blocks);
        for (int i = 0; i < blocks; ++i) {
            l[static_cast<size_t>(i)] = std::min(l[static_cast<size_t>(i)], a[static_cast<size_t>(i)]);
            h[static_cast<size_t>(i)] = std::min(h[static_cast<size_t>(i)], b[static_cast<size_t>(i)]);
        }
    }
    double lSum = 0, hSum = 0, lWorst = 0, hWorst = 0;
    for (int i = 0; i < blocks; ++i) {
        lSum += l[static_cast<size_t>(i)];
        hSum += h[static_cast<size_t>(i)];
        lWorst = std::max(lWorst, l[static_cast<size_t>(i)]);
        hWorst = std::max(hWorst, h[static_cast<size_t>(i)]);
    }
    const double budget = double(kBlock) / kRate;
    std::printf("  silent heavy strips: mean %.1f%% vs %.1f%% of the budget, worst block %.1f%% vs %.1f%% (x%.2f, x%.2f)\n",
                100 * hSum / blocks / budget, 100 * lSum / blocks / budget, 100 * hWorst / budget, 100 * lWorst / budget,
                hSum / lSum, hWorst / lWorst);
    // The silent strips and idle synths cost next to nothing: the song stays in its budget.
    CHECK(hSum < 1.5 * lSum);
    CHECK(hWorst < 2.0 * lWorst + 0.02 * budget);
}

// Waking: the first hit after seconds of silence goes through its strip's effects at once (none of
// it lost to the skipped silence), as when every effect ran on the silence.
void testQuietStripWakesOnItsFirstHit() {
    using S = ps::InsertSlot;
    ps::Engine engine(kRate);
    const int slot = ps::Mixer::kDrums * ps::Mixer::kInserts;
    engine.post({ps::CommandType::SetInsertType, 0.0f, slot, S::ClipperFx});
    engine.post({ps::CommandType::SetTempo, 120.0f});
    std::vector<float> out(kBlock * kChannels);
    for (int i = 0; i < static_cast<int>(3 * kRate) / kBlock; ++i) engine.process(nullptr, 0, 0, out.data(), kBlock, kChannels);
    engine.post({ps::CommandType::SetDrumHit, 1.0f, ps::DrumKit::Kick, 0});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    float peak = 0.0f;
    for (int i = 0; i < static_cast<int>(kRate / 4) / kBlock; ++i) {
        engine.process(nullptr, 0, 0, out.data(), kBlock, kChannels);
        for (float v : out) peak = std::max(peak, std::fabs(v));
    }
    std::printf("  first kick after 3 s of silence through a clipper: peak %.3f\n", peak);
    CHECK(peak > 0.05f);
    CHECK(std::isfinite(peak));
}

}  // namespace charge

#define PS_CHARGE_TESTS                                                         \
    {"charge_silent_strips_stay_in_budget", charge::testSilentStripsStayInBudget}, \
    {"charge_quiet_strip_wakes_on_its_first_hit", charge::testQuietStripWakesOnItsFirstHit},
