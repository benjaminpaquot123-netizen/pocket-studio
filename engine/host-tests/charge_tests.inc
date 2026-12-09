// CHARGE-MOTEUR (docs/lots/CHARGE-MOTEUR.md): the heavy styles (Jump up, Dubstep, Techno...) went
// over the phone's callback budget. Most of their effects sit on strips that are silent most of the
// time (a pad between its hits, a layer, a part that waits for its scene) and the engine ran every one
// of them on silence anyway. This test holds the budget: a song whose silent strips carry heavy
// effects (driven, oversampled) and whose idle synths have their drive on costs about what the same
// song costs without them, block by block. Timed here for the record; judged in cost_count.cpp,
// where the work is counted (lot K3: the clock went red on a loaded machine).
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
    // Lot K3: indicative only; the verdict is the counted cost (cost_count.cpp, silent heavy strips:
    // the same bounds on blocks run instead of seconds).
}

// Waking: the first hit after seconds of silence goes through its strip's effects at once (none of
// it lost to the skipped silence), as when every effect ran on the silence. Strong (L10): the insert
// is proven asleep before the hit (the test fails without the skip), and the hit sounds as the same
// hit played at once, never asleep.
// The first quarter second after a kick hit through a driven clipper, after silentBlocks of silence.
std::vector<float> firstKick(int silentBlocks, bool* asleep) {
    using S = ps::InsertSlot;
    ps::Engine engine(kRate);
    const int slot = ps::Mixer::kDrums * ps::Mixer::kInserts;
    engine.post({ps::CommandType::SetInsertType, 0.0f, slot, S::ClipperFx});
    engine.post({ps::CommandType::SetInsertParam, 1.0f, slot, 0});  // driven hard: the clipper shows
    engine.post({ps::CommandType::SetTempo, 120.0f});
    std::vector<float> out(kBlock * kChannels);
    for (int i = 0; i < silentBlocks; ++i) engine.process(nullptr, 0, 0, out.data(), kBlock, kChannels);
    if (asleep != nullptr) *asleep = engine.mixer().insertAsleep(ps::Mixer::kDrums, 0);
    engine.post({ps::CommandType::SetDrumHit, 1.0f, ps::DrumKit::Kick, 0});
    engine.post({ps::CommandType::SetTransport, 1.0f, 0});
    std::vector<float> all;
    for (int i = 0; i < static_cast<int>(kRate / 4) / kBlock; ++i) {
        engine.process(nullptr, 0, 0, out.data(), kBlock, kChannels);
        all.insert(all.end(), out.begin(), out.end());
    }
    return all;
}

// LOT-CHARGE-MOTEUR-4: the hit after the sleep is the hit of a strip that never slept, sample for
// sample, so a skip that missed the hit (the clipper left out) fails here.
void testQuietStripWakesOnItsFirstHit() {
    bool asleep = false;
    const auto slept = firstKick(static_cast<int>(3 * kRate) / kBlock, &asleep);
    const auto awake = firstKick(1, nullptr);
    float peak = 0.0f, diff = 0.0f;
    for (size_t i = 0; i < awake.size(); ++i) {
        peak = std::max(peak, std::fabs(awake[i]));
        diff = std::max(diff, std::fabs(slept[i] - awake[i]));
    }
    std::printf("  first kick after 3 s of silence through a driven clipper: asleep %d, peak %.4f, "
                "largest difference to a strip never asleep %.5f\n", asleep ? 1 : 0, peak, diff);
    CHECK(asleep);  // the clipper was skipped on the silence
    CHECK(peak > 0.05f);
    CHECK(std::isfinite(diff));
    CHECK(diff < 0.001f * peak);  // nothing of the hit lost to the sleep
}

// The synth's post stages (drive, mid layer) sleep on silence, and the first note after the sleep
// sounds as a note played on a synth that never slept (LOT-CHARGE-MOTEUR-5).
ps::Synth& postSynth(ps::Synth& synth, int rate) {
    synth.prepare(rate);
    synth.setParam(ps::Synth::Drive, 1.0f);
    synth.setParam(ps::Synth::MidLayer, 0.5f);
    synth.setParam(ps::Synth::Lfo1ToPitch, 0.0f);
    synth.setParam(ps::Synth::Lfo2ToCutoff, 0.0f);
    return synth;
}

void renderFrames(ps::Synth& synth, int frames) {
    std::vector<float> l(kBlock), r(kBlock);
    for (int done = 0; done < frames; done += kBlock) {
        const int n = std::min(kBlock, frames - done);
        std::fill(l.begin(), l.end(), 0.0f);
        std::fill(r.begin(), r.end(), 0.0f);
        synth.render(l.data(), r.data(), n);
    }
}

double noteRms(ps::Synth& synth) {
    synth.noteOn(45, 1.0f);
    std::vector<float> l(kBlock), r(kBlock);
    double sum = 0.0;
    int count = 0;
    for (int done = 0; done < kRate / 2; done += kBlock) {
        std::fill(l.begin(), l.end(), 0.0f);
        std::fill(r.begin(), r.end(), 0.0f);
        synth.render(l.data(), r.data(), kBlock);
        for (int i = 0; i < kBlock; ++i) sum += double(l[static_cast<size_t>(i)]) * l[static_cast<size_t>(i)] + double(r[static_cast<size_t>(i)]) * r[static_cast<size_t>(i)];
        count += 2 * kBlock;
    }
    return std::sqrt(sum / count);
}

void testSynthPostSleepsAndWakes() {
    ps::Synth slept, fresh;
    postSynth(slept, kRate);
    postSynth(fresh, kRate);
    renderFrames(slept, 3 * kRate);
    renderFrames(fresh, kRate / 2);
    const bool asleep = slept.postAsleep(), freshAsleep = fresh.postAsleep();
    const double a = noteRms(slept), b = noteRms(fresh);
    std::printf("  synth post stages: asleep after 3 s %d (0.5 s: %d), first note %.2f dB vs never asleep\n",
                asleep ? 1 : 0, freshAsleep ? 1 : 0, 20.0 * std::log10(a / b));
    CHECK(asleep);
    CHECK(!freshAsleep);
    CHECK(!slept.postAsleep());  // the note woke them
    CHECK(b > 1e-3);
    CHECK(std::fabs(20.0 * std::log10(a / b)) < 0.1);
}

// Loading a preset (its settings, one by one) wakes the post stages (LOT-CHARGE-MOTEUR-3).
void testSynthPresetWakesPost() {
    ps::Synth synth;
    postSynth(synth, kRate);
    renderFrames(synth, 3 * kRate);
    const bool before = synth.postAsleep();
    synth.setParam(ps::Synth::Cutoff, 0.8f);
    std::printf("  synth post stages: asleep %d, after a preset's setting %d\n", before ? 1 : 0, synth.postAsleep() ? 1 : 0);
    CHECK(before);
    CHECK(!synth.postAsleep());
}

// The 2 s of quiet before a sleep are 2 s at every rate (LOT-CHARGE-MOTEUR-6).
void testQuietIsTwoSecondsAtEveryRate() {
    using S = ps::InsertSlot;
    for (int rate : {44100, 48000, 96000}) {
        ps::Engine engine(rate);
        const int slot = ps::Mixer::kDrums * ps::Mixer::kInserts;
        engine.post({ps::CommandType::SetInsertType, 0.0f, slot, S::ClipperFx});
        std::vector<float> out(kBlock * kChannels);
        const auto run = [&](int frames) {
            for (int done = 0; done < frames; done += kBlock) engine.process(nullptr, 0, 0, out.data(), kBlock, kChannels);
        };
        run(rate * 3 / 2);
        const bool early = engine.mixer().insertAsleep(ps::Mixer::kDrums, 0);
        run(rate);
        const bool late = engine.mixer().insertAsleep(ps::Mixer::kDrums, 0);
        ps::Synth synth;
        postSynth(synth, rate);
        renderFrames(synth, rate * 3 / 2);
        const bool synthEarly = synth.postAsleep();
        renderFrames(synth, rate);
        const bool synthLate = synth.postAsleep();
        std::printf("  %d Hz: insert asleep at 1.5 s %d, 2.5 s %d; synth %d, %d\n", rate, early ? 1 : 0, late ? 1 : 0,
                    synthEarly ? 1 : 0, synthLate ? 1 : 0);
        CHECK(!early);
        CHECK(late);
        CHECK(!synthEarly);
        CHECK(synthLate);
    }
}

}  // namespace charge

#define PS_CHARGE_TESTS                                                         \
    {"charge_silent_strips_stay_in_budget", charge::testSilentStripsStayInBudget}, \
    {"charge_quiet_strip_wakes_on_its_first_hit", charge::testQuietStripWakesOnItsFirstHit},     \
    {"charge_synth_post_sleeps_and_wakes", charge::testSynthPostSleepsAndWakes},                 \
    {"charge_synth_preset_wakes_post", charge::testSynthPresetWakesPost},                         \
    {"charge_quiet_is_two_seconds_at_every_rate", charge::testQuietIsTwoSecondsAtEveryRate},
