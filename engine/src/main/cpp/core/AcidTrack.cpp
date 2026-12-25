#include "AcidTrack.h"
#include "Params.h"

#include <algorithm>
#include <cmath>

// Open303 headers are not written for -Wall -Wextra and type-pun through pointers.
#pragma GCC diagnostic push
#pragma GCC diagnostic ignored "-Wall"
#pragma GCC diagnostic ignored "-Wextra"
#pragma GCC diagnostic ignored "-Wstrict-aliasing"
#include "rosic_Open303.h"
#pragma GCC diagnostic pop

namespace ps {

// Exposes Open303's note primitives. Its public noteOn() keeps a std::list of held notes,
// which allocates: the engine never calls it from the audio thread.
class AcidVoice : public rosic::Open303 {
public:
    void trigger(int key, bool accent) { triggerNote(key, accent); }
    void slide(int key, bool accent) { slideToNote(key, accent); }
    void gateOff() { ampEnv.noteOff(); }
};

int32_t AcidStep::pack() const {
    return (note & 0xF) | ((std::clamp(octave, -1, 2) + 1) << 4) | (accent ? 1 << 6 : 0) |
           (slide ? 1 << 7 : 0) | (gate ? 1 << 8 : 0);
}

AcidStep AcidStep::unpack(int32_t bits) {
    AcidStep s;
    s.note = std::clamp(bits & 0xF, 0, 12);
    s.octave = std::clamp(((bits >> 4) & 0x3) - 1, -1, 2);
    s.accent = (bits >> 6) & 1;
    s.slide = (bits >> 7) & 1;
    s.gate = (bits >> 8) & 1;
    return s;
}

AcidTrack::AcidTrack() : voice_(std::make_unique<AcidVoice>()) {
    automated_.fill(-1.0f);
    voice_->setVolume(-6.0);
    // Musical defaults: squelchy but not screaming.
    setParam(Cutoff, 0.35f);
    setParam(Resonance, 0.7f);
    setParam(EnvMod, 0.5f);
    setParam(Decay, 0.3f);
    setParam(Accent, 0.6f);
    setParam(Tuning, 0.5f);
    setParam(Waveform, 0.0f);
    setParam(Drive, 0.3f);
    setParam(Level, 0.7f);
}

AcidTrack::~AcidTrack() = default;

void AcidTrack::prepare(int sampleRate) {
    if (sampleRate > 0) dcCoef_ = std::exp(-2.0f * 3.14159265f * 5.0f / static_cast<float>(sampleRate));  // 5 Hz: -0.1 dB at 32 Hz
    dcIn_ = dcOut_ = 0.0f;
    // Keeps the sound settings; only rebuilds what depends on the sample rate.
    if (sampleRate != sampleRate_) {
        voice_->setSampleRate(sampleRate);
        sampleRate_ = sampleRate;
    }
    pending_.offset = -1;
}

void AcidTrack::setStep(int index, AcidStep step) {
    if (index >= 0 && index < kMaxSteps) steps_[static_cast<size_t>(index)] = step;
}

void AcidTrack::setLength(int steps) { length_ = std::clamp(steps, 1, kMaxSteps); }

void AcidTrack::setRoot(int midiNote) { root_ = std::clamp(midiNote, 24, 60); }

void AcidTrack::setParam(Param param, float value) {
    if (std::isnan(value)) return;  // see Params.h
    const double v = std::clamp(static_cast<double>(value), 0.0, 1.0);
    switch (param) {
        case Cutoff: voice_->setCutoff(314.0 * std::pow(2394.0 / 314.0, v)); break;
        case Resonance: voice_->setResonance(100.0 * v); break;
        case EnvMod: voice_->setEnvMod(100.0 * v); break;
        case Decay: voice_->setDecay(200.0 * std::pow(10.0, v)); break;
        case Accent: voice_->setAccent(100.0 * v); break;
        case Tuning: voice_->setTuning(440.0 * std::pow(2.0, (v - 0.5) * 2.0)); break;  // +/- 1 octave
        case Waveform: voice_->setWaveform(v); break;
        case Drive:
            drive_ = static_cast<float>(v);
            driveGain_ = 1.0f + 9.0f * drive_;
            makeup_ = 1.0f / std::tanh(driveGain_);  // keeps loudness steady as drive changes
            break;
        case Level: level_ = static_cast<float>(v); break;
        default: break;
    }
}

void AcidTrack::automate(Param param, float value, int frameOffset) {
    if (param < 0 || param >= ParamCount) return;
    // Two steps in one block: the earlier one's settings take effect now.
    if (automatedAt_ >= 0 && frameOffset != automatedAt_) applyAutomated();
    automated_[static_cast<size_t>(param)] = std::clamp(value, 0.0f, 1.0f);
    automatedAt_ = std::max(0, frameOffset);
}

void AcidTrack::applyAutomated() {
    for (int p = 0; p < ParamCount; ++p) {
        float& v = automated_[static_cast<size_t>(p)];
        if (v >= 0.0f) setParam(static_cast<Param>(p), v);
        v = -1.0f;
    }
    automatedAt_ = -1;
}

void AcidTrack::onStep(int frameOffset, int step, double samplesPerStep) {
    if (liveKey_ >= 0) {
        previousSlide_ = false;
        return;
    }
    const int index = step % length_;
    const AcidStep& s = steps_[static_cast<size_t>(index)];
    if (!s.gate) {
        // A note held to slide into this step that has none (the line changed under it: a scene
        // swap, a live launch or stop): it lets go here instead of droning on.
        if (sounding_ && releaseCountdown_ < 0 && pending_.offset < 0) releaseCountdown_ = frameOffset + 1;
        previousSlide_ = false;
        return;
    }
    const AcidStep& next = steps_[static_cast<size_t>((index + 1) % length_)];
    const bool holdIntoNext = s.slide && next.gate;
    pending_.offset = frameOffset;
    pending_.key = std::clamp(root_ + s.note + 12 * s.octave, 0, 127);
    pending_.accent = s.accent;
    pending_.slide = previousSlide_ && sounding_;
    // Normal notes are released after half a step, like the original gate.
    pending_.releaseAfter = holdIntoNext ? -1 : static_cast<int>(samplesPerStep * 0.5);
    previousSlide_ = holdIntoNext;
}

void AcidTrack::liveNote(int key, bool accent) {
    if (key < 0) {
        if (liveKey_ >= 0 && pending_.offset >= 0) {
            // A tap shorter than a block: the note has not started yet. It plays, briefly, then
            // lets go (its release was lost: it rang on until the next one).
            pending_.releaseAfter = std::max(1, sampleRate_ / 100);
        } else if (liveKey_ >= 0 && sounding_) {
            releaseCountdown_ = 1;
        }
        liveKey_ = -1;
        return;
    }
    pending_.offset = 0;
    pending_.key = std::clamp(key, 0, 127);
    pending_.accent = accent;
    pending_.slide = liveKey_ >= 0 && sounding_;
    pending_.releaseAfter = -1;
    liveKey_ = pending_.key;
}

void AcidTrack::stop() {
    liveKey_ = -1;
    pending_.offset = -1;
    if (automatedAt_ >= 0) applyAutomated();
    releaseCountdown_ = 1;
    previousSlide_ = false;
}

void AcidTrack::render(float* mono, int numFrames) {
    for (int i = 0; i < numFrames; ++i) {
        // The step's automated settings first, so that its note starts with them.
        if (i == automatedAt_) applyAutomated();
        if (i == pending_.offset) {
            if (pending_.slide) {
                voice_->slide(pending_.key, pending_.accent);
            } else {
                voice_->trigger(pending_.key, pending_.accent);
            }
            notesPlayed_.store(notesPlayed_.load(std::memory_order_relaxed) + 1, std::memory_order_relaxed);
            sounding_ = true;
            releaseCountdown_ = pending_.releaseAfter;
            pending_.offset = -1;
        }
        if (releaseCountdown_ > 0 && --releaseCountdown_ == 0) {
            voice_->gateOff();
            sounding_ = false;
        }
        const float dry = static_cast<float>(voice_->getSample());
        const float sat = level_ * makeup_ * std::tanh(driveGain_ * dry);
        const float y = sat - dcIn_ + dcCoef_ * dcOut_;
        dcIn_ = sat;
        dcOut_ = y;
        mono[i] += y;
    }
    if (pending_.offset >= numFrames) pending_.offset -= numFrames;
    if (automatedAt_ >= numFrames) automatedAt_ -= numFrames;
}

}  // namespace ps
