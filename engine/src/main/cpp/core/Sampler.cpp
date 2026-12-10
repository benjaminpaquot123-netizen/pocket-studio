#include "Sampler.h"

#include <algorithm>
#include <array>
#include <cmath>

#include "Pan.h"

namespace ps {

Sampler::~Sampler() {
    for (auto*& s : slots_) {
        if (s && s->release()) delete s;
        s = nullptr;
    }
    for (auto*& s : held_) {
        if (s && s->release()) delete s;
        s = nullptr;
    }
    for (auto& pad : layers_) {
        for (auto& l : pad) {
            if (l.sample && l.sample->release()) delete l.sample;
            l.sample = nullptr;
        }
    }
    for (auto& pad : layerHeld_) {
        for (auto*& s : pad) {
            if (s && s->release()) delete s;
            s = nullptr;
        }
    }
    collectGarbage();
}

void Sampler::releaseWhenSilent(int slot, Sample* s) {
    if (!s) return;
    if (voices_[slot].sample != s && tails_[slot].sample != s) {
        retire(s);
        return;
    }
    for (auto*& h : layerHeld_[slot]) {
        if (!h) {
            h = s;
            return;
        }
    }
    // More replaced sounds still ringing than room to hold them (sounds swapped faster than they
    // fade): the pad goes quiet at once, and they all go.
    voices_[slot] = Voice{};
    tails_[slot] = Voice{};
    if (held_[slot]) {
        retire(held_[slot]);
        held_[slot] = nullptr;
    }
    releaseSilentHeld(slot);
    retire(s);
}

void Sampler::releaseSilentHeld(int slot) {
    for (auto*& h : layerHeld_[slot]) {
        if (h && voices_[slot].sample != h && tails_[slot].sample != h) {
            retire(h);
            h = nullptr;
        }
    }
}

void Sampler::installLayer(int slot, int layer, int velocityLow, int velocityHigh, Sample* sample) {
    if (slot < 0 || slot >= kSlots || layer < 0 || layer >= kLayers) {
        retire(sample);
        return;
    }
    Layer& l = layers_[static_cast<size_t>(slot)][static_cast<size_t>(layer)];
    const int low = std::clamp(std::min(velocityLow, velocityHigh), 0, 127);
    const int high = std::clamp(std::max(velocityLow, velocityHigh), 0, 127);
    if (sample == l.sample) {  // the same sound again: only its range may change
        retire(sample);
        if (l.sample) {
            l.low = low;
            l.high = high;
        }
        return;
    }
    Sample* old = l.sample;
    if (old && !sample) --layerCount_[slot];
    if (!old && sample) ++layerCount_[slot];
    l = Layer{sample, low, high};
    if (!has(slot)) pendingOffset_[slot] = -1;
    releaseWhenSilent(slot, old);
}

const Sample* Sampler::pick(int slot, float velocity) {
    if (layerCount_[slot] == 0) return slots_[slot];
    const int v = static_cast<int>(std::lround(std::clamp(velocity, 0.0f, 1.0f) * 127.0f));
    const auto& pad = layers_[static_cast<size_t>(slot)];
    auto distance = [v](const Layer& l) { return v < l.low ? l.low - v : v > l.high ? v - l.high : 0; };
    int best = 1 << 30, count = 0, first = 0;
    for (int i = 0; i < kLayers; ++i) {
        const Layer& l = pad[static_cast<size_t>(i)];
        if (!l.sample) continue;
        const int d = distance(l);
        if (d < best) {
            best = d;
            count = 1;
            first = i;
        } else if (d == best) {
            ++count;
        }
    }
    uint32_t& turn = roundRobin_[static_cast<size_t>(slot)][static_cast<size_t>(first)];
    const int k = static_cast<int>(turn++ % static_cast<uint32_t>(std::max(1, count)));
    int seen = 0;
    for (const Layer& l : pad) {
        if (l.sample && distance(l) == best && seen++ == k) return l.sample;
    }
    return slots_[slot];
}

void Sampler::prepare(int sampleRate) {
    sampleRate_ = sampleRate;
    swapFadeFrames_ = std::max(1, sampleRate / 200);
    stopAll();
}

void Sampler::retire(Sample* s) {
    if (s && s->release() && !retired_.push(s)) {
        // Queue full (512 releases without a collection): leak rather than free here.
        ++leaked_;
    }
}

void Sampler::install(int slot, Sample* sample) {
    if (slot < 0 || slot >= kSlots) {
        retire(sample);
        return;
    }
    // Same sound again (undo, back to the app, resync): keep playing, drop the extra reference.
    if (sample == slots_[slot] && layerCount_[slot] == 0) {
        retire(sample);
        return;
    }
    Sample* old = slots_[slot];
    Voice& voice = voices_[slot];
    Voice& tail = tails_[slot];
    // A sound replaced less than 5 ms ago is still fading: it goes now (only one fade per slot).
    if (held_[slot]) {
        if (tail.sample == held_[slot]) tail = Voice{};
        retire(held_[slot]);
        held_[slot] = nullptr;
    }
    if (voice.sample) {
        // No hard cut: the old sound fades out on the tail (a fading hit there is let go).
        const Voice was = voice;
        tail = was;
        tail.fade = tail.fadeLength = swapFadeFrames_;
        voice = Voice{};
        // A loop goes on with the new sound at the same point of its region (a tempo-fitted copy
        // replaced after a tempo change keeps its place in the bar), fading in under the old one.
        if (was.loop && sample) {
            Voice v;
            shape(v, sample, params_[slot], was.velocity, was.hitPitch, nullptr);  // a loop ignores the end shape
            const double span = was.hi - was.lo;
            double phase = span > 0.0 ? (was.pos - was.lo) / span : 0.0;
            phase = std::clamp(phase, 0.0, 1.0);
            v.pos = std::min(v.lo + phase * (v.hi - v.lo), std::max(v.lo, v.hi - 1.0));
            v.gainL = was.gainL;
            v.gainR = was.gainR;
            v.age = was.age;  // the envelope goes on where it was
            v.fadeIn = v.fadeInLength = swapFadeFrames_;
            voice = v;
        }
    }
    slots_[slot] = sample;
    ends_[slot] = analyzeEnd(sample, sampleRate_);
    // The old sound is let go once its tail no longer plays it (end of render()).
    if (old && tail.sample == old) held_[slot] = old;
    else retire(old);
    // A base sound replaces the pad's layers.
    for (Layer& l : layers_[static_cast<size_t>(slot)]) {
        Sample* s = l.sample;
        l = Layer{};
        releaseWhenSilent(slot, s);
    }
    layerCount_[slot] = 0;
    if (!sample) pendingOffset_[slot] = -1;  // a hit waiting for this frame plays the new sound
}

void Sampler::setParam(int slot, int param, float v) {
    if (slot < 0 || slot >= kSlots || !std::isfinite(v)) return;
    PadParams& p = params_[slot];
    switch (param) {
        case Start: p.start = std::clamp(v, 0.0f, 0.999f); break;
        case End: p.end = std::clamp(v, 0.001f, 1.0f); break;
        case Pitch: p.pitch = std::clamp(v, -24.0f, 24.0f); break;
        case Reverse: p.reverse = v > 0.5f; break;
        case Loop: p.loop = v > 0.5f; break;
        case Attack: p.attack = std::clamp(v, 0.0f, 2.0f); break;
        case Decay: p.decay = std::clamp(v, 0.0f, 2.0f); break;
        case Sustain: p.sustain = std::clamp(v, 0.0f, 1.0f); break;
        case Release:
            p.release = std::clamp(v, 0.0f, 2.0f);
            p.releaseChosen = std::fabs(p.release - PadParams{}.release) > 1e-6f;
            break;
        case Choke: p.choke = std::clamp(static_cast<int>(std::lround(v)), 0, kChokeGroups); break;
        case Gain: p.gain = std::clamp(v, 0.0f, 2.0f); break;
        default: break;
    }
}

void Sampler::trigger(int slot, float velocity, int frameOffset, float pan, float pitch) {
    if (!has(slot)) return;
    pendingOffset_[slot] = std::max(0, frameOffset);
    pendingVelocity_[slot] = std::clamp(velocity, 0.0f, 1.0f);
    pendingPan_[slot] = std::isfinite(pan) ? pan : 0.0f;
    pendingPitch_[slot] = std::isfinite(pitch) ? pitch : 0.0f;
}

void Sampler::fadeOut(int slot) {
    if (!voices_[slot].sample) return;
    tails_[slot] = voices_[slot];
    tails_[slot].fade = tails_[slot].fadeLength = kFadeFrames;
    voices_[slot] = Voice{};
}

Sampler::EndShape Sampler::analyzeEnd(const Sample* s, int sampleRate) {
    EndShape e;
    if (!s || !s->data() || sampleRate <= 0) return e;
    constexpr int kWindows = 512;
    const int64_t w = std::max(1, sampleRate / 200);  // 5 ms
    const int64_t frames = s->frames();
    if (frames < 4 * w || frames > kWindows * w) return e;
    const int ch = s->channels();
    const float* d = s->data();
    std::array<float, kWindows> lv{};
    const int n = static_cast<int>((frames + w - 1) / w);
    float peak = 0.0f;
    // Runs in the audio callback (InstallSample): first channel, one frame in kStride, so a
    // 16-pad kit stays far under a callback's budget.
    constexpr int64_t kStride = 4;
    const auto rms = [&](int64_t a, int64_t b) {
        float sum = 0.0f;
        int64_t count = 0;
        for (int64_t f = a; f < b; f += kStride, ++count) sum += d[f * ch] * d[f * ch];
        return count > 0 ? std::sqrt(sum / static_cast<float>(count)) : 0.0f;
    };
    for (int i = 0; i < n; ++i) {
        const int64_t a = i * w, b = std::min(frames, a + w);
        lv[static_cast<size_t>(i)] = rms(a, b);
        peak = std::max(peak, lv[static_cast<size_t>(i)]);
    }
    if (peak <= 0.0f) return e;
    const float ringing = peak * 0.005623f;  // -45 dB
    const float quiet = peak * 0.003162f;    // -50 dB
    const float halfWindow = 0.0025f;        // seconds
    // A cut inside the file: a ringing window, the next 24 dB under it, nothing over -50 dB after.
    for (int i = 4; i + 1 < n; ++i) {
        const float l = lv[static_cast<size_t>(i)];
        if (l <= ringing || lv[static_cast<size_t>(i + 1)] >= l * 0.0631f) continue;
        float after = 0.0f;
        for (int j = i + 1; j < n; ++j) after = std::max(after, lv[static_cast<size_t>(j)]);
        if (after >= quiet) continue;
        e.cut = (i + 1) * w;
        e.fade = halfWindow * l / quiet;
        return e;
    }
    // A file that stops while it still rings: a fade long enough to reach -50 dB smoothly.
    // The last full window before the end (a partial one can hold a single frame near zero).
    const float last = rms(frames - w, frames);
    const float fade = halfWindow * last / quiet;
    if (fade > 0.03f) e.fade = fade;
    return e;
}

void Sampler::shape(Voice& v, const Sample* s, const PadParams& p, float velocity, float pitch,
                    const EndShape* end) const {
    const double frames = static_cast<double>(s->frames());
    double lo = std::floor(std::min(p.start, p.end) * frames);
    double hi = std::floor(std::max(p.start, p.end) * frames);
    // Lot KICK-4: a one-shot played forward stops before a cut inside its file.
    const bool ends = end && !p.loop && !p.releaseChosen && !p.reverse;
    if (ends && end->cut > 0 && static_cast<double>(end->cut) > lo) hi = std::min(hi, static_cast<double>(end->cut));
    if (hi - lo < 1.0) hi = std::min(frames, lo + 1.0);
    const double rate = std::pow(2.0, std::clamp(p.pitch + pitch, -36.0f, 36.0f) / 12.0);
    v.sample = s;
    v.lo = lo;
    v.hi = hi;
    v.step = p.reverse ? -rate : rate;
    v.loop = p.loop;
    v.velocity = velocity;
    v.hitPitch = pitch;
    v.gain = velocity * p.gain;
    v.length = static_cast<int64_t>((hi - lo) / rate);
    const float sr = static_cast<float>(sampleRate_);
    v.attackFrames = p.attack * sr;
    v.decayFrames = p.decay * sr;
    v.sustain = p.sustain;
    // Never let the release eat more than half of a short sound.
    v.releaseFrames = std::max(1.0f, std::min(p.release * sr, 0.5f * static_cast<float>(v.length)));
    // Lot KICK-3 (K3-4): a one-shot whose file stops while it still rings (a kick cut at -25 dB)
    // fades out over at least 30 ms, at most a quarter of the sound, instead of 3 ms: a « tac » at
    // the end otherwise. A file that ends in silence is not changed (its last 30 ms are silent);
    // a release the user chose (Pad Live « Fin ») is kept as it is.
    if (!p.loop && !p.releaseChosen)
        v.releaseFrames = std::max(v.releaseFrames, std::min(0.03f * sr, 0.25f * static_cast<float>(v.length)));
    // Lot KICK-4 (K4-2, K4-3): a file cut while it rings louder fades out longer, to -50 dB (a quarter at most).
    // Only when the region reaches the file's end or its cut (a user trim keeps its own end).
    const bool reachesEnd = ends && hi >= (end->cut > 0 ? std::min(frames, static_cast<double>(end->cut)) : frames) - 1.0;
    if (reachesEnd && end->fade > 0.0f)
        v.releaseFrames = std::max(v.releaseFrames, std::min(end->fade * sr / static_cast<float>(std::fabs(v.step)),
                                                             0.25f * static_cast<float>(v.length)));
}

void Sampler::start(int slot, float velocity, float pan, float pitch) {
    const PadParams& p = params_[slot];
    fadeOut(slot);  // the other pads of a choke group were cut at this frame by render()
    const Sample* sound = pick(slot, velocity);
    if (!sound) return;
    Voice v;
    shape(v, sound, p, velocity, pitch, sound == slots_[slot] ? &ends_[slot] : nullptr);
    v.pos = p.reverse ? v.hi - 1.0 : v.lo;
    panGains(pan, v.gainL, v.gainR);
    voices_[slot] = v;
}

void Sampler::releaseLoops() {
    for (int slot = 0; slot < kSlots; ++slot) {
        if (voices_[slot].loop) fadeOut(slot);
    }
}

void Sampler::stopAll() {
    voices_.fill(Voice{});
    tails_.fill(Voice{});
    pendingOffset_.fill(-1);
    for (auto*& s : held_) {
        retire(s);
        s = nullptr;
    }
    for (int slot = 0; slot < kSlots; ++slot) releaseSilentHeld(slot);
}

void Sampler::renderVoice(Voice& v, float* left, float* right, int from, int to) {
    const Sample* s = v.sample;
    if (!s) return;
    const int ch = s->channels();
    const float* d = s->data();
    const int64_t last = s->frames() - 1;
    // Channel c of frame i (a mono sound gives the same to both sides).
    auto at = [&](int64_t i, int c) {
        i = std::clamp<int64_t>(i, 0, last);
        return ch == 2 ? d[i * 2 + c] : d[i];
    };
    auto hermite = [&](int64_t i1, float t, int c) {
        const float y0 = at(i1 - 1, c), y1 = at(i1, c), y2 = at(i1 + 1, c), y3 = at(i1 + 2, c);
        const float c1 = 0.5f * (y2 - y0);
        const float c2 = y0 - 2.5f * y1 + 2.0f * y2 - 0.5f * y3;
        const float c3 = 0.5f * (y3 - y0) + 1.5f * (y1 - y2);
        return ((c3 * t + c2) * t + c1) * t + y1;
    };
    for (int i = from; i < to; ++i) {
        if (!v.loop && (v.pos >= v.hi || v.pos < v.lo)) {
            v.sample = nullptr;
            return;
        }
        // 4-point Hermite interpolation: clean pitch shifts.
        const int64_t i1 = static_cast<int64_t>(std::floor(v.pos));
        const float t = static_cast<float>(v.pos - static_cast<double>(i1));
        const float xl = hermite(i1, t, 0);
        const float xr = ch == 2 ? hermite(i1, t, 1) : xl;

        // Envelope: attack, decay to sustain, release before the end of a one-shot.
        const float age = static_cast<float>(v.age);
        float env = 1.0f;
        if (age < v.attackFrames) {
            env = age / v.attackFrames;
        } else if (v.decayFrames > 0.0f) {
            const float k = std::min(1.0f, (age - v.attackFrames) / v.decayFrames);
            env = 1.0f - (1.0f - v.sustain) * k;
        } else {
            env = v.sustain;
        }
        if (!v.loop) {
            const float remaining = static_cast<float>(v.length - v.age);
            if (remaining < v.releaseFrames) env *= std::max(0.0f, remaining / v.releaseFrames);
        }
        float g = env * v.gain;
        if (v.fadeIn > 0) {
            g *= 1.0f - static_cast<float>(v.fadeIn) / static_cast<float>(v.fadeInLength);
            --v.fadeIn;
        }
        if (v.fade > 0) g *= static_cast<float>(v.fade) / static_cast<float>(v.fadeLength);
        left[i] += xl * g * v.gainL;
        right[i] += xr * g * v.gainR;
        if (v.fade > 0 && --v.fade == 0) {
            v.sample = nullptr;
            return;
        }
        ++v.age;
        v.pos += v.step;
        if (v.loop) {
            const double span = v.hi - v.lo;
            if (v.pos >= v.hi) v.pos -= span * std::floor((v.pos - v.lo) / span);
            else if (v.pos < v.lo) v.pos += span * std::ceil((v.lo - v.pos) / span);
        }
    }
}

void Sampler::render(float* left, float* right, int numFrames) {
    std::array<float*, kSlots> ls, rs;
    ls.fill(left);
    rs.fill(right);
    render(ls.data(), rs.data(), numFrames);
}

void Sampler::render(float* const* lefts, float* const* rights, int numFrames) {
    // Choke groups: a hit cuts the other pads of its group at the hit's own frame.
    std::array<int, kSlots> cutAt;
    cutAt.fill(-1);
    for (int slot = 0; slot < kSlots; ++slot) {
        const int at = pendingOffset_[slot];
        const int group = params_[slot].choke;
        if (at < 0 || at >= numFrames || group == 0) continue;
        for (int other = 0; other < kSlots; ++other) {
            if (other != slot && params_[other].choke == group && (cutAt[other] < 0 || at < cutAt[other])) cutAt[other] = at;
        }
    }
    for (int slot = 0; slot < kSlots; ++slot) {
        float* left = lefts[slot];
        float* right = rights[slot];
        int at = pendingOffset_[slot];
        if (at >= numFrames) {
            pendingOffset_[slot] = at - numFrames;
            at = -1;
        }
        int cut = cutAt[slot];
        int pos = 0;
        // Up to two events in time order: a cut from the group, this pad's own hit.
        while (cut >= 0 || at >= 0) {
            const bool cutFirst = cut >= 0 && (at < 0 || cut <= at);
            const int when = cutFirst ? cut : at;
            renderVoice(voices_[slot], left, right, pos, when);
            renderVoice(tails_[slot], left, right, pos, when);
            pos = when;
            if (cutFirst) {
                fadeOut(slot);
                cut = -1;
            } else {
                start(slot, pendingVelocity_[slot], pendingPan_[slot], pendingPitch_[slot]);
                pendingOffset_[slot] = -1;
                at = -1;
            }
        }
        renderVoice(voices_[slot], left, right, pos, numFrames);
        renderVoice(tails_[slot], left, right, pos, numFrames);
        // A replaced sound whose fade is over (or was cut by a new hit) can go.
        if (held_[slot] && tails_[slot].sample != held_[slot] && voices_[slot].sample != held_[slot]) {
            retire(held_[slot]);
            held_[slot] = nullptr;
        }
        releaseSilentHeld(slot);
    }
}

void Sampler::collectGarbage() {
    Sample* s = nullptr;
    while (retired_.pop(s)) delete s;
}

}  // namespace ps
