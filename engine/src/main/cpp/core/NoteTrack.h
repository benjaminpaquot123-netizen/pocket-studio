#pragma once

#include <array>
#include <cstdint>


namespace ps {

// The synth's piano-roll pattern, played sample-accurately by the sequencer.
// Positions are in ticks: 24 per sixteenth (96 per beat). Real-time safe: fixed storage.
class NoteTrack {
public:
    static constexpr int kTicksPerStep = 24;
    static constexpr int kMaxNotes = 512;
    static constexpr int kMaxSteps = 256;  // 16 bars

    struct Note {
        int start = 0;   // ticks
        int length = 1;  // ticks
        int pitch = 60;
        float velocity = 0.0f;
    };

    // b packs start (12 bits) | length (12 bits) << 12 | pitch (7 bits) << 24.
    static int32_t pack(int start, int length, int pitch) {
        return (start & 0xFFF) | ((length & 0xFFF) << 12) | ((pitch & 0x7F) << 24);
    }
    // Past 4095 ticks (a 16-bar loop is 6144), SetSynthNote's `a` (its low 16 bits) carries the
    // index in 10 bits, then the start's bits 12..14 and the length's bits 12..14: senders from
    // before (index < 512, nothing above) mean the same as ever.
    static int32_t packIndex(int index, int start, int length) {
        return (index & 0x3FF) | (((start >> 12) & 0x7) << 10) | (((length >> 12) & 0x7) << 13);
    }
    static int indexOf(int arg) { return arg & 0x3FF; }
    static int highOf(int arg) { return (arg >> 10) & 0x3F; }
    // `high`: highOf() of the command's `a` (0: start and length fit in b).
    void setNote(int index, int32_t packed, float velocity, int high = 0);
    void setCount(int count);
    void setSteps(int steps);
    int steps() const { return steps_; }

    // A note ending at most this many frames after another starts only touches it (grid rounding).
    static constexpr int64_t kTouchFrames = 2;

    // P-36: every block an odd step is still to come, before onStep: that step comes in late by the swing of
    // the tempo of the moment, the notes ending on it and after follow. `toGrid`: frames from this block's
    // first one to the step's place without the swing.
    void onOddStepWaiting(double toGrid, double samplesPerStep);
    // Called for every sequencer step (index from the scene's start, so its parity is the
    // sequencer's): queues the notes starting in it. `swing` is the sequencer's (odd steps late).
    void onStep(int offset, int step, double samplesPerStep, double swing = 0.0);
    // Sends this block's note-ons and note-offs to `sink` (noteOn/noteOff with a frame offset),
    // before it renders. At the same frame the note-offs go first: a note that ends where the next
    // one starts lets go before it (a new attack, not a glide).
    template <typename Sink>
    void advance(int numFrames, Sink& sink) {
        for (int i = 0; i < pendingCount_; ++i) {
            const Pending& p = pending_[static_cast<size_t>(i)];
            if (p.at < numFrames && p.velocity == 0.0f) sink.noteOff(p.pitch, static_cast<int>(p.at));
        }
        int kept = 0;
        for (int i = 0; i < pendingCount_; ++i) {
            Pending p = pending_[static_cast<size_t>(i)];
            if (p.at < numFrames) {
                if (p.velocity > 0.0f) sink.noteOn(p.pitch, p.velocity, static_cast<int>(p.at));
            } else {
                p.at -= numFrames;
                pending_[static_cast<size_t>(kept++)] = p;
            }
        }
        pendingCount_ = kept;
    }
    // Transport stop: releases every sounding note.
    template <typename Sink>
    void stop(Sink& sink) {
        for (int i = 0; i < pendingCount_; ++i) {
            const Pending& p = pending_[static_cast<size_t>(i)];
            if (p.velocity == 0.0f) sink.noteOff(p.pitch, 0);  // a note that is sounding now
        }
        pendingCount_ = 0;
    }

    int pendingCount() const { return pendingCount_; }  // tests

private:
    struct Pending {
        int64_t at = 0;  // frames from the start of the current block
        int pitch = 0;
        float velocity = 0.0f;  // 0 = note-off
    };
    void push(int64_t at, int pitch, float velocity);

    std::array<Note, kMaxNotes> notes_{};
    int count_ = 0;
    int steps_ = 16;
    std::array<Pending, 256> pending_{};
    int pendingCount_ = 0;
};

}  // namespace ps
