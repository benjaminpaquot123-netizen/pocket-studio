#pragma once

#include <atomic>

#include <algorithm>
#include <cmath>
#include <cstdint>

namespace ps {

// Sample-accurate 16th-note clock, driven from the audio callback.
//
// Steps are counted from the start of playback; negative steps are the count-in.
// The unswung grid advances by one 16th at the current tempo; every odd step is
// delayed by `swing` x one 16th. Tempo changes apply from the next step on, so
// the groove never jumps.
class Sequencer {
public:
    static constexpr int kStepsPerBeat = 4;
    static constexpr int kStepsPerBar = 16;  // in 4/4; see stepsPerBar()

    void prepare(int sampleRate) { sampleRate_ = sampleRate; }

    // A NaN would slip through the clamp and make the step loop spin: ignored.
    void setTempo(double bpm) { if (std::isfinite(bpm)) bpm_ = std::clamp(bpm, 40.0, 300.0); }
    void setSwing(double swing) { if (std::isfinite(swing)) swing_ = std::clamp(swing, 0.0, 0.75); }
    double tempo() const { return bpm_; }
    // Time signature n/4: a bar is 4n sixteenths (count-in, bar lines, metronome accent).
    void setBeatsPerBar(int beats) { stepsPerBar_ = std::clamp(beats, 2, 7) * kStepsPerBeat; }
    int stepsPerBar() const { return stepsPerBar_; }

    // Starts so that the first pattern step (step 0) sounds after `countInBars` bars of clicks.
    void start(int countInBars) {
        running_.store(true, std::memory_order_relaxed);
        nextStep_ = -countInBars * stepsPerBar_;
        frame_ = 0;
        gridFrame_ = 0.0;
        stepLength_ = samplesPerStep();
    }
    void stop() { running_.store(false, std::memory_order_relaxed); }
    // REV-11: read by the app thread too (written only by the audio thread).
    bool running() const { return running_.load(std::memory_order_relaxed); }

    double swing() const { return swing_; }
    double samplesPerStep() const { return sampleRate_ * 60.0 / (bpm_ * kStepsPerBeat); }
    // Where the transport is at the next block's first frame, in steps of the unswung grid (counted
    // from step 0; negative in the count-in), with a fraction: the step in progress keeps the length
    // it started with when the tempo changes, as advance() counts it. Running only.
    double position() const { return nextStep_ - (gridFrame_ - static_cast<double>(frame_)) / stepLength_; }

    // P-36: frames from the next block's first one to `step` (a fraction: between two steps), where the
    // hits of that step are, late by the swing as they are (the swing warps the inside of an odd step,
    // as NoteTrack does); negative once it has gone by, counted in the length in force. Running only.
    double framesTo(double step) const {
        const double whole = std::floor(step + 1e-3);
        const bool odd = std::fmod(std::fabs(whole), 2.0) > 0.5;
        const double late = odd ? swing_ * (1.0 - std::max(0.0, step - whole)) : 0.0;
        const double length = whole < nextStep_ ? stepLength_ : samplesPerStep();
        return toGrid() + (step + late - nextStep_) * length;
    }
    // P-36: an odd step is still to come: its swing is counted in the tempo of the moment (advance), so
    // whatever ends on it has to follow each change of it, from its place without the swing (toGrid,
    // in frames from the next block's first one). Running only.
    bool oddStepWaits() const { return isOdd(nextStep_); }
    double toGrid() const { return gridFrame_ - static_cast<double>(frame_); }
    // The length of the step in progress, in frames (a new tempo counts from the next one on).
    double lengthInForce() const { return stepLength_; }

    // Calls onStep(frameOffsetInBlock, step) for every step that starts inside the next
    // `numFrames` frames, in order (until one of them stops the clock), then moves the clock forward.
    template <typename F>
    void advance(int numFrames, F&& onStep) {
        if (!running()) return;
        const int64_t blockEnd = frame_ + numFrames;
        while (running()) {  // a step may stop the clock (the song's end): no step after it
            const double late = isOdd(nextStep_) ? swing_ : 0.0;
            const double eventFrame = gridFrame_ + late * samplesPerStep();
            const auto eventSample = static_cast<int64_t>(std::llround(eventFrame));
            if (eventSample >= blockEnd) break;
            const int offset = static_cast<int>(std::max<int64_t>(0, eventSample - frame_));
            onStep(offset, nextStep_);
            // P-36: a tempo set by the step itself: what is left of an odd one lasts at the new tempo.
            const double length = samplesPerStep();
            gridFrame_ = eventFrame + (1.0 - late) * length;
            stepLength_ = length;
            ++nextStep_;
        }
        frame_ = blockEnd;
    }

private:
    static bool isOdd(int step) { return (step & 1) != 0; }

    int sampleRate_ = 48000;
    int stepsPerBar_ = kStepsPerBar;
    double bpm_ = 120.0;
    double swing_ = 0.0;
    std::atomic<bool> running_{false};
    int nextStep_ = 0;
    int64_t frame_ = 0;
    double gridFrame_ = 0.0;
    double stepLength_ = 6000.0;  // frames of the step in progress (ending on gridFrame_)
};

}  // namespace ps
