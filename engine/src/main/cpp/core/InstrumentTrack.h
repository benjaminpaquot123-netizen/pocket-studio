#pragma once

#include <algorithm>
#include <array>
#include <cmath>
#include <cstdint>

#include "MultiSampler.h"
#include "NoteTrack.h"
#include "PlaitsSynth.h"
#include "SampleInstrument.h"
#include "SoundFontPlayer.h"
#include "Synth.h"
#include "Track808.h"

namespace ps {

// One instrument track: its piano-roll pattern and its sound (a General MIDI instrument when one
// is loaded, else Plaits, a sample played across the keys, a multizone instrument (phase 38), the
// studio 808 or the subtractive synth). Everything is preallocated: real-time safe.
struct InstrumentTrack {
    enum Source { SynthSource = 0, PlaitsSource = 1, SampledSource = 2, MultiSource = 3, Bass808Source = 4 };
    // G1b, « une piste = une pile de couches »: up to kLayers more sounds (each an InstrumentTrack of
    // its own, held by the engine) play this track's notes: the same note events (the sequencer's,
    // the keyboard's, the arpeggiator's), kept to the layer's note range and transposed. The track's
    // own sound is the first of its four. Each layer has its own mixer strip (Mixer::kFirstLayer),
    // which feeds the track's strip. Everything is preallocated: real-time safe.
    static constexpr int kLayers = 3;
    struct Layer {
        InstrumentTrack* sound = nullptr;  // set once by the engine (never null there)
        bool on = false;
        int low = 0, high = 127;  // the incoming notes it plays
        int transpose = 0;        // semitones
        float fine = 0.0f;        // semitones (a fine tune of -1..1, from cents)
        // For each incoming note, the note it started on the layer (-1: none): its note-off goes
        // there whatever the range or the transposition became meanwhile (no note hangs).
        std::array<int8_t, 128> playing = minusOnes();
        static std::array<int8_t, 128> minusOnes() {
            std::array<int8_t, 128> a{};
            a.fill(-1);
            return a;
        }
    };
    std::array<Layer, kLayers> layers{};
    enum LayerParam { LayerOn = 0, LayerLow = 1, LayerHigh = 2, LayerTranspose = 3, LayerFine = 4 };
    // SetLayer: real-time safe. A layer switched off lets its notes go (their release rings out).
    void setLayer(int k, int param, float v) {
        if (k < 0 || k >= kLayers || !std::isfinite(v)) return;
        auto& l = layers[static_cast<size_t>(k)];
        switch (param) {
            case LayerOn:
                if (l.on && v <= 0.5f) releaseLayer(l, 0);
                l.on = v > 0.5f;
                break;
            case LayerLow: l.low = std::clamp(static_cast<int>(std::lround(v)), 0, 127); break;
            case LayerHigh: l.high = std::clamp(static_cast<int>(std::lround(v)), 0, 127); break;
            case LayerTranspose: l.transpose = std::clamp(static_cast<int>(std::lround(v)), -48, 48); break;
            case LayerFine:
                l.fine = std::clamp(v, -1.0f, 1.0f);
                if (l.sound) l.sound->setExpression(Bend, bend_ + l.fine);
                break;
            default: break;
        }
    }
    bool layerOn(int k) const { return k >= 0 && k < kLayers && layers[static_cast<size_t>(k)].on; }
    Synth synth;
    SoundFontPlayer instrument;
    PlaitsSynth plaits;
    SampleInstrument sampled;
    MultiSampler multi;
    Track808 bass808;
    NoteTrack notes;
    int source = SynthSource;
    // Switched off tracks are neither rendered nor mixed (track 0 is always on).
    bool on = false;

    // The waiting scene's notes for this track, copied over `notes` at the swap.
    struct Staged {
        std::array<int32_t, NoteTrack::kMaxNotes> packed{};
        std::array<float, NoteTrack::kMaxNotes> velocity{};
        std::array<uint8_t, NoteTrack::kMaxNotes> high{};  // NoteTrack::highOf
        int count = 0;
        int steps = 16;
    } staged;

    void prepare(int sampleRate) {
        synth.prepare(sampleRate);
        plaits.prepare(sampleRate);
        sampled.prepare(sampleRate);
        multi.prepare(sampleRate);
        bass808.prepare(sampleRate);
    }

    // Sequenced or live, the note sounds (a General MIDI instrument wins, then the chosen source;
    // a sampled or multizone source without its sound yet falls back to the synth: a song never
    // waits for a download).
    void noteOn(int n, float v, int at) {
        if (n >= 0 && n < 128) sustained[static_cast<size_t>(n)] = false;
        if (n >= 0 && n < 128) {
            for (auto& l : layers) {
                // Transposed past the keyboard's ends: not played (two keys never share one layer note).
                const int m = n + l.transpose;
                if (!l.on || l.sound == nullptr || n < l.low || n > l.high || m < 0 || m > 127) continue;
                auto& was = l.playing[static_cast<size_t>(n)];
                if (was >= 0) l.sound->noteOff(was, at);
                was = static_cast<int8_t>(m);
                l.sound->noteOn(m, v, at);
            }
        }
        if (instrument.active()) instrument.noteOn(n, v, at);
        else if (source == PlaitsSource) plaits.noteOn(n, v, at);
        else if (source == SampledSource && sampled.active()) sampled.noteOn(n, v, at);
        else if (source == MultiSource && multi.active()) multi.noteOn(n, v, at);
        else if (source == Bass808Source) bass808.noteOn(n, v, at);
        else synth.noteOn(n, v, at);
    }
    // Held by the sustain pedal until it is released.
    void noteOff(int n, int at) {
        if (sustain && n >= 0 && n < 128) {
            sustained[static_cast<size_t>(n)] = true;
            return;
        }
        soundOff(n, at);
    }
    // Silence. `keepArpKeys` (transport stop): the keys still held stay in the arpeggiator, which
    // goes on with them (their own key-up takes them out); a panic or a track switched off forgets them.
    void allNotesOff(bool keepArpKeys = false) {
        synth.allNotesOff();
        instrument.allNotesOff();
        plaits.allNotesOff();
        sampled.allNotesOff();
        multi.allNotesOff();
        bass808.allNotesOff();
        for (auto& l : layers) {
            if (l.sound) l.sound->allNotesOff();
            l.playing.fill(-1);
        }
        sustained.fill(false);
        if (!keepArpKeys) arp.count = 0;
        arp.sounding = -1;
        arp.offIn = -1.0;
    }
    void setSource(int s) {
        s = std::clamp(s, 0, 4);
        if (s == source) return;
        synth.allNotesOff();
        plaits.allNotesOff();
        sampled.allNotesOff();
        multi.allNotesOff();
        bass808.allNotesOff();
        source = s;
    }

    // --- Live playing: expression, sustain pedal and arpeggiator --------------------------------

    enum Expression { Bend = 0, Mod = 1, Sustain = 2, ArpOn = 3, ArpRate = 4, ArpMode = 5, ArpOctaves = 6, ArpGate = 7 };
    enum ArpModes { Up = 0, Down = 1, UpDown = 2, Random = 3 };

    // A key from the keyboard or MIDI: into the arpeggiator when it is on.
    void liveOn(int n, float v) {
        if (!arp.on) {
            noteOn(n, v, 0);
            return;
        }
        if (arp.count >= static_cast<int>(arp.held.size())) return;
        for (int i = 0; i < arp.count; ++i) if (arp.held[static_cast<size_t>(i)] == n) return;
        // Kept in pitch order.
        int at = arp.count;
        while (at > 0 && arp.held[static_cast<size_t>(at - 1)] > n) {
            arp.held[static_cast<size_t>(at)] = arp.held[static_cast<size_t>(at - 1)];
            --at;
        }
        arp.held[static_cast<size_t>(at)] = n;
        arp.velocity = v;
        if (arp.count++ == 0) {
            arp.next = 0.0;  // the first key starts at once
            arp.index = 0;
            arp.gridded = false;
        }
    }
    void liveOff(int n) {
        if (arp.on) {
            for (int i = 0; i < arp.count; ++i) {
                if (arp.held[static_cast<size_t>(i)] != n) continue;
                for (int k = i; k + 1 < arp.count; ++k) arp.held[static_cast<size_t>(k)] = arp.held[static_cast<size_t>(k + 1)];
                --arp.count;
                return;
            }
        }
        // Not an arpeggiated key (or held since before the arpeggiator came on): it sounds, release it.
        noteOff(n, 0);
    }
    void setExpression(int kind, float value) {
        switch (kind) {
            case Bend:
                synth.setBend(value); plaits.setBend(value); sampled.setBend(value); instrument.setBend(value);
                multi.setBend(value); bass808.setBend(value);
                bend_ = value;
                for (auto& l : layers) if (l.sound) l.sound->setExpression(Bend, value + l.fine);
                break;
            case Mod:
                synth.setMod(value); plaits.setMod(value);
                for (auto& l : layers) if (l.sound) l.sound->setExpression(Mod, value);
                break;
            case Sustain:
                sustain = value > 0.5f;
                if (!sustain) {
                    for (int n = 0; n < 128; ++n) {
                        if (!sustained[static_cast<size_t>(n)]) continue;
                        sustained[static_cast<size_t>(n)] = false;
                        soundOff(n, 0);
                    }
                }
                break;
            case ArpOn:
                if ((value > 0.5f) != arp.on) {
                    arp.on = value > 0.5f;
                    if (arp.sounding >= 0) soundOff(arp.sounding, 0);
                    arp.sounding = -1;
                    arp.count = 0;
                    arp.gridded = false;
                }
                break;
            case ArpRate:
                arp.steps = std::clamp(value, 0.5f, 4.0f);
                arp.gridded = false;  // the next note finds its place on the new grid
                break;
            case ArpMode: arp.mode = std::clamp(static_cast<int>(value), 0, 3); break;
            case ArpOctaves: arp.octaves = std::clamp(static_cast<int>(value), 1, 4); break;
            case ArpGate: arp.gate = std::clamp(value, 0.05f, 1.0f); break;
            default: break;
        }
    }
    // A sequencer step (transport running): the arpeggio lines up with the grid, swung as the
    // drums' steps are (`offset`: where this step sounds, its swing included).
    void arpSync(int offset, int step, double stepFrames, double swing) {
        arp.synced = true;
        arp.step = step;
        arp.stepAt = offset;
        arp.swing = swing;
        if (!arp.on || arp.count == 0) return;
        if (arp.gridded) {
            const double ahead = arp.grid - step;
            if (ahead >= 0.0 && ahead <= arp.steps) {
                arp.next = arpTime(arp.grid, stepFrames);
                return;
            }
            // Still to play earlier in this block, before the step: its place is right.
            if (ahead < 0.0 && ahead > -1.0) return;
            arp.gridded = false;  // the transport jumped
        }
        const int half = static_cast<int>(arp.steps * 2.0f + 0.5f);  // rate in 32nds
        if (half > 1 && (step * 2) % half != 0) return;
        // Just fired (on the edge of the previous block): already in time, no second note.
        if (arp.next - offset > 0.5 * stepFrames * arp.steps) return;
        arp.next = offset;
        arp.grid = step;
        arp.gridded = true;
    }
    // Plays the arpeggio for this block (before rendering), `stepFrames` = a sixteenth.
    // `running`: the transport plays; stopped, the arpeggio keeps its own even time.
    void arpAdvance(int numFrames, double stepFrames, bool running) {
        if (!running) arp.synced = arp.gridded = false;
        arpPlay(numFrames, stepFrames);
        arp.stepAt -= numFrames;
    }
    // Where a place of the grid (in sixteenths) sounds, in frames from the block's start: an odd
    // step sounds `swing` of a step late, what lies between two steps stretches with them.
    double arpTime(double grid, double stepFrames) const {
        const double base = std::floor(grid), in = grid - base;
        const bool odd = std::fmod(base, 2.0) != 0.0;
        const double place = odd ? base + arp.swing + in * (1.0 - arp.swing) : base + in * (1.0 + arp.swing);
        const double here = arp.step + ((arp.step & 1) != 0 ? arp.swing : 0.0);
        return arp.stepAt + (place - here) * stepFrames;
    }
    // The note after the one at `arp.next`: the grid's next place, or a plain period later without one.
    double arpNext(double stepFrames, double period) {
        if (!arp.synced) return arp.next + period;
        // The first place more than half a note away (a key pressed off the grid joins it there).
        double k = std::floor((arp.gridded ? arp.grid : static_cast<double>(arp.step)) / arp.steps + 0.5);
        double at = 0.0;
        for (int tries = 0; tries < 16; ++tries) {
            k += 1.0;
            arp.grid = k * arp.steps;
            if (std::fabs(arp.grid - std::round(arp.grid)) < 1e-3) arp.grid = std::round(arp.grid);
            at = arpTime(arp.grid, stepFrames);
            if (arp.gridded || at >= arp.next + 0.5 * period) break;
        }
        arp.gridded = true;
        return std::max(at, arp.next + 32.0);
    }
    void arpPlay(int numFrames, double stepFrames) {
        if (!arp.on) return;
        if (arp.offIn >= 0.0 && arp.offIn < numFrames && arp.sounding >= 0) {
            soundOff(arp.sounding, static_cast<int>(arp.offIn));
            arp.sounding = -1;
            arp.offIn = -1.0;
        }
        if (arp.count == 0) {
            if (arp.sounding >= 0) soundOff(arp.sounding, 0);
            arp.sounding = -1;
            arp.offIn = -1.0;
            return;
        }
        const double period = std::max(32.0, stepFrames * arp.steps);
        while (arp.next < numFrames) {
            const int at = std::max(0, static_cast<int>(arp.next));
            if (arp.sounding >= 0) soundOff(arp.sounding, at);
            const int n = arpNote();
            noteOn(n, arp.velocity, at);
            arp.sounding = n;
            const double next = arpNext(stepFrames, period);
            // A note's length follows the gap to the next one (a swung step is a shorter one).
            const double gap = next - arp.next;
            arp.offIn = arp.next + (gap < period - 1.0 ? gap : period) * arp.gate;
            if (arp.offIn < numFrames) {
                soundOff(n, static_cast<int>(arp.offIn));
                arp.sounding = -1;
                arp.offIn = -1.0;
            }
            arp.next = next;
        }
        arp.next -= numFrames;
        if (arp.offIn >= 0.0) arp.offIn -= numFrames;
    }

    void swapIn() {
        for (int i = 0; i < staged.count; ++i) {
            const auto k = static_cast<size_t>(i);
            notes.setNote(i, staged.packed[k], staged.velocity[k], staged.high[k]);
        }
        notes.setCount(staged.count);
        notes.setSteps(staged.steps);
    }
    struct Arp {
        bool on = false;
        float steps = 1.0f;  // sixteenths per note (0.5 = 1/32 .. 4 = 1/4)
        int mode = Up, octaves = 1;
        float gate = 0.5f, velocity = 0.8f;
        std::array<int, 16> held{};
        int count = 0, index = 0, sounding = -1;
        double next = 0.0, offIn = -1.0;
        // The transport's last step, where it sounded (frames from the block's start), its swing,
        // and the place on its grid (in sixteenths) of the note at `next`.
        bool synced = false, gridded = false;
        int step = 0;
        double stepAt = 0.0, swing = 0.0, grid = 0.0;
        uint32_t rng = 12345u;
    } arp;
    bool sustain = false;
    std::array<bool, 128> sustained{};

    // S4 (sound version 2): General MIDI instruments and stereo samples play in stereo (before,
    // both were folded to mono). The synth is stereo whenever its own settings make it so.
    void setStereoSounds(bool on) { stereoSounds = on; }
    bool stereoSounds = false;
    // A multizone instrument is new with phase 38: its stereo recordings play in stereo whatever the version.
    bool stereo() const {
        return synth.stereo() || (stereoSounds && (instrument.active() || sampled.stereoSample())) || multiWide();
    }
    bool multiWide() const { return source == MultiSource && multi.active() && multi.stereo(); }

    // A curve's value for a synth setting, [offset] frames into the next block. The number of voices is only
    // read when the synth starts to render: it waits here, and the render is cut on its frame (S-19-4).
    void automateSynth(Synth::Param p, float v, int offset) {
        if (p != Synth::Unison || std::isnan(v) || unisonCount_ >= static_cast<int>(unison_.size())) {
            synth.automate(p, v, offset);
            return;
        }
        unison_[static_cast<size_t>(unisonCount_++)] = {std::max(0, offset), v};
    }

    // Adds the track's sound into `left` and, when it is stereo (returns true), `right` (the same
    // length, cleared by the caller). Mono: `left` only, exactly as before.
    bool render(float* left, float* right, int numFrames) {
        if (right == nullptr || !stereo()) {
            renderSynth(left, nullptr, numFrames);
            instrument.render(left, numFrames);
            plaits.render(left, numFrames);
            sampled.render(left, numFrames);
            multi.render(left, nullptr, numFrames);
            bass808.render(left, numFrames);
            return false;
        }
        // The mono parts first, copied to the right, then the stereo ones into both.
        const bool synthWide = synth.stereo();
        const bool fontWide = stereoSounds && instrument.active();
        const bool sampleWide = stereoSounds && sampled.stereoSample();
        if (!synthWide) renderSynth(left, nullptr, numFrames);
        if (!fontWide) instrument.render(left, numFrames);
        const bool multiWideNow = multiWide();
        plaits.render(left, numFrames);
        if (!sampleWide) sampled.render(left, numFrames);
        if (!multiWideNow) multi.render(left, nullptr, numFrames);
        bass808.render(left, numFrames);
        std::copy(left, left + numFrames, right);
        if (synthWide) renderSynth(left, right, numFrames);
        if (fontWide) instrument.render(left, right, numFrames);
        if (sampleWide) sampled.render(left, right, numFrames);
        if (multiWideNow) multi.render(left, right, numFrames);
        return true;
    }
    void render(float* out, int numFrames) { render(out, nullptr, numFrames); }

private:
    struct UnisonAt {
        int offset;
        float value;
    };
    std::array<UnisonAt, 8> unison_{};  // in the order of their frames
    int unisonCount_ = 0;
    void renderSynth(float* left, float* right, int numFrames) {
        int from = 0, done = 0;
        for (; done < unisonCount_ && unison_[static_cast<size_t>(done)].offset < numFrames; ++done) {
            const auto& u = unison_[static_cast<size_t>(done)];
            if (u.value == synth.param(Synth::Unison)) continue;
            if (u.offset > from) {
                synth.render(left + from, right != nullptr ? right + from : nullptr, u.offset - from);
                from = u.offset;
            }
            synth.setParam(Synth::Unison, u.value);
        }
        if (numFrames > from) synth.render(left + from, right != nullptr ? right + from : nullptr, numFrames - from);
        for (int i = done; i < unisonCount_; ++i) {
            unison_[static_cast<size_t>(i - done)] = {unison_[static_cast<size_t>(i)].offset - numFrames, unison_[static_cast<size_t>(i)].value};
        }
        unisonCount_ -= done;
    }
    float bend_ = 0.0f;  // the track's bend, which the layers follow (plus their fine tune)
    void releaseLayer(Layer& l, int at) {
        for (auto& m : l.playing) {
            if (m >= 0 && l.sound) l.sound->noteOff(m, at);
            m = -1;
        }
    }
    void soundOff(int n, int at) {
        if (n >= 0 && n < 128) {
            for (auto& l : layers) {
                auto& m = l.playing[static_cast<size_t>(n)];
                if (m < 0) continue;
                if (l.sound) l.sound->noteOff(m, at);
                m = -1;
            }
        }
        // Note-offs go everywhere: a source switched while a key was held must not hang.
        instrument.noteOff(n, at);
        plaits.noteOff(n, at);
        sampled.noteOff(n, at);
        multi.noteOff(n, at);
        bass808.noteOff(n, at);
        synth.noteOff(n, at);
    }
    int arpNote() {
        const int span = arp.count * arp.octaves;
        int i = 0;
        switch (arp.mode) {
            case Down: i = span - 1 - (arp.index % span); break;
            case UpDown: {
                const int cycle = span > 1 ? 2 * span - 2 : 1;
                const int k = arp.index % cycle;
                i = k < span ? k : cycle - k;
                break;
            }
            case Random:
                arp.rng = arp.rng * 1664525u + 1013904223u;
                i = static_cast<int>((arp.rng >> 8) % static_cast<uint32_t>(span));
                break;
            default: i = arp.index % span; break;
        }
        ++arp.index;
        return std::min(127, arp.held[static_cast<size_t>(i % arp.count)] + 12 * (i / arp.count));
    }
};

}  // namespace ps
