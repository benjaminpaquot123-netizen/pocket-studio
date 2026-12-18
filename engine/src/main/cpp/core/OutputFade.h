#pragma once

#include <atomic>

namespace ps {

// The stream's own fade (crackles of 2026-11-30: « un bruit […] à la sortie ou avant d'enclencher
// un son »). A stream started on the engine's first block, or closed in the middle of a sound (a
// note ringing, a reverb tail), jumps from silence to the music or back: a pop in the speaker.
// The output ramps in from silence after reset(), and down to silence on requestSilence(true);
// silent() then tells the closing thread it may stop the stream.
// apply() runs on the audio thread: no allocation, no lock, atomics only.
class OutputFade {
public:
    explicit OutputFade(int rampFrames = 480) : step_(1.0f / static_cast<float>(rampFrames > 0 ? rampFrames : 1)) {}

    // Before the stream starts (its callback not running): the next sound ramps in from silence.
    void reset() {
        gain_ = 0.0f;
        wantSilent_.store(false, std::memory_order_release);
        silent_.store(false, std::memory_order_release);
    }

    // Any thread: ramp down to silence (true) or back up (false).
    void requestSilence(bool silent) {
        if (!silent) silent_.store(false, std::memory_order_release);
        wantSilent_.store(silent, std::memory_order_release);
    }

    // Any thread: the ramp down is over, the output only gives zeros.
    bool silent() const { return silent_.load(std::memory_order_acquire); }

    // Audio thread: one interleaved block, in place.
    void apply(float* out, int frames, int channels) {
        const bool down = wantSilent_.load(std::memory_order_acquire);
        const float target = down ? 0.0f : 1.0f;
        if (gain_ == target) {
            if (down) {
                for (int i = 0; i < frames * channels; ++i) out[i] = 0.0f;
                silent_.store(true, std::memory_order_release);
            }
            return;
        }
        for (int f = 0; f < frames; ++f) {
            if (down) gain_ = gain_ > step_ ? gain_ - step_ : 0.0f;
            else gain_ = gain_ + step_ < 1.0f ? gain_ + step_ : 1.0f;
            for (int c = 0; c < channels; ++c) out[f * channels + c] *= gain_;
        }
        if (down && gain_ == 0.0f) silent_.store(true, std::memory_order_release);
    }

private:
    const float step_;
    float gain_ = 1.0f;  // audio thread only (and reset(), before the callback runs)
    std::atomic<bool> wantSilent_{false};
    std::atomic<bool> silent_{false};
};

}  // namespace ps
