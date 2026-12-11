#pragma once

#include <cmath>
#include <cstdint>
#include <cstring>

namespace ps {

// One-pole parameter smoother used to avoid zipper noise and clicks.
class Smoother {
public:
    Smoother() = default;
    explicit Smoother(float value) : current_(value), target_(value) {}
    void configure(float sampleRate, float timeMs) {
        coeff_ = std::exp(-1.0f / (0.001f * timeMs * sampleRate));
    }
    void setTarget(float target) { target_ = target; }
    void snap(float value) { current_ = target_ = value; }
    float next() {
        current_ = target_ + coeff_ * (current_ - target_);
        return current_;
    }
    // True when next() gives target() and goes on giving it until a new target: the smoother has
    // come to rest there (target + coeff * 0 is the target itself, a -0 target aside, and an
    // infinite one: inf - inf is NaN). A block can then use target() as one value, and
    // snap(target()) after it, bit for bit as next() would.
    // The -0 test reads the bits: the engine is built with -ffast-math, which lets the compiler
    // fold std::signbit of a zero away.
    bool atRest() const {
        uint32_t t;
        std::memcpy(&t, &target_, sizeof t);
        return current_ == target_ && std::isfinite(target_) && t != 0x80000000u;
    }
    float current() const { return current_; }
    float target() const { return target_; }

private:
    float coeff_ = 0.0f;
    float current_ = 0.0f;
    float target_ = 0.0f;
};

}  // namespace ps
