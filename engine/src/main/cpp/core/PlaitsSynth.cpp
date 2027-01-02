#include "PlaitsSynth.h"
#include "Params.h"
#include "Synth.h"

#include <algorithm>
#include <atomic>
#include <cmath>

#include "plaits/dsp/voice.h"

namespace ps {

namespace {

constexpr int kBlock = 12;  // plaits::kBlockSize
// Plaits is tuned for the module's actual 47872 Hz clock: at an exact 48 kHz it would be 4.6 cents
// sharp, and at another stream rate further off. Semitones to add at [rate].
float tuningFor(float rate) { return -12.0f * std::log2(rate / plaits::kCorrectedSampleRate); }

// Heavy models get fewer voices (measured cost per voice, Linux desktop, -O3): chords 1.9 %,
// particles 3 %, modal 6.2 %, bass drum 2.8 %; everything else under 1.1 %.
int voiceLimit(int model) {
    switch (model) {
        case 14: return 4;  // chords (already several notes per voice)
        case 18: return 3;  // particles
        case 20: return 2;  // modal resonator
        case 21: return 3;  // analog bass drum
        default: return PlaitsSynth::kVoices;
    }
}

struct Event {
    int at = 0;  // frames from the start of the current render() call
    int note = 0;
    float velocity = 0.0f;  // 0 = note off
};

}  // namespace

struct PlaitsSynth::Impl {
    struct Voice {
        plaits::Voice dsp;
        char buffer[16384];
        stmlib::BufferAllocator allocator;
        int note = -1;
        bool gate = false;
        bool retrigger = false;  // a held voice taken by a new note: one block of low trigger first
        float velocity = 0.0f;
        float level = 0.0f;  // our gate envelope, fed to Plaits' low-pass gate
        bool fastRelease = false;  // beyond a new model's voice limit: fade out within a few ms
        uint32_t age = 0;
        uint32_t onBlock = 0;  // block in which the current note started
        float velocityGain = 1.0f;  // sound version 3: this note's level from its velocity, glided per block
    };
    std::array<Voice, kVoices> voices;
    plaits::Patch patch{};
    std::array<float, ParamCount> params{0.0f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.3f, 0.8f, 0.5f};
    std::array<Event, 256> events{};
    int eventCount = 0;
    float out[kBlock] = {};
    int outPos = kBlock;  // samples of `out` already used
    uint32_t clock = 0;
    uint32_t block = 0;  // counts rendered blocks
    // Plaits' random generator is one global: each synth swaps its own state in while it renders,
    // so its noise never depends on the other tracks nor on the block size.
    static constexpr uint32_t kRandomSeed = 0x21u;
    uint32_t random = kRandomSeed;
    float bend = 0.0f, mod = 0.0f;  // live pitch bend (semitones) and mod wheel
    float attackStep = 0.0f, releaseCoef = 0.0f;
    float rate = 48000.0f;  // the stream's (prepare)
    bool velocityLevel = false;  // sound version 3 (setVelocityLevel)
    float tuning = tuningFor(48000.0f);

    void updatePatch() {
        patch.engine = static_cast<int>(std::lround(params[Model] * (kModels - 1)));
        patch.harmonics = params[Harmonics];
        patch.timbre = params[Timbre];
        patch.morph = params[Morph];
        patch.decay = params[Decay];
        patch.lpg_colour = params[Colour];
        patch.frequency_modulation_amount = 0.0f;
        patch.timbre_modulation_amount = 0.0f;
        patch.morph_modulation_amount = 0.0f;
        // Release 10 ms .. 2 s, per 12-sample block.
        const float releaseSeconds = 0.01f * std::pow(200.0f, params[Release]);
        releaseCoef = std::exp(-static_cast<float>(kBlock) / (releaseSeconds * rate));
        attackStep = static_cast<float>(kBlock) / (0.003f * rate);  // 3 ms
    }

    // False when a note-off must wait for the next block: its note started in this one and
    // would otherwise never be heard (a very short MIDI note).
    bool apply(const Event& e) {
        if (e.velocity > 0.0f) {
            const int limit = voiceLimit(patch.engine);
            Voice* v = nullptr;
            for (int k = 0; k < limit; ++k) if (voices[static_cast<size_t>(k)].note == e.note) v = &voices[static_cast<size_t>(k)];  // retrigger
            if (!v) {
                for (int k = 0; k < limit; ++k) {
                    auto& c = voices[static_cast<size_t>(k)];
                    if (!c.gate && c.level < 0.001f) { v = &c; break; }
                }
            }
            if (!v) {  // all busy: the quietest voice already let go (a held chord outlives quick notes)
                for (int k = 0; k < limit; ++k) {
                    auto& c = voices[static_cast<size_t>(k)];
                    if (!c.gate && (!v || c.level < v->level)) v = &c;
                }
            }
            if (!v) {  // else the oldest held one
                v = &voices[0];
                for (int k = 0; k < limit; ++k) if (voices[static_cast<size_t>(k)].age < v->age) v = &voices[static_cast<size_t>(k)];
            }
            v->retrigger = v->gate || v->level > 0.001f;
            v->note = e.note;
            v->gate = true;
            v->velocity = std::clamp(e.velocity, 0.0f, 1.0f);
            // A silent voice starts at its note's level at once; a sounding one glides there.
            if (!v->retrigger) v->velocityGain = 0.3f + 0.7f * v->velocity;
            v->fastRelease = false;
            v->age = ++clock;
            v->onBlock = block;
        } else {
            for (auto& c : voices) if (c.note == e.note && c.gate && c.onBlock == block) return false;
            for (auto& c : voices) if (c.note == e.note && c.gate) c.gate = false;
        }
        return true;
    }

    // One 12-sample block of every sounding voice into `out`.
    void renderBlock() {
        std::fill(out, out + kBlock, 0.0f);
        plaits::Voice::Frame frames[kBlock];
        // A Plaits voice is full scale: about -6 dB each keeps six notes from piling up too high.
        const float gain = params[Level] * Synth::gainOf(params[Gain]) * 0.5f / 32768.0f;
        for (auto& v : voices) {
            if (!v.gate && v.level < 1e-4f) {
                v.level = 0.0f;
                continue;
            }
            if (v.gate) v.level = std::min(1.0f, v.level + attackStep);
            else v.level *= v.fastRelease ? 0.6f : releaseCoef;
            plaits::Modulations m{};
            m.trigger_patched = true;
            m.level_patched = true;
            m.trigger = v.gate && !v.retrigger ? 1.0f : 0.0f;
            v.retrigger = false;
            m.level = v.level * (0.4f + 0.6f * v.velocity);
            plaits::Patch p = patch;
            p.note = static_cast<float>(v.note) + tuning + bend;
            p.timbre = std::min(1.0f, p.timbre + 0.5f * mod);
            v.dsp.Render(p, m, frames, kBlock);
            if (velocityLevel && velocityShapesLevel(patch.engine)) {
                // Towards the note's level within a few blocks (a voice taken by a softer note: no step).
                // Ramped within the block: a 30 % jump at a block's edge could click.
                const float g0 = gain * v.velocityGain;
                v.velocityGain += (0.3f + 0.7f * v.velocity - v.velocityGain) * 0.5f;
                const float step = (gain * v.velocityGain - g0) / kBlock;
                for (int i = 0; i < kBlock; ++i) out[i] += frames[i].out * (g0 + step * static_cast<float>(i + 1));
            } else {
                for (int i = 0; i < kBlock; ++i) out[i] += frames[i].out * gain;
            }
        }
    }
};

PlaitsSynth::PlaitsSynth() : impl_(std::make_unique<Impl>()) {
    for (auto& v : impl_->voices) {
        v.allocator.Init(v.buffer, sizeof(v.buffer));
        v.dsp.Init(&v.allocator);
    }
    impl_->updatePatch();
}

PlaitsSynth::~PlaitsSynth() = default;

void PlaitsSynth::prepare(int sampleRate) {
    // Plaits renders at whatever rate the stream runs: its tuning and our envelopes follow it.
    if (sampleRate > 0) {
        impl_->rate = static_cast<float>(sampleRate);
        impl_->tuning = tuningFor(impl_->rate);
    }
    impl_->updatePatch();
}

void PlaitsSynth::setParam(Param p, float value) {
    // A NaN would become a table index inside Plaits (decay, colour): out of bounds.
    if (p < 0 || p >= ParamCount || !clampSetting(impl_->params[static_cast<size_t>(p)], value, 0.0f, 1.0f)) return;
    impl_->updatePatch();
    if (p == Model) {
        // A heavier model has fewer voices: release the ones beyond its limit.
        for (int k = voiceLimit(impl_->patch.engine); k < kVoices; ++k) {
            auto& v = impl_->voices[static_cast<size_t>(k)];
            v.gate = false;
            v.fastRelease = true;
        }
    }
}

void PlaitsSynth::setBend(float semitones) { impl_->bend = semitones; }
void PlaitsSynth::setMod(float amount) { impl_->mod = amount; }

void PlaitsSynth::noteOn(int note, float velocity, int offset) {
    auto& im = *impl_;
    if (im.eventCount < static_cast<int>(im.events.size())) im.events[static_cast<size_t>(im.eventCount++)] = {std::max(0, offset), note, std::max(velocity, 0.01f)};
}

void PlaitsSynth::noteOff(int note, int offset) {
    auto& im = *impl_;
    if (im.eventCount < static_cast<int>(im.events.size())) im.events[static_cast<size_t>(im.eventCount++)] = {std::max(0, offset), note, 0.0f};
}

void PlaitsSynth::allNotesOff() {
    for (auto& v : impl_->voices) v.gate = false;
    impl_->eventCount = 0;
}

void PlaitsSynth::drop() {
    auto& im = *impl_;
    allNotesOff();
    for (auto& v : im.voices) {
        if (v.level > 0.0f) {
            // Plaits' models keep their strings and envelopes ringing inside: from new (its own buffer).
            v.allocator.Init(v.buffer, sizeof(v.buffer));
            v.dsp.Init(&v.allocator);
        }
        v.level = 0.0f;
        v.note = -1;
        v.fastRelease = v.retrigger = false;
    }
    std::fill(im.out, im.out + kBlock, 0.0f);
    im.outPos = kBlock;
}

static_assert(std::atomic<uint32_t>::is_always_lock_free, "the noise generator's state must be lock-free on the audio thread");

void PlaitsSynth::render(float* mono, int numFrames) {
    auto& im = *impl_;
    // Insertion sort, stable and allocation-free (std::stable_sort may allocate a buffer).
    for (int k = 1; k < im.eventCount; ++k) {
        const Event e = im.events[static_cast<size_t>(k)];
        int j = k - 1;
        while (j >= 0 && im.events[static_cast<size_t>(j)].at > e.at) {
            im.events[static_cast<size_t>(j + 1)] = im.events[static_cast<size_t>(j)];
            --j;
        }
        im.events[static_cast<size_t>(j + 1)] = e;
    }
    int next = 0;
    // This synth's own noise sequence swapped in while it renders (one atomic step each way: see
    // stmlib/utils/random.h). Another engine rendering at the same moment on another thread may
    // draw from it too: its noise is then not the same from one render to the next, never unsafe.
    const uint32_t sharedRandom = stmlib::Random::Exchange(im.random);
    for (int i = 0; i < numFrames; ++i) {
        if (im.outPos >= kBlock) {
            // Events due by this block's first frame start with it (at most 11 samples late): the
            // block an event lands in never depends on how the callback is cut (the next call's
            // events cannot be seen yet, so taking them early would depend on it).
            while (next < im.eventCount && im.events[static_cast<size_t>(next)].at <= i) {
                if (!im.apply(im.events[static_cast<size_t>(next)])) break;  // the rest waits a block
                ++next;
            }
            im.renderBlock();
            ++im.block;
            im.outPos = 0;
        }
        mono[i] += im.out[im.outPos++];
    }
    im.random = stmlib::Random::Exchange(sharedRandom);
    // Events past this call (offset beyond numFrames) move to the next one.
    int kept = 0;
    for (int k = next; k < im.eventCount; ++k) {
        Event e = im.events[static_cast<size_t>(k)];
        e.at = std::max(0, e.at - numFrames);
        im.events[static_cast<size_t>(kept++)] = e;
    }
    im.eventCount = kept;
}

void PlaitsSynth::restartNoise() { impl_->random = Impl::kRandomSeed; }

void PlaitsSynth::setVelocityLevel(bool on) { impl_->velocityLevel = on; }

int PlaitsSynth::activeVoices() const {
    int n = 0;
    for (const auto& v : impl_->voices) if (v.gate || v.level > 1e-4f) ++n;
    return n;
}

}  // namespace ps
