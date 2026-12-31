#include "Effects.h"
#include "PlateReverb.h"
#include "Params.h"

#include <algorithm>
#include <cmath>
#include <utility>

namespace ps {

namespace {

constexpr double kPi = 3.14159265358979323846;

float dbToGain(float db) { return std::pow(10.0f, db / 20.0f); }

// 0..1 -> lo..hi on a log scale.
float expMap(float v, float lo, float hi) { return lo * std::pow(hi / lo, std::clamp(v, 0.0f, 1.0f)); }

float onePoleCoef(float rate, float hz) { return 1.0f - std::exp(-2.0f * static_cast<float>(kPi) * hz / rate); }

}  // namespace

// --- Biquad ----------------------------------------------------------------------------------

void Biquad::set(double b0, double b1, double b2, double a0, double a1, double a2) {
    b0_ = static_cast<float>(b0 / a0);
    b1_ = static_cast<float>(b1 / a0);
    b2_ = static_cast<float>(b2 / a0);
    a1_ = static_cast<float>(a1 / a0);
    a2_ = static_cast<float>(a2 / a0);
}

void Biquad::lowShelf(float rate, float freq, float gainDb) {
    const double a = std::pow(10.0, gainDb / 40.0), w = 2 * kPi * freq / rate;
    const double cs = std::cos(w), alpha = std::sin(w) / 2 * std::sqrt(2.0), sq = 2 * std::sqrt(a) * alpha;
    set(a * ((a + 1) - (a - 1) * cs + sq), 2 * a * ((a - 1) - (a + 1) * cs), a * ((a + 1) - (a - 1) * cs - sq),
        (a + 1) + (a - 1) * cs + sq, -2 * ((a - 1) + (a + 1) * cs), (a + 1) + (a - 1) * cs - sq);
}

void Biquad::highShelf(float rate, float freq, float gainDb) {
    const double a = std::pow(10.0, gainDb / 40.0), w = 2 * kPi * freq / rate;
    const double cs = std::cos(w), alpha = std::sin(w) / 2 * std::sqrt(2.0), sq = 2 * std::sqrt(a) * alpha;
    set(a * ((a + 1) + (a - 1) * cs + sq), -2 * a * ((a - 1) + (a + 1) * cs), a * ((a + 1) + (a - 1) * cs - sq),
        (a + 1) - (a - 1) * cs + sq, 2 * ((a - 1) - (a + 1) * cs), (a + 1) - (a - 1) * cs - sq);
}

void Biquad::peak(float rate, float freq, float q, float gainDb) {
    const double a = std::pow(10.0, gainDb / 40.0), w = 2 * kPi * freq / rate;
    const double cs = std::cos(w), alpha = std::sin(w) / (2 * q);
    set(1 + alpha * a, -2 * cs, 1 - alpha * a, 1 + alpha / a, -2 * cs, 1 - alpha / a);
}

void Biquad::lowPass(float rate, float freq) {
    const double w = 2 * kPi * freq / rate, cs = std::cos(w), alpha = std::sin(w) / (2 * 0.7071);
    set((1 - cs) / 2, 1 - cs, (1 - cs) / 2, 1 + alpha, -2 * cs, 1 - alpha);
}

void Biquad::highPass(float rate, float freq) {
    const double w = 2 * kPi * freq / rate, cs = std::cos(w), alpha = std::sin(w) / (2 * 0.7071);
    set((1 + cs) / 2, -(1 + cs), (1 + cs) / 2, 1 + alpha, -2 * cs, 1 - alpha);
}

void Biquad::lowPassQ(float rate, float freq, float q) {
    const double w = 2 * kPi * freq / rate, cs = std::cos(w), alpha = std::sin(w) / (2 * q);
    set((1 - cs) / 2, 1 - cs, (1 - cs) / 2, 1 + alpha, -2 * cs, 1 - alpha);
}

void Biquad::highPassQ(float rate, float freq, float q) {
    const double w = 2 * kPi * freq / rate, cs = std::cos(w), alpha = std::sin(w) / (2 * q);
    set((1 + cs) / 2, -(1 + cs), (1 + cs) / 2, 1 + alpha, -2 * cs, 1 - alpha);
}

// The low cut is wholly in from here up; below, it comes in little by little.
constexpr float kLowCutOpen = 0.01f;

void ParamEq::setParam(int p, float v) {
    if (p < 0 || p >= 4 || !std::isfinite(v)) return;
    p_[static_cast<size_t>(p)] = std::clamp(v, 0.0f, 1.0f);
    update();
}

void ParamEq::reset() {
    bellL_.reset();
    bellR_.reset();
    cutL_.reset();
    cutR_.reset();
}

void ParamEq::update() {
    const float f = std::min(expMap(p_[0], 20.0f, 20000.0f), rate_ * 0.45f);
    const float db = (p_[1] - 0.5f) * 36.0f, q = expMap(p_[2], 0.3f, 10.0f);
    bellL_.peak(rate_, f, q, db);
    bellR_.peak(rate_, f, q, db);
    // Closed, it keeps listening at its lowest (process() leaves it out): cut short, what it held would click.
    const float cut = expMap(std::max(p_[3], kLowCutOpen), 20.0f, 500.0f);
    cutL_.highPass(rate_, cut);
    cutR_.highPass(rate_, cut);
}

void ParamEq::process(float* l, float* r, int n) {
    // The low cut's share: all of it from kLowCutOpen up, none at 0 (the sound itself, untouched).
    const float dry = std::max(0.0f, 1.0f - p_[3] / kLowCutOpen);
    for (int i = 0; i < n; ++i) {
        const float cl = cutL_.process(l[i]), cr = cutR_.process(r[i]);
        l[i] = bellL_.process(dry >= 1.0f ? l[i] : cl + dry * (l[i] - cl));
        r[i] = bellR_.process(dry >= 1.0f ? r[i] : cr + dry * (r[i] - cr));
    }
}

// --- EQ --------------------------------------------------------------------------------------

void Eq3::prepare(float rate) {
    rate_ = rate;
    update();
    reset();
}

void Eq3::setParam(int p, float v) {
    if (p < 0 || p >= 3 || !clampSetting(gain_[static_cast<size_t>(p)], v, 0.0f, 1.0f)) return;
    update();
}

void Eq3::reset() {
    for (auto& b : bands_) b.reset();
}

void Eq3::update() {
    const auto db = [&](int i) { return (gain_[static_cast<size_t>(i)] - 0.5f) * 24.0f; };
    // The coefficients only (the state stays: a knob turned while it plays, as before).
    Biquad low, mid, high;
    low.lowShelf(rate_, 100.0f, db(0));
    mid.peak(rate_, 1000.0f, 0.9f, db(1));
    high.highShelf(rate_, 8000.0f, db(2));
    bands_[0].set(low);
    bands_[1].set(mid);
    bands_[2].set(high);
}

void Eq3::process(float* l, float* r, int n) {
    for (int i = 0; i < n; ++i) {
        Float2 x(l[i], r[i]);
        for (auto& band : bands_) x = band.process(x);
        l[i] = x.v[0];
        r[i] = x.v[1];
    }
}

// --- Compressor ------------------------------------------------------------------------------

void Compressor::prepare(float rate) {
    rate_ = rate;
    update();
    reset();
}

void Compressor::setParam(int p, float v) {
    if (p < 0 || p >= kParams || !clampSetting(p_[static_cast<size_t>(p)], v, 0.0f, 1.0f)) return;
    update();
}

void Compressor::reset() {
    envDb_ = -120.0f;
    meanSquare_ = 0.0f;
    averageDb_ = 0.0f;
    reduction_ = 0.0f;
    detL_.reset();
    detR_.reset();
}

void Compressor::update() {
    threshold_ = -40.0f + 40.0f * p_[0];
    ratio_ = expMap(p_[1], 1.0f, 20.0f);
    const float attackMs = expMap(p_[2], 0.1f, 80.0f), releaseMs = expMap(p_[3], 20.0f, 800.0f);
    attack_ = std::exp(-1.0f / (0.001f * attackMs * rate_));
    release_ = std::exp(-1.0f / (0.001f * releaseMs * rate_));
    // The user's make-up only: nothing is added below the threshold (before phase 33 a fixed half
    // of the full-scale reduction was; Effects.kt writes it here for the projects saved then).
    makeup_ = dbToGain(24.0f * p_[4]);
    autoMakeup_ = p_[5] >= 0.5f;
    rms_ = p_[6] >= 0.5f;
    highPass_ = p_[7] >= 0.01f;
    if (highPass_) {
        const float hz = expMap(p_[7], 20.0f, 400.0f);
        detL_.highPass(rate_, hz);
        detR_.highPass(rate_, hz);
    }
    mix_ = p_[8];
    rmsCoef_ = 1.0f - std::exp(-1.0f / (0.010f * rate_));     // RMS over ~10 ms
    averageCoef_ = 1.0f - std::exp(-1.0f / (1.5f * rate_));  // auto make-up follows over ~1.5 s
}

void Compressor::process(float* l, float* r, int n) {
    constexpr float kKnee = 6.0f;
    float reduction = 0.0f;
    for (int i = 0; i < n; ++i) {
        // The detector hears the sound (high-passed: the kick no longer drives a bus).
        const float dl = highPass_ ? detL_.process(l[i]) : l[i];
        const float dr = highPass_ ? detR_.process(r[i]) : r[i];
        float inDb;
        if (rms_) {
            meanSquare_ += rmsCoef_ * (0.5f * (dl * dl + dr * dr) - meanSquare_);
            inDb = meanSquare_ > 1e-12f ? 10.0f * std::log10(meanSquare_) : -120.0f;
        } else {
            const float level = std::max(std::fabs(dl), std::fabs(dr));
            inDb = level > 1e-6f ? 20.0f * std::log10(level) : -120.0f;
        }
        envDb_ = inDb > envDb_ ? attack_ * envDb_ + (1.0f - attack_) * inDb : release_ * envDb_ + (1.0f - release_) * inDb;
        const float over = envDb_ - threshold_;
        float gr = 0.0f;  // dB, ≤ 0
        if (over >= kKnee / 2) {
            gr = over * (1.0f / ratio_ - 1.0f);
        } else if (over > -kKnee / 2) {
            const float x = over + kKnee / 2;
            gr = (1.0f / ratio_ - 1.0f) * x * x / (2.0f * kKnee);
        }
        reduction = std::min(reduction, gr);
        // « Auto »: the reduction made on average is given back (nothing when nothing is squeezed).
        // The average only follows while the compressor works: through a silence or a break it
        // holds, so the music comes back at the level it left (it used to fall to 0 in 1.5 s and
        // the sound swelled back over 1.5 s at every restart).
        if (gr < -0.05f) averageDb_ += averageCoef_ * (gr - averageDb_);
        const float g = dbToGain(autoMakeup_ ? gr - averageDb_ : gr) * makeup_;
        const float k = mix_ >= 1.0f ? g : 1.0f + mix_ * (g - 1.0f);  // parallel: the dry sound under it
        l[i] *= k;
        r[i] *= k;
    }
    reduction_ = reduction;
}

// --- Saturation ------------------------------------------------------------------------------

void Saturator::prepare(float rate) {
    rate_ = rate;
    glide_ = 1.0f - std::exp(-1.0f / (0.010f * rate));  // 10 ms
    update();
    reset();
}

void Saturator::setParam(int p, float v) {
    if (p < 0 || p >= kParams || !clampSetting(p_[static_cast<size_t>(p)], v, 0.0f, 1.0f)) return;
    update();
}


namespace {

// DaisySP Overdrive::SetDrive's gains (MIT) for [drive].
void overdriveGains(float drive, float& pre, float& post) {
    const float d = drive * 2.0f, d2 = d * d;
    const float preA = d * 0.5f, preB = d2 * d2 * d * 24.0f;
    pre = preA + (preB - preA) * d2;
    const float squashed = d * (2.0f - d);
    post = 1.0f / static_cast<float>(SoftClipShape{}.f(0.33 + squashed * (pre - 0.33)));
}

// The compensation's sine (one period, 64 points at -15 dBFS RMS), computed once at load: the
// audio thread only runs the curve on it (REVIEW m1).
constexpr int kCompPoints = 64;
const std::array<float, kCompPoints> kCompSine = [] {
    std::array<float, kCompPoints> t{};
    constexpr float kAmp = 0.25f;
    for (int k = 0; k < kCompPoints; ++k) t[static_cast<size_t>(k)] = kAmp * std::sin(2.0f * static_cast<float>(kPi) * (static_cast<float>(k) + 0.5f) / kCompPoints);
    return t;
}();

// The overdrive's gain at [drive] on that sine, divided out. A light drive is linear there:
// quieter sounds keep their level too.
float compensation(float drive) {
    float in = 0.0f, out = 0.0f, pre = 1.0f, post = 1.0f;
    overdriveGains(drive, pre, post);
    const SoftClipShape curve;
    for (float x : kCompSine) {
        const float y = static_cast<float>(curve.f(static_cast<double>(x) * pre)) * post;
        in += x * x;
        out += y * y;
    }
    return out > 1e-12f ? std::sqrt(in / out) : 1.0f;
}

// compensation() over the drive's range, computed once at load: the glide reads it every frame
// (a function of the drive alone, so any block size gives the same sound).
constexpr int kCompSteps = 1024;
const std::array<float, kCompSteps + 1> kCompTable = [] {
    std::array<float, kCompSteps + 1> t{};
    for (int k = 0; k <= kCompSteps; ++k) t[static_cast<size_t>(k)] = compensation(static_cast<float>(k) / kCompSteps);
    return t;
}();
float compensationAt(float drive) {
    const float x = std::clamp(drive, 0.0f, 1.0f) * kCompSteps;
    const int k = std::min(static_cast<int>(x), kCompSteps - 1);
    const float f = x - static_cast<float>(k);
    return kCompTable[static_cast<size_t>(k)] + f * (kCompTable[static_cast<size_t>(k + 1)] - kCompTable[static_cast<size_t>(k)]);
}

}  // namespace

void Saturator::setDrive(float drive) {
    drive_ = drive;
    overdriveGains(drive, pre_, post_);
}

void Saturator::update() {
    // DaisySP's drive above ~0.9 is a hard square: keep the useful range.
    driveTarget_ = std::clamp(0.05f + 0.8f * p_[0], 0.0f, 1.0f);
    // The tone at its top: open, no low-pass (below, 1.5 to 18 kHz, one pole, as always).
    toneCoef_ = p_[1] >= kOpenTone ? 1.0f : onePoleCoef(rate_, expMap(p_[1], 1500.0f, 18000.0f));
    mix_ = p_[2];
    level_ = p_[3] / 0.7f;
    // Compensation at rest: the drive it glides to. While the drive glides, process() follows it
    // (REVIEW m2: it used to jump to its end at once, a dip then a 10 ms rise).
    wetGain_ = p_[4] >= 0.5f ? compensation(driveTarget_) : 1.0f;
}

void Saturator::process(float* l, float* r, int n) {
    const SoftClipShape curve;
    const bool open = toneCoef_ >= 1.0f;
    const bool compensate = p_[4] >= 0.5f;
    constexpr int kChunk = DriveShaperPair::kMaxBlock;
    float gain[kChunk], post[kChunk], comp[kChunk], wetL[kChunk], wetR[kChunk], dryL[kChunk], dryR[kChunk];
    for (int from = 0; from < n; from += kChunk) {
        const int m = std::min(kChunk, n - from);
        // The drive's glide, frame by frame as before; then both channels' curves in one go.
        // While it glides, the compensation follows it frame by frame. At rest: wetGain_.
        for (int i = 0; i < m; ++i) {
            if (drive_ != driveTarget_) setDrive(std::fabs(driveTarget_ - drive_) < 1e-5f ? driveTarget_ : drive_ + (driveTarget_ - drive_) * glide_);
            gain[i] = pre_;
            post[i] = post_;
            comp[i] = compensate && drive_ != driveTarget_ ? compensationAt(drive_) : wetGain_;
        }
        float* bl = l + from;
        float* br = r + from;
        sh_.process(bl, br, wetL, wetR, dryL, dryR, m, gain, nullptr, curve);
        for (int i = 0; i < m; ++i) {
            // (post x wetGain first: the rounding the frame-by-frame loop had, bit for bit.)
            const float pw = post[i] * comp[i], wl = wetL[i] * pw, wr = wetR[i] * pw;
            if (open) {
                lpL_ = wl;
                lpR_ = wr;
            } else {
                lpL_ += toneCoef_ * (wl - lpL_);
                lpR_ += toneCoef_ * (wr - lpR_);
            }
            bl[i] = (dryL[i] + mix_ * (lpL_ - dryL[i])) * level_;
            br[i] = (dryR[i] + mix_ * (lpR_ - dryR[i])) * level_;
        }
    }
}

// --- Chorus ----------------------------------------------------------------------------------

void StereoChorus::prepare(float rate) {
    rate_ = rate;
    chorus_.Init(rate);
    update();
}

namespace {
// Zeroed (static storage): DaisySP's Init keeps its LFOs' direction of travel (the sign of their
// step), so a chorus started again from this one runs exactly as a new one.
const daisysp::Chorus kNewChorus;
}  // namespace

StereoChorus::StereoChorus() : chorus_(kNewChorus) {}

void StereoChorus::restartLfo() {
    if (p_[4] < 0.5f) return;
    // DaisySP keeps its LFOs private: all of it again (its lines hold under 50 ms of what played before).
    chorus_ = kNewChorus;
    prepare(rate_);
}

void StereoChorus::setParam(int p, float v) {
    if (p < 0 || p >= static_cast<int>(p_.size()) || !clampSetting(p_[static_cast<size_t>(p)], v, 0.0f, 1.0f)) return;
    update();
}

void StereoChorus::update() {
    const float hz = expMap(p_[0], 0.05f, 5.0f);
    chorus_.SetLfoFreq(hz, hz * 1.13f);
    chorus_.SetLfoDepth(p_[1]);
    chorus_.SetDelay(0.1f + 0.8f * p_[2]);
    chorus_.SetFeedback(0.15f);
    mix_ = p_[3];
}

void StereoChorus::process(float* l, float* r, int n) {
    if (p_[4] >= 0.5f) {
        // The centre through the chorus as the mono input does; the side passes untouched.
        for (int i = 0; i < n; ++i) {
            const float m = 0.5f * (l[i] + r[i]);
            chorus_.Process(m);
            l[i] += mix_ * (chorus_.GetLeft() - m);
            r[i] += mix_ * (chorus_.GetRight() - m);
        }
        return;
    }
    for (int i = 0; i < n; ++i) {
        chorus_.Process(0.5f * (l[i] + r[i]));
        l[i] += mix_ * (chorus_.GetLeft() - l[i]);
        r[i] += mix_ * (chorus_.GetRight() - r[i]);
    }
}

// --- Track macros ------------------------------------------------------------------------

void TrackMacros::prepare(float rate) {
    rate_ = rate;
    left_.Init(rate);
    right_.Init(rate);
    // DaisySP's built-in cubic drive makes the filter blow up near its top cutoff on loud input.
    left_.SetDrive(0.0f);
    right_.SetDrive(0.0f);
    drive_.prepare(rate);
    chorus_.prepare(rate);
    inPower_ = outPower_ = 0.0f;
    makeup_ = 1.0f;
    dirtOn_ = false;
    filterMixNow_ = 0.0f;  // nothing heard: update() takes the colour's side at once
    update();
    filterMixNow_ = filterMix_;
}

void TrackMacros::set(int macro, float v) {
    if (macro < 0 || macro >= kCount || !std::isfinite(v)) return;
    v_[static_cast<size_t>(macro)] = std::clamp(v, 0.0f, 1.0f);
    update();
}

void TrackMacros::update() {
    // Colour: below the middle a low-pass closes down to 150 Hz, above it a high-pass opens up to
    // 2.5 kHz; the first 5 % around the middle fade the filter in, so the rest point is clean.
    const float c = v_[Color] - 0.5f;
    // C18T-12: across the middle, the side being heard fades out where it was (its cutoff kept),
    // then process() calls this again for the other side to fade in.
    const bool wantHigh = c > 0.0f;
    if (wantHigh == highPass_ || filterMixNow_ <= 0.0f) {
        highPass_ = wantHigh;
        filterMix_ = std::min(1.0f, std::fabs(c) * 20.0f);
        const float amount = std::fabs(c) * 2.0f;
        const float f = highPass_ ? expMap(amount, 20.0f, 2500.0f) : expMap(1.0f - amount, 150.0f, 18000.0f);
        left_.SetFreq(std::min(f, rate_ * 0.45f));
        right_.SetFreq(std::min(f, rate_ * 0.45f));
    } else {
        filterMix_ = 0.0f;
    }
    left_.SetRes(0.25f);
    right_.SetRes(0.25f);
    // Dirt: more drive and a little darker; process() keeps the loudness of the clean sound.
    const float d = v_[Dirt];
    drive_.setParam(0, d);
    drive_.setParam(1, 0.75f - 0.25f * d);
    drive_.setParam(2, std::min(1.0f, d * 3.0f));
    drive_.setParam(3, 0.7f);
    // Motion: a chorus that gets deeper and a bit faster.
    const float m = v_[Motion];
    chorus_.setParam(0, 0.2f + 0.35f * m);
    chorus_.setParam(1, m);
    chorus_.setParam(2, 0.4f);
    chorus_.setParam(3, std::min(0.6f, m * 1.2f));
}

void TrackMacros::process(float* l, float* r, int n) {
    if (filterMix_ > 0.0f || filterMixNow_ > 0.0f) {
        const float step = 1.0f / (0.01f * rate_);  // 10 ms to fade the filter in or out
        for (int i = 0; i < n; ++i) {
            filterMixNow_ += std::clamp(filterMix_ - filterMixNow_, -step, step);
            if (filterMixNow_ <= 0.0f && highPass_ != (v_[Color] > 0.5f)) update();  // faded out: the other side
            left_.Process(l[i]);
            right_.Process(r[i]);
            const float a = highPass_ ? left_.High() : left_.Low();
            const float b = highPass_ ? right_.High() : right_.Low();
            l[i] += filterMixNow_ * (a - l[i]);
            r[i] += filterMixNow_ * (b - r[i]);
        }
    }
    // Dirt: runs on until its loudness makeup is back at 1, so turning it off never jumps.
    const bool dirt = v_[Dirt] > 0.005f;
    if (!dirt && !dirtOn_) {
        // fully off
    } else if (!dirt && std::fabs(makeup_ - 1.0f) < 0.01f) {
        dirtOn_ = false;
        makeup_ = 1.0f;
    } else {
        if (!dirtOn_) {
            dirtOn_ = true;
            inPower_ = outPower_ = 0.0f;
            makeup_ = 1.0f;
        }
        // Loudness follows the input (50 ms power averages): drive changes the colour, not the level.
        float in = 0.0f;
        for (int i = 0; i < n; ++i) in += l[i] * l[i] + r[i] * r[i];
        drive_.process(l, r, n);
        float out = 0.0f;
        for (int i = 0; i < n; ++i) out += l[i] * l[i] + r[i] * r[i];
        const float k = 1.0f - std::exp(-static_cast<float>(n) / (0.05f * rate_));
        inPower_ += k * (in / static_cast<float>(n) - inPower_);
        outPower_ += k * (out / static_cast<float>(n) - outPower_);
        const float target = outPower_ > 1e-9f ? std::clamp(std::sqrt(inPower_ / outPower_), 0.1f, 2.0f) : 1.0f;
        for (int i = 0; i < n; ++i) {
            makeup_ += 0.002f * (target - makeup_);
            l[i] *= makeup_;
            r[i] *= makeup_;
        }
    }
    if (v_[Motion] > 0.005f) chorus_.process(l, r, n);
}

// --- Filter ----------------------------------------------------------------------------------

// The filters run without DaisySP's internal drive (it diverged into NaN on a hot signal). That
// drive also tamed the resonant peak: without it a high resonance is up to about 10 dB louder,
// so the output is lowered by as much (10 dB at full resonance, 3.6 dB at 0.6).
float resonanceCompensation(float res) {
    return std::pow(10.0f, -10.0f * res * res / 20.0f);
}

void SweepFilter::prepare(float rate) {
    rate_ = rate;
    left_.Init(rate);
    right_.Init(rate);
    // No input drive: DaisySP's default saturates inside the filter and, on a hot master with a
    // high cutoff, diverges into NaN.
    left_.SetDrive(0.0f);
    right_.SetDrive(0.0f);
    update();
}

void SweepFilter::setParam(int p, float v) {
    if (p < 0 || p >= 4 || !clampSetting(p_[static_cast<size_t>(p)], v, 0.0f, 1.0f)) return;
    update();
}

void SweepFilter::update() {
    const float f = std::min(expMap(p_[0], 40.0f, 18000.0f), rate_ * 0.45f);
    left_.SetFreq(f);
    right_.SetFreq(f);
    left_.SetRes(0.95f * p_[1]);
    right_.SetRes(0.95f * p_[1]);
    gain_ = resonanceCompensation(0.95f * p_[1]);
    type_ = std::min(2, static_cast<int>(p_[2] * 3.0f));
    mix_ = p_[3];
}

void SweepFilter::process(float* l, float* r, int n) {
    for (int i = 0; i < n; ++i) {
        left_.Process(l[i]);
        right_.Process(r[i]);
        const float a = gain_ * (type_ == 0 ? left_.Low() : type_ == 1 ? left_.Band() : left_.High());
        const float b = gain_ * (type_ == 0 ? right_.Low() : type_ == 1 ? right_.Band() : right_.High());
        l[i] += mix_ * (a - l[i]);
        r[i] += mix_ * (b - r[i]);
    }
}

// --- Sidechain pump --------------------------------------------------------------------------

// --- Keyed sidechain (S5) ---------------------------------------------------------------------

void KeyedDucker::prepare(float rate) {
    rate_ = rate > 0.0f ? rate : 48000.0f;
    refFall_ = std::exp(-1.0f / (4.0f * rate_));             // the key's peak reference: about 4 s
    down_ = 1.0f - std::exp(-1.0f / (0.001f * rate_));        // 1 ms down
    up_ = 1.0f - std::exp(-1.0f / (0.010f * rate_));          // 10 ms up
    for (auto* f : {&lpL_, &lpR_}) for (auto& b : *f) b.lowPass(rate_, kLowHz);
    for (auto* f : {&hpL_, &hpR_}) for (auto& b : *f) b.highPass(rate_, kLowHz);
    xfadeLen_ = std::max(1, static_cast<int>(0.010f * rate_));  // 10 ms
    set(depth_, lowDepth_, 150.0f);
    reset();
}

void KeyedDucker::reset() {
    env_ = ref_ = 0.0f;
    gHi_ = gLo_ = 1.0f;
    split_ = false;
    xfade_ = 0;
    for (auto* f : {&lpL_, &lpR_, &hpL_, &hpR_}) for (auto& b : *f) b.reset();
}

void KeyedDucker::set(float depth, float lowDepth, float releaseMs) {
    depth_ = std::isfinite(depth) ? std::clamp(depth, 0.0f, 1.0f) : 0.0f;
    lowDepth_ = std::isfinite(lowDepth) ? std::clamp(lowDepth, 0.0f, 1.0f) : depth_;
    const float ms = std::isfinite(releaseMs) ? std::clamp(releaseMs, 10.0f, 2000.0f) : 150.0f;
    release_ = std::exp(-1.0f / (0.001f * ms * rate_));
}

void KeyedDucker::process(float* l, float* r, const float* key, int n) {
    // Under this the key is silence (-80 dBFS): nothing ducks.
    constexpr float kFloor = 1e-4f;
    constexpr float kFull = 0.5f;  // -6 dB
    // Split for good once the two depths differ (switching the all-pass in and out would click):
    // until reset(), even when they are equal again; the split fades in from the direct path.
    if (!split_ && lowDepth_ != depth_) {
        split_ = true;
        xfade_ = xfadeLen_;
    }
    const bool split = split_;
    for (int i = 0; i < n; ++i) {
        const float k = key ? std::fabs(key[i]) : 0.0f;
        const float a = std::isfinite(k) ? k : 0.0f;
        ref_ = a > ref_ ? a : ref_ * refFall_;
        env_ = a > env_ ? a : env_ * release_;
        // Full duck while the key is within kFull of its peak (a kick's body, not only its click).
        const float x = ref_ > kFloor ? std::min(1.0f, env_ / (kFull * ref_)) : 0.0f;
        const float tHi = 1.0f - depth_ * x, tLo = 1.0f - lowDepth_ * x;
        gHi_ += (tHi - gHi_) * (tHi < gHi_ ? down_ : up_);
        gLo_ += (tLo - gLo_) * (tLo < gLo_ ? down_ : up_);
        // Back at rest: exactly unity (the sound comes out as it went in).
        if (tHi == 1.0f && gHi_ > 0.999999f) gHi_ = 1.0f;
        if (tLo == 1.0f && gLo_ > 0.999999f) gLo_ = 1.0f;
        if (split) {
            const float ll = lpL_[1].process(lpL_[0].process(l[i])), lr = lpR_[1].process(lpR_[0].process(r[i]));
            const float hl = hpL_[1].process(hpL_[0].process(l[i])), hr = hpR_[1].process(hpR_[0].process(r[i]));
            const float sl = gHi_ * hl + gLo_ * ll, sr = gHi_ * hr + gLo_ * lr;
            if (xfade_ > 0) {
                // From the direct path (the high band's gain) to the split one.
                const float w = 1.0f - static_cast<float>(xfade_--) / static_cast<float>(xfadeLen_);
                l[i] = gHi_ * l[i] + w * (sl - gHi_ * l[i]);
                r[i] = gHi_ * r[i] + w * (sr - gHi_ * r[i]);
            } else {
                l[i] = sl;
                r[i] = sr;
            }
        } else if (gHi_ != 1.0f) {
            l[i] *= gHi_;
            r[i] *= gHi_;
        }
    }
}

void Ducker::prepare(float rate) {
    rate_ = rate;
    attack_ = 1.0f - std::exp(-1.0f / (0.002f * rate));  // 2 ms down, no click
    keyed_.prepare(rate);
    update();
    reset();
}

void Ducker::setParam(int p, float v) {
    if (p < 0 || p >= 4 || !clampSetting(p_[static_cast<size_t>(p)], v, 0.0f, 1.0f)) return;
    update();
}

void Ducker::update() {
    depth_ = p_[0];
    const float releaseMs = expMap(p_[1], 50.0f, 600.0f);
    release_ = std::exp(-1.0f / (0.001f * releaseMs * rate_));
    keyed_.set(depth_, depth_, releaseMs);
}

void Ducker::process(float* l, float* r, int n, const float* key) {
    if (audioKey()) {
        keyed_.process(l, r, key, n);
        pending_ = -1;
        return;
    }
    for (int i = 0; i < n; ++i) {
        if (i == pending_) {
            target_ = 1.0f;
            pending_ = -1;
        }
        // Fast duck towards the target, then a smooth release back up.
        if (target_ > 0.0f) {
            env_ += attack_ * (target_ - env_);
            if (env_ > 0.99f) target_ = 0.0f;
        } else {
            env_ *= release_;
        }
        const float g = 1.0f - depth_ * env_;
        l[i] *= g;
        r[i] *= g;
    }
    if (pending_ >= n) pending_ -= n;
}

// --- Soft clipper (S5) ------------------------------------------------------------------------

float SoftClipper::shape(float knee, float u) {
    const float a = std::fabs(u);
    if (a <= knee) return u;
    const float w = 1.0f - knee;
    const float y = knee + w * std::tanh((a - knee) / w);
    return u < 0.0f ? -y : y;
}

double SoftClipper::antiderivative(float knee, double u) {
    const double a = std::fabs(u), k = knee;
    if (a <= k) return 0.5 * u * u;
    const double w = 1.0 - k;
    // The integral of the straight part, then of k + w tanh((x - k) / w): k x + w^2 ln cosh(...).
    return 0.5 * k * k + k * (a - k) + w * w * Distortion::antiderivative(0, (a - k) / w);
}

void SoftClipper::prepare(float rate) {
    rate_ = rate > 0.0f ? rate : 48000.0f;
    msCoef_ = 1.0f - std::exp(-1.0f / (0.200f * rate_));
    reset();
}

void SoftClipper::setParam(int p, float v) {
    if (p >= 0 && p < 4) clampSetting(p_[static_cast<size_t>(p)], v, 0.0f, 1.0f);
}

void SoftClipper::reset() {
    ms_ = 0.0f;
    w_ = 0.0f;
    ceiling_ = 1.0f;
    sh_.reset();
}

void SoftClipper::process(float* l, float* r, int n) {
    const float margin = dbToGain(3.0f + 12.0f * p_[0]);
    const float knee = 0.95f - 0.75f * p_[1];  // never 1: the curve's round part keeps a width
    const float mix = p_[2];
    struct Curve {
        float knee;
        double f(double x) const { return SoftClipper::shape(knee, static_cast<float>(x)); }
        double F(double x) const { return SoftClipper::antiderivative(knee, x); }
    } const curve{knee};
    constexpr int kChunk = DriveShaperPair::kMaxBlock;
    float xl[kChunk], xr[kChunk], inv[kChunk], ceiling[kChunk], yl[kChunk], yr[kChunk], dl[kChunk], dr[kChunk];
    for (int from = 0; from < n; from += kChunk) {
        const int m = std::min(kChunk, n - from);
        float* bl = l + from;
        float* br = r + from;
        for (int i = 0; i < m; ++i) {
            xl[i] = std::isfinite(bl[i]) ? bl[i] : 0.0f;
            xr[i] = std::isfinite(br[i]) ? br[i] : 0.0f;
            // The running level (both sides, the louder): the ceiling sits `margin` over it, never
            // under -60 dBFS (silence is not clipped up).
            const float power = 0.5f * (xl[i] * xl[i] + xr[i] * xr[i]);
            ms_ += (power - ms_) * msCoef_;
            // Under -80 dBFS: silence, the weight fades with the energy gathered (the level stays the
            // one before until a sound comes, then that sound's own takes over at once).
            if (power < 1e-8f) w_ -= w_ * msCoef_;
            else w_ += (1.0f - w_) * msCoef_;
            const float level = w_ > 1e-12f ? ms_ / w_ : 0.0f;
            ceiling_ = std::max(1e-3f, std::sqrt(level) * margin);
            ceiling[i] = ceiling_;
            inv[i] = 1.0f / ceiling_;
        }
        // Both channels' curves in one go (audit stage 4: the same output, in less time).
        sh_.process(xl, xr, yl, yr, dl, dr, m, inv, nullptr, curve);
        for (int i = 0; i < m; ++i) {
            const float wl = yl[i] * ceiling[i], wr = yr[i] * ceiling[i];
            bl[i] = dl[i] + mix * (wl - dl[i]);
            br[i] = dr[i] + mix * (wr - dr[i]);
        }
    }
}

// The live performance effects (PerformanceFx, Isolator) are in LiveEffects.cpp.

// --- Light effects ---------------------------------------------------------------------------

namespace {
void setClamped(std::array<float, 4>& p, int i, float v) {
    if (i >= 0 && i < 4) clampSetting(p[static_cast<size_t>(i)], v, 0.0f, 1.0f);
}
constexpr double kTwoPiD = 2.0 * kPi;
}  // namespace

void Flanger::prepare(float rate) {
    rate_ = rate;
    const auto size = static_cast<size_t>(rate * 0.012f) + 4;  // 12 ms
    bufL_.assign(size, 0.0f);
    bufR_.assign(size, 0.0f);
    pos_ = 0;
}

void Flanger::setParam(int p, float v) { setClamped(p_, p, v); }

void Flanger::reset() {
    std::fill(bufL_.begin(), bufL_.end(), 0.0f);
    std::fill(bufR_.begin(), bufR_.end(), 0.0f);
}

float Flanger::read(const std::vector<float>& b, float delay) const {
    const auto size = static_cast<int>(b.size());
    float at = static_cast<float>(pos_) - delay;
    while (at < 0.0f) at += static_cast<float>(size);
    const int i0 = static_cast<int>(at);
    const float f = at - static_cast<float>(i0);
    const float a = b[static_cast<size_t>(i0 % size)], c = b[static_cast<size_t>((i0 + 1) % size)];
    return a + f * (c - a);
}

void Flanger::process(float* l, float* r, int n) {
    if (bufL_.empty()) return;
    const double inc = expMap(p_[0], 0.05f, 5.0f) / rate_;
    const float minD = rate_ * 0.001f, span = rate_ * 0.009f * p_[1];
    const float fb = 0.9f * p_[2], mix = p_[3];
    const auto size = static_cast<int>(bufL_.size());
    for (int i = 0; i < n; ++i) {
        const float lfoL = 0.5f + 0.5f * static_cast<float>(std::sin(kTwoPiD * phase_));
        const float lfoR = 0.5f + 0.5f * static_cast<float>(std::cos(kTwoPiD * phase_));
        const float dl = read(bufL_, minD + span * lfoL), dr = read(bufR_, minD + span * lfoR);
        bufL_[static_cast<size_t>(pos_)] = l[i] + fb * dl;
        bufR_[static_cast<size_t>(pos_)] = r[i] + fb * dr;
        pos_ = (pos_ + 1) % size;
        l[i] += mix * (0.5f * (l[i] + dl) - l[i]);
        r[i] += mix * (0.5f * (r[i] + dr) - r[i]);
        phase_ += inc;
        if (phase_ >= 1.0) phase_ -= 1.0;
    }
}

void Phaser::setParam(int p, float v) { setClamped(p_, p, v); }

void Phaser::reset() {
    zl_.fill(0.0f);
    zr_.fill(0.0f);
    fbL_ = fbR_ = 0.0f;
}

void Phaser::process(float* l, float* r, int n) {
    const double inc = expMap(p_[0], 0.05f, 5.0f) / rate_;
    const float depth = p_[1], fb = 0.85f * p_[2], mix = p_[3];
    for (int i = 0; i < n; ++i) {
        // The notches sweep 200 Hz .. 200 Hz x 2^(depth x 5), the right side a quarter turn later.
        const float lfoL = 0.5f + 0.5f * static_cast<float>(std::sin(kTwoPiD * phase_));
        const float lfoR = 0.5f + 0.5f * static_cast<float>(std::cos(kTwoPiD * phase_));
        auto coef = [&](float lfo) {
            const float f = 200.0f * std::exp2(depth * 5.0f * lfo);
            const float t = std::tan(static_cast<float>(kPi) * std::min(f, rate_ * 0.45f) / rate_);
            return (t - 1.0f) / (t + 1.0f);
        };
        const float al = coef(lfoL), ar = coef(lfoR);
        float xl = l[i] + fb * fbL_, xr = r[i] + fb * fbR_;
        for (int k = 0; k < kStages; ++k) {
            const float yl = al * xl + zl_[static_cast<size_t>(k)];
            zl_[static_cast<size_t>(k)] = xl - al * yl;
            xl = yl;
            const float yr = ar * xr + zr_[static_cast<size_t>(k)];
            zr_[static_cast<size_t>(k)] = xr - ar * yr;
            xr = yr;
        }
        fbL_ = xl;
        fbR_ = xr;
        l[i] += mix * (0.5f * (l[i] + xl) - l[i]);
        r[i] += mix * (0.5f * (r[i] + xr) - r[i]);
        phase_ += inc;
        if (phase_ >= 1.0) phase_ -= 1.0;
    }
}

void Gate::prepare(float rate) {
    rate_ = rate;
    holdFrames_ = static_cast<int>(rate * 0.05f);
    update();
}

void Gate::setParam(int p, float v) {
    setClamped(p_, p, v);
    update();
}

void Gate::update() {
    threshold_ = dbToGain(-80.0f + 80.0f * p_[0]);
    // Time constants as labelled: a one-pole at 1 / (2π τ).
    const float twoPi = 2.0f * static_cast<float>(kPi);
    attack_ = onePoleCoef(rate_, 1000.0f / (twoPi * expMap(p_[1], 0.1f, 50.0f)));
    release_ = onePoleCoef(rate_, 1000.0f / (twoPi * expMap(p_[2], 10.0f, 1000.0f)));
    floor_ = 1.0f - p_[3];
}

void Gate::process(float* l, float* r, int n) {
    for (int i = 0; i < n; ++i) {
        const float x = std::max(std::fabs(l[i]), std::fabs(r[i]));
        env_ = x > env_ ? x : env_ + (x - env_) * 0.002f;  // peak follower, ~10 ms fall
        if (env_ >= threshold_) hold_ = holdFrames_;
        else if (hold_ > 0) --hold_;
        const float target = hold_ > 0 ? 1.0f : floor_;
        gain_ += (target - gain_) * (target > gain_ ? attack_ : release_);
        l[i] *= gain_;
        r[i] *= gain_;
    }
}

void Tremolo::setParam(int p, float v) { setClamped(p_, p, v); }

void Tremolo::process(float* l, float* r, int n) {
    const double inc = expMap(p_[0], 0.1f, 20.0f) / rate_;
    const float depth = p_[1], shape = p_[2], pan = p_[3];
    for (int i = 0; i < n; ++i) {
        const float s = static_cast<float>(std::sin(kTwoPiD * phase_));
        // From a sine to a soft square: the shape steepens the wave.
        const float wave = std::tanh(s * (1.0f + 9.0f * shape)) / std::tanh(1.0f + 9.0f * shape);
        const float g = 1.0f - depth * (0.5f - 0.5f * wave);
        const float gOpp = 1.0f - depth * (0.5f + 0.5f * wave);
        // pan 0: both sides move together; 1: they move in turn (auto-pan).
        l[i] *= g;
        r[i] *= g + pan * (gOpp - g);
        phase_ += inc;
        if (phase_ >= 1.0) phase_ -= 1.0;
    }
}

void Widener::setParam(int p, float v) { setClamped(p_, p, v); }

void Widener::reset() {
    spreading_ = false;
    spreadNow_ = 0.0f;
    lowS_ = 0.0f;
    line_.fill(0.0f);
    write_ = 0;
    hp1_ = hp2_ = 0.0f;
    lfo1_ = 0.0;
    lfo2_ = 0.25;
}

void Widener::process(float* l, float* r, int n) {
    const float width = 2.0f * p_[0];
    const bool monoBass = p_[1] > 0.01f;
    const float coef = monoBass ? onePoleCoef(rate_, expMap(p_[1], 40.0f, 300.0f)) : 0.0f;
    const float spread = std::clamp(p_[2], 0.0f, 1.0f);
    if (spread < 0.005f && (!spreading_ || spreadNow_ < 0.005f)) {
        spreading_ = false;
        spreadNow_ = 0.0f;
        for (int i = 0; i < n; ++i) {
            const float m = 0.5f * (l[i] + r[i]);
            float s = 0.5f * (l[i] - r[i]);
            if (monoBass) {
                lowS_ += (s - lowS_) * coef;
                s -= lowS_;  // the side's lows go: bass stays in the middle
            }
            s *= width;
            l[i] = m + s;
            r[i] = m - s;
        }
        return;
    }
    // The taps' delays in frames, read once a block (they sway at 0.23 and 0.31 Hz: a block of 96 to
    // 1024 frames moves them by a fraction of a frame), interpolated linearly in between.
    // Turned on again (knob, automation): from silence, not the audio of when it was turned off.
    if (!spreading_) {
        line_.fill(0.0f);
        write_ = 0;
        hp1_ = hp2_ = 0.0f;
        spreading_ = true;
        spreadNow_ = spread;  // from silence: its copies come in as the line fills (7 ms and more)
    }
    // (REVIEW S7) A turned knob or an automation glides over the block (no zipper); a still one is
    // exactly the setting, as before. Turned off, it fades out over a block, then rests.
    const float spreadFrom = spreadNow_, spreadTo = spread < 0.005f ? 0.0f : spread;
    spreadNow_ = spreadTo;
    const float ms = rate_ / 1000.0f;
    const float hpCoef = onePoleCoef(rate_, 250.0f);
    const double inc1 = 0.23 * n / rate_, inc2 = 0.31 * n / rate_;
    auto tapAt = [&](double phase, float centre, float swing) {
        return std::clamp((centre + swing * static_cast<float>(std::sin(2.0 * kPi * phase))) * ms, 1.0f, static_cast<float>(kSpreadLen - 2));
    };
    const float d1a = tapAt(lfo1_, 10.0f, 3.0f), d2a = tapAt(lfo2_, 16.0f, 3.0f);
    lfo1_ += inc1;
    lfo2_ += inc2;
    if (lfo1_ >= 1.0) lfo1_ -= 1.0;
    if (lfo2_ >= 1.0) lfo2_ -= 1.0;
    const float d1b = tapAt(lfo1_, 10.0f, 3.0f), d2b = tapAt(lfo2_, 16.0f, 3.0f);
    const float step = n > 0 ? 1.0f / static_cast<float>(n) : 0.0f;
    // 0.75 x the difference of two (nearly) uncorrelated taps: about as much side as centre at 1.
    const float gainStep = spreadTo - spreadFrom;
    auto read = [&](float delay) {
        const float pos = static_cast<float>(write_) - delay;
        const float wrapped = pos < 0.0f ? pos + static_cast<float>(kSpreadLen) : pos;
        const int i0 = static_cast<int>(wrapped);
        const float frac = wrapped - static_cast<float>(i0);
        const int i1 = i0 + 1 < kSpreadLen ? i0 + 1 : 0;
        return line_[static_cast<size_t>(i0)] + frac * (line_[static_cast<size_t>(i1)] - line_[static_cast<size_t>(i0)]);
    };
    for (int i = 0; i < n; ++i) {
        const float m = 0.5f * (l[i] + r[i]);
        float s = 0.5f * (l[i] - r[i]);
        if (monoBass) {
            lowS_ += (s - lowS_) * coef;
            s -= lowS_;
        }
        hp1_ += (m - hp1_) * hpCoef;
        const float h1 = m - hp1_;
        hp2_ += (h1 - hp2_) * hpCoef;
        line_[static_cast<size_t>(write_)] = h1 - hp2_;
        const float t = static_cast<float>(i) * step;
        const float made = read(d1a + t * (d1b - d1a)) - read(d2a + t * (d2b - d2a));
        const float gain = 0.75f * (spreadFrom + t * gainStep);
        if (++write_ >= kSpreadLen) write_ = 0;
        s = width * (s + gain * made);
        l[i] = m + s;
        r[i] = m - s;
    }
}

void Bitcrusher::setParam(int p, float v) { setClamped(p_, p, v); }

void Bitcrusher::process(float* l, float* r, int n) {
    const float bits = 16.0f - 14.0f * p_[0];
    const float steps = std::exp2(bits - 1.0f);
    const int every = 1 + static_cast<int>(std::lround(31.0f * p_[1] * p_[1]));
    const float mix = p_[2], volume = 2.0f * p_[3] * p_[3];
    for (int i = 0; i < n; ++i) {
        if (count_ <= 0) {
            holdL_ = std::round(l[i] * steps) / steps;
            holdR_ = std::round(r[i] * steps) / steps;
            count_ = every;
        }
        --count_;
        l[i] = (l[i] + mix * (holdL_ - l[i])) * volume;
        r[i] = (r[i] + mix * (holdR_ - r[i])) * volume;
    }
}

// --- The crazy effects -----------------------------------------------------------------------

void RingMod::setParam(int p, float v) { setClamped(p_, p, v); }

void RingMod::process(float* l, float* r, int n) {
    const double base = expMap(p_[0], 30.0f, 2000.0f);
    const float mix = p_[1], swing = p_[2];
    const double lfoInc = expMap(p_[3], 0.1f, 8.0f) / rate_;
    for (int i = 0; i < n; ++i) {
        const double f = base * (1.0 + 0.5 * swing * std::sin(kTwoPiD * lfo_));
        const float c = static_cast<float>(std::sin(kTwoPiD * phase_));
        l[i] += mix * (l[i] * c - l[i]);
        r[i] += mix * (r[i] * c - r[i]);
        phase_ += f / rate_;
        if (phase_ >= 1.0) phase_ -= 1.0;
        lfo_ += lfoInc;
        if (lfo_ >= 1.0) lfo_ -= 1.0;
    }
}

void AutoWah::setParam(int p, float v) { setClamped(p_, p, v); }

void AutoWah::process(float* l, float* r, int n) {
    const float gain = expMap(p_[0], 1.0f, 40.0f);
    const float low = expMap(p_[1], 150.0f, 1200.0f);
    const float k = 2.0f - 1.9f * p_[2];  // damping: 2 (soft) .. 0.1 (sharp)
    const float mix = p_[3];
    const float attack = onePoleCoef(rate_, 1000.0f / (2.0f * static_cast<float>(kPi) * 2.0f));   // ~2 ms
    const float release = onePoleCoef(rate_, 1000.0f / (2.0f * static_cast<float>(kPi) * 80.0f)); // ~80 ms
    for (int i = 0; i < n; ++i) {
        const float x = std::max(std::fabs(l[i]), std::fabs(r[i]));
        env_ += (x - env_) * (x > env_ ? attack : release);
        // The cutoff only moves every 8 frames: tan() is the costly part.
        if (tick_-- <= 0) {
            tick_ = 7;
            cutoff_ = std::min(low * std::exp2(3.5f * std::min(1.0f, env_ * gain)), 0.45f * rate_);
            g_ = std::tan(static_cast<float>(kPi) * cutoff_ / rate_);
            a1_ = 1.0f / (1.0f + g_ * (g_ + k));
            a2_ = g_ * a1_;
        }
        const float g = g_, a1 = a1_, a2 = a2_;
        auto band = [&](float in, float& s1, float& s2) {
            const float v3 = in - s2;
            const float v1 = a1 * s1 + a2 * v3;
            const float v2 = s2 + a2 * s1 + g * a2 * v3;
            s1 = 2.0f * v1 - s1;
            s2 = 2.0f * v2 - s2;
            return k * v1;  // band-pass, 0 dB at its peak
        };
        const float wl = band(l[i], s1L_, s2L_), wr = band(r[i], s1R_, s2R_);
        l[i] += mix * (wl - l[i]);
        r[i] += mix * (wr - r[i]);
    }
}

void Vinyl::prepare(float rate) {
    rate_ = rate;
    const auto size = static_cast<size_t>(rate * 0.03f) + 4;  // 30 ms: room for the wow
    bufL_.assign(size, 0.0f);
    bufR_.assign(size, 0.0f);
    reset();
}

void Vinyl::setParam(int p, float v) { setClamped(p_, p, v); }

void Vinyl::reset() {
    std::fill(bufL_.begin(), bufL_.end(), 0.0f);
    std::fill(bufR_.begin(), bufR_.end(), 0.0f);
    write_ = 0;
    wow_ = flutter_ = 0.0;
    wowNow_ = p_[0];
    lp1L_ = lp2L_ = lp1R_ = lp2R_ = click_ = pop_ = 0.0f;
}

float Vinyl::noise() {
    seed_ = seed_ * 1664525u + 1013904223u;  // its own generator: no shared state, no lock
    return static_cast<float>(seed_ >> 8) / 8388608.0f - 1.0f;
}

void Vinyl::process(float* l, float* r, int n) {
    if (bufL_.empty()) return;
    const size_t size = bufL_.size();
    const float crackle = p_[1], age = p_[2], mix = p_[3];
    const float wowGlide = onePoleCoef(rate_, 3.0f);  // ~50 ms
    const float tone = onePoleCoef(rate_, expMap(1.0f - age, 2500.0f, 18000.0f));
    // A few pops a second (three at the styles' 0.4, nineteen all the way up), at the same count per
    // second at any rate. They sit under the music (peaks under -34 dBFS at 0.4, docs/audits/ultra/
    // rapports/craq.md): at -20 dBFS and nine a second the mix bus and the live gain pushed them over
    // the chords (« ça craque à fond », lo-fi and boom bap).
    const float clicks = crackle * crackle * 0.0004f * 48000.0f / rate_;
    const float clickDecay = std::exp(-1.0f / (0.0007f * rate_));  // a click dies in about a millisecond
    const float popCoef = onePoleCoef(rate_, 2500.0f);             // rounded: no edge above ~2.5 kHz
    for (int i = 0; i < n; ++i) {
        bufL_[write_] = l[i];
        bufR_[write_] = r[i];
        // A warped record: a slow pitch wobble (0.55 Hz) and a faster flutter (6 Hz). No wow, no
        // delay at all (a fixed one would comb the dry sound and put the track late).
        wowNow_ += (p_[0] - wowNow_) * wowGlide;
        const double delay = wowNow_ * (0.0067 + 0.006 * std::sin(kTwoPiD * wow_) + 0.0006 * std::sin(kTwoPiD * flutter_)) * rate_;
        wow_ += 0.55 / rate_;
        flutter_ += 6.0 / rate_;
        if (wow_ >= 1.0) wow_ -= 1.0;
        if (flutter_ >= 1.0) flutter_ -= 1.0;
        const double readPos = static_cast<double>(write_) + static_cast<double>(size) - delay;
        const auto i0 = static_cast<size_t>(readPos) % size;  // delay < size: readPos stays positive
        const auto i1 = (i0 + 1) % size;
        const float t = static_cast<float>(readPos - std::floor(readPos));
        float wl = bufL_[i0] + t * (bufL_[i1] - bufL_[i0]);
        float wr = bufR_[i0] + t * (bufR_[i1] - bufR_[i0]);
        write_ = (write_ + 1) % size;
        // Dull and narrow with age, two gentle low-passes.
        lp1L_ += (wl - lp1L_) * tone; lp2L_ += (lp1L_ - lp2L_) * tone;
        lp1R_ += (wr - lp1R_) * tone; lp2R_ += (lp1R_ - lp2R_) * tone;
        const float mid = 0.5f * (lp2L_ + lp2R_);
        const float narrow = 0.6f * age;
        wl = lp2L_ + narrow * (mid - lp2L_);
        wr = lp2R_ + narrow * (mid - lp2R_);
        // Crackles: rare short clicks that die in a millisecond; a soft hiss under them.
        if (0.5f + 0.5f * noise() < clicks) {
            const float size = 0.5f + 0.5f * noise();                     // mostly small, a few bigger
            click_ = 0.045f * crackle * (0.3f + 0.7f * size * size) * (noise() < 0.0f ? -1.0f : 1.0f);
        }
        click_ *= clickDecay;
        pop_ += (click_ - pop_) * popCoef;
        const float hiss = 0.004f * age * noise();
        wl += pop_ + hiss;
        wr += pop_ + hiss;
        l[i] += mix * (wl - l[i]);
        r[i] += mix * (wr - r[i]);
    }
}

void Radio::setParam(int p, float v) { setClamped(p_, p, v); }

void Radio::process(float* l, float* r, int n) {
    const float narrow = p_[0], drive = p_[1], hiss = p_[2], mix = p_[3];
    const float lo = 250.0f + 650.0f * narrow, hi = 4000.0f - 2200.0f * narrow;
    const float hpCoef = 1.0f - onePoleCoef(rate_, lo), lpCoef = onePoleCoef(rate_, hi);
    // More grain, not more level: the output comes down as the drive goes up.
    const float push = 1.0f + 15.0f * drive, norm = 1.0f / std::tanh(push) / (1.0f + 4.0f * drive);
    for (int i = 0; i < n; ++i) {
        const float x = 0.5f * (l[i] + r[i]);  // a radio is mono
        // High-pass (one pole, twice) then low-pass (twice): the telephone band.
        hp1_ = hpCoef * (hp1_ + x - prevIn_);
        prevIn_ = x;
        hp2_ = hpCoef * (hp2_ + hp1_ - prevHp_);
        prevHp_ = hp1_;
        lp1_ += (hp2_ - lp1_) * lpCoef;
        lp2_ += (lp1_ - lp2_) * lpCoef;
        float y = std::tanh(lp2_ * push) * norm * 0.7f;
        // Static rides on the voice (none in the silences).
        env_ += (std::fabs(x) - env_) * 0.001f;
        seed_ = seed_ * 1664525u + 1013904223u;
        const float noise = static_cast<float>(seed_ >> 8) / 8388608.0f - 1.0f;
        y += hiss * 0.15f * noise * std::min(1.0f, env_ * 6.0f);
        l[i] += mix * (y - l[i]);
        r[i] += mix * (y - r[i]);
    }
}

namespace {
// One beat in four sixteenths: x plays, . is cut.
constexpr const char* kChopPatterns[Chopper::kPatterns] = {"x.x.", "xx.x", "x..x", "x.xx", ".x.x", "xxx.", "x...", "xx.."};
}  // namespace

void Chopper::setParam(int p, float v) { setClamped(p_, p, v); }

namespace {
// The chopper's step at `pos` frames into a beat of `beat` frames, in `split` steps: with the
// song's swing, the second sixteenth of each pair starts swing x a sixteenth late (the sequencer's
// grid); in 32nds, each (swung) sixteenth splits in two halves.
int chopStep(int64_t pos, int64_t beat, double swing, int split) {
    if (swing <= 0.0) return static_cast<int>(pos * split / beat);
    const double sixteenth = static_cast<double>(beat) / 4.0;
    const double first = sixteenth * (1.0 + swing);
    const double p = static_cast<double>(pos);
    const int pair = std::min(1, static_cast<int>(p / (2.0 * sixteenth)));
    const double inPair = p - pair * 2.0 * sixteenth;
    const bool second = inPair >= first;
    const double frac = second ? (inPair - first) / (sixteenth * (1.0 - swing)) : inPair / first;
    const int six = pair * 2 + (second ? 1 : 0);
    return split == 8 ? six * 2 + (frac >= 0.5 ? 1 : 0) : six;
}
}  // namespace

void Chopper::process(float* l, float* r, int n) {
    const char* pattern = kChopPatterns[std::min(kPatterns - 1, static_cast<int>(p_[0] * kPatterns))];
    const float depth = p_[1];
    const float smooth = onePoleCoef(rate_, 1000.0f / (2.0f * static_cast<float>(kPi) * expMap(p_[2], 1.0f, 30.0f)));
    const int split = p_[3] >= 0.5f ? 8 : 4;  // 32nds or sixteenths in a beat
    for (int i = 0; i < n; ++i) {
        if (i == pending_) {
            sinceBeat_ = 0;  // the song's beat: the pattern starts again here
        }
        const int step = chopStep(sinceBeat_ % beatFrames_, beatFrames_, swing_, split);
        const bool on = pattern[step % 4] == 'x';
        const float target = on ? 1.0f : 1.0f - depth;
        gain_ += (target - gain_) * smooth;
        l[i] *= gain_;
        r[i] *= gain_;
        ++sinceBeat_;
    }
    pending_ = -1;
}

// --- Insert slot -----------------------------------------------------------------------------

void InsertSlot::reset() {
    // Only the effect in place: the others' states are cleared when their type is set (setType).
    // A slot coming back in at a scene change thus clears one small state (the long units clear in
    // constant time), not the delay lines of every effect it could hold.
    resetState();
    if (echo_) echo_->reset();
    if (reverb_) reverb_->reset();
    if (tape_) tape_->reset();
}

void InsertSlot::prepare(float rate) {
    eq_.prepare(rate);
    comp_.prepare(rate);
    sat_.prepare(rate);
    chorus_.prepare(rate);
    filter_.prepare(rate);
    pump_.prepare(rate);
    flanger_.prepare(rate);
    phaser_.prepare(rate);
    gate_.prepare(rate);
    tremolo_.prepare(rate);
    widener_.prepare(rate);
    crusher_.prepare(rate);
    paramEq_.prepare(rate);
    robot_.prepare(rate);
    wah_.prepare(rate);
    vinyl_.prepare(rate);
    radio_.prepare(rate);
    chopper_.prepare(rate);
    distortion_.prepare(rate);
    autoPan_.prepare(rate);
    ott_.prepare(rate);
    shifter_.prepare(rate);
    wobble_.prepare(rate);
    clipper_.prepare(rate);
    exciter_.prepare(rate);
}

namespace {
// The engine's defaults of the long effects (the same as the app's), for a unit borrowed before
// any parameter came.
std::array<float, InsertSlot::kParams> longDefaults(int type) {
    switch (type) {
        case InsertSlot::EchoFx: return {0.42f, 0.4f, 0.55f, 0.35f};
        case InsertSlot::PingPongFx: return {0.25f, 0.45f, 0.55f, 0.35f};
        case InsertSlot::ReverbFx: return {0.6f, 0.5f, 0.1f, 0.3f};
        case InsertSlot::TapeStopFx: return {0.0f, 0.5f, 0.2f, 0.0f};
        default: return {0.0f, 0.0f, 0.0f, 0.0f};
    }
}

// longParams_ in two halves, for every type: the settings as they play (-1: not told yet), then
// where a curve is taking them by the end of the next block (-1: nowhere).
constexpr int kGlideParams = InsertSlot::kParams / 2;
// A gliding setting moves every so many frames (its steps are then too small and too close to be heard).
constexpr int kGlideFrames = 8;
constexpr int kFastGlideFrames = 2;  // a setting that crosses a good part of its range within a few ms
// The shortest time it takes for its whole way (10 ms: in 5, a low cut thrown open still snapped).
constexpr float kGlideFullFrames = 480.0f;

// The place of a setting in those halves (-1: it never slides). The compressor's mix, past them, takes
// the place of its « auto » switch.
int glidePlace(int type, int p) {
    if (type == InsertSlot::Comp && p >= kGlideParams - 1) return p == 8 ? kGlideParams - 1 : -1;
    return p >= 0 && p < kGlideParams ? p : -1;
}
int glideParam(int type, int place) { return type == InsertSlot::Comp && place == kGlideParams - 1 ? 8 : place; }

// The equaliser's low cut, `frames` nearer to `to`: a curve that jumps would switch it in or out at once and
// click. It takes 10 ms to come in or to go out, and no less for its whole way in between.
constexpr size_t kLowCutPlace = 3;
float lowCutToward(float now, float to, int frames) {
    constexpr float kFrames = 480.0f;
    if (now > kLowCutOpen) to = std::max(to, kLowCutOpen);
    const float most = (now < kLowCutOpen || to < kLowCutOpen ? kLowCutOpen : 1.0f) * static_cast<float>(frames) / kFrames;
    return now + std::clamp(to - now, -most, most);
}

// These keep the beat's place in the block they are given: never cut in pieces.
bool wholeBlocks(int type) {
    return type == InsertSlot::ChopperFx || type == InsertSlot::AutoPanFx || type == InsertSlot::WobbleFx;
}
}  // namespace

void InsertSlot::releaseUnit() {
    if (pool_) {
        if (echo_) pool_->echoes.give(echo_);
        if (reverb_) pool_->reverbs.give(reverb_);
        if (tape_) pool_->tapeStops.give(tape_);
    }
    echo_ = nullptr;
    reverb_ = nullptr;
    tape_ = nullptr;
}

void InsertSlot::takeUnit() {
    if (!pool_ || !isLong(type_) || hasUnit()) return;
    switch (type_) {
        case EchoFx:
        case PingPongFx:
            echo_ = pool_->echoes.take();
            if (echo_) {
                echo_->setPingPong(type_ == PingPongFx);
                // take() has just reset it (once: no second clear in the callback).
                for (int k = 0; k < kGlideParams; ++k) echo_->setParam(k, longParams_[static_cast<size_t>(k)]);
            }
            break;
        case ReverbFx:
            reverb_ = pool_->reverbs.take();
            if (reverb_) for (int k = 0; k < kGlideParams; ++k) reverb_->setParam(k, longParams_[static_cast<size_t>(k)]);
            break;
        case TapeStopFx:
            tape_ = pool_->tapeStops.take();
            if (tape_) for (int k = 0; k < kGlideParams; ++k) tape_->setParam(k, longParams_[static_cast<size_t>(k)]);
            break;
        default: break;
    }
}

void InsertSlot::setStepFrames(double framesPerSixteenth) {
    chopper_.setStepFrames(framesPerSixteenth);
    autoPan_.setStepFrames(framesPerSixteenth);
    wobble_.setStepFrames(framesPerSixteenth);
    if (echo_) echo_->setStepFrames(framesPerSixteenth);
}

float InsertSlot::echoFrames() const { return echo_ ? echo_->delayFrames() : 0.0f; }

void InsertSlot::resetState() {
    switch (type_) {
        case Eq: eq_.reset(); break;
        case Comp: comp_.reset(); break;
        case Saturation: sat_.reset(); break;
        case Chorus: chorus_.reset(); break;
        case Filter: filter_.reset(); break;
        case Pump: pump_.reset(); break;
        case FlangerFx: flanger_.reset(); break;
        case PhaserFx: phaser_.reset(); break;
        case GateFx: gate_.reset(); break;
        case TremoloFx: tremolo_.reset(); break;
        case WidenerFx: widener_.reset(); break;
        case Crusher: crusher_.reset(); break;
        case ParamEqFx: paramEq_.reset(); break;
        case RobotFx: robot_.reset(); break;
        case WahFx: wah_.reset(); break;
        case VinylFx: vinyl_.reset(); break;
        case RadioFx: radio_.reset(); break;
        case ChopperFx: chopper_.reset(); break;
        case DistortionFx: distortion_.reset(); break;
        case AutoPanFx: autoPan_.reset(); break;
        case OttFx: ott_.reset(); break;
        case FreqShiftFx: shifter_.reset(); break;
        case WobbleFx: wobble_.reset(); break;
        case ClipperFx: clipper_.reset(); break;
        case BassExciterFx: exciter_.reset(); break;
        default: break;
    }
}

void InsertSlot::setType(int type) {
    if (type < 0 || type >= kTypes || type == type_) return;
    releaseUnit();
    type_ = type;
    longParams_.fill(-1.0f);
    if (isLong(type_)) {
        const auto defaults = longDefaults(type_);
        std::copy_n(defaults.begin(), kGlideParams, longParams_.begin());
        takeUnit();
    }
    // A widener pushed with its two first params only does not inherit the spread of the last one here.
    if (type_ == WidenerFx) widener_.setParam(2, 0.0f);
    // Nor a chorus the stereo input of the last one (a project saved before it sends four params).
    if (type_ == Chorus) chorus_.setParam(4, 0.0f);
    resetState();
}

void InsertSlot::restartLfo() {
    switch (type_) {
        case FlangerFx: flanger_.restartLfo(); break;
        case PhaserFx: phaser_.restartLfo(); break;
        case TremoloFx: tremolo_.restartLfo(); break;
        case RobotFx: robot_.restartLfo(); break;
        case VinylFx: vinyl_.restartLfo(); break;
        case FreqShiftFx: shifter_.restartLfo(); break;
        // (REVIEW S7) The stereo-input chorus (the assistant's songs since the leads chantier) from its
        // start too; the mono-input one runs on as always (every project saved before exports the same).
        case Chorus: chorus_.restartLfo(); break;
        // C18T-12: slower than a beat, it only went to its nearest beat: a second ▶ could start on the other side.
        case AutoPanFx: autoPan_.reset(); break;
        default: break;
    }
}

void InsertSlot::setParam(int p, float v) {
    // Past the settings (kParams + p, from the engine's curves): the setting p slides to v over the next block.
    if (p >= kParams) {
        p -= kParams;
        const int place = glidePlace(type_, p);
        if (place < 0 || !std::isfinite(v)) return;
        if (longParams_[static_cast<size_t>(place)] >= 0.0f) {
            longParams_[static_cast<size_t>(kGlideParams + place)] = std::clamp(v, 0.0f, 1.0f);
            return;
        }
    }
    if (const int place = glidePlace(type_, p); place >= 0 && std::isfinite(v)) {
        longParams_[static_cast<size_t>(place)] = std::clamp(v, 0.0f, 1.0f);
        longParams_[static_cast<size_t>(kGlideParams + place)] = -1.0f;
    }
    switch (type_) {
        case Eq: eq_.setParam(p, v); break;
        case Comp: comp_.setParam(p, v); break;
        case Saturation: sat_.setParam(p, v); break;
        case Chorus: chorus_.setParam(p, v); break;
        case Filter: filter_.setParam(p, v); break;
        case Pump: pump_.setParam(p, v); break;
        case FlangerFx: flanger_.setParam(p, v); break;
        case PhaserFx: phaser_.setParam(p, v); break;
        case GateFx: gate_.setParam(p, v); break;
        case TremoloFx: tremolo_.setParam(p, v); break;
        case WidenerFx: widener_.setParam(p, v); break;
        case Crusher: crusher_.setParam(p, v); break;
        case ParamEqFx: paramEq_.setParam(p, v); break;
        case RobotFx: robot_.setParam(p, v); break;
        case WahFx: wah_.setParam(p, v); break;
        case VinylFx: vinyl_.setParam(p, v); break;
        case RadioFx: radio_.setParam(p, v); break;
        case ChopperFx: chopper_.setParam(p, v); break;
        case DistortionFx: distortion_.setParam(p, v); break;
        case AutoPanFx: autoPan_.setParam(p, v); break;
        case OttFx: ott_.setParam(p, v); break;
        case FreqShiftFx: shifter_.setParam(p, v); break;
        case WobbleFx: wobble_.setParam(p, v); break;
        case ClipperFx: clipper_.setParam(p, v); break;
        case BassExciterFx: exciter_.setParam(p, v); break;
        case EchoFx:
        case PingPongFx: if (echo_) echo_->setParam(p, v); break;
        case ReverbFx: if (reverb_) reverb_->setParam(p, v); break;
        case TapeStopFx: if (tape_) tape_->setParam(p, v); break;
        default: break;
    }
}

void InsertSlot::process(float* l, float* r, int n) {
    // Settings a curve is moving: they go straight to their place over the block, in small steps.
    std::array<float, kGlideParams> from{}, to{};
    bool gliding = false;
    for (size_t k = 0; k < from.size(); ++k) {
        from[k] = longParams_[k];
        to[k] = std::exchange(longParams_[k + from.size()], -1.0f);
        if (to[k] == from[k]) to[k] = -1.0f;
        gliding = gliding || to[k] >= 0.0f;
    }
    if (gliding && n > 0) {
        // Never faster than their whole way in 10 ms: the rest over the next blocks (a finger, play, a scene).
        std::array<float, kGlideParams> later{};
        bool fast = false;
        for (size_t k = 0; k < to.size(); ++k) {
            later[k] = -1.0f;
            const float most = static_cast<float>(n) / kGlideFullFrames;
            fast = fast || (to[k] >= 0.0f && std::fabs(to[k] - from[k]) > 0.25f * most);
            if (to[k] < 0.0f || std::fabs(to[k] - from[k]) <= most * 1.02f) continue;
            later[k] = to[k];
            to[k] = std::clamp(to[k], from[k] - most, from[k] + most);
        }
        const float* key = key_;
        const int piece = wholeBlocks(type_) ? n : fast ? kFastGlideFrames : kGlideFrames;
        for (int at = 0; at < n; at += piece) {
            const int m = std::min(piece, n - at);
            const bool last = at + m >= n;
            const float t = static_cast<float>(at + m) / static_cast<float>(n);
            for (size_t k = 0; k < from.size(); ++k) {
                if (to[k] < 0.0f) continue;
                float v = last ? to[k] : from[k] + t * (to[k] - from[k]);
                if (type_ == ParamEqFx && k == kLowCutPlace) v = lowCutToward(longParams_[k], v, m);
                setParam(glideParam(type_, static_cast<int>(k)), v);
            }
            key_ = key ? key + at : nullptr;
            process(l + at, r + at, m);  // nothing glides any more: one level deep
        }
        key_ = key;
        for (size_t k = 0; k < later.size(); ++k) {
            if (later[k] >= 0.0f) longParams_[kGlideParams + k] = later[k];
        }
        // Not there yet: the rest of its way over the next block.
        if (later[kLowCutPlace] < 0.0f && type_ == ParamEqFx && to[kLowCutPlace] >= 0.0f && longParams_[kLowCutPlace] != to[kLowCutPlace]) {
            longParams_[kGlideParams + kLowCutPlace] = to[kLowCutPlace];
        }
        return;
    }
    switch (type_) {
        case Eq: eq_.process(l, r, n); break;
        case Comp: comp_.process(l, r, n); break;
        case Saturation: sat_.process(l, r, n); break;
        case Chorus: chorus_.process(l, r, n); break;
        case Filter: filter_.process(l, r, n); break;
        case Pump: pump_.process(l, r, n, key_); break;
        case FlangerFx: flanger_.process(l, r, n); break;
        case PhaserFx: phaser_.process(l, r, n); break;
        case GateFx: gate_.process(l, r, n); break;
        case TremoloFx: tremolo_.process(l, r, n); break;
        case WidenerFx: widener_.process(l, r, n); break;
        case Crusher: crusher_.process(l, r, n); break;
        case ParamEqFx: paramEq_.process(l, r, n); break;
        case RobotFx: robot_.process(l, r, n); break;
        case WahFx: wah_.process(l, r, n); break;
        case VinylFx: vinyl_.process(l, r, n); break;
        case RadioFx: radio_.process(l, r, n); break;
        case ChopperFx: chopper_.process(l, r, n); break;
        case DistortionFx: distortion_.process(l, r, n); break;
        case AutoPanFx: autoPan_.process(l, r, n); break;
        case OttFx: ott_.process(l, r, n); break;
        case FreqShiftFx: shifter_.process(l, r, n); break;
        case WobbleFx: wobble_.process(l, r, n); break;
        case ClipperFx: clipper_.process(l, r, n); break;
        case BassExciterFx: exciter_.process(l, r, n); break;
        case EchoFx:
        case PingPongFx: if (echo_) echo_->process(l, r, n); break;
        case ReverbFx: if (reverb_) reverb_->process(l, r, n); break;
        case TapeStopFx: if (tape_) tape_->process(l, r, n); break;
        default: break;
    }
}

// --- Reverb (Freeverb) -----------------------------------------------------------------------

namespace {
constexpr int kCombTuning[8] = {1116, 1188, 1277, 1356, 1422, 1491, 1557, 1617};
constexpr int kAllpassTuning[4] = {556, 441, 341, 225};
constexpr int kStereoSpread = 23;
constexpr float kFixedGain = 0.015f;
}  // namespace

void Reverb::prepare(float rate) {
    rate_ = rate;
    const double scale = rate / 44100.0;
    for (int i = 0; i < 8; ++i) {
        combL_[static_cast<size_t>(i)].buf.assign(static_cast<size_t>(kCombTuning[i] * scale), 0.0f);
        combR_[static_cast<size_t>(i)].buf.assign(static_cast<size_t>((kCombTuning[i] + kStereoSpread) * scale), 0.0f);
    }
    for (int i = 0; i < 4; ++i) {
        apL_[static_cast<size_t>(i)].buf.assign(static_cast<size_t>(kAllpassTuning[i] * scale), 0.0f);
        apR_[static_cast<size_t>(i)].buf.assign(static_cast<size_t>((kAllpassTuning[i] + kStereoSpread) * scale), 0.0f);
    }
    pre_.assign(static_cast<size_t>(0.2f * rate) + 1, 0.0f);
    freezeStep_ = 1.0f / std::max(1.0f, 0.01f * rate);
    typeStep_ = 1.0f / std::max(1.0f, 0.02f * rate);
    glide_ = 1.0f - std::exp(-1.0f / (0.01f * rate));  // 10 ms
    update();
    reset();
}

// A knob of the shared effects turned at once crosses its whole range in 5 ms: this much a frame.
constexpr float kKnobStep = 1.0f / 240.0f;

void Reverb::setParam(int p, float v) {
    if (p < 0 || p >= kParams || !clampSetting(p_[static_cast<size_t>(p)], v, 0.0f, 1.0f)) return;
    update();
}

namespace {
// The room's early reflections: taps on the pre-delay line (ms, gain), alternately left and right.
constexpr float kRoomTaps[6][2] = {{4.3f, 0.84f}, {7.9f, 0.73f}, {11.6f, 0.62f}, {15.2f, 0.52f}, {21.1f, 0.42f}, {27.7f, 0.33f}};
constexpr float kRoomTapsGain = 0.9f;
}  // namespace

void Reverb::update() {
    const int type = std::clamp(static_cast<int>(std::lround(p_[4] * 2.0f)), 0, 2);
    // The index of the setting: 0 hall, 0.5 plate, 1 room.
    type_ = type == 1 ? Plate : (type == 2 ? Room : Hall);
    if (type_ == Plate && plate_ != nullptr) {
        // Clouds' own mapping, a little longer: 1.4 to 7 s; the damping darkens its loop.
        plateSet(p_[0], p_[1], freezeMix_);
    }
    feedback_ = type_ == Room ? 0.6f + 0.2f * p_[0] : 0.7f + 0.28f * p_[0];
    damp1_ = type_ == Room ? 0.25f + 0.45f * p_[1] : 0.4f * p_[1];
    damp2_ = 1.0f - damp1_;
    const float width = p_[2];
    wet1_ = 3.0f * (width / 2 + 0.5f);  // Freeverb's scalewet
    wet2_ = 3.0f * ((1 - width) / 2);
    preLen_ = std::clamp<size_t>(static_cast<size_t>(p_[3] * 0.2f * rate_), 1, pre_.empty() ? 1 : pre_.size());
}

void Reverb::plateSet(float size, float damping, float freeze) {
    // Frozen: the loop keeps everything (no decay, no damping), as the hall's freeze.
    const float time = 0.25f + 0.45f * size, lp = 0.85f - 0.55f * damping;
    plate_->set(time + freeze * (1.0f - time), lp + freeze * (1.0f - lp), 0.65f);
}

void Reverb::reset() {
    if (plate_ != nullptr) plate_->reset();
    for (auto* set : {&combL_, &combR_}) {
        for (auto& c : *set) { std::fill(c.buf.begin(), c.buf.end(), 0.0f); c.idx = 0; c.store = 0; }
    }
    for (auto* set : {&apL_, &apR_}) {
        for (auto& a : *set) { std::fill(a.buf.begin(), a.buf.end(), 0.0f); a.idx = 0; }
    }
    std::fill(pre_.begin(), pre_.end(), 0.0f);
    preIdx_ = 0;
    weightsSet_ = false;  // the next block starts on its type, no crossfade
    feedbackNow_ = feedback_;
    damp1Now_ = damp1_;
}

float Reverb::preDelayed(float x) {
    const auto at = [&](size_t length) { return length <= 1 ? x : pre_[(preIdx_ + pre_.size() - length) % pre_.size()]; };
    if (preFade_ >= 1.0f) {
        if (preNow_ == preLen_) return at(preNow_);
        preFrom_ = preNow_;
        preNow_ = preLen_;
        preFade_ = 0.0f;
    }
    preFade_ = std::min(1.0f, preFade_ + typeStep_);
    const float was = at(preFrom_), share = preFade_ * preFade_ * (3.0f - 2.0f * preFade_);
    return was + share * (at(preNow_) - was);
}

void Reverb::glideWidth() {
    if (wet1Now_ == wet1_ && wet2Now_ == wet2_) return;
    // Its whole way (1.5 each) in 5 ms at the shortest; the two shares keep the same sum.
    const float most = 1.5f * kKnobStep;
    wet1Now_ += std::clamp(wet1_ - wet1Now_, -most, most);
    wet2Now_ += std::clamp(wet2_ - wet2Now_, -most, most);
}

void Reverb::tankFrame(float in, float room, float& l, float& r) {
    // Frozen (Freeverb's freeze): no more input, the combs keep everything (feedback 1, no
    // damping); the switch glides over about 10 ms (freezeMix_, moved by the caller).
    if (feedbackNow_ != feedback_ || damp1Now_ != damp1_) {
        feedbackNow_ += (feedback_ - feedbackNow_) * glide_;
        damp1Now_ += (damp1_ - damp1Now_) * glide_;
        if (std::fabs(feedback_ - feedbackNow_) < 1e-6f) feedbackNow_ = feedback_;
        if (std::fabs(damp1_ - damp1Now_) < 1e-6f) damp1Now_ = damp1_;
    }
    const float feedback = feedbackNow_ + freezeMix_ * (1.0f - feedbackNow_);
    const float damp1 = damp1Now_ * (1.0f - freezeMix_), damp2 = 1.0f - damp1;
    const float input = in * kFixedGain * (1.0f - freezeMix_);
    l = 0.0f;
    r = 0.0f;
    for (size_t k = 0; k < 8; ++k) {
        for (int side = 0; side < 2; ++side) {
            Comb& c = side == 0 ? combL_[k] : combR_[k];
            const float out = c.buf[c.idx];
            c.store = out * damp2 + c.store * damp1;
            c.buf[c.idx] = input + c.store * feedback;
            if (++c.idx >= c.buf.size()) c.idx = 0;
            (side == 0 ? l : r) += out;
        }
    }
    for (size_t k = 0; k < 4; ++k) {
        for (int side = 0; side < 2; ++side) {
            Allpass& a = side == 0 ? apL_[k] : apR_[k];
            float& v = side == 0 ? l : r;
            const float bufOut = a.buf[a.idx];
            a.buf[a.idx] = v + bufOut * 0.5f;
            v = bufOut - v;
            if (++a.idx >= a.buf.size()) a.idx = 0;
        }
    }
    if (room > 0.0f) {
        // Early reflections from the walls, read back from the pre-delay line (the frame was just written).
        const size_t now = (preIdx_ + pre_.size() - 1) % pre_.size();
        for (int k = 0; k < 6; ++k) {
            const size_t back = static_cast<size_t>(kRoomTaps[k][0] * 0.001f * rate_);
            const float tap = pre_[(now + pre_.size() - std::min(back, pre_.size() - 1)) % pre_.size()] * kRoomTaps[k][1] * kRoomTapsGain * 0.05f;
            (k % 2 == 0 ? l : r) += room * tap;
        }
    }
}

void Reverb::processBlend(const float* inL, const float* inR, float* outL, float* outR, int n, float plateTarget, float roomTarget) {
    for (int from = 0; from < n; from += static_cast<int>(plateIn_.size())) {
        const int m = std::min(n - from, static_cast<int>(plateIn_.size()));
        std::array<float, 256> share{};
        const float frozenBefore = freezeMix_;
        bool plateHeard = false;
        for (int i = 0; i < m; ++i) {
            const auto glide = [this](float& w, float target) { w = w < target ? std::min(target, w + typeStep_) : std::max(target, w - typeStep_); };
            glide(plateW_, plateTarget);
            glide(roomW_, roomTarget);
            freezeMix_ = std::clamp(freezeMix_ + (freeze_ ? freezeStep_ : -freezeStep_), 0.0f, 1.0f);
            const float x = inL[from + i] + inR[from + i];
            const float in = preDelayed(x);
            pre_[preIdx_] = x;
            preIdx_ = (preIdx_ + 1) % pre_.size();
            plateIn_[static_cast<size_t>(i)] = in * (1.0f - freezeMix_);
            share[static_cast<size_t>(i)] = plateW_;
            plateHeard |= plateW_ > 0.0f;
            float l = 0.0f, r = 0.0f;
            tankFrame(in, roomW_, l, r);
            const float t = 1.0f - plateW_;
            glideWidth();
            outL[from + i] += t * (l * wet1Now_ + r * wet2Now_);
            outR[from + i] += t * (r * wet1Now_ + l * wet2Now_);
        }
        if (!plateHeard || plate_ == nullptr) continue;
        if (freezeMix_ != frozenBefore || freezeMix_ > 0.0f) plateSet(p_[0], p_[1], freezeMix_);
        std::array<float, 256> wl{}, wr{};
        plate_->process(plateIn_.data(), wl.data(), wr.data(), m);
        const float w1 = wet1Now_ / 3.0f, w2 = wet2Now_ / 3.0f;
        for (int i = 0; i < m; ++i) {
            const auto k = static_cast<size_t>(i);
            outL[from + i] += share[k] * (wl[k] * w1 + wr[k] * w2);
            outR[from + i] += share[k] * (wr[k] * w1 + wl[k] * w2);
        }
    }
}

void Reverb::process(const float* inL, const float* inR, float* outL, float* outR, int n) {
    if (pre_.empty()) return;
    const float plateTarget = type_ == Plate && plate_ != nullptr ? 1.0f : 0.0f;
    const float roomTarget = type_ == Room ? 1.0f : 0.0f;
    if (!weightsSet_) {
        plateW_ = plateTarget;
        roomW_ = roomTarget;
        preNow_ = preLen_;
        preFade_ = 1.0f;
        wet1Now_ = wet1_;
        wet2Now_ = wet2_;
        weightsSet_ = true;
    }
    if (plateW_ != plateTarget || roomW_ != roomTarget) {
        processBlend(inL, inR, outL, outR, n, plateTarget, roomTarget);
        return;
    }
    if (plateTarget > 0.0f) {
        // The plate: the same pre-delay on the mono sum, then Clouds' tank (no freeze: the hall's).
        for (int from = 0; from < n; from += static_cast<int>(plateIn_.size())) {
            const int m = std::min(n - from, static_cast<int>(plateIn_.size()));
            // The freeze (the Live page's « Réverbe figée »): the input fades out and the loop holds,
            // gliding over about 10 ms (the loop's settings follow it a chunk at a time).
            const float frozenBefore = freezeMix_;
            for (int i = 0; i < m; ++i) {
                freezeMix_ = std::clamp(freezeMix_ + (freeze_ ? freezeStep_ : -freezeStep_), 0.0f, 1.0f);
                const float x = inL[from + i] + inR[from + i];
                plateIn_[static_cast<size_t>(i)] = preDelayed(x) * (1.0f - freezeMix_);
                pre_[preIdx_] = x;
                preIdx_ = (preIdx_ + 1) % pre_.size();
            }
            if (freezeMix_ != frozenBefore || freezeMix_ > 0.0f) plateSet(p_[0], p_[1], freezeMix_);
            // The width as the hall's: each side with some of the other.
            float* l = outL + from;
            float* r = outR + from;
            std::array<float, 256> wl{}, wr{};
            plate_->process(plateIn_.data(), wl.data(), wr.data(), m);
            for (int i = 0; i < m; ++i) {
                glideWidth();
                const float w1 = wet1Now_ / 3.0f, w2 = wet2Now_ / 3.0f;
                l[i] += wl[static_cast<size_t>(i)] * w1 + wr[static_cast<size_t>(i)] * w2;
                r[i] += wr[static_cast<size_t>(i)] * w1 + wl[static_cast<size_t>(i)] * w2;
            }
        }
        return;
    }
    for (int i = 0; i < n; ++i) {
        freezeMix_ = std::clamp(freezeMix_ + (freeze_ ? freezeStep_ : -freezeStep_), 0.0f, 1.0f);
        // Pre-delay on the mono sum (kept unscaled: the plate reads the same line), then the tank.
        const float x = inL[i] + inR[i];
        const float in = preDelayed(x);
        pre_[preIdx_] = x;
        preIdx_ = (preIdx_ + 1) % pre_.size();
        float l = 0.0f, r = 0.0f;
        tankFrame(in, roomTarget, l, r);
        glideWidth();
        outL[i] += l * wet1Now_ + r * wet2Now_;
        outR[i] += r * wet1Now_ + l * wet2Now_;
    }
}

// --- Tempo delay -----------------------------------------------------------------------------

void TempoDelay::prepare(float rate, float maxSeconds) {
    rate_ = rate;
    bufL_.assign(static_cast<size_t>(maxSeconds * rate) + 4, 0.0f);
    bufR_.assign(bufL_.size(), 0.0f);
    smooth_ = 1.0f - std::exp(-1.0f / (0.05f * rate));  // 50 ms glide on time changes
    update();
    current_ = target_;
    reset();
}

void TempoDelay::setParam(int p, float v) {
    if (p < 0 || p >= 4 || !clampSetting(p_[static_cast<size_t>(p)], v, 0.0f, 1.0f)) return;
    update();
}

void TempoDelay::setStepFrames(double framesPerSixteenth) {
    if (framesPerSixteenth > 0 && std::fabs(framesPerSixteenth - stepFrames_) > 1e-6) {
        stepFrames_ = framesPerSixteenth;
        update();
    }
}

void TempoDelay::update() {
    static constexpr int kSteps[6] = {1, 2, 3, 4, 6, 8};  // 1/16, 1/8, 3/16, 1/4, 3/8, 1/2
    const int steps = kSteps[std::clamp(static_cast<int>(p_[0] * 6.0f), 0, 5)];
    const float maxFrames = static_cast<float>(bufL_.empty() ? 1 : bufL_.size() - 2);
    target_ = std::clamp(static_cast<float>(steps * stepFrames_), 1.0f, maxFrames);
    feedback_ = 0.9f * p_[1];
    pingPong_ = p_[2];
    toneCoef_ = onePoleCoef(rate_, expMap(p_[3], 800.0f, 16000.0f));
    if (fresh_) {
        current_ = target_;
        feedbackNow_ = feedback_;
        pingPongNow_ = pingPong_;
    }
}

void TempoDelay::reset() {
    // No clearing: what was written before reads as silence (filled_), in constant time.
    write_ = 0;
    filled_ = 0;
    fresh_ = true;
    feedbackNow_ = feedback_;
    pingPongNow_ = pingPong_;
    current_ = target_;  // nothing to glide from: the time is right from the first repeat
    lpL_ = lpR_ = 0.0f;
}

float TempoDelay::read(const std::vector<float>& buf, float delay) const {
    const size_t size = buf.size();
    const float pos = static_cast<float>(write_) - delay + static_cast<float>(size);
    const auto i0 = static_cast<size_t>(pos);
    const float frac = pos - static_cast<float>(i0);
    const size_t j0 = i0 % size, j1 = (i0 + 1) % size;
    float a = buf[j0], b = buf[j1];
    if (filled_ < size) {
        // Only the frames written since the reset count (age 1 = the last one written).
        const size_t age0 = (write_ + size - j0) % size, age1 = (write_ + size - j1) % size;
        if (age0 == 0 || age0 > filled_) a = 0.0f;
        if (age1 == 0 || age1 > filled_) b = 0.0f;
    }
    return a + frac * (b - a);
}

void TempoDelay::process(const float* inL, const float* inR, float* outL, float* outR, int n) {
    if (bufL_.empty()) return;
    if (n > 0) fresh_ = false;
    for (int i = 0; i < n; ++i) {
        current_ += smooth_ * (target_ - current_);
        feedbackNow_ += std::clamp(feedback_ - feedbackNow_, -kKnobStep, kKnobStep);
        pingPongNow_ += std::clamp(pingPong_ - pingPongNow_, -kKnobStep, kKnobStep);
        const float dl = read(bufL_, current_), dr = read(bufR_, current_);
        lpL_ += toneCoef_ * (dl - lpL_);
        lpR_ += toneCoef_ * (dr - lpR_);
        // Ping-pong: the input enters on the left only and the repeats cross sides.
        const float mono = 0.5f * (inL[i] + inR[i]);
        const float feedL = pingPongNow_ * lpR_ + (1.0f - pingPongNow_) * lpL_;
        const float feedR = pingPongNow_ * lpL_ + (1.0f - pingPongNow_) * lpR_;
        bufL_[write_] = pingPongNow_ * mono + (1.0f - pingPongNow_) * inL[i] + feedbackNow_ * feedL;
        bufR_[write_] = (1.0f - pingPongNow_) * inR[i] + feedbackNow_ * feedR;
        if (++write_ >= bufL_.size()) write_ = 0;
        if (filled_ < bufL_.size()) ++filled_;
        outL[i] += dl;
        outR[i] += dr;
    }
}

}  // namespace ps
