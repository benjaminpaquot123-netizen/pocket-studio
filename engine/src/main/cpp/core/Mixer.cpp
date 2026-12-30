#include "Mixer.h"
#include "Params.h"

#include <algorithm>
#include <cmath>
#include <cstdint>
#include <cstring>

namespace ps {

namespace {

// C18T-12: the returns' equalisers and « Grave en mono » switched on or off while they are heard:
// their filters fade in and out over kShareMs instead of coming and going at once. Each filter's
// share (0 passed by .. 1 heard) is kept in the master's strip, in the settings that strip never
// uses: every setter of a fader, a pan, a layer's gain or a send refuses kMaster, and nothing but
// computeTargets (for gains the master's strip does not apply) reads them.
constexpr float kShareMs = 20.0f;
template <class Strip>
float& lowCutShare(Strip& master, int bus) { return master.send[static_cast<size_t>(bus)]; }
template <class Strip>
float& highCutShare(Strip& master, int bus) { return bus == 0 ? master.volume : master.linear; }
template <class Strip>
float& monoBassShare(Strip& master) { return master.pan; }

// One frame of a share's way to on or off.
float stepShare(float& share, bool on, float step) {
    share = on ? std::min(1.0f, share + step) : std::max(0.0f, share - step);
    return share;
}

}  // namespace

void Mixer::prepare(int sampleRate) {
    const auto rate = static_cast<float>(sampleRate);
    quietFrames_ = 2 * sampleRate;  // 2 s at any rate
    for (auto& s : strips_) {
        s.gainL.configure(rate, 15.0f);
        s.gainR.configure(rate, 15.0f);
        for (auto& g : s.sendGain) g.configure(rate, 15.0f);
    }
    pool_->prepare(rate);
    speakerKick_.prepare(rate);
    for (auto& strip : inserts_) {
        for (auto& slot : strip) {
            slot.prepare(rate);
            slot.attachPool(pool_.get());
            slot.takeUnit();  // a long type chosen before the stream opened
        }
    }
    unitWaits_ = true;  // the next change looks again
    for (auto& m : macros_) m.prepare(rate);
    for (size_t ch = 0; ch < chops_.size(); ++ch) {
        chops_[ch].prepare(rate);
        chops_[ch].setParam(1, chopOn_[ch] ? 1.0f : 0.0f);  // depth: off lets the sound through
    }
    rate_ = rate;
    plate_->prepare(rate);
    reverb_.prepare(rate);
    reverb_.attachPlate(plate_.get());
    delay_.prepare(rate);
    stripLevel_.fill(0.0f);  // nothing heard: the shares go straight to their settings
    for (int b = 0; b < kBuses; ++b) updateReturnEq(b);
    setMonoBass(monoBassHz_);
    groupDuck_.prepare(rate);
    updateGroupDuck();
    for (auto& r : busReturn_) r.configure(rate, 20.0f);
    perf_.prepare(rate);
    for (auto& iso : *isolators_) iso.prepare(rate);
    for (size_t ch = 0; ch < killWant_.size(); ++ch) {
        for (int b = 0; b < Isolator::kBands; ++b) (*isolators_)[ch].setKill(b, killWant_[ch][static_cast<size_t>(b)]);
    }
    for (auto& m : masterSend_) m.configure(rate, 15.0f);
    gateStep_ = 1.0f / std::max(1.0f, kGateMs * 0.001f * rate);
    for (auto& strip : gates_) {
        for (auto& g : strip) g.mix = g.on ? 1.0f : 0.0f;
    }
    gateCount_ = 0;
    // Stream closed: an effect still waiting for its swap goes in at once.
    for (int ch = 0; ch < kChannels; ++ch) finishSwaps(ch);
    stripLevel_.fill(0.0f);
    chain_->prepare(sampleRate);
    compare_->prepare(sampleRate, chain_->latency());
    masterGain_.configure(rate, 15.0f);
    masterGain_.snap(masterGain_.target());
    masterFader_.configure(rate, 10.0f);
    masterFader_.snap(masterFader_.target());
    drumsOwn_.configure(rate, 5.0f);
    for (auto& own : trackOwn_) {
        own.configure(rate, 5.0f);
        own.snap(own.target());
    }
    computeTargets();
    targetsDirty_ = false;
    for (auto& s : strips_) {
        s.gainL.snap(s.gainL.target());
        s.gainR.snap(s.gainR.target());
        for (auto& g : s.sendGain) g.snap(g.target());
    }
}

void Mixer::setVolume(int ch, float v) {
    if (ch == kMaster) {
        // The master's fader (the song curve's « Fondu d'entrée / de sortie »): after the master
        // chain, the strips' law (0.8 = unity) capped at unity, so the ceiling of the true-peak
        // limiter still holds.
        if (std::isfinite(v)) masterFader_.setTarget(std::min(1.0f, (std::clamp(v, 0.0f, 1.0f) / 0.8f) * (std::clamp(v, 0.0f, 1.0f) / 0.8f)));
        return;
    }
    if (ch < 0 || ch >= kChannels) return;
    if (!clampSetting(strips_[static_cast<size_t>(ch)].volume, v, 0.0f, 1.0f)) return;
    updateTargets();
}

void Mixer::setPan(int ch, float pan) {
    if (ch < 0 || ch >= kChannels || ch == kMaster) return;
    if (!clampSetting(strips_[static_cast<size_t>(ch)].pan, pan, -1.0f, 1.0f)) return;
    updateTargets();
}

void Mixer::setMute(int ch, bool on) {
    if (ch < 0 || ch >= kChannels || ch == kMaster) return;
    strips_[static_cast<size_t>(ch)].mute = on;
    updateTargets();
}

void Mixer::setLayerGain(int ch, float gain) {
    if (!isLayer(ch)) return;
    if (!clampSetting(strips_[static_cast<size_t>(ch)].linear, gain, 0.0f, 4.0f)) return;
    updateTargets();
}

void Mixer::setLayerThrough(int ch, bool through) {
    if (isLayer(ch)) through_[static_cast<size_t>(ch)] = through;
}

void Mixer::setLayerListen(int track, int mask) {
    if (track < 0 || track >= kLayerTracks) return;
    listen_[static_cast<size_t>(track)] = mask & 0xF;
    trackOwn_[static_cast<size_t>(track)].setTarget((mask & 1) != 0 ? 1.0f : 0.0f);
    updateTargets();
}

void Mixer::setSolo(int ch, bool on) {
    // A layer is heard alone through setLayerListen (its track's solo is the track's).
    if (ch < 0 || ch >= kChannels || ch == kMaster || isLayer(ch)) return;
    strips_[static_cast<size_t>(ch)].solo = on;
    updateTargets();
}

void Mixer::setInsertType(int ch, int slot, int type) {
    if (ch < 0 || ch >= kChannels || slot < 0 || slot >= kInserts) return;
    requestType(ch, slot, type);
}

bool Mixer::stripOpen(int ch) const {
    const auto& s = strips_[static_cast<size_t>(ch)];
    const auto open = [](const Smoother& g) { return g.current() > 1e-5f || g.target() > 1e-5f; };
    return ch == kMaster || open(s.gainL) || open(s.gainR) || std::any_of(s.sendGain.begin(), s.sendGain.end(), open);
}

void Mixer::clearInserts(int ch) {
    if (ch < 0 || ch >= kChannels) return;
    for (int slot = 0; slot < kInserts; ++slot) {
        requestType(ch, slot, InsertSlot::None);
        auto& sw = swaps_[static_cast<size_t>(ch)][static_cast<size_t>(slot)];
        // Heard: what its echo or its reverb still holds fades out. Muted (the app lets the mute go next): gone at once.
        if (sw.type == InsertSlot::None && !stripOpen(ch)) swapNow(ch, slot, InsertSlot::None, false);
        sw.ringsOut = sw.type == InsertSlot::None;
        // An empty slot plays in every scene again.
        if (inserts_[static_cast<size_t>(ch)][static_cast<size_t>(slot)].type() == InsertSlot::None &&
            swaps_[static_cast<size_t>(ch)][static_cast<size_t>(slot)].type < 0) {
            gates_[static_cast<size_t>(ch)][static_cast<size_t>(slot)] = Gate{};
        }
    }
}

bool Mixer::ringsOut(int ch) const {
    const auto& swaps = swaps_[static_cast<size_t>(ch)];
    return std::any_of(swaps.begin(), swaps.end(), [](const Swap& sw) { return sw.type >= 0 && sw.ringsOut; });
}

void Mixer::finishSwaps(int ch) {
    for (int slot = 0; slot < kInserts; ++slot) {
        auto& sw = swaps_[static_cast<size_t>(ch)][static_cast<size_t>(slot)];
        if (sw.type >= 0) swapNow(ch, slot, sw.type, false);
        sw.fade = 1.0f;
    }
}

bool Mixer::slotHeard(int ch, int slot) const {
    if (ch == kMaster && !masterFxOn_) return false;
    if (inserts_[static_cast<size_t>(ch)][static_cast<size_t>(slot)].type() == InsertSlot::None) return false;
    const auto& g = gates_[static_cast<size_t>(ch)][static_cast<size_t>(slot)];
    if (!g.on && g.mix <= 0.0f) return false;
    return stripLevel_[static_cast<size_t>(ch)] >= kSilentLevel;
}

void Mixer::requestType(int ch, int slot, int type) {
    if (type < 0 || type >= InsertSlot::kTypes) return;
    auto& sw = swaps_[static_cast<size_t>(ch)][static_cast<size_t>(slot)];
    const int current = inserts_[static_cast<size_t>(ch)][static_cast<size_t>(slot)].type();
    if (sw.type >= 0) {
        // Still fading out: back to the effect in place (it fades in again), or another one waits.
        if (sw.ringsOut) {
            // The strip is in use again: nothing of what it played before comes back, the effect starts anew.
            sw.ringsOut = false;
        } else if (type == current) {
            sw.type = -1;
            sw.mask = 0;
            afterInsertChange(ch);
            return;
        }
        if (type != sw.type) sw.mask = 0;
        sw.type = type;
        sw.gateOn = true;
        return;
    }
    if (type == current) {
        afterInsertChange(ch);  // a slot still waiting for a long effect's unit tries again
        return;
    }
    if (!slotHeard(ch, slot)) {
        // Nothing of the old effect heard: in at once (from silence when the strip sounds).
        swapNow(ch, slot, type, stripLevel_[static_cast<size_t>(ch)] >= kSilentLevel && !(ch == kMaster && !masterFxOn_));
        return;
    }
    sw.type = type;
    sw.gateOn = true;
    sw.mask = 0;
}

void Mixer::swapNow(int ch, int slot, int type, bool fadeIn) {
    auto& s = inserts_[static_cast<size_t>(ch)][static_cast<size_t>(slot)];
    auto& sw = swaps_[static_cast<size_t>(ch)][static_cast<size_t>(slot)];
    const bool on = sw.type >= 0 ? sw.gateOn : true;
    if (type == s.type()) s.reset();  // the same effect put back in an emptied strip
    s.setType(type);
    wake(ch, slot);
    // Another effect in the slot plays in every scene until a SetInsertOn says otherwise (the
    // gate of the one before must not keep it silent); put in while the strip sounds, it glides in.
    auto& g = gates_[static_cast<size_t>(ch)][static_cast<size_t>(slot)];
    g.on = on;
    g.mix = fadeIn ? 0.0f : (on ? 1.0f : 0.0f);
    for (int p = 0; p < InsertSlot::kParams; ++p) {
        if (sw.mask & (1u << p)) s.setParam(p, sw.params[static_cast<size_t>(p)]);
    }
    sw.type = -1;
    sw.ringsOut = false;
    sw.mask = 0;
    sw.fade = 1.0f;
    afterInsertChange(ch);
}

void Mixer::afterInsertChange(int ch) {
    auto& strip = inserts_[static_cast<size_t>(ch)];
    // A slot only starts waiting through a change of its own strip (setType, just before).
    for (const auto& s : strip) unitWaits_ |= s.waitingForUnit();
    // A unit given back may be waiting for: the first slot still without one gets it. Nothing
    // waiting: the walk over every slot would change nothing (a project's opening calls this per slot).
    if (unitWaits_) {
        bool still = false;
        for (auto& s : inserts_) {
            for (auto& other : s) {
                if (other.waitingForUnit()) other.takeUnit();
                still |= other.waitingForUnit();
            }
        }
        unitWaits_ = still;
    }
    activeInserts_[static_cast<size_t>(ch)] =
        static_cast<int>(std::count_if(strip.begin(), strip.end(), [](const InsertSlot& s) { return s.type() != InsertSlot::None; }));
}

void Mixer::setInsertParam(int ch, int slot, int param, float v) {
    if (ch < 0 || ch >= kChannels || slot < 0 || slot >= kInserts) return;
    auto& sw = swaps_[static_cast<size_t>(ch)][static_cast<size_t>(slot)];
    if (sw.type >= 0) {
        // For the effect waiting to go in, not the one fading out.
        if (param >= 0 && param < InsertSlot::kParams) {
            sw.params[static_cast<size_t>(param)] = v;
            sw.mask |= 1u << param;
        }
        return;
    }
    inserts_[static_cast<size_t>(ch)][static_cast<size_t>(slot)].setParam(param, v);
    wake(ch, slot);
}

void Mixer::setInsertOn(int ch, int slot, bool on) {
    if (ch < 0 || ch >= kChannels || slot < 0 || slot >= kInserts) return;
    applyGate(ch, slot, on);
}

void Mixer::scheduleInsertOn(int ch, int slot, bool on, int offset) {
    if (ch < 0 || ch >= kChannels || slot < 0 || slot >= kInserts) return;
    if (offset <= 0 || gateCount_ >= static_cast<int>(gateEvents_.size())) {
        applyGate(ch, slot, on);
        return;
    }
    gateEvents_[static_cast<size_t>(gateCount_++)] = {ch, slot, offset, on};
}

void Mixer::applyGate(int ch, int slot, bool on) {
    auto& g = gates_[static_cast<size_t>(ch)][static_cast<size_t>(slot)];
    auto& sw = swaps_[static_cast<size_t>(ch)][static_cast<size_t>(slot)];
    if (sw.type >= 0) sw.gateOn = on;  // for the effect waiting to go in
    // Back from silence: no tail or LFO left from the scene it last played in.
    if (on && !g.on && g.mix <= 0.0f) inserts_[static_cast<size_t>(ch)][static_cast<size_t>(slot)].reset();
    g.on = on;
    wake(ch, slot);
}

namespace {
// The effects that keep no time of their own (no LFO, beat, delay line or noise of their own): left
// alone on silence long enough, they hold nothing but silence, and they pick up again from where
// they were as they would have.
bool settlesInSilence(int type) {
    switch (type) {
        case InsertSlot::Eq:
        case InsertSlot::Comp:
        case InsertSlot::Saturation:
        case InsertSlot::GateFx:
        case InsertSlot::ParamEqFx:
        case InsertSlot::DistortionFx:
        case InsertSlot::OttFx:
        case InsertSlot::ClipperFx:
        case InsertSlot::BassExciterFx:
            return true;
        default:
            return false;
    }
}
// blockPeak(l, r, n) == 0, but it stops at the first sound, so a playing strip pays one sample,
// not the whole block. A NaN on the left drops its pair there, so it does here (bits, not
// std::isnan, which -ffast-math may fold away).
bool silentBlock(const float* l, const float* r, int n) {
    for (int i = 0; i < n; ++i) {
        if (std::fabs(l[i]) > 0.0f || std::fabs(r[i]) > 0.0f) {
            uint32_t a;
            std::memcpy(&a, &l[i], sizeof a);
            if ((a & 0x7fffffffu) <= 0x7f800000u) return false;
        }
    }
    return true;
}

// The same test as std::isfinite on every sample (exponent bits all set = inf or NaN), written on
// the bits so that the loop has no branch and the compiler runs it four or eight samples at a time.
bool allFinite(const float* l, const float* r, int n) {
    uint32_t bad = 0;
    for (int i = 0; i < n; ++i) {
        uint32_t a, b;
        std::memcpy(&a, &l[i], sizeof a);
        std::memcpy(&b, &r[i], sizeof b);
        bad |= static_cast<uint32_t>((a & 0x7f800000u) == 0x7f800000u) | static_cast<uint32_t>((b & 0x7f800000u) == 0x7f800000u);
    }
    return bad == 0;
}
}  // namespace

void Mixer::processInserts(int ch, float* l, float* r, int n, bool silent, bool fed) {
    auto& strip = inserts_[static_cast<size_t>(ch)];
    auto& gates = gates_[static_cast<size_t>(ch)];
    auto& swaps = swaps_[static_cast<size_t>(ch)];
    for (size_t k = 0; k < strip.size(); ++k) {
        auto& slot = strip[k];
        auto& g = gates[k];
        auto& sw = swaps[k];
        const bool swapping = sw.type >= 0 || sw.fade < 1.0f;
        auto& quiet = quiet_[static_cast<size_t>(ch)][k];
        if (!swapping && g.on && g.mix >= 1.0f) {
            // `silent`: the block is known to be silent (its peak was 0), no need to look again.
            const bool silentIn = silent || silentBlock(l, r, n);
            if (silentIn && quiet >= quietFrames_ && settlesInSilence(slot.type())) {
                meterReduction(ch, k, slot);
                silent = true;
                continue;  // silence in, silence out: l and r stay silent
            }
            slot.setKey(chunkKey_);
            slot.process(l, r, n);
            const float out = silentIn ? blockPeak(l, r, n) : 1.0f;
            silent = out == 0.0f;
            quiet = silentIn && out < kQuietPeak ? std::min(quiet + n, quietFrames_) : 0;
            meterReduction(ch, k, slot);
            continue;
        }
        silent = false;
        quiet = 0;
        if (!g.on && g.mix <= 0.0f) {
            // Not in this scene: the sound goes through untouched (an effect waiting goes in now).
            if (sw.type >= 0) swapNow(ch, static_cast<int>(k), sw.type, true);
            sw.fade = 1.0f;
            slot.missBeats(n);  // REV-71: its beats are not kept for when it plays again
            continue;
        }
        // A strip emptied dies away in kRingOutMs, unless another effect waits for the memory it holds or
        // the strip still gets sound of its own once a removed track would have faded out (20 ms).
        const bool inUse = fed && sw.fade < 1.0f - 20.0f / kRingOutMs;
        const float outStep = sw.ringsOut && !unitWaits_ && !inUse ? gateStep_ * kGateMs / kRingOutMs : gateStep_;
        // Gliding in or out (a scene's « Joue dans », an effect swapped): the dry sound and the
        // effect's, crossfaded. An effect fading out for another one is swapped on the frame its
        // share reaches 0, and the new one glides in from there (the same whatever the blocks).
        for (int from = 0; from < n;) {
            int to = n;
            bool ends = false;  // the old effect's share reaches 0 at `to`
            if (sw.type >= 0) {
                const int left = std::max(1, static_cast<int>(std::ceil(sw.fade / outStep - 1e-3f)));
                if (from + left <= n) {
                    to = from + left;
                    ends = true;
                }
            }
            const int m = to - from;
            std::copy(l + from, l + to, dryL_.begin());
            std::copy(r + from, r + to, dryR_.begin());
            slot.setKey(chunkKey_ ? chunkKey_ + from : nullptr);
            slot.process(l + from, r + from, m);
            const float step = g.on ? gateStep_ : -gateStep_;
            const float fadeStep = sw.type >= 0 ? -outStep : gateStep_;
            float mix = g.mix, fade = sw.fade;
            for (int i = 0; i < m; ++i) {
                mix = std::clamp(mix + step, 0.0f, 1.0f);
                fade = std::clamp(fade + fadeStep, 0.0f, 1.0f);
                const float wet = mix * fade;
                const auto j = static_cast<size_t>(i);
                l[from + i] = dryL_[j] + wet * (l[from + i] - dryL_[j]);
                r[from + i] = dryR_[j] + wet * (r[from + i] - dryR_[j]);
            }
            g.mix = mix;
            sw.fade = fade;
            if (ends) swapNow(ch, static_cast<int>(k), sw.type, true);
            from = to;
        }
        meterReduction(ch, k, slot);
    }
}

void Mixer::setSend(int ch, int bus, float level) {
    if (ch < 0 || ch >= kChannels || ch == kMaster || bus < 0 || bus >= kBuses) return;
    if (!clampSetting(strips_[static_cast<size_t>(ch)].send[static_cast<size_t>(bus)], level, 0.0f, 1.0f)) return;
    updateTargets();
}

void Mixer::setMacro(int ch, int macro, float v) {
    if (ch < 0 || ch >= kChannels || ch == kMaster) return;
    if (macro >= kKillMacro && macro < kKillMacro + Isolator::kBands) {
        const bool on = std::isfinite(v) && v > 0.5f;
        killWant_[static_cast<size_t>(ch)][static_cast<size_t>(macro - kKillMacro)] = on;
        if (!lineWaits()) (*isolators_)[static_cast<size_t>(ch)].setKill(macro - kKillMacro, on);
        return;
    }
    if (macro >= kThrowMacro && macro < kThrowMacro + kBuses) {
        throwEdge(ch, macro - kThrowMacro, std::isfinite(v) && v > 0.5f);
        return;
    }
    if (macro == kChopMacro) {
        // The strip's chopper (« Hachoir de voie »): sixteenths on and off, in time with the beat.
        const bool on = std::isfinite(v) && v > 0.5f;
        auto& was = chopOn_[static_cast<size_t>(ch)];
        if (on == was) return;
        // Switched on between two beats (a finger, any frame): it starts where the beat is, as it
        // does from a song curve on a beat (it only counts while it plays).
        if (on && !chopActive(ch)) chops_[static_cast<size_t>(ch)].syncTo(framesSinceBeat_);
        was = on;
        chops_[static_cast<size_t>(ch)].setParam(1, on ? 1.0f : 0.0f);
        return;
    }
    macros_[static_cast<size_t>(ch)].set(macro, v);
    if (macro == TrackMacros::Space) updateTargets();
}

void Mixer::setBusParam(int bus, int param, float v) {
    if (bus < 0 || bus >= kBuses) return;
    if (param == kBusLowCut || param == kBusHighCut) {
        auto& eq = returnEq_[static_cast<size_t>(bus)];
        if (!clampSetting(param == kBusLowCut ? eq.lowCut : eq.highCut, v, 0.0f, 1.0f)) return;
        updateReturnEq(bus);
        return;
    }
    if (bus == 0) reverb_.setParam(param, v);
    else delay_.setParam(param, v);
}

void Mixer::updateReturnEq(int bus) {
    auto& eq = returnEq_[static_cast<size_t>(bus)];
    const float low = 40.0f * std::pow(25.0f, eq.lowCut);
    const float high = 1000.0f * std::pow(20.0f, eq.highCut);
    // Switched off while heard: the filter fades out as it was. From off, it starts from silence.
    auto& master = strips_[kMaster];
    float& lowShare = lowCutShare(master, bus);
    float& highShare = highCutShare(master, bus);
    const bool lowOn = eq.lowCut > 0.0f, highOn = eq.highCut < 1.0f;
    if (lowShare <= 0.0f) {
        eq.hpL.reset();
        eq.hpR.reset();
    }
    if (highShare <= 0.0f) {
        eq.lpL.reset();
        eq.lpR.reset();
    }
    if (stripLevel_[kMaster] < kSilentLevel) {
        lowShare = lowOn ? 1.0f : 0.0f;
        highShare = highOn ? 1.0f : 0.0f;
    }
    if (lowOn) {
        eq.hpL.highPass(rate_, low);
        eq.hpR.highPass(rate_, low);
    }
    if (highOn) {
        eq.lpL.lowPass(rate_, std::min(high, 0.45f * rate_));
        eq.lpR.lowPass(rate_, std::min(high, 0.45f * rate_));
    }
}

void Mixer::setMonoBass(float hz) {
    if (std::isnan(hz)) return;
    monoBassHz_ = std::clamp(hz, 0.0f, 400.0f);
    if (monoBassHz_ < 20.0f) monoBassHz_ = 0.0f;
    const bool on = monoBassHz_ > 0.0f;
    float& share = monoBassShare(strips_[kMaster]);
    // Off while heard: the filters run on as they were until their share is gone (processChunk).
    if (share <= 0.0f) {
        for (auto& f : monoBass_) f.reset();
    }
    if (stripLevel_[kMaster] < kSilentLevel) share = on ? 1.0f : 0.0f;
    if (!on) return;
    for (auto& f : monoBass_) f.highPass(rate_, monoBassHz_);
}

void Mixer::setGroupMember(int ch, bool on) {
    if (ch < 0 || ch >= kChannels || ch == kMaster || isPad(ch) || isLayer(ch)) return;  // pads go through the drums, layers through their track
    if (group_[static_cast<size_t>(ch)] == on) return;
    group_[static_cast<size_t>(ch)] = on;
    groupCount_ += on ? 1 : -1;
}

void Mixer::setGroupReturn(int bus, bool on) {
    if (bus < 0 || bus >= kBuses || groupReturn_[static_cast<size_t>(bus)] == on) return;
    groupReturn_[static_cast<size_t>(bus)] = on;
    groupCount_ += on ? 1 : -1;
}

void Mixer::setGroupDuck(int param, float v) {
    if (param < 0 || param >= static_cast<int>(groupParams_.size()) || !std::isfinite(v)) return;
    groupParams_[static_cast<size_t>(param)] = std::clamp(v, 0.0f, 1.0f);
    updateGroupDuck();
}

void Mixer::updateGroupDuck() {
    const float releaseMs = 50.0f * std::pow(12.0f, groupParams_[2]);  // 50..600 ms, the Pump's
    groupDuck_.set(groupParams_[0], groupParams_[1], releaseMs);
}

void Mixer::computeTargets() {
    // Solo: a track's strip, or a pad's (16..31). A soloed pad is heard through the drums' strip,
    // whose own sound (the pads without a strip of their own) then goes quiet, as do the other pads.
    bool anyTrackSolo = false, anyPadSolo = false;
    for (size_t ch = 0; ch < strips_.size(); ++ch) {
        if (!isLayer(static_cast<int>(ch))) (isPad(static_cast<int>(ch)) ? anyPadSolo : anyTrackSolo) |= strips_[ch].solo;
    }
    const bool anySolo = anyTrackSolo || anyPadSolo;
    const auto& drums = strips_[kDrums];
    const bool drumsAudible = !drums.mute && (!anySolo || drums.solo || anyPadSolo);
    drumsOwn_.setTarget(!anyPadSolo || drums.solo ? 1.0f : 0.0f);
    // A pad's dry sound goes through the drums' fader; its sends must follow that fader too.
    const float drumsFader = (drums.volume / 0.8f) * (drums.volume / 0.8f);
    for (size_t ch = 0; ch < strips_.size(); ++ch) {
        auto& s = strips_[ch];
        if (ch == kMaster) {
            // No fader nor sends of its own; a whole-mix echo throw still counts for echoInUse.
            s.sendGain[1].setTarget(throws_[ch][1].on ? 1.0f : 0.0f);
            continue;
        }
        // A pad's strip goes through the drums' one: heard when the drums are (its reverb too).
        const bool pad = isPad(static_cast<int>(ch));
        const bool padAudible = anyPadSolo ? (s.solo || drums.solo) : (!anySolo || drums.solo);
        bool audible = !s.mute && (pad ? !drums.mute && padAudible : ch == kDrums ? drumsAudible : (!anySolo || s.solo));
        // A layer: heard when its track is (its mute, its solo) and the track's listening takes it.
        const bool layer = isLayer(static_cast<int>(ch));
        float parentFader = 1.0f;
        if (layer) {
            const auto& parent = strips_[static_cast<size_t>(layerParent(static_cast<int>(ch)))];
            const int k = (static_cast<int>(ch) - kFirstLayer) % kLayersPerTrack;
            const bool listened = ((listen_[static_cast<size_t>(layerTrack(static_cast<int>(ch)))] >> (k + 1)) & 1) != 0;
            audible = !s.mute && !parent.mute && (!anySolo || parent.solo) && listened;
            parentFader = (parent.volume / 0.8f) * (parent.volume / 0.8f);
        }
        // Fader: 0.8 = unity gain, 1.0 = +2 dB, quadratic below for a natural feel.
        const float gain = audible ? (s.volume / 0.8f) * (s.volume / 0.8f) * s.linear : 0.0f;
        // Equal-power pan; centre = -3 dB per side, compensated so centre stays at unity.
        const float angle = (s.pan + 1.0f) * 0.25f * 3.14159265f;
        s.gainL.setTarget(gain * std::cos(angle) * 1.41421356f);
        s.gainR.setTarget(gain * std::sin(angle) * 1.41421356f);
        // Sends follow the fader (post-fader); squared for a usable range. The Space macro adds
        // reverb, and some delay past its middle.
        const float space = macros_[ch].get(TrackMacros::Space);
        const float extra[kBuses] = {0.75f * space, 0.5f * std::max(0.0f, space - 0.5f)};
        for (size_t b = 0; b < s.send.size(); ++b) {
            // A throw: the send wide open for its beat.
            const float level = throws_[ch][b].on ? 1.0f : std::min(1.0f, s.send[b] + extra[b]);
            s.sendGain[b].setTarget(level * level * (pad ? drumsFader : layer ? parentFader : 1.0f));
        }
    }
}

void Mixer::storeMax(std::atomic<float>& a, float v) {
    float prev = a.load(std::memory_order_relaxed);
    while (v > prev && !a.compare_exchange_weak(prev, v, std::memory_order_acq_rel)) {
    }
}

void Mixer::storeMin(std::atomic<float>& a, float v) {
    float prev = a.load(std::memory_order_relaxed);
    while (v < prev && !a.compare_exchange_weak(prev, v, std::memory_order_acq_rel)) {
    }
}

void Mixer::process(const float* const* channels, const float* const* rights, const float* direct, float* out, int numFrames,
                    int outChannels) {
    for (int offset = 0; offset < numFrames;) {
        int end = std::min(offset + kChunk, numFrames);
        // « Joue dans » switches due now take effect; a later one in this chunk ends it there.
        for (int e = 0; e < gateCount_; ++e) {
            auto& ev = gateEvents_[static_cast<size_t>(e)];
            if (ev.offset < 0) continue;  // done
            if (ev.offset <= offset) {
                applyGate(ev.ch, ev.slot, ev.on);
                ev.offset = -1;
            } else if (ev.offset < end) {
                end = ev.offset;
            }
        }
        for (int e = 0; e < settingCount_; ++e) {
            auto& ev = settingEvents_[static_cast<size_t>(e)];
            if (ev.offset < 0) continue;
            if (ev.offset <= offset) {
                applySetting(ev);
                ev.offset = -1;
            } else if (ev.offset < end) {
                end = ev.offset;
            }
        }
        // A chunk starts on every step: the live switches waiting for a grid line take effect on
        // its first frame, whatever the size of the blocks (the export sounds like the take).
        for (int e = 0; e < events_; ++e) {
            const int at = eventOffset_[static_cast<size_t>(e)];
            if (at > offset && at < end) end = at;
        }
        for (int e = 0; e < events_; ++e) {
            if (eventOffset_[static_cast<size_t>(e)] == offset) liveLine(eventStep_[static_cast<size_t>(e)], eventBar_[static_cast<size_t>(e)]);
        }
        // A throw pressed with no step known (stopped, or just before ▶) lasts a beat of frames, with
        // the clock running or not (C18T-12). The chunk ends with it: the same whatever the blocks.
        auto framedThrow = [](const Throw& t) { return (t.on || t.held) && t.endStep < 0; };
        if (anyThrow_) {
            for (const auto& strip : throws_) {
                for (const auto& t : strip) {
                    if (framedThrow(t) && t.framesLeft < end - offset) end = offset + std::max(1, static_cast<int>(std::ceil(t.framesLeft)));
                }
            }
        }
        const int n = end - offset;
        updateMasterSends();
        // Hand this chunk's sidechain events to the pumps (every insert slot, master included).
        int beatAt = -1;
        for (int e = 0; e < events_; ++e) {
            const int at = eventOffset_[static_cast<size_t>(e)];
            if (at < offset || at >= offset + n) continue;
            for (auto& strip : inserts_) {
                for (auto& slot : strip) {
                    slot.sidechain(at - offset, eventKick_[static_cast<size_t>(e)], eventBeat_[static_cast<size_t>(e)], eventStep_[static_cast<size_t>(e)]);
                }
            }
            perf_.onStep(at - offset, eventStep_[static_cast<size_t>(e)], eventBar_[static_cast<size_t>(e)]);
            if (eventBeat_[static_cast<size_t>(e)]) {
                beatAt = at;
                for (size_t ch = 0; ch < chops_.size(); ++ch) {
                    if (chopActive(static_cast<int>(ch))) chops_[ch].beat(at - offset);
                }
            }
        }
        // Frames since the last beat at this chunk's end (a chopper switched on there starts in phase).
        framesSinceBeat_ = beatAt >= 0 ? offset + n - beatAt : framesSinceBeat_ + n;
        flushTargets();
        processChunk(channels, rights, direct, out + static_cast<size_t>(offset) * outChannels, n, outChannels, offset);
        sinceStep_ += n;
        if (anyThrow_) {
            for (auto& strip : throws_) {
                for (auto& t : strip) {
                    if (!framedThrow(t)) continue;
                    t.framesLeft -= n;
                    if (t.framesLeft <= 0.0) {
                        t.on = t.held = false;
                        updateTargets();
                        updateMasterSends();
                    }
                }
            }
        }
        offset = end;
    }
    // A switch past this call's frames (never scheduled so): at once rather than lost.
    for (int e = 0; e < gateCount_; ++e) {
        const auto& ev = gateEvents_[static_cast<size_t>(e)];
        if (ev.offset >= 0) applyGate(ev.ch, ev.slot, ev.on);
    }
    gateCount_ = 0;
    for (int e = 0; e < settingCount_; ++e) {
        const auto& ev = settingEvents_[static_cast<size_t>(e)];
        if (ev.offset >= 0) applySetting(ev);
    }
    settingCount_ = 0;
    events_ = 0;
}

void Mixer::scheduleSetting(int kind, int a, int b, float v, int offset) {
    const SettingEvent e{kind, a, b, v, std::max(0, offset)};
    // Full (never with 16 lanes a step): at once rather than lost.
    if (settingCount_ >= static_cast<int>(settingEvents_.size())) {
        applySetting(e);
        return;
    }
    settingEvents_[static_cast<size_t>(settingCount_++)] = e;
}

void Mixer::applySetting(const SettingEvent& e) {
    switch (e.kind) {
        case PerformanceSetting: setPerformance(e.a, e.v); break;
        case ReturnSetting: setBusReturn(e.a, e.v); break;
        case MacroSetting: setMacro(e.a, e.b, e.v); break;
        default: break;
    }
}

void Mixer::processChunk(const float* const* channels, const float* const* rights, const float* direct, float* out, int n,
                         int outChannels, int offset) {
    std::fill(mL_.begin(), mL_.begin() + n, 0.0f);
    std::fill(mR_.begin(), mR_.begin() + n, 0.0f);
    for (auto& b : busL_) std::fill(b.begin(), b.begin() + n, 0.0f);
    for (auto& b : busR_) std::fill(b.begin(), b.begin() + n, 0.0f);

    std::fill(padsL_.begin(), padsL_.begin() + n, 0.0f);
    std::fill(padsR_.begin(), padsR_.begin() + n, 0.0f);
    const bool grouped = groupCount_ > 0;
    if (grouped) {
        std::fill(grpL_.begin(), grpL_.begin() + n, 0.0f);
        std::fill(grpR_.begin(), grpR_.begin() + n, 0.0f);
    }
    // S5: the sidechain key for this chunk, before any strip (mono; a NaN is silence).
    chunkKey_ = nullptr;
    if (keyCh_ >= 0) {
        const float* kl = channels[keyCh_] ? channels[keyCh_] + offset : (keyInL_ ? keyInL_ + offset : nullptr);
        const float* kr = channels[keyCh_] ? (rights && rights[keyCh_] ? rights[keyCh_] + offset : kl) : (keyInR_ ? keyInR_ + offset : kl);
        if (kl) {
            for (int i = 0; i < n; ++i) {
                const float k = 0.5f * (kl[i] + kr[i]);
                keyBuf_[static_cast<size_t>(i)] = std::isfinite(k) ? k : 0.0f;
            }
            chunkKey_ = keyBuf_.data();
        }
        // REV-160: a track's key is the track with its layers (a note on a layer alone keys too).
        const int keyTrack = keyCh_ == trackStrip(0) ? 0 : keyCh_ >= trackStrip(1) && keyCh_ < trackStrip(1) + kLayerTracks - 1 ? keyCh_ - 4 : -1;
        if (keyTrack >= 0 && keyTrack < kLayerTracks) {
            for (int k = 0; k < kLayersPerTrack; ++k) {
                const int ch = layerChannel(keyTrack, k);
                const float* ll = channels[ch];
                if (!ll) continue;
                const float* lr = rights && rights[ch] ? rights[ch] : ll;
                if (!chunkKey_) {
                    std::fill(keyBuf_.begin(), keyBuf_.begin() + n, 0.0f);
                    chunkKey_ = keyBuf_.data();
                }
                for (int i = 0; i < n; ++i) {
                    const float v = 0.5f * (ll[offset + i] + lr[offset + i]);
                    if (std::isfinite(v)) keyBuf_[static_cast<size_t>(i)] += v;
                }
            }
        }
    }

    fedPre_.fill(false);
    fedPost_.fill(false);
    std::array<float, kChannels> blockPeaks{};
    // The pads' strips first: the drums' strip then takes their sum along with the other pads.
    for (int k = 0; k < kChannels; ++k) {
        const int ch = (k + kFirstPad) % kChannels;
        const bool pad = isPad(ch);
        auto& s = strips_[static_cast<size_t>(ch)];
        if (ch == kMaster) continue;  // the master's slot
        // A track just removed: its strip goes on, fed with silence, as long as its effects or its layers' ring out.
        const int owner = stripTrack(ch);
        const bool rings = !channels[ch] && (ringsOut(ch) || (owner >= 0 && (fedPre_[static_cast<size_t>(owner)] ||
                                                                            fedPost_[static_cast<size_t>(owner)])));
        if (!channels[ch] && !rings) {  // an unused track or pad
            stripLevel_[static_cast<size_t>(ch)] = 0.0f;
            finishSwaps(ch);  // not heard: an effect waiting goes in now
            // REV-71: a beat given for this block is not left waiting to fire in a later one.
            for (auto& slot : inserts_[static_cast<size_t>(ch)]) slot.missBeats(n);
            chops_[static_cast<size_t>(ch)].missBeat(n);
            continue;
        }
        static constexpr std::array<float, kChunk> kSilence{};
        const float* inL = rings ? kSilence.data() : channels[ch] + offset;
        const float* inR = !rings && rights && rights[ch] ? rights[ch] + offset : inL;
        // A stray NaN must not get into the effects' state (it would stay there for good).
        // The same pass takes the block's peak (MOTEUR-CHARGE-2): every sample is finite now, so
        // it is blockPeak's answer, bit for bit, while nothing below adds to the strip.
        uint32_t copyPeak = 0;
        for (int i = 0; i < n; ++i) {
            // As std::isfinite(x) ? x : 0.0f, on the bits and without a branch.
            uint32_t a, b;
            std::memcpy(&a, &inL[i], sizeof a);
            std::memcpy(&b, &inR[i], sizeof b);
            a &= -static_cast<uint32_t>((a & 0x7f800000u) != 0x7f800000u);
            b &= -static_cast<uint32_t>((b & 0x7f800000u) != 0x7f800000u);
            std::memcpy(&chL_[static_cast<size_t>(i)], &a, sizeof a);
            std::memcpy(&chR_[static_cast<size_t>(i)], &b, sizeof b);
            const uint32_t ma = a & 0x7fffffffu, mb = b & 0x7fffffffu;
            const uint32_t ab = ma > mb ? ma : mb;
            copyPeak = copyPeak > ab ? copyPeak : ab;
        }
        bool reshaped = false;  // chL_ changed since the copy: its peak is taken again
        if (ch == kDrums) {
            reshaped = true;
            const bool own = drumsOwn_.target() >= 1.0f && drumsOwn_.current() >= 1.0f;
            for (int i = 0; i < n; ++i) {
                // A soloed pad: the drums' own sound (pads without a strip) goes quiet.
                const float g = own ? 1.0f : drumsOwn_.next();
                chL_[static_cast<size_t>(i)] = chL_[static_cast<size_t>(i)] * g + padsL_[static_cast<size_t>(i)];
                chR_[static_cast<size_t>(i)] = chR_[static_cast<size_t>(i)] * g + padsR_[static_cast<size_t>(i)];
            }
        }
        // G1b: a track's layers join its own sound (the part of it heard: setLayerListen).
        const int lt = stripTrack(ch);
        if (lt >= 0) {
            auto& own = trackOwn_[static_cast<size_t>(lt)];
            if (own.target() < 1.0f || own.current() < 1.0f) {
                reshaped = true;
                for (int i = 0; i < n; ++i) {
                    const float g = own.next();
                    chL_[static_cast<size_t>(i)] *= g;
                    chR_[static_cast<size_t>(i)] *= g;
                }
                if (own.target() >= 1.0f && own.current() > 0.99999f) own.snap(1.0f);
            }
            if (fedPre_[static_cast<size_t>(lt)]) {
                reshaped = true;
                const auto& pl = (*preL_)[static_cast<size_t>(lt)];
                const auto& pr = (*preR_)[static_cast<size_t>(lt)];
                for (int i = 0; i < n; ++i) {
                    chL_[static_cast<size_t>(i)] += pl[static_cast<size_t>(i)];
                    chR_[static_cast<size_t>(i)] += pr[static_cast<size_t>(i)];
                }
            }
        }
        // What goes into the inserts and what comes out (an effect's tail): a swap fades if heard.
        float level;
        if (reshaped) {
            level = blockPeak(chL_.data(), chR_.data(), n);
        } else {
            std::memcpy(&level, &copyPeak, sizeof level);
        }
        if (activeInserts_[static_cast<size_t>(ch)] > 0) {
            processInserts(ch, chL_.data(), chR_.data(), n, level == 0.0f, channels[ch] && !isLayer(ch) && level > 0.0f);
            level = std::max(level, blockPeak(chL_.data(), chR_.data(), n));
        }
        // The layers that pass the track's inserts by (a clean sub under a driven bass).
        if (lt >= 0 && fedPost_[static_cast<size_t>(lt)]) {
            const auto& pl = (*postL_)[static_cast<size_t>(lt)];
            const auto& pr = (*postR_)[static_cast<size_t>(lt)];
            for (int i = 0; i < n; ++i) {
                chL_[static_cast<size_t>(i)] += pl[static_cast<size_t>(i)];
                chR_[static_cast<size_t>(i)] += pr[static_cast<size_t>(i)];
            }
            level = std::max(level, blockPeak(chL_.data(), chR_.data(), n));
        }
        stripLevel_[static_cast<size_t>(ch)] = level;
        macros_[static_cast<size_t>(ch)].process(chL_.data(), chR_.data(), n);
        if (chopActive(ch)) chops_[static_cast<size_t>(ch)].process(chL_.data(), chR_.data(), n);
        auto& iso = (*isolators_)[static_cast<size_t>(ch)];
        if (iso.active()) iso.process(chL_.data(), chR_.data(), n);
        // An effect that blew up (extreme settings on a very loud sound): this strip goes quiet
        // for one block and its effects start again from silence, instead of a NaN reaching the
        // buses and the master, where it would stay for good.
        const bool finite = allFinite(chL_.data(), chR_.data(), n);
        if (!finite) {
            std::fill(chL_.begin(), chL_.begin() + n, 0.0f);
            std::fill(chR_.begin(), chR_.begin() + n, 0.0f);
            for (auto& slot : inserts_[static_cast<size_t>(ch)]) slot.reset();
            macros_[static_cast<size_t>(ch)].reset();
            iso.reset();
            blewUp_.store(true, std::memory_order_relaxed);
        }
        // Tour 5 (kick): on the phone's speaker only, the kick's harmonics and click, before its
        // fader: on pad 1's strip, or on the drums' when that pad has none.
        if (ch == kFirstPad || (ch == kDrums && !channels[kFirstPad])) speakerKick_.process(chL_.data(), chR_.data(), n);
        float peak = 0.0f;
        const bool toGroup = grouped && group_[static_cast<size_t>(ch)];
        float* toL = pad ? padsL_.data() : toGroup ? grpL_.data() : mL_.data();
        float* toR = pad ? padsR_.data() : toGroup ? grpR_.data() : mR_.data();
        if (isLayer(ch)) {
            // Into its track's strip (processed after every layer's: kFirstLayer > the tracks' strips
            // in the order above), before or after the track's inserts.
            const auto t = static_cast<size_t>(layerTrack(ch));
            const bool pre = through_[static_cast<size_t>(ch)];
            auto& fed = pre ? fedPre_[t] : fedPost_[t];
            toL = (pre ? *preL_ : *postL_)[t].data();
            toR = (pre ? *preR_ : *postR_)[t].data();
            if (!fed) {
                std::fill(toL, toL + n, 0.0f);
                std::fill(toR, toR + n, 0.0f);
                fed = true;
            }
        }
        // Lot E: a « returns only » stem keeps every strip out of the mix (its sends still feed the buses).
        const bool toMix = stemMode_ < StemReturn0 || pad || isLayer(ch);
        // The strip after its fader, in place (chL_ is this strip's own until the next one), in
        // separate passes: each output sample gets the same sums in the same order as one pass
        // did, but a gain at rest is one value for the whole block, so the passes have no chain
        // from one sample to the next and run several samples at a time.
        float* sl = chL_.data();
        float* sr = chR_.data();
        if (s.gainL.atRest() && s.gainR.atRest()) {
            const float gl = s.gainL.target(), gr = s.gainR.target();
            for (int i = 0; i < n; ++i) {
                sl[i] *= gl;
                sr[i] *= gr;
            }
            s.gainL.snap(gl);
            s.gainR.snap(gr);
        } else {
            for (int i = 0; i < n; ++i) {
                sl[i] *= s.gainL.next();
                sr[i] *= s.gainR.next();
            }
        }
        if (toMix) {
            for (int i = 0; i < n; ++i) {
                toL[i] += sl[i];
                toR[i] += sr[i];
            }
        }
        // Only a finite strip may skip a send at 0: inf * 0 is NaN, and the bus would have had it.
        int stripFinite = -1;  // not looked at yet
        for (size_t b = 0; b < kBuses; ++b) {
            auto& send = s.sendGain[b];
            float* bl = busL_[b].data();
            float* br = busR_[b].data();
            if (send.atRest()) {
                const float g = send.target();
                send.snap(g);
                // A send at rest at +0 (atRest leaves -0 out) of a finite strip adds only zeros: a
                // bus starts the block at +0 and a sum of floats never makes -0 from it, so they
                // would change nothing.
                if (g == 0.0f) {
                    if (stripFinite < 0) stripFinite = allFinite(sl, sr, n) ? 1 : 0;
                    if (stripFinite) continue;
                }
                for (int i = 0; i < n; ++i) {
                    bl[i] += sl[i] * g;
                    br[i] += sr[i] * g;
                }
            } else {
                for (int i = 0; i < n; ++i) {
                    const float g = send.next();
                    bl[i] += sl[i] * g;
                    br[i] += sr[i] * g;
                }
            }
        }
        peak = blockPeak(sl, sr, n);
        blockPeaks[static_cast<size_t>(ch)] = peak;
    }
    // The whole mix into the buses (the build-up, a whole-mix throw).
    for (size_t b = 0; b < kBuses; ++b) {
        auto& g = masterSend_[b];
        if (g.target() <= 0.0f && g.current() <= 0.0f) continue;
        for (int i = 0; i < n; ++i) {
            // Back at rest on a frame of its own (not a block's): the same whatever the blocks.
            if (g.target() <= 0.0f && g.current() < 1e-5f) g.snap(0.0f);
            const float k = g.next();
            // The Musique bus is part of the whole mix.
            const float wl = grouped ? mL_[static_cast<size_t>(i)] + grpL_[static_cast<size_t>(i)] : mL_[static_cast<size_t>(i)];
            const float wr = grouped ? mR_[static_cast<size_t>(i)] + grpR_[static_cast<size_t>(i)] : mR_[static_cast<size_t>(i)];
            busL_[b][static_cast<size_t>(i)] += wl * k;
            busR_[b][static_cast<size_t>(i)] += wr * k;
        }
    }
    // Send returns, then the master inserts and the Live effects; the metronome / test tone after
    // them (a tape stop or the DJ filter must not take the click along), before the limiter.
    const float shareStep = 1.0f / (0.001f * kShareMs * rate_);
    for (size_t b = 0; b < kBuses; ++b) {
        auto& ret = busReturn_[b];
        // Turned by the live grid, or equalised (S4): into its own buffer first.
        auto& eq = returnEq_[b];
        float& lowShare = lowCutShare(strips_[kMaster], static_cast<int>(b));
        float& highShare = highCutShare(strips_[kMaster], static_cast<int>(b));
        const bool equalised = eq.active() || lowShare > 0.0f || highShare > 0.0f;
        const bool plain = ret.target() == 1.0f && ret.current() == 1.0f && !equalised;
        // Turned by the live grid: the effect plays into its own buffer, then into the mix scaled
        // (S5: or into the Musique bus).
        const bool retGroup = grouped && groupReturn_[b];
        float* mixL = retGroup ? grpL_.data() : mL_.data();
        float* mixR = retGroup ? grpR_.data() : mR_.data();
        float* outL = plain ? mixL : retL_.data();
        float* outR = plain ? mixR : retR_.data();
        if (!plain) {
            std::fill(retL_.begin(), retL_.begin() + n, 0.0f);
            std::fill(retR_.begin(), retR_.begin() + n, 0.0f);
        }
        // Lot E: a « dry » stem leaves every return out; a « returns » one keeps its bus's alone. The
        // bus still runs (its tail is the same in every stem of the export).
        const bool heard = stemMode_ == StemNormal || stemMode_ == StemReturn0 + static_cast<int>(b);
        if (!heard) {
            outL = retL_.data();
            outR = retR_.data();
            std::fill(retL_.begin(), retL_.begin() + n, 0.0f);
            std::fill(retR_.begin(), retR_.begin() + n, 0.0f);
        }
        if (b == 0) reverb_.process(busL_[b].data(), busR_[b].data(), outL, outR, n);
        else delay_.process(busL_[b].data(), busR_[b].data(), outL, outR, n);
        if (!heard) continue;
        if (plain) continue;
        if (equalised) {
            const bool lowOn = eq.lowCut > 0.0f, highOn = eq.highCut < 1.0f;
            for (int i = 0; i < n; ++i) {
                float l = retL_[static_cast<size_t>(i)], r = retR_[static_cast<size_t>(i)];
                if (lowOn || lowShare > 0.0f) {
                    const float fl = eq.hpL.process(l), fr = eq.hpR.process(r);
                    const float k = stepShare(lowShare, lowOn, shareStep);
                    l = k >= 1.0f ? fl : l + k * (fl - l);
                    r = k >= 1.0f ? fr : r + k * (fr - r);
                    if (k <= 0.0f) {
                        eq.hpL.reset();
                        eq.hpR.reset();
                    }
                }
                if (highOn || highShare > 0.0f) {
                    const float fl = eq.lpL.process(l), fr = eq.lpR.process(r);
                    const float k = stepShare(highShare, highOn, shareStep);
                    l = k >= 1.0f ? fl : l + k * (fl - l);
                    r = k >= 1.0f ? fr : r + k * (fr - r);
                    if (k <= 0.0f) {
                        eq.lpL.reset();
                        eq.lpR.reset();
                    }
                }
                retL_[static_cast<size_t>(i)] = l;
                retR_[static_cast<size_t>(i)] = r;
            }
        }
        for (int i = 0; i < n; ++i) {
            const float g = ret.next();
            mixL[i] += retL_[static_cast<size_t>(i)] * g;
            mixR[i] += retR_[static_cast<size_t>(i)] * g;
        }
        // Back at rest: the plain path again from the next block.
        if (std::fabs(ret.current() - ret.target()) < 1e-5f) ret.snap(ret.target());
    }
    // S5: the Musique bus, ducked once under the key, joins the mix.
    if (grouped) {
        if (groupDuck_.active()) groupDuck_.process(grpL_.data(), grpR_.data(), chunkKey_, n);
        for (int i = 0; i < n; ++i) {
            mL_[static_cast<size_t>(i)] += grpL_[static_cast<size_t>(i)];
            mR_[static_cast<size_t>(i)] += grpR_[static_cast<size_t>(i)];
        }
    }
    // Lot E: the mix as it comes into the master's processing, for « écoute A/B ».
    const bool comparing = !chainBypass_ && compare_->active();
    if (comparing) {
        std::copy(mL_.begin(), mL_.begin() + n, abL_.begin());
        std::copy(mR_.begin(), mR_.begin() + n, abR_.begin());
    }
    float masterLevel = blockPeak(mL_.data(), mR_.data(), n);
    if (activeInserts_[kMaster] > 0 && masterFxOn_) {
        processInserts(kMaster, mL_.data(), mR_.data(), n, masterLevel == 0.0f, true);
        masterLevel = std::max(masterLevel, blockPeak(mL_.data(), mR_.data(), n));
    } else {
        finishSwaps(kMaster);
    }
    stripLevel_[kMaster] = masterLevel;
    // The same guard as the strips', on the send effects and the master's own effects: one NaN
    // left there would keep the whole output silent for good. Checked before the Live effects,
    // which write what they hear into their memory with every NaN made 0 (the NaN's source would
    // then never be found nor reset), and once more after them, for their own state.
    auto finiteMix = [this, n]() { return allFinite(mL_.data(), mR_.data(), n); };
    if (!finiteMix()) {
        std::fill(mL_.begin(), mL_.begin() + n, 0.0f);
        std::fill(mR_.begin(), mR_.begin() + n, 0.0f);
        for (auto& slot : inserts_[kMaster]) slot.reset();
        reverb_.reset();
        delay_.reset();
        blewUp_.store(true, std::memory_order_relaxed);
    }
    // Always runs: the repeat and the tape stop need the last seconds already recorded.
    perf_.process(mL_.data(), mR_.data(), n);
    if (!finiteMix()) {
        std::fill(mL_.begin(), mL_.begin() + n, 0.0f);
        std::fill(mR_.begin(), mR_.begin() + n, 0.0f);
        perf_.recover();
        blewUp_.store(true, std::memory_order_relaxed);
    }

    // S4: the lows in mono (the side high-passed), before the master's gain and chain.
    float& monoShare = monoBassShare(strips_[kMaster]);
    if (monoBassHz_ > 0.0f || monoShare > 0.0f) {
        for (int i = 0; i < n; ++i) {
            const float l = mL_[static_cast<size_t>(i)], r = mR_[static_cast<size_t>(i)];
            const float mid = 0.5f * (l + r), wide = 0.5f * (l - r);
            const float high = monoBass_[1].process(monoBass_[0].process(wide));
            const float k = stepShare(monoShare, monoBassHz_ > 0.0f, shareStep);
            const float side = k >= 1.0f ? high : wide + k * (high - wide);
            mL_[static_cast<size_t>(i)] = mid + side;
            mR_[static_cast<size_t>(i)] = mid - side;
        }
        if (monoShare <= 0.0f) {
            for (auto& f : monoBass_) f.reset();
        }
    }
    // The master's gain, then the master chain (drive, clipper, true-peak limiter, meter), the
    // click / test tone added after the drive. Without the limiter (a pre-master export) the peaks
    // over 0 dBFS stay as they are, delayed the same.
    bool directBlewUp = false;
    // S7 (mix version 4, live): the master's fader here, before the chain, as in an export.
    const bool preFader = faderBeforeChain_ && !chainBypass_;
    const bool faderAtUnity = masterFader_.target() == 1.0f && masterFader_.current() == 1.0f;
    for (int i = 0; i < n; ++i) {
        float l = mL_[static_cast<size_t>(i)], r = mR_[static_cast<size_t>(i)];
        if (!std::isfinite(l)) l = 0.0f;
        if (!std::isfinite(r)) r = 0.0f;
        const float fader = preFader && !faderAtUnity ? masterFader_.next() : 1.0f;
        const float master = masterGain_.next() * fader;
        outL_[static_cast<size_t>(i)] = l * master;
        outR_[static_cast<size_t>(i)] = r * master;
        if (direct) {
            float d = direct[offset + i];
            if (!std::isfinite(d)) {
                d = 0.0f;
                directBlewUp = true;
            }
            // (REVIEW S7) The fader before the chain (mix version 4) still turns the click down, as
            // it did after the chain.
            click_[static_cast<size_t>(i)] = d * fader;
        }
    }
    MasterChain::Stats stats;
    if (chainBypass_) {
        for (int i = 0; i < n; ++i) {
            const float d = direct ? click_[static_cast<size_t>(i)] : 0.0f;
            outL_[static_cast<size_t>(i)] += d;
            outR_[static_cast<size_t>(i)] += d;
            stats.inPeak = std::max(stats.inPeak, std::max(std::fabs(outL_[static_cast<size_t>(i)]), std::fabs(outR_[static_cast<size_t>(i)])));
        }
    } else {
        stats = chain_->process(outL_.data(), outR_.data(), direct ? click_.data() : nullptr, n);
        if (comparing) compare_->process(abL_.data(), abR_.data(), outL_.data(), outR_.data(), n);
    }
    float masterPeak = 0.0f;
    for (int i = 0; i < n; ++i) {
        const float fader = faderAtUnity || preFader ? 1.0f : masterFader_.next();
        const float l = outL_[static_cast<size_t>(i)] * fader, r = outR_[static_cast<size_t>(i)] * fader;
        masterPeak = std::max(masterPeak, std::max(std::fabs(l), std::fabs(r)));
        if (outChannels == 1) {
            out[i] = 0.5f * (l + r);
        } else {
            out[i * outChannels] = l;
            out[i * outChannels + 1] = r;
            for (int c = 2; c < outChannels; ++c) out[i * outChannels + c] = 0.0f;
        }
    }
    for (int ch = 0; ch < kChannels; ++ch) storeMax(peaks_[static_cast<size_t>(ch)], blockPeaks[static_cast<size_t>(ch)]);
    storeMax(masterPeak_, masterPeak);
    storeMax(masterInPeak_, stats.inPeak);
    if (directBlewUp) blewUp_.store(true, std::memory_order_relaxed);
    limiterGainOut_.store(stats.minGain, std::memory_order_relaxed);
    storeMin(limiterMin_, stats.minGain);
}

float Mixer::blockPeak(const float* l, const float* r, int n) {
    // The largest size in the block, as the plain std::max loop gives it, NaN left out. Done on
    // the bits: the sizes of floats that are not NaN rank as their bit patterns do (sign
    // cleared), a NaN's pattern is above infinity's and counts as 0. Whole
    // numbers have a max the compiler runs four samples at a time; the answer is the same float.
    int32_t m = 0;
    for (int i = 0; i < n; ++i) {
        int32_t a, b;
        std::memcpy(&a, &l[i], sizeof a);
        std::memcpy(&b, &r[i], sizeof b);
        a &= 0x7fffffff;
        b &= 0x7fffffff;
        // As std::max(|l|, |r|) then std::max(peak, that): a NaN on the left drops the pair, a
        // NaN on the right drops itself.
        // Written with masks, not branches: a loop without a jump in it on every compiler.
        const int32_t keepA = -static_cast<int32_t>(a <= 0x7f800000);
        const int32_t keepB = -static_cast<int32_t>(b <= 0x7f800000);
        b &= keepA & keepB;
        a &= keepA;
        const int32_t ab = a > b ? a : b;
        m = m > ab ? m : ab;
    }
    float peak;
    std::memcpy(&peak, &m, sizeof peak);
    return peak;
}

// --- The Live page's switches --------------------------------------------------------------

void Mixer::setPerformance(int param, float v) {
    if (!std::isfinite(v)) return;
    const bool on = v > 0.5f;
    switch (param) {
        case PerformanceFx::kReverbReturn:
        case PerformanceFx::kEchoReturn: setBusReturn(param - PerformanceFx::kReverbReturn, 2.0f * std::clamp(v, 0.0f, 1.0f)); return;
        case PerformanceFx::ReverbFreeze:
            freezeWant_ = on;
            if (!lineWaits()) reverb_.setFreeze(on);
            return;
        case PerformanceFx::ThrowReverb:
        case PerformanceFx::ThrowEcho: throwEdge(kMaster, param - PerformanceFx::ThrowReverb, on); return;
        case PerformanceFx::Drop:
            // The buses' part of the drop, on the same bar line as the master's effects.
            if (on && !dropWant_) {
                if (clock_) dropPending_ = true;
                else liveReset();
            }
            dropWant_ = on;
            break;
        case PerformanceFx::ResetAll:
            if (on && !resetWant_) liveReset();
            resetWant_ = on;
            break;
        default: break;
    }
    perf_.setParam(param, v);
    if (param == PerformanceFx::BuildUp) updateMasterSends();
}

void Mixer::setClockRunning(bool on, bool rolling) {
    if (rolling != rolling_) {
        rolling_ = rolling;
        // P-36: a throw going on ends with the stop, but takes up what is left of its beat when ▶ comes
        // (with a count-in or not) before that beat is over.
        if (!rolling) throwsToFrames();
        bool changed = false;
        if (anyThrow_) {
            for (auto& strip : throws_) {
                for (auto& t : strip) {
                    if (!(rolling ? t.held : t.on && t.carried)) continue;
                    t.on = rolling;
                    t.held = !rolling;
                    changed = true;
                }
            }
        }
        if (changed) {
            updateTargets();
            updateMasterSends();
        }
    }
    if (on == clock_) return;
    // P-36: ▶ given again with a count-in: no step comes for a while, the throw's beat goes on in frames.
    if (!on) throwsToFrames();
    clock_ = on;
    perf_.setClock(on);
    if (on) lastStep_ = -1;  // C18T-12: the last play's step says nothing of this one's beats
    // ▶: the integrated loudness and the true peak count from here.
    if (on) chain_->meter().reset();
    if (on) return;
    // Stopped (or counting in): what waited for a line happens now.
    reverb_.setFreeze(freezeWant_);
    for (size_t ch = 0; ch < killWant_.size(); ++ch) {
        for (int b = 0; b < Isolator::kBands; ++b) (*isolators_)[ch].setKill(b, killWant_[ch][static_cast<size_t>(b)]);
    }
    for (int ch = 0; ch < kChannels; ++ch) {
        for (int b = 0; b < kBuses; ++b) {
            auto& t = throws_[static_cast<size_t>(ch)][static_cast<size_t>(b)];
            if (t.pending) startThrow(ch, b);
        }
    }
    if (dropPending_) liveReset();
    updateTargets();
    updateMasterSends();
}

void Mixer::throwEdge(int ch, int bus, bool on) {
    if (ch < 0 || ch >= kChannels || bus < 0 || bus >= kBuses) return;
    auto& t = throws_[static_cast<size_t>(ch)][static_cast<size_t>(bus)];
    // A press: the next beat line (at once without the grid or a transport).
    if (on && !t.want) {
        if (lineWaits()) {
            t.pending = true;
            anyThrow_ = true;
        } else {
            startThrow(ch, bus);
        }
    }
    t.want = on;
}

void Mixer::startThrow(int ch, int bus) {
    auto& t = throws_[static_cast<size_t>(ch)][static_cast<size_t>(bus)];
    t.pending = false;
    t.carried = t.held = false;
    t.on = true;
    // One beat: to the step a beat after this one (or a beat of frames with no transport).
    t.endStep = clock_ && lastStep_ >= 0 ? lastStep_ + 4 : -1;
    t.framesLeft = 4.0 * stepFrames_;
    anyThrow_ = true;
    updateTargets();
    updateMasterSends();
}

// The throws counting steps go on for what is left of their beat, counted in frames.
void Mixer::throwsToFrames() {
    for (auto& strip : throws_) {
        for (auto& t : strip) {
            if (!t.on || t.endStep < 0) continue;
            // P-36: the steps left, an odd one late by the swing; what the step in progress has already
            // lasted counts at its own length (the tempo may move at the restart itself).
            const double late = swing_ * ((t.endStep & 1) - (lastStep_ & 1));
            t.framesLeft = std::max(1.0, (t.endStep - lastStep_ + late - sinceStep_ / lineFrames_) * stepFrames_);
            t.endStep = -1;
            t.carried = true;
        }
    }
}

void Mixer::updateMasterSends() {
    for (int b = 0; b < kBuses; ++b) {
        const float t = throws_[kMaster][static_cast<size_t>(b)].on ? 1.0f : perf_.buildSend(b);
        masterSend_[static_cast<size_t>(b)].setTarget(t);
    }
}

void Mixer::liveLine(int step, int stepsPerBar) {
    if (step < 0) return;
    // C18T-N1: ▶ given again (or ■ then ▶ at once) starts the steps over with the clock never seen
    // stopped: the last play's steps say nothing of these ones.
    if (step <= lastStep_ && anyThrow_) throwsToFrames();
    lastStep_ = step;
    sinceStep_ = 0.0;
    lineFrames_ = stepFrames_;
    const int grid = perf_.gridSteps();
    const bool onGrid = grid <= 0 || step % grid == 0;
    if (dropPending_ && stepsPerBar > 0 && step % stepsPerBar == 0) liveReset();
    if (onGrid && reverb_.frozen() != freezeWant_) reverb_.setFreeze(freezeWant_);
    if (onGrid) {
        for (size_t ch = 0; ch < killWant_.size(); ++ch) {
            auto& iso = (*isolators_)[ch];
            for (int b = 0; b < Isolator::kBands; ++b) {
                if (iso.kill(b) != killWant_[ch][static_cast<size_t>(b)]) iso.setKill(b, killWant_[ch][static_cast<size_t>(b)]);
            }
        }
    }
    if (!anyThrow_) return;
    bool any = false, changed = false;
    for (int ch = 0; ch < kChannels; ++ch) {
        for (int b = 0; b < kBuses; ++b) {
            auto& t = throws_[static_cast<size_t>(ch)][static_cast<size_t>(b)];
            if (t.on && t.endStep >= 0 && step >= t.endStep) {
                t.on = false;
                changed = true;
            }
            // Throws wait for a beat line.
            if (t.pending && step % 4 == 0) {
                t.pending = false;
                t.on = true;
                t.endStep = step + 4;
                t.carried = t.held = false;
                t.framesLeft = 4.0 * stepFrames_;
                changed = true;
            }
            any |= t.on || t.pending || t.held;
        }
    }
    anyThrow_ = any;
    if (changed) {
        updateTargets();
        updateMasterSends();
    }
}

void Mixer::liveReset() {
    // « Tout remettre » (or the drop on its bar line): the freeze, the throws, the strips' kills and
    // the returns back at rest; the master's effects reset themselves (PerformanceFx).
    dropPending_ = false;
    freezeWant_ = false;
    reverb_.setFreeze(false);
    for (auto& strip : throws_) {
        for (auto& t : strip) t = Throw{t.want, false, false, -1, 0.0};
    }
    anyThrow_ = false;
    for (size_t ch = 0; ch < killWant_.size(); ++ch) {
        killWant_[ch].fill(false);
        for (int b = 0; b < Isolator::kBands; ++b) (*isolators_)[ch].setKill(b, false);
    }
    for (int b = 0; b < kBuses; ++b) setBusReturn(b, 1.0f);
    perf_.setParam(PerformanceFx::BuildUp, 0.0f);  // its sends close with the rest (the drop's bar line)
    updateTargets();
    updateMasterSends();
}

}  // namespace ps
