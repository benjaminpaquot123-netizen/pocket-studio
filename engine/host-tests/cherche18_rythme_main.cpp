// CHERCHE-18, zone « rythme »: a frozen track at the song's end. Red on the frozen code, so it stays out of
// CMakeLists.txt on purpose; the build command is in docs/audits/ultra/cherche-18/rythme.md.
#include <algorithm>
#include <cmath>
#include <cstdio>
#include <vector>

#include "Engine.h"
#include "OfflineRenderer.h"

namespace {
constexpr int kRate = 48000;
constexpr int64_t kSong = kRate * 2;  // one bar at 120 BPM
constexpr int kTrack = 1;

// The loudest sample from `from` to `to` seconds after the song's end.
float after(const std::vector<float>& out, double from, double to) {
    float peak = 0.0f;
    const size_t a = size_t(kSong + int64_t(from * kRate)) * 2, b = size_t(kSong + int64_t(to * kRate)) * 2;
    for (size_t i = a; i < std::min(b, out.size()); ++i) peak = std::max(peak, std::fabs(out[i]));
    return peak;
}

// A synth pad whose last note is held up to the song's end, with a long release.
std::vector<float> pad() {
    ps::OfflineRenderer r(kRate);
    const int t = kTrack << 16;
    r.post({ps::CommandType::SetTempo, 120.0f});
    r.post({ps::CommandType::SetTrackOn, 1.0f, kTrack});
    r.post({ps::CommandType::SynthParam, 0.8f, ps::Synth::AmpRelease | t});
    r.post({ps::CommandType::SetSynthSteps, 0.0f, 16 | t});
    r.post({ps::CommandType::SetSynthNote, 0.9f, 0 | t, ps::NoteTrack::pack(12 * ps::NoteTrack::kTicksPerStep, 4 * ps::NoteTrack::kTicksPerStep, 69)});
    r.post({ps::CommandType::SetSynthNoteCount, 0.0f, 1 | t});
    return r.renderToBuffer(kSong, kRate);  // one second of tail, as « Geler la piste » renders it
}

// The same song once frozen: that render played as a song clip, the notes silent.
std::vector<float> frozen(const std::vector<float>& sound) {
    ps::OfflineRenderer r(kRate);
    r.post({ps::CommandType::SetTempo, 120.0f});
    ps::Command c{ps::CommandType::InstallAudioClip, 0.0f, 0};
    c.sample = ps::Sample::create(sound.data(), int64_t(sound.size() / 2), 2, kRate, kRate);
    r.post(c);
    r.post({ps::CommandType::SetAudioClipParam, 1.0f, 0, ps::AudioTracks::Song});
    return r.renderToBuffer(kSong, kRate);
}
}  // namespace

int main() {
    const auto live = pad();
    const auto ice = frozen(live);
    const float inSong = std::max(1e-9f, [&] { float p = 0; for (int64_t i = kSong * 2 - 20000; i < kSong * 2; ++i) p = std::max(p, std::fabs(ice[size_t(i)])); return p; }());
    const float a = after(live, 0.05, 0.3), b = after(ice, 0.05, 0.3);
    std::printf("last note in the song, frozen: %.4f; 50 to 300 ms after its end: track %.4f, frozen track %.4f\n", inSong, a, b);
    const bool control = a > 0.01f && inSong > 0.01f;
    const bool green = b > a * 0.5f;
    std::printf("[%s] control: the track rings on, its frozen sound is heard in the song\n", control ? " OK " : "FAIL");
    std::printf("[%s] aFrozenTrackRingsOnAfterTheSongLikeTheTrack\n", green ? " OK " : "FAIL");
    return control && green ? 0 : 1;
}
