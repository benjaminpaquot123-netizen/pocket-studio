#include "AudioTracks.h"

#include <cmath>

namespace ps {

namespace {
// The softest volume a clip glides to: a volume pulled to nothing ends there, then is exactly zero.
constexpr float kSoftest = 1e-7f;

// A pass on its way out: it fades over `declick`; one still waiting for its frame (the clip shifted
// later) never made a sound, it is forgotten (it would start after a stop).
template <typename Voice>
void letGo(Voice& v, int declick) {
    if (!v.sample) return;
    if (v.due > 0) {
        v = Voice{};
    } else if (v.fade == 0) {
        v.fade = declick;
    }
}
}  // namespace

AudioTracks::~AudioTracks() {
    for (auto& t : tracks_) {
        if (t.sample && t.sample->release()) delete t.sample;
        if (t.held && t.held->release()) delete t.held;
        t.sample = t.held = nullptr;
    }
    collectGarbage();
}

void AudioTracks::releaseHeld(Track& t) {
    if (!t.held) return;
    if (t.voice.sample == t.held) t.voice = Voice{};
    for (Voice& v : t.tails) {
        if (v.sample == t.held) v = Voice{};
    }
    retire(t.held);
    t.held = nullptr;
}

void AudioTracks::fadeAway(Track& t) {
    letGo(t.voice, declick_);
    if (!t.voice.sample) return;
    Voice* to = &t.tails[0];
    for (Voice& v : t.tails) {
        if (!v.sample) {
            to = &v;
            break;
        }
        if (to->sample && v.fade < to->fade) to = &v;
    }
    *to = t.voice;
    t.voice = Voice{};
}

void AudioTracks::retire(Sample* s) {
    if (s && s->release() && !retired_.push(s)) {
        // Queue full (64 releases without a collection): leak rather than free here.
    }
}

void AudioTracks::collectGarbage() {
    Sample* s = nullptr;
    while (retired_.pop(s)) delete s;
}

void AudioTracks::install(int track, Sample* sample, bool refit, double steps, double stepFrames) {
    if (track < 0 || track >= kTracks) {
        retire(sample);
        return;
    }
    Track& t = tracks_[static_cast<size_t>(track)];
    if (sample == t.sample) {  // the same clip again (resync, undo): keep playing
        retire(sample);
        return;
    }
    const Voice was = t.voice;
    // A clip replaced before (still fading): cut now, it is let go.
    releaseHeld(t);
    // The sounding pass fades out over the declick (audit 13: it was cut, a click), the old clip
    // held until it is done; render() lets it go then.
    fadeAway(t);
    if (t.sample && t.tailOf(t.sample)) {
        t.held = t.sample;
    } else {
        retire(t.sample);
    }
    t.sample = sample;
    t.resync = true;  // a song clip replaced while the song plays picks up where the song is
    // A loop refitted to a new tempo: the transport's place in its pass, in the new copy (made for
    // the tempo playing now), faded in.
    if (refit && sample && !t.song && was.sample && was.fade == 0 && was.due == 0 && was.sample->frames() > 0) {
        const double at = stepFrames > 1.0 ? (steps - was.zero) * stepFrames
                                            : static_cast<double>(was.pos) * static_cast<double>(sample->frames()) / static_cast<double>(was.sample->frames());
        const auto pos = static_cast<int64_t>(std::llround(at));
        if (pos >= 0 && pos < sample->frames()) t.voice = Voice{sample, pos, 0, 0, declick_, was.zero};
    }
}

void AudioTracks::setParam(int track, int param, float value) {
    if (track < 0 || track >= kTracks || !std::isfinite(value)) return;
    Track& t = tracks_[static_cast<size_t>(track)];
    switch (param) {
        case Start: {
            const int start = std::clamp(static_cast<int>(std::lround(value)), 0, 65535);
            if (start != t.start && t.song) t.resync = true;
            t.start = start;
            break;
        }
        case LoopSteps: t.loopSteps = std::clamp(static_cast<int>(std::lround(value)), 0, 4096); break;
        case Gain: {
            const float gain = std::clamp(value, 0.0f, 4.0f);
            if (!t.voice.sample && !t.tails[0].sample && !t.tails[1].sample) {
                t.gain = gain;
                break;
            }
            // Turned while it sounds: the level takes up the difference, and render() brings it
            // back to its place (a jump of the volume clicked).
            const float next = std::max(gain, kSoftest);
            t.level *= t.gain / next;
            t.gain = next;
            break;
        }
        case FadeIn: t.fadeIn = std::clamp(static_cast<int>(value), 0, 48000 * 10); break;
        case FadeOut: t.fadeOut = std::clamp(static_cast<int>(value), 0, 48000 * 10); break;
        case Song: {
            const bool song = value > 0.5f;
            if (song == t.song) break;
            t.song = song;
            t.resync = true;
            t.level = t.on ? 1.0f : 0.0f;
            // What played in the other mode fades: the clip starts again from its new anchor.
            letGo(t.voice, declick_);
            break;
        }
        case Offset: {
            const int frames = std::clamp(static_cast<int>(std::lround(value)), -kMaxOffset, kMaxOffset);
            if (frames != t.offset && t.song) t.resync = true;
            t.offset = frames;
            break;
        }
        default: break;
    }
}

void AudioTracks::setOn(int track, bool on) {
    if (track < 0 || track >= kTracks) return;
    Track& t = tracks_[static_cast<size_t>(track)];
    t.on = on;
    // A song clip keeps its place: it only goes quiet (render() ramps its level).
    if (t.song) return;
    if (!on) letGo(t.voice, declick_);
}

void AudioTracks::songJump() {
    for (auto& t : tracks_) {
        if (!t.song) continue;
        t.resync = true;
        t.ringing = false;
        letGo(t.voice, declick_);
    }
}

// Whether `s` is as good as silent at frame `at`: for about a millisecond, under -60 dB or, the room's
// noise, 30 dB under an attack that the declick would soften; or for less, up to an attack that leaps
// out of it or, however soft, that comes out of as long a silence before `at` (a slow wave crossing
// zero is no silence). A start there makes no click that is heard.
// Bounded: the audio thread calls it.
bool AudioTracks::quietFrom(const Sample& s, int64_t at) const {
    const auto peak = [&](int frames) {
        const int64_t end = std::min<int64_t>(s.frames(), at + std::max(1, frames));
        float p = 0.0f;
        for (int64_t i = at * s.channels(); i < end * s.channels(); ++i) p = std::max(p, std::fabs(s.data()[i]));
        return p;
    };
    const float loudest = peak(declick_);
    const float quiet = std::max(0.001f, 0.03f * loudest);
    const int ch = s.channels();
    const int64_t end = std::min<int64_t>(s.frames(), at + std::max(1, declick_ / 5));
    for (int64_t f = at; f < end; ++f) {
        for (int c = 0; c < ch; ++c) {
            const float x = s.data()[f * ch + c];
            if (std::fabs(x) < quiet) continue;
            if (f == at) return false;
            if (std::fabs(x - s.data()[(f - 1) * ch + c]) > 0.05f * loudest) return true;
            for (int64_t i = std::max<int64_t>(0, at - (end - at)) * ch; i < at * ch; ++i) {
                if (std::fabs(s.data()[i]) >= quiet) return false;
            }
            return at > 0;
        }
    }
    return true;
}

// The clip `pos` frames past its step (before the offset) starts sounding `offset` frames into the block.
void AudioTracks::startVoice(Track& t, int offset, int64_t pos, double zero) {
    // The previous pass, if still sounding, fades out under the new one.
    fadeAway(t);
    const int64_t at = pos - t.offset;  // a later clip (offset > 0) is that much behind
    // Picked up in its middle (the song started from there, or the clip moved earlier: C18T-N1), it
    // rises over the declick: its first sample is anywhere on the wave. From its own start, or from
    // the silence before its first sound (a take moved to make up for the latency), it keeps its
    // attack whole.
    const int rise = at > 0 && !quietFrom(*t.sample, at) ? declick_ : 0;
    t.voice = at >= 0 ? Voice{t.sample, at, offset, 0, rise, zero} : Voice{t.sample, 0, offset - at, 0, 0, zero};
}

void AudioTracks::onStep(int offset, const std::array<int, kTracks>& locals, int songStep, double samplesPerStep, double swing, int songOrigin,
                         int transportStep) {
    for (size_t k = 0; k < tracks_.size(); ++k) {
        auto& t = tracks_[k];
        const int local = locals[k];
        if (!t.sample) continue;
        if (t.song) {
            if (songStep < 0) continue;
            const bool resync = t.resync;
            t.resync = false;
            if (songStep == t.start) {
                startVoice(t, offset, 0);
            } else if (resync && songStep > t.start && samplesPerStep > 0.0) {
                // Started in its middle: where it would be had it played from its step (odd
                // sequencer steps sound `swing` of a step late).
                const auto late = [&](int s) { return ((s + songOrigin) & 1) != 0 ? swing * samplesPerStep : 0.0; };
                const double elapsed = (songStep - t.start) * samplesPerStep + late(songStep) - late(t.start);
                const auto pos = static_cast<int64_t>(std::llround(elapsed));
                if (pos - t.offset < t.sample->frames()) startVoice(t, offset, pos);
            }
            continue;
        }
        if (!t.on || local < t.start) continue;
        const int since = local - t.start;
        if (t.loopSteps > 0 ? since % t.loopSteps != 0 : since != 0) continue;
        // Frame 0 on this step, later by its swing (an odd step) and the clip's offset.
        const double late = (transportStep & 1) != 0 && samplesPerStep > 0.0 ? swing : 0.0;
        startVoice(t, offset, 0, transportStep + late + (samplesPerStep > 0.0 ? t.offset / samplesPerStep : 0.0));
    }
}

void AudioTracks::stop(bool songEnds) {
    for (auto& t : tracks_) {
        // A song clip with only its tail left (a frozen track's last note) goes on to its end, as the live track does; a
        // recording that runs on past the song is cut there.
        const bool tail = songEnds && t.song && (t.on || t.ringing) && t.voice.sample && t.voice.sample->frames() - t.voice.pos <= declick_ * kTailDeclicks;
        // The passes already fading go on to their end: cut, the one that just started over clicked.
        t.ringing = tail;
        if (!tail) letGo(t.voice, declick_);
        t.resync = true;
    }
}

void AudioTracks::play(const Track& t, Voice& v, float& l, float& r) {
    if (!v.sample) return;
    if (v.due > 0) {
        --v.due;
        return;
    }
    const int64_t frames = v.sample->frames();
    if (v.pos >= frames) {
        v = Voice{};
        return;
    }
    float g = t.gain * t.level;
    if (t.fadeIn > 0 && v.pos < t.fadeIn) g *= static_cast<float>(v.pos) / static_cast<float>(t.fadeIn);
    if (t.fadeOut > 0 && frames - v.pos < t.fadeOut) g *= static_cast<float>(frames - v.pos) / static_cast<float>(t.fadeOut);
    if (v.fade > 0) {
        g *= static_cast<float>(v.fade) / static_cast<float>(declick_);
        if (--v.fade == 0) {
            v = Voice{};
            return;
        }
    }
    if (v.rise > 0) g *= 1.0f - static_cast<float>(v.rise--) / static_cast<float>(declick_);
    const float* d = v.sample->data();
    if (v.sample->channels() == 2) {
        l += d[v.pos * 2] * g;
        r += d[v.pos * 2 + 1] * g;
    } else {
        l += d[v.pos] * g;
        r += d[v.pos] * g;
    }
    ++v.pos;
}

void AudioTracks::render(float* const* lefts, float* const* rights, int numFrames) {
    for (int k = 0; k < kTracks; ++k) {
        Track& t = tracks_[static_cast<size_t>(k)];
        const float target = !t.song || t.on || t.ringing ? 1.0f : 0.0f;
        if (!t.voice.sample && !t.tails[0].sample && !t.tails[1].sample) {
            t.level = target;
            t.ringing = false;
            if (t.gain <= kSoftest) t.gain = 0.0f;
            continue;
        }
        const float ramp = 1.0f / static_cast<float>(declick_);
        float* L = lefts[k];
        float* R = rights[k];
        for (int i = 0; i < numFrames; ++i) {
            if (t.level != target) {
                // Over the declick; a volume turned down (the level then well over its place) comes
                // down by a share of what is left, never by less than the ramp.
                const float step = std::max(1.0f, std::fabs(target - t.level)) * ramp;
                t.level = t.level < target ? std::min(target, t.level + step) : std::max(target, t.level - step);
            }
            float l = 0.0f, r = 0.0f;
            play(t, t.voice, l, r);
            play(t, t.tails[0], l, r);
            play(t, t.tails[1], l, r);
            L[i] += l;
            R[i] += r;
        }
        if (t.held && t.voice.sample != t.held && !t.tailOf(t.held)) releaseHeld(t);
    }
}

}  // namespace ps
