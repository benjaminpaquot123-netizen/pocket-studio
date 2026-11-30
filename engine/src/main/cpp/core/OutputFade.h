#pragma once

#include <atomic>

namespace ps {

// The stream's own fade (crackles of 2026-11-30: « un bruit […] à la sortie ou avant d'enclencher
// un son »). Placeholder: no fade yet.
class OutputFade {
public:
    explicit OutputFade(int rampFrames = 480) { (void)rampFrames; }
    void reset() {}
    void requestSilence(bool silent) { wantSilent_.store(silent, std::memory_order_release); }
    bool silent() const { return wantSilent_.load(std::memory_order_acquire); }
    void apply(float* out, int frames, int channels) { (void)out; (void)frames; (void)channels; }

private:
    std::atomic<bool> wantSilent_{false};
};

}  // namespace ps
