#include "RoundTripMeter.h"

#include <algorithm>
#include <cmath>
#include <complex>

namespace ps {

namespace {
constexpr double kPi = 3.14159265358979323846;

// In-place iterative radix-2 FFT (size a power of two); inverse without the 1/n scale.
void fft(std::vector<std::complex<double>>& a, bool inverse) {
    const size_t n = a.size();
    for (size_t i = 1, j = 0; i < n; ++i) {
        size_t bit = n >> 1;
        for (; j & bit; bit >>= 1) j ^= bit;
        j ^= bit;
        if (i < j) std::swap(a[i], a[j]);
    }
    for (size_t len = 2; len <= n; len <<= 1) {
        const double angle = (inverse ? 2.0 : -2.0) * kPi / static_cast<double>(len);
        const std::complex<double> step(std::cos(angle), std::sin(angle));
        for (size_t i = 0; i < n; i += len) {
            std::complex<double> w(1.0, 0.0);
            for (size_t k = 0; k < len / 2; ++k) {
                const std::complex<double> u = a[i + k];
                const std::complex<double> v = a[i + k + len / 2] * w;
                a[i + k] = u + v;
                a[i + k + len / 2] = u - v;
                w *= step;
            }
        }
    }
}
}

void RoundTripMeter::prepare(int sampleRate) {
    sampleRate_ = sampleRate;
    burstStart_ = sampleRate / 4;              // 250 ms of silence first
    const int burstLength = sampleRate / 24;   // ~42 ms of noise
    record_.assign(static_cast<size_t>(sampleRate + sampleRate / 4), 0.0f);
    burst_.resize(static_cast<size_t>(burstLength));
    uint32_t seed = 0x1234567u;
    for (int i = 0; i < burstLength; ++i) {
        seed = seed * 1664525u + 1013904223u;
        const float white = (static_cast<float>(seed >> 8) / 8388608.0f) - 1.0f;
        const float window = 0.5f - 0.5f * static_cast<float>(std::cos(2.0 * kPi * i / (burstLength - 1)));
        burst_[static_cast<size_t>(i)] = 0.6f * white * window;
    }
    state_.store(static_cast<int>(State::Idle), std::memory_order_release);
}

void RoundTripMeter::start() {
    position_ = 0;
    recordPos_ = 0;
    inputPeak_ = 0.0f;
    std::fill(record_.begin(), record_.end(), 0.0f);
    state_.store(static_cast<int>(State::Running), std::memory_order_release);
}

void RoundTripMeter::cancel() {
    state_.store(static_cast<int>(State::Idle), std::memory_order_release);
}

void RoundTripMeter::process(const float* input, int numInputFrames, int inputChannels,
                             float* output, int numOutputFrames, int outputChannels) {
    if (state() != State::Running) return;
    const int recordLength = static_cast<int>(record_.size());
    const int burstLength = static_cast<int>(burst_.size());
    for (int i = 0; i < numOutputFrames; ++i) {
        float sample = 0.0f;
        const int burstIndex = position_ + i - burstStart_;
        if (burstIndex >= 0 && burstIndex < burstLength) sample = burst_[static_cast<size_t>(burstIndex)];
        for (int c = 0; c < outputChannels; ++c) output[i * outputChannels + c] = sample;
    }
    position_ += numOutputFrames;

    if (input != nullptr) {
        const int n = std::min(numInputFrames, recordLength - recordPos_);
        for (int i = 0; i < n; ++i) {
            const float v = input[i * inputChannels];
            record_[static_cast<size_t>(recordPos_ + i)] = v;
            inputPeak_ = std::max(inputPeak_, std::fabs(v));
        }
        recordPos_ += std::max(n, 0);
    }
    // Done when the recording is full, or after a grace second if the microphone stays mute.
    if (recordPos_ >= recordLength || position_ >= recordLength + sampleRate_) {
        state_.store(static_cast<int>(State::Done), std::memory_order_release);
    }
}

RoundTripMeter::Result RoundTripMeter::analyze() const {
    Result result;
    result.inputFrames = recordPos_;
    result.inputPeak = inputPeak_;
    if (recordPos_ < static_cast<int>(record_.size()) / 2) {
        result.failure = Failure::NoInput;
        return result;
    }
    if (inputPeak_ < kSilenceThreshold) {
        result.failure = Failure::SilentInput;
        return result;
    }
    result.failure = Failure::LowConfidence;
    const int recordLength = static_cast<int>(record_.size());
    const int burstLength = static_cast<int>(burst_.size());
    const int maxLag = recordLength - burstLength;
    if (maxLag <= burstStart_) return result;

    // Cross-correlation by FFT (REV-5: the plain sum took ~100 ms on a phone). The size covers
    // the whole record, so every lag looked at (lag + burst <= record) never wraps around.
    size_t size = 1;
    while (size < static_cast<size_t>(recordLength)) size <<= 1;
    std::vector<std::complex<double>> rec(size), pulse(size);
    for (int i = 0; i < recordLength; ++i) rec[static_cast<size_t>(i)] = record_[static_cast<size_t>(i)];
    for (int i = 0; i < burstLength; ++i) pulse[static_cast<size_t>(i)] = burst_[static_cast<size_t>(i)];
    fft(rec, false);
    fft(pulse, false);
    for (size_t k = 0; k < size; ++k) rec[k] *= std::conj(pulse[k]);
    fft(rec, true);
    const double scale = 1.0 / static_cast<double>(size);

    std::vector<double> correlation(static_cast<size_t>(maxLag - burstStart_), 0.0);
    double bestValue = 0.0;
    int bestLag = 0;
    for (int lag = burstStart_; lag < maxLag; ++lag) {
        const double magnitude = std::fabs(rec[static_cast<size_t>(lag)].real() * scale);
        correlation[static_cast<size_t>(lag - burstStart_)] = magnitude;
        if (magnitude > bestValue) {
            bestValue = magnitude;
            bestLag = lag;
        }
    }
    double energy = 0.0;
    for (double v : correlation) energy += v * v;
    const double rms = std::sqrt(energy / static_cast<double>(correlation.size()));
    if (rms <= 0.0 || bestValue <= 0.0) return result;

    result.latencyFrames = bestLag - burstStart_;
    result.latencyMs = 1000.0 * result.latencyFrames / sampleRate_;
    result.confidence = bestValue / rms;
    result.valid = result.confidence >= kMinConfidence;
    if (result.valid) result.failure = Failure::None;
    return result;
}

}  // namespace ps
