#include "Engine.h"
#include "Params.h"

#include "DenormalGuard.h"

#include <algorithm>
#include <cmath>
#include <limits>
#include <time.h>

namespace ps {

namespace {
void turnInsert(Mixer& mixer, int ch, int slot, int param, float v);  // with the curves, below
constexpr double kTwoPi = 6.28318530717958647692;
// songStart_ after a start on a scene of its own, outside the song: no step of the song is known there.
constexpr int kNoSongStart = std::numeric_limits<int>::min() / 2;

// The song position moves on transport step `step`, `offset` frames into the block: the song began on
// step `from`, it now begins on step `to`. The Remix's song goes there with it, as the audio tracks laid
// along the song do. Coming from outside the song (from == kNoSongStart), the app placed its start frame
// for the part heard (Remix.kt, remixFromStepAlone): the part entered is taken to be that one.
void moveStems(StemPlayer& stems, int offset, int step, int from, int to, double stepFrames) {
    if (from == to) return;
    stems.start(-1, from == kNoSongStart ? std::numeric_limits<double>::quiet_NaN() : static_cast<double>(to) - from, 0.0);
    stems.start(offset, step, -stepFrames);
}

// C18T-19: the lane of a waiting hit that is a kick shifted off its step (its pumps wait for it).
constexpr int kShiftedKick = -1;

// The pumps that follow the kick duck `offset` frames into the next block. Not Mixer::sidechainEvent:
// that one is a step, which the live effects count.
void kickPumps(const Mixer& mixer, int offset) {
    for (int ch = 0; ch < Mixer::kChannels; ++ch) {
        for (int k = 0; k < Mixer::kInserts; ++k) {
            // The engine's own mixer, on its thread; the accessor is only read-only for the others.
            const_cast<InsertSlot&>(mixer.insert(ch, k)).sidechain(offset, true, false);
        }
    }
}

// C18T-19: a track switched off (deleted) is heard this much longer, fading out; then its voices are
// dropped. Two sources can only be let go, not dropped (Plaits, a General MIDI instrument): they are
// played out unheard, kRemovedDrainSpeed times faster, so that the track given back starts silent.
// While a track is off, its first layerTail_ holds what is left of that for the track and its layers:
// minus the frames, the fade first.
constexpr float kRemovedFadeMs = 10.0f;
constexpr int kRemovedDrainSeconds = 20;
constexpr int kRemovedDrainSpeed = 4;
// layerTail_ of a track just silenced and not rendered since: switched off and on again in the same block (a
// song load may do it many times), it has nothing to fade and nothing to drop. That work is not free.
constexpr int kStillSilent = -1;

int removedFade(int sampleRate) { return std::max(1, static_cast<int>(kRemovedFadeMs * 0.001f * static_cast<float>(sampleRate))); }

// Every voice stops at once, the settings and the sounds loaded stay. Audio thread: no allocation.
void silenceSound(InstrumentTrack& t, int sampleRate) {
    t.allNotesOff();
    t.synth.noteOff(-1, -1);  // drops the voices (see Synth::noteOff)
    t.sampled.prepare(sampleRate);
    t.multi.prepare(sampleRate);
    t.bass808.prepare(sampleRate);
}

// The rest of a sound that can only be let go, played into `scratch`. False: nothing is left of it.
bool drainSound(InstrumentTrack& t, float* scratch, int numFrames) {
    float peak = 0.0f;
    for (int pass = 0; pass < kRemovedDrainSpeed; ++pass) {
        std::fill(scratch, scratch + numFrames, 0.0f);
        t.plaits.render(scratch, numFrames);
        t.instrument.render(scratch, numFrames);
        for (int i = 0; i < numFrames; ++i) peak = std::max(peak, std::fabs(scratch[i]));
    }
    return t.plaits.activeVoices() > 0 || peak > 1e-6f;
}

}  // namespace

Engine::Engine(int sampleRate) {
    frequency_.snap(440.0f);
    for (int t = 0; t < kTracks; ++t) {
        for (int k = 0; k < kLayers; ++k) {
            tracks_[static_cast<size_t>(t)].layers[static_cast<size_t>(k)].sound = &sound(layerSound(t, k));
            sound(layerSound(t, k)).synth.setVoiceLimit(kLayerVoices);
        }
    }
    resetSlots(0);
    for (int k = 0; k < kSlots; ++k) publishSlot(k);
    prepare(sampleRate);
}

Engine::~Engine() {
    // Commands never applied may still own sample references.
    Command command;
    while (commands_.pop(command)) {
        if (command.sample && command.sample->release()) delete command.sample;
        SoundFontPlayer::close(command.font);
        if (command.stems && command.stems->release()) delete command.stems;
        if (command.record) command.record->state.store(2, std::memory_order_release);
        // ResampleStop's pointer only names its take (never touched): ResampleArm's is the one handed over.
        if (command.resample && command.type == CommandType::ResampleArm) command.resample->state.store(2, std::memory_order_release);
    }
    finishRecording();
    finishResample();
}

void Engine::prepare(int sampleRate) {
    // Apply pending UI commands so a reopened stream keeps the user's settings,
    // but never replay a stale latency test request.
    Command command;
    while (commands_.pop(command)) {
        if (command.type != CommandType::StartLatencyTest) applyCommand(command);
    }
    // Revue neuve (MOYEN 4): a reopened output may be the speaker now (headphones unplugged): the
    // voice is no longer sent back until the app, seeing it off, turns it on again for headphones.
    monitorTrack_ = -1;
    monitorRead_ = monitorCount_ = 0;
    monitorHeard_.store(-1, std::memory_order_relaxed);
    sampleRate_ = sampleRate;
    frequency_.configure(static_cast<float>(sampleRate), 20.0f);
    gain_.configure(static_cast<float>(sampleRate), 10.0f);
    frequency_.snap(frequency_.target());
    gain_.snap(0.0f);
    phase_ = 0.0;
    meter_.prepare(sampleRate);
    sequencer_.prepare(sampleRate);
    metronome_.prepare(sampleRate);
    drums_.prepare(sampleRate);
    acid_.prepare(sampleRate);
    for (auto& t : tracks_) t.prepare(sampleRate);
    for (auto& l : *layers_) l.prepare(sampleRate);
    tracks_[0].on = true;
    mixer_.prepare(sampleRate);
    stems_.prepare(sampleRate);
    remixCells_.prepare(sampleRate);
    preview_.prepare(sampleRate);
    clips_.prepare(sampleRate);
    audio_.prepare(sampleRate);
    sampler_.prepare(sampleRate);
}

void Engine::applyCommand(const Command& command) {
    switch (command.type) {
        case CommandType::SetPlaying:
            playing_.store(command.value > 0.5f, std::memory_order_relaxed);
            break;
        case CommandType::SetFrequency:
            if (!std::isnan(command.value)) frequency_.setTarget(std::clamp(command.value, kMinFrequency, kMaxFrequency));
            break;
        case CommandType::SetGain:
            volume_ = clampOr(command.value, 0.0f, 1.0f, volume_);
            break;
        case CommandType::StartLatencyTest:
            meter_.start();
            break;
        case CommandType::CancelLatencyTest:
            meter_.cancel();
            break;
        case CommandType::SetTransport:
            if (command.value > 0.5f) {
                // Started again from the top while playing: the MIDI clock sends a new Start.
                clockBeat_ = -1;
                songEnded_ = false;
                sequencer_.start(std::clamp(command.a, 0, 4));
                rollCount_ = 0;
                lookaheadStep_ = -1;
                lookaheadLanes_ = 0;
                sceneStart_ = 0;
                // Started from a later song part: the song position counts from that part's place.
                // b < 0: a scene played on its own, outside the song (song automation and song
                // clips wait for the song).
                inSong_ = command.b >= 0;
                songStart_ = inSong_ ? -command.b : kNoSongStart;
                songRestart_ = false;
                // Every slot counts from the first step (a song part carrying on: from where it was,
                // SetSlotOffset); launches armed while stopped fire on it.
                resetSlots(0);
                for (int k = 0; k < kSlots; ++k) {
                    auto& sl = slots_[static_cast<size_t>(k)];
                    const int offset = sl.transportOffset;
                    sl.transportOffset = 0;
                    if (sl.pending != kNoLaunch) continue;  // its launch on the first step takes its staged offset
                    sl.start = -offset;
                    curveStart_ = std::min(curveStart_, -offset);
                    publishSlot(k);
                }
                songMarkStep_.store(-1, std::memory_order_relaxed);
                transportPosition_.store(-1.0, std::memory_order_relaxed);
                lastTransport_ = -1;
                audio_.songJump();
                lastLocal_ = -1;
                countInStep_ = 0;
                playPosition_.store(-1.0, std::memory_order_relaxed);
                // Free LFOs and noise from their start: an export, which starts here, sounds like
                // the take (otherwise their phase is the time since the effect was put on).
                drums_.resetNoise();
                sampler_.resetRoundRobin();
                mixer_.restartLfos();
                for (int k = 0; k < kSounds; ++k) {
                    auto& t = sound(k);
                    t.synth.restartLfos();
                    t.plaits.restartNoise();
                    t.multi.resetRoundRobin();
                }
            } else {
                // The app says « stop » in its turn when the song ended here by itself: the tails still ring.
                stopTransport(outTotal_, command.b == 1 || songEnded_);
                songEnded_ = false;
            }
            break;
        case CommandType::SetTempo: {
            const double oldStep = sequencer_.samplesPerStep();
            sequencer_.setTempo(command.value);
            // The song waiting for its bar still comes in with it.
            if (sequencer_.running()) stems_.retime(oldStep, sequencer_.samplesPerStep());
            // A loop refitted to this tempo may arrive in the same block: it is fitted to the new beat.
            clips_.setBeatFrames(sequencer_.samplesPerStep() * Sequencer::kStepsPerBeat);
            break;
        }
        case CommandType::SetKitVersion:
            if (std::isfinite(command.value)) drums_.setVersion(static_cast<int>(std::lround(command.value)));
            break;
        case CommandType::SetSoundVersion:
            if (std::isfinite(command.value)) {
                for (int k = 0; k < kSounds; ++k) {
                    sound(k).setStereoSounds(command.value >= 1.5f);
                    sound(k).plaits.setVelocityLevel(command.value >= 2.5f);
                }
            }
            break;
        case CommandType::SetSidechain:
            if (!std::isfinite(command.value)) break;
            if (command.a == 0) {
                const int ch = static_cast<int>(std::lround(command.value));
                mixer_.setSidechainKey(ch);
                keyPad_ = Mixer::isPad(mixer_.sidechainKey()) ? mixer_.sidechainKey() - Mixer::kFirstPad : -1;
            } else if (command.a >= 1 && command.a <= 3) {
                mixer_.setGroupDuck(command.a - 1, command.value);
            } else if (command.a == 4) {
                mixer_.setGroupMember(command.b, command.value > 0.5f);
            } else if (command.a == 5) {
                mixer_.setGroupReturn(command.b, command.value > 0.5f);
            }
            break;
        case CommandType::SetMixVersion:
            if (std::isfinite(command.value)) {
                mixer_.masterChain().setMode(command.value >= 1.5f ? MasterChain::Mode::Drop : MasterChain::Mode::Song);
                // Version 3 (« des basses qui tapent »): the Drop mode with the master's low cut at 25 Hz.
                // Version 4 (S7 son: the assistant's songs since, wider) is the Drop mode without it.
                mixer_.masterChain().setLowCut(command.value >= 2.5f && command.value < 3.5f);
                // Version 4: the master's fader before the chain live, as an export has it (Mixer::setFaderBeforeChain).
                mixer_.setFaderBeforeChain(command.value >= 3.5f);
            }
            break;
        case CommandType::SetDrumLaneSteps:
            if (command.a >= 0 && command.a < kLanes && std::isfinite(command.value)) {
                const int n = std::clamp(static_cast<int>(std::lround(command.value)), 0, kMaxSteps);
                (staging_ ? staged_.laneSteps : laneSteps_)[command.a] = static_cast<uint16_t>(n);
            }
            break;
        case CommandType::SetDrumStepChance:
            if (command.a >= 0 && command.a < kLanes && command.b >= 0 && command.b < kMaxSteps && std::isfinite(command.value)) {
                const int chance = static_cast<int>(std::lround(std::clamp(command.value, 0.0f, 1.0f) * 100.0f));
                (staging_ ? staged_.skip : skip_)[command.a][command.b] = static_cast<uint8_t>(100 - chance);
            }
            break;
        case CommandType::SetDrumSeed:
            if (std::isfinite(command.value)) chanceSeed_ = static_cast<uint32_t>(std::clamp(std::lround(command.value), 0L, 1L << 24));
            break;
        case CommandType::SetSwing:
            sequencer_.setSwing(command.value);
            break;
        case CommandType::SetMetronome:
            metronomeOn_ = command.value > 0.5f;
            break;
        case CommandType::SetMetronomeLevel:
            metronome_.setLevel(command.value);
            break;
        case CommandType::SetPatternSteps:
            if (staging_) staged_.drumSteps = std::clamp(command.a, 8, kMaxSteps);
            else if (const int steps = std::clamp(command.a, 8, kMaxSteps); steps != patternSteps_) {
                // The loop itself changes length: every curve on it follows again.
                patternSteps_ = steps;
                for (auto& clock : curveClocks_) clock.steps = 0;
            }
            break;
        case CommandType::SetAcidStep:
            if (staging_) {
                if (command.a >= 0 && command.a < AcidTrack::kMaxSteps) staged_.acid[static_cast<size_t>(command.a)] = AcidStep::unpack(command.b);
            } else {
                acid_.setStep(command.a, AcidStep::unpack(command.b));
            }
            break;
        case CommandType::SetAcidLength:
            if (staging_) staged_.acidLength = std::clamp(command.a, 1, AcidTrack::kMaxSteps);
            else acid_.setLength(command.a);
            break;
        case CommandType::SetSynthEngine:
            sound(soundOf(command.a)).setSource(trackArg(command.a));
            break;
        case CommandType::InstallTrackSample: {
            auto& t = sound(soundOf(command.a));
            const int zone = trackArg(command.a) - 1;
            if (zone >= 0) t.multi.installZone(zone, command.sample);  // takes the reference
            else t.sampled.install(command.sample);
            break;
        }
        case CommandType::SetTrackZone: {
            auto& t = sound(soundOf(command.a));
            if (command.b < 0) t.multi.setParam(trackArg(command.a), command.value);
            else t.multi.setZoneParam(command.b, trackArg(command.a), command.value);
            break;
        }
        case CommandType::SetTrack808Param:
            sound(soundOf(command.a)).bass808.setParam(trackArg(command.a), command.value);
            break;
        case CommandType::SetTrackSampleParam:
            sound(soundOf(command.a)).sampled.setParam(trackArg(command.a), command.value);
            break;
        case CommandType::SetLayer: {
            const int track = trackOf(command.a);
            const int layer = (command.a >> 8) & 0xFF;
            const int param = command.a & 0xFF;
            if (layer >= kLayers || !std::isfinite(command.value)) break;
            auto& t = tracks_[static_cast<size_t>(track)];
            const int ch = Mixer::layerChannel(track, layer);
            if (param == LayerGain) mixer_.setLayerGain(ch, command.value);
            else if (param == LayerThrough) mixer_.setLayerThrough(ch, command.value > 0.5f);
            else t.setLayer(layer, param, command.value);
            // (A track that is off keeps its fade there: renderLayers sets it when the track is back.)
            if (param == InstrumentTrack::LayerOn && command.value > 0.5f && t.on) {
                layerTail_[static_cast<size_t>(track * kLayers + layer)] = static_cast<int>(kLayerTailSeconds * static_cast<float>(sampleRate_));
            }
            break;
        }
        case CommandType::SetLayerListen:
            if (std::isfinite(command.value)) mixer_.setLayerListen(std::clamp(command.a, 0, kTracks - 1), static_cast<int>(std::lround(command.value)));
            break;
        case CommandType::SetPadStrip:
            if (command.a >= 0 && command.a < kLanes) padStrip_[static_cast<size_t>(command.a)] = command.value > 0.5f;
            break;
        case CommandType::InstallAudioClip:
            // kRefit on the track: the same loop stretched to a new tempo (picked up where it is).
            audio_.install(command.a & ~kRefit, command.sample, (command.a & kRefit) != 0,
                           sequencer_.running() ? sequencer_.position() : 0.0, sequencer_.running() ? sequencer_.samplesPerStep() : 0.0);
            break;
        case CommandType::SetAudioClipParam:
            // A part's own loop ("once" clips): it takes over with the waiting scene.
            if (staging_ && command.b == AudioTracks::LoopSteps && command.a >= 0 && command.a < AudioTracks::kTracks) {
                staged_.audioLoop[static_cast<size_t>(command.a)] = std::max(0, static_cast<int>(std::lround(command.value)));
            } else {
                audio_.setParam(command.a, command.b, command.value);
            }
            break;
        case CommandType::RecordArm:
            finishRecording();
            record_ = command.record;
            if (record_) {
                recordOnStart_ = command.a == 1;
                // Recording right away: nothing before it to keep.
                recordRunning_ = !recordOnStart_;
                record_->written.store(recordRunning_ ? record_->preroll : 0, std::memory_order_relaxed);
                record_->state.store(recordOnStart_ ? 0 : 1, std::memory_order_release);
            }
            break;
        case CommandType::RecordStop:
            finishRecording();
            break;
        case CommandType::SetMonitor:
            if (command.a < 0 || command.a >= AudioTracks::kTracks) {
                monitorTrack_ = -1;
            } else {
                if (monitorTrack_ != command.a) monitorRead_ = monitorCount_ = 0;
                monitorTrack_ = command.a;
            }
            monitorHeard_.store(monitorTrack_, std::memory_order_relaxed);
            monitorGain_ = std::isfinite(command.value) ? std::clamp(command.value, 0.0f, 2.0f) : 1.0f;
            break;
        case CommandType::RecordMuteAt:
            restorePunchMute();
            muteTrack_ = command.a >= 0 && command.a < AudioTracks::kTracks ? command.a : -1;
            muteFrom_ = command.b;
            muteSong_ = command.value > 0.5f;
            break;
        case CommandType::SetAudioOn:
            if (command.a >= 0 && command.a < AudioTracks::kTracks) {
                if (staging_) staged_.audioOn[static_cast<size_t>(command.a)] = command.value > 0.5f;
                else audio_.setOn(command.a, command.value > 0.5f);
                // During a punch the app's word is what the take's end gives back (the next step mutes again).
                if (command.a == muteTrack_ && muteApplied_ && !staging_) muteWasOn_ = command.value > 0.5f;
            }
            break;
        case CommandType::SetBeatsPerBar:
            sequencer_.setBeatsPerBar(command.a);
            clips_.setBeatsPerBar(sequencer_.stepsPerBar() / Sequencer::kStepsPerBeat);
            break;
        case CommandType::SetTrackOn:
            if (command.a > 0 && command.a < kTracks) {
                auto& t = tracks_[static_cast<size_t>(command.a)];
                const bool was = t.on;
                t.on = command.value > 0.5f;
                int* tails = &layerTail_[static_cast<size_t>(command.a * kLayers)];
                if (!t.on) {
                    t.notes.stop(t);
                    t.notes.setCount(0);
                    t.staged.count = 0;
                    t.allNotesOff();
                    // C18T-19: what sounds fades out instead of stopping dead (renderLayers).
                    if (was && tails[0] != kStillSilent) tails[0] = -(removedFade(sampleRate_) + kRemovedDrainSeconds * sampleRate_);
                } else if (!was && tails[0] != kStillSilent) {
                    // C18T-19: given back (undo): nothing of what it played before comes along.
                    silenceSound(t, sampleRate_);
                    for (int j = 0; j < kLayers; ++j) {
                        // A layer at 0 was dropped with the track's fade, or had ended before it.
                        if (tails[j] != 0) silenceSound((*layers_)[static_cast<size_t>(command.a * kLayers + j)], sampleRate_);
                        tails[j] = 0;
                    }
                    tails[0] = kStillSilent;
                }
            }
            break;
        case CommandType::InstallClip:
            clips_.install(command.a & ~kRefit, command.sample, (command.a & kRefit) != 0);  // takes the reference
            break;
        case CommandType::SetClipParam:
            clips_.setParam(command.a, command.b, command.value);
            break;
        case CommandType::ToggleClip:
            if (command.a < 0) clips_.stopAll();
            else clips_.toggle(command.a, !sequencer_.running(), command.value);
            break;
        case CommandType::LaunchClipRow:
            clips_.launchRow(command.a, command.b, !sequencer_.running());
            break;
        case CommandType::ResampleArm:
            finishResample();
            resample_ = command.resample;
            if (resample_) {
                resampleWait_ = command.a == 1;
                resampleArmed_ = outTotal_;
                resample_->written.store(0, std::memory_order_relaxed);
                resample_->state.store(0, std::memory_order_release);
            }
            applySpeakerOutput();
            break;
        case CommandType::ResampleStop:
            // Its take named (the app's): a late stop for the take before leaves the new one alone.
            if (!resample_ || (command.resample && command.resample != resample_)) break;
            // Still waiting for its first bar line: nothing recorded, it ends here.
            if (command.a == 1 || resample_->state.load(std::memory_order_relaxed) == 0) finishResample();
            else if (resampleStop_ < 0) resampleStop_ = outTotal_;
            break;
        case CommandType::SetMidiClockOut: {
            const bool on = command.value > 0.5f;
            if (on == clockOut_.load(std::memory_order_relaxed)) break;
            if (!on && clockBeat_ >= 0) clockEvent(outTotal_, 0xFC);
            clockOut_.store(on, std::memory_order_relaxed);
            // Switched on while the transport runs: the other machine carries on from the next tick.
            clockContinue_ = on && clockBeat_ >= 0;
            break;
        }
        case CommandType::PlayPreview:
            if (command.value > 0.5f) {
                preview_.setStartFrame(0);
                preview_.start(0);
            } else {
                preview_.stop();
            }
            break;
        case CommandType::SetPreviewParam:
            preview_.setParam(command.a, command.b, command.value);
            break;
        case CommandType::SetPlaitsParam:
            if (trackArg(command.a) < PlaitsSynth::ParamCount) {
                sound(soundOf(command.a)).plaits.setParam(static_cast<PlaitsSynth::Param>(trackArg(command.a)), command.value);
            }
            break;
        case CommandType::SetPerformance:
            mixer_.setPerformance(command.a, command.value);
            break;
        case CommandType::SetStaging:
            staging_ = command.value > 0.5f;
            break;
        case CommandType::ArmSceneSwap: {
            // Leaving the song at once (a take's end) with no scene swap armed: the live grid's
            // launches still waiting stay armed, with what they staged (only the song position goes).
            bool gridWaits = false;
            for (const auto& sl : slots_) gridWaits |= sl.pending != kNoLaunch;
            const bool keepLaunches = command.a < 0 && command.b == 3 && swapAt_ < 0 && gridWaits;
            // The whole scene (the song, a scene chosen): what the live grid armed is dropped.
            if (!keepLaunches) cancelLaunches(kAllSlots, false);  // (its staging was just sent: kept)
            swapAt_ = command.a < 0 ? -1 : command.a;
            if (command.a < 0 && !keepLaunches) {
                // The cancelled scene's loops and effects never apply later.
                staged_.audioLoop.fill(-1);
                staged_.insertOn.fill(-1);
                staged_.remixOn = true;
                staged_.remixCell = -1;
            }
            songRestart_ = command.b == 1;  // the waiting scene starts the song over (it loops)
            songRestartAt_ = command.b == 1 && std::isfinite(command.value)
                ? static_cast<int>(std::lround(std::clamp(command.value, 0.0f, static_cast<float>(kMaxSongStep)))) : 0;
            stopAtSwap_ = command.b == 2;   // the song ends there: the transport stops instead
            leaveSong_ = command.b == 3;    // the waiting scene plays on its own, outside the song
            if (command.a < 0 && command.b == 3) leaveSongNow();
            staging_ = false;  // arming ends a staging burst even if its "off" was dropped
            break;
        }
        case CommandType::SetAcidRoot:
            acid_.setRoot(command.a);
            break;
        case CommandType::AcidLiveNote:
            acid_.liveNote(command.a, std::isfinite(command.value) && command.value > 0.8f);
            break;
        case CommandType::SetAcidParam:
            if (command.a >= 0 && command.a < AcidTrack::ParamCount) {
                acid_.setParam(static_cast<AcidTrack::Param>(command.a), command.value);
            }
            break;
        case CommandType::SynthNoteOn:
            tracks_[static_cast<size_t>(trackOf(command.a))].liveOn(trackArg(command.a) & 0x7F, command.value);
            break;
        case CommandType::SynthNoteOff:
            tracks_[static_cast<size_t>(trackOf(command.a))].liveOff(trackArg(command.a) & 0x7F);
            break;
        case CommandType::SetExpression:
            if (std::isfinite(command.value)) tracks_[static_cast<size_t>(trackOf(command.a))].setExpression(trackArg(command.a), command.value);
            break;
        case CommandType::SynthParam:
            if (trackArg(command.a) < Synth::ParamCount) {
                sound(soundOf(command.a)).synth.setParam(static_cast<Synth::Param>(trackArg(command.a)), command.value);
            }
            break;
        case CommandType::SynthAllOff:
            for (auto& t : tracks_) t.allNotesOff();
            break;
        case CommandType::SetChannelVolume:
            mixer_.setVolume(command.a, command.value);
            break;
        case CommandType::SetChannelPan:
            mixer_.setPan(command.a, command.value);
            break;
        case CommandType::SetChannelMute:
            mixer_.setMute(command.a, command.value > 0.5f);
            break;
        case CommandType::SetChannelSolo:
            mixer_.setSolo(command.a, command.value > 0.5f);
            break;
        case CommandType::InstallSample:
            // a: the pad, or Sampler::layerArg (a layer of a sampled kit). Takes the command's reference.
            if (((command.a >> 8) & 0xFF) != 0) {
                sampler_.installLayer(command.a & 0xFF, ((command.a >> 8) & 0xFF) - 1, (command.a >> 16) & 0xFF, (command.a >> 24) & 0xFF,
                                      command.sample);
            } else {
                sampler_.install(command.a, command.sample);
            }
            break;
        case CommandType::SetPadParam:
            sampler_.setParam(command.a, command.b, command.value);
            break;
        case CommandType::SetSynthNote: {
            auto& t = tracks_[static_cast<size_t>(trackOf(command.a))];
            const int index = NoteTrack::indexOf(trackArg(command.a));
            const int high = NoteTrack::highOf(trackArg(command.a));
            if (!staging_) {
                t.notes.setNote(index, command.b, command.value, high);
            } else if (index < NoteTrack::kMaxNotes) {
                t.staged.packed[static_cast<size_t>(index)] = command.b;
                t.staged.velocity[static_cast<size_t>(index)] = command.value;
                t.staged.high[static_cast<size_t>(index)] = static_cast<uint8_t>(high);
            }
            break;
        }
        case CommandType::SetSynthNoteCount: {
            auto& t = tracks_[static_cast<size_t>(trackOf(command.a))];
            if (staging_) t.staged.count = std::clamp(trackArg(command.a), 0, NoteTrack::kMaxNotes);
            else t.notes.setCount(trackArg(command.a));
            break;
        }
        case CommandType::SetSynthSteps: {
            auto& t = tracks_[static_cast<size_t>(trackOf(command.a))];
            if (staging_) t.staged.steps = trackArg(command.a);
            else t.notes.setSteps(trackArg(command.a));
            break;
        }
        case CommandType::InstallStems:
            if (command.a == 1) preview_.install(command.stems);  // takes the reference
            else if (sequencer_.running()) stems_.install(command.stems, sequencer_.position(), sequencer_.samplesPerStep(), &sequencer_);
            else stems_.install(command.stems);
            break;
        case CommandType::SetStemParam:
            stems_.setParam(command.a, command.b, command.value);
            break;
        case CommandType::SetInsertType:
            mixer_.setInsertType(command.a / Mixer::kInserts, command.a % Mixer::kInserts, command.b);
            break;
        case CommandType::ClearInserts:
            mixer_.clearInserts(command.a);
            break;
        case CommandType::SetInsertOn:
            if (command.a >= 0 && command.a < Mixer::kChannels * Mixer::kInserts) {
                if (staging_) staged_.insertOn[static_cast<size_t>(command.a)] = command.value > 0.5f ? 1 : 0;
                else mixer_.setInsertOn(command.a / Mixer::kInserts, command.a % Mixer::kInserts, command.value > 0.5f);
            }
            break;
        case CommandType::SetInsertParam:
            turnInsert(mixer_, command.a / Mixer::kInserts, command.a % Mixer::kInserts, command.b, command.value);
            break;
        case CommandType::SetMacro:
            mixer_.setMacro(command.a, command.b, command.value);
            break;
        case CommandType::SetMaster:
            if (command.a == 0) mixer_.setMasterGain(command.value);
            else if (command.a == 1) mixer_.setLimiter(command.value > 0.5f);
            else if (command.a == 2) mixer_.setMasterFx(command.value > 0.5f);
            else if (command.a == 3 && std::isfinite(command.value)) mixer_.setLiveNoises(static_cast<int>(std::lround(std::clamp(command.value, 0.0f, 2.0f))));
            else if (command.a == 4) mixer_.setLoudnessTarget(command.value);  // LUFS; 0 or NaN: no target
            else if (command.a == 5) mixer_.setCeiling(command.value);         // dBTP
            else if (command.a == 6) mixer_.resetLoudnessEstimate();           // another project
            else if (command.a == 7) mixer_.setMonoBass(command.value);        // Hz, 0: off (S4)
            else if (command.a == 8) mixer_.masterChain().setKnownDrive(command.value);  // dB, an export's (S5)
            else if (command.a == 9) mixer_.masterChain().setDriveCeilingDb(command.value);  // dBTP, offline (S6); NaN: none
            else if (command.a == 10) mixer_.masterChain().setKnownLevel(command.value);  // LUFS, the known drive's loud part (S7)
            break;
        case CommandType::SetSpeakerOutput:
            speakerOutput_ = std::isfinite(command.value) && command.value > 0.5f;
            applySpeakerOutput();
            break;
        case CommandType::SetMasterPro:
            if (!std::isfinite(command.value)) break;
            switch (command.a) {
                case ProListen: mixer_.masterCompare().setListen(static_cast<int>(std::lround(command.value))); break;
                case ProArmed: mixer_.masterCompare().setArmed(command.value > 0.5f); break;
                case ProForceSong: mixer_.masterChain().setForceSong(command.value > 0.5f); break;
                case ProLimiterAttack: mixer_.masterChain().setLimiterAttack(command.value); break;
                case ProLimiterRelease: mixer_.masterChain().setLimiterRelease(command.value); break;
                case ProStemMode: mixer_.setStemMode(static_cast<int>(std::lround(command.value))); break;
                default: break;
            }
            break;
        case CommandType::InstallReference:
            mixer_.masterCompare().install(command.sample);
            mixer_.masterCompare().setReferenceLufs(command.value);
            break;
        case CommandType::SetSend:
            mixer_.setSend(command.a, command.b, command.value);
            break;
        case CommandType::SetBusParam:
            mixer_.setBusParam(command.a, command.b, command.value);
            break;
        case CommandType::SetAutomationTarget:
            if (command.a >= 0 && command.a < Automation::kLanes) {
                auto& lane = automation_.lanes[command.a];
                // The master's fade curve gone (or moved elsewhere): the master back at unity.
                if (lane.target == Automation::pack(Automation::Volume, Mixer::kMaster, 0, 0) && command.b != lane.target) {
                    mixer_.setVolume(Mixer::kMaster, 0.8f);
                }
                lane.target = command.b;
                lane.mode = Automation::Loop;
                lane.values.fill(-1.0f);
                lane.hasStaged = false;
                lane.songPoints = 0;
                lane.perBeat = false;
                lane.held = false;
                lane.flat.fill(0);
            }
            break;
        case CommandType::SetAutomationPoint:
            if (command.a >= 0 && command.a < Automation::kLanes && command.b >= 0 && command.b < Automation::kSteps) {
                auto& lane = automation_.lanes[command.a];
                const float v = !std::isfinite(command.value) || command.value < 0.0f ? -1.0f : std::min(command.value, 1.0f);
                if (staging_) {
                    // A per-scene lane: the waiting scene's values, taken over at the swap.
                    if (!lane.hasStaged) lane.staged.fill(-1.0f);
                    lane.hasStaged = true;
                    lane.staged[static_cast<size_t>(command.b)] = v;
                } else {
                    lane.values[static_cast<size_t>(command.b)] = v;
                }
            }
            break;
        case CommandType::SetAutomationHold:
            automation_.hold(command.a, command.value > 0.5f);
            break;
        case CommandType::ArmLaunch: {
            const int32_t mask = command.a & kAllSlots;
            if (mask == 0) break;
            const int tag = std::isfinite(command.value) && command.value >= 0.0f ? std::min(32767, static_cast<int>(std::lround(command.value))) : -1;
            const int quantum = std::clamp(command.b & 0x1FFFF, 1, 1 << 16);
            // Just past a line (what is heard lags what is rendered, a finger lags the beat): that line.
            const double grace = static_cast<double>((command.b >> 17) & 0x3FFF) / 64.0;
            int late = -1;
            if (grace > 0.0 && sequencer_.running() && lastTransport_ >= 0) {
                const int line = lastTransport_ - lastTransport_ % quantum;
                const double since = transportPosition_.load(std::memory_order_relaxed) - line;
                if (since >= 0.0 && since < grace) late = line;
            }
            for (int k = 0; k < kSlots; ++k) {
                if ((mask & (1 << k)) == 0) continue;
                auto& sl = slots_[static_cast<size_t>(k)];
                sl.pending = tag;
                sl.quantum = quantum;
                sl.late = late;
                publishSlot(k);
            }
            anyPending_ = true;
            staging_ = false;  // arming ends a staging burst even if its "off" was dropped (as ArmSceneSwap)
            if (mask == kAllSlots) {
                // A whole row: it replaces a scene swap armed before (the last command wins).
                swapAt_ = -1;
                stopAtSwap_ = false;
                leaveSong_ = false;
                songRestart_ = false;
            }
            break;
        }
        case CommandType::CancelLaunch:
            cancelLaunches(command.a, true);
            break;
        case CommandType::SetBusReturn:
            mixer_.setBusReturn(command.a, command.value);
            break;
        case CommandType::SetAutomationSongRun: {
            const int first = command.b & 0xFFFF;
            const int count = (command.b >> 16) & 0xFFFF;
            if (command.a >= 0 && command.a < Automation::kLanes && first < Automation::kSongPoints && std::isfinite(command.value)) {
                auto& song = automation_.lanes[static_cast<size_t>(command.a)].song;
                const float v = std::clamp(command.value, 0.0f, 1.0f);
                std::fill(song.begin() + first, song.begin() + std::min(first + count, Automation::kSongPoints), v);
            }
            break;
        }
        case CommandType::MarkSong:
            markQuantum_ = std::clamp(command.a, 0, 1 << 16);
            // Bounded before the conversion (a huge float to int is undefined): far past any song.
            markSongStep_ = std::isfinite(command.value) ? static_cast<int>(std::lround(std::clamp(command.value, 0.0f, static_cast<float>(kMaxSongStep)))) : 0;
            break;
        case CommandType::SetSlotOffset:
            if (command.a >= 0 && command.a < kSlots) {
                // Bounded: `step - start` must never overflow (a negative local would index before a pattern).
                auto& sl = slots_[static_cast<size_t>(command.a)];
                (staging_ ? sl.stagedOffset : sl.transportOffset) = std::clamp(command.b, 0, kMaxSongStep);
            }
            break;
        case CommandType::SetRemixOn:
            if (staging_) {
                staged_.remixOn = command.value > 0.5f;
            } else {
                remixHeard_ = command.value > 0.5f;
                applyRemix(0, remixLocalNow());
            }
            break;
        case CommandType::InstallRemixCell:
            remixCells_.install(command.a & ~kRefit, command.sample, command.b, (command.a & kRefit) != 0);  // takes the reference
            break;
        case CommandType::SetRemixCell: {
            const int cell = command.a >= 0 && command.a < RemixCells::kCells ? command.a : -1;
            if (staging_) {
                staged_.remixCell = cell;
            } else {
                remixCell_ = cell;
                applyRemix(0, remixLocalNow());
            }
            break;
        }
        case CommandType::SetAutomationSongRamp: {
            const int lane = command.a & 0xFF;
            const int first = command.b & 0xFFFF;
            const int count = (command.b >> 16) & 0xFFFF;
            if (lane < Automation::kLanes && first < Automation::kSongPoints && count > 0 && std::isfinite(command.value)) {
                auto& song = automation_.lanes[static_cast<size_t>(lane)].song;
                const float from = std::clamp(command.value, 0.0f, 1.0f);
                const float to = static_cast<float>((command.a >> 8) & 0xFFFF) / 65535.0f;
                const int last = std::min(first + count, Automation::kSongPoints);
                for (int i = first; i < last; ++i) song[static_cast<size_t>(i)] = from + (to - from) * static_cast<float>(i - first) / static_cast<float>(count);
            }
            break;
        }
        case CommandType::SetAutomationMode:
            if (command.a >= 0 && command.a < Automation::kLanes) {
                auto& lane = automation_.lanes[static_cast<size_t>(command.a)];
                lane.mode = std::clamp(command.b & 0xF, 0, 2);
                lane.perBeat = (command.b & Automation::kPerBeat) != 0;
                lane.held = (command.b & Automation::kHeld) != 0;
                lane.loopSteps = std::clamp((command.b >> 8) & 0xFF, 0, Automation::kSteps);
                const int most = lane.perBeat ? Automation::kSongPoints : Automation::kSongBars;
                lane.songPoints = std::isfinite(command.value) ? static_cast<int>(std::clamp(command.value, 0.0f, static_cast<float>(most))) : 0;
                lane.flat.fill(0);  // the curve's jumps follow it (SetAutomationSongFlat)
            }
            break;
        case CommandType::SetAutomationSongFlat: {
            const int first = command.b & 0xFFFF;
            const int count = (command.b >> 16) & 0xFFFF;
            if (command.a >= 0 && command.a < Automation::kLanes && first < Automation::kSongPoints) {
                auto& flat = automation_.lanes[static_cast<size_t>(command.a)].flat;
                std::fill(flat.begin() + first, flat.begin() + std::min(first + count, Automation::kSongPoints), command.value > 0.5f ? uint8_t{1} : uint8_t{0});
            }
            break;
        }
        case CommandType::SetAutomationSong:
            if (command.a >= 0 && command.a < Automation::kLanes && command.b >= 0 && command.b < Automation::kSongPoints && std::isfinite(command.value)) {
                automation_.lanes[command.a].song[static_cast<size_t>(command.b)] = std::clamp(command.value, 0.0f, 1.0f);
            }
            break;
        case CommandType::SetStemStart:
            stems_.setStartFrame(command.a, command.b);
            break;
        case CommandType::SetStemClip:
            stems_.setClipField(command.a >> 16, (command.a >> 8) & 0xff, command.a & 0xff, command.b);
            break;
        case CommandType::CommitStemClips:
            stems_.commitClips(command.a, command.b);
            break;
        case CommandType::SetInstrument: {
            auto& t = sound(soundOf(command.a));
            // "No instrument" on a track that has none changes nothing: its synth notes keep sounding.
            if (command.font == nullptr && !t.instrument.active()) break;
            t.synth.allNotesOff();
            t.instrument.install(command.font, trackArg(command.a));  // takes the instance
            break;
        }
        case CommandType::SetPadPan:
            if (command.a >= 0 && command.a < kLanes && std::isfinite(command.value)) {
                padPan_[static_cast<size_t>(command.a)] = std::clamp(command.value, -1.0f, 1.0f);
            }
            break;
        case CommandType::SetDrumStepDetail: {
            const int step = command.b & 0xFFFF;
            if (command.a >= 0 && command.a < kLanes && step < kMaxSteps && std::isfinite(command.value)) {
                const int pitch = std::clamp(((command.b >> 16) & 0xFF) - 64, -24, 24);
                (staging_ ? staged_.pan : stepPan_)[command.a][step] = static_cast<int8_t>(std::lround(std::clamp(command.value, -1.0f, 1.0f) * 100.0f));
                (staging_ ? staged_.pitch : stepPitch_)[command.a][step] = static_cast<int8_t>(pitch);
            }
            break;
        }
        case CommandType::TriggerPad:
            if (command.a >= 0 && command.a < kLanes) {
                triggerPad(command.a, command.value, 0, padPan_[static_cast<size_t>(command.a)], 0.0f, 0);
                laneTriggers_[static_cast<size_t>(command.a)].fetch_add(1, std::memory_order_relaxed);
            }
            break;
        case CommandType::SetDrumRepeat:
            if (command.a >= 0 && command.a < kLanes && command.b >= 0 && command.b < kMaxSteps && std::isfinite(command.value)) {
                (staging_ ? staged_.repeats : repeats_)[command.a][command.b] = static_cast<uint8_t>(std::clamp(static_cast<int>(command.value), 1, kMaxRollHits));
            }
            break;
        case CommandType::SetDrumHit: {
            // b: step in the low 16 bits, hits in the step (0 or 1 = plain, up to 16 = a roll) above.
            const int step = command.b & 0xFFFF;
            const int repeats = std::clamp((command.b >> 16) & 0xFF, 1, kMaxRollHitsPerStep);
            if (command.a >= 0 && command.a < kLanes && step < kMaxSteps) {
                (staging_ ? staged_.drums : pattern_)[command.a][step] = std::clamp(command.value, 0.0f, 1.0f);
                (staging_ ? staged_.repeats : repeats_)[command.a][step] = static_cast<uint8_t>(repeats);
                // Pan, pitch, timing and glide go back to plain: a SetDrumStepDetail, SetDrumStepOffset
                // or SetDrumStepGlide follows when the hit has any. The roll's ramp comes with the hit
                // (bits 24..25: Hit.ramp); a SetDrumStepRoll after it may reshape the roll.
                (staging_ ? staged_.pan : stepPan_)[command.a][step] = 0;
                (staging_ ? staged_.pitch : stepPitch_)[command.a][step] = 0;
                (staging_ ? staged_.skip : skip_)[command.a][step] = 0;  // always plays, until a SetDrumStepChance
                DrumStepExtra x;
                switch ((command.b >> 24) & 0x3) {
                    case 1: x.ramp = 2; x.amount = kHitRampAmount; break;  // rising
                    case 2: x.ramp = 3; x.amount = kHitRampAmount; break;  // falling
                    case 3: x.ramp = 1; break;                              // even
                    default: break;                                         // as before (0.85 x each)
                }
                (staging_ ? staged_.extra : stepExtra_)[command.a][step] = x;
            }
            break;
        }
        case CommandType::SetDrumStepOffset:
            if (command.a >= 0 && command.a < kLanes && command.b >= 0 && command.b < kMaxSteps && std::isfinite(command.value)) {
                (staging_ ? staged_.extra : stepExtra_)[command.a][command.b].offset =
                    static_cast<int16_t>(std::lround(std::clamp(command.value, -50.0f, 50.0f) * 10.0f));
            }
            break;
        case CommandType::SetDrumStepRoll: {
            const int step = command.b & 0xFF;
            if (command.a >= 0 && command.a < kLanes && step < kMaxSteps && std::isfinite(command.value)) {
                DrumStepExtra& x = (staging_ ? staged_.extra : stepExtra_)[command.a][step];
                x.span = static_cast<uint8_t>(std::clamp((command.b >> 8) & 0xF, 1, kMaxRollSpan));
                x.ramp = static_cast<uint8_t>(std::clamp((command.b >> 12) & 0x7, 0, 3));
                x.triplet = static_cast<uint8_t>((command.b >> 15) & 1);
                x.amount = static_cast<uint8_t>(std::lround(std::clamp(command.value, 0.0f, 1.0f) * 100.0f));
                const int hits = std::clamp((command.b >> 16) & 0xFF, 1, std::min(kMaxRollHits, kMaxRollHitsPerStep * x.span));
                (staging_ ? staged_.repeats : repeats_)[command.a][step] = static_cast<uint8_t>(hits);
            }
            break;
        }
        case CommandType::SetDrumStepGlide:
            if (command.a >= 0 && command.a < kLanes && command.b >= 0 && command.b < kMaxSteps && std::isfinite(command.value)) {
                (staging_ ? staged_.extra : stepExtra_)[command.a][command.b].glide =
                    static_cast<uint8_t>(std::lround(std::clamp(command.value, 0.0f, 500.0f) * 0.5f));
            }
            break;
        case CommandType::SetPadVoice:
            if (std::isfinite(command.value)) drums_.setKind(command.a, static_cast<int>(std::lround(command.value)));
            break;
        case CommandType::SetPadVoiceParam:
            drums_.setVoiceParam(command.a, command.b, command.value);
            break;
    }
}

// Stop: everything the transport started goes quiet (the stop command, or a song that ends).
void Engine::stopTransport(int64_t at, bool songEnds) {
    if (clockBeat_ >= 0) {
        clockEvent(at >= 0 ? at : outTotal_, 0xFC);
        clockBeat_ = -1;
    }
    swapAt_ = -1;
    stopAtSwap_ = false;
    leaveSong_ = false;
    staging_ = false;  // a lost "staging off" must never trap later edits
    staged_.audioLoop.fill(-1);  // a part that never came must not change a clip's loop at a later swap
    staged_.insertOn.fill(-1);   // nor its effects
    sequencer_.stop();
    // A song that faded out leaves the pads played live audible.
    mixer_.setVolume(Mixer::kMaster, 0.8f);
    rollCount_ = 0;
    lookaheadStep_ = -1;
    lookaheadLanes_ = 0;
    stems_.stop();
    // The live grid starts again from its rows: nothing armed, every slot heard (the app sends the
    // patterns of the scene shown again).
    cancelLaunches(kAllSlots, true);
    resetSlots(0);
    for (auto& sl : slots_) {
        sl.stagedOffset = 0;
        sl.transportOffset = 0;  // a part sent while playing never moves the next start
    }
    staged_.remixOn = true;
    staged_.remixCell = -1;
    stems_.setLive(true);
    remixHeard_ = true;
    remixCells_.stop();
    transportStep_.store(-1, std::memory_order_relaxed);
    transportPosition_.store(-1.0, std::memory_order_relaxed);
    lastTransport_ = -1;
    markQuantum_ = 0;
    acid_.stop();
    audio_.stop(songEnds);
    if (record_ && !recordOnStart_) finishRecording();
    sampler_.releaseLoops();
    for (auto& t : tracks_) {
        t.notes.stop(t);
        // Belt and braces: a note-off dropped by a full queue must not leave a note hanging. Keys
        // still held stay in the arpeggiator: it goes on with them.
        t.allNotesOff(true);
    }
    currentStep_.store(-1, std::memory_order_relaxed);
    absoluteStep_.store(-1, std::memory_order_relaxed);
    songStep_.store(-1, std::memory_order_relaxed);
    playPosition_.store(-1.0, std::memory_order_relaxed);
    lastLocal_ = -1;
    countInStep_ = 0;
}

void Engine::onStep(int offset, int step) {
    const int bar = sequencer_.stepsPerBar();
    const int beatStep = ((step % bar) + bar) % bar;
    const bool onBeat = beatStep % Sequencer::kStepsPerBeat == 0;
    // The song ends on this bar line: the transport stops before anything of this step sounds.
    if (step >= 0 && swapAt_ >= 0 && stopAtSwap_) {
        const int local = step - sceneStart_;
        if (local > 0 && local % bar == 0 && (swapAt_ == 0 || local >= swapAt_)) {
            stopTransport(blockOut_ + offset, true);
            songEnded_ = true;
            sceneSwaps_.fetch_add(1, std::memory_order_relaxed);
            return;
        }
    }
    // Clicks during the count-in always; afterwards only with the metronome on.
    if (onBeat && (step < 0 || metronomeOn_)) {
        metronome_.trigger(beatStep == 0, offset);
        metronomeClicks_.fetch_add(1, std::memory_order_relaxed);
    }
    if (step < 0) {
        // Counting in: the position runs below zero up to the first step (a note played just
        // ahead of the "1" is still recorded on it).
        countInStep_ = step;
        stepOffset_ = offset;
        return;
    }
    if (step == 0) {
        stems_.start(offset, 0.0, sequencer_.samplesPerStep());
        applyRemix(offset, -static_cast<double>(slots_[kSlotRemix].start));
        if (record_ && recordOnStart_) {
            recordOnStart_ = false;
            recordStartOut_ = blockOut_ + offset;
            record_->state.store(1, std::memory_order_release);
        }
    }
    if (onBeat) {
        clips_.syncBeat(offset, step / Sequencer::kStepsPerBeat);
        clockBeat(blockOut_ + offset, step / Sequencer::kStepsPerBeat);
    }
    transportStep_.store(step, std::memory_order_relaxed);
    lastTransport_ = step;
    // A recorded performance starts here: the song position is the one it will have in the song.
    if (markQuantum_ > 0 && step % markQuantum_ == 0) {
        const int start = step - markSongStep_;
        if (start != songStart_ || !inSong_) audio_.songJump();
        moveStems(stems_, offset, step, songStart_, start, sequencer_.samplesPerStep());
        songStart_ = start;
        inSong_ = true;
        markQuantum_ = 0;
        songMarkStep_.store(step, std::memory_order_relaxed);
    }
    // A waiting scene takes over on its step (or the next bar), before anything of this step plays.
    if (swapAt_ >= 0) {
        const int local = step - sceneStart_;
        // Always on a bar line: a swap armed late waits for the next bar instead of cutting one.
        const bool onBar = local > 0 && local % bar == 0;
        if (onBar && !stopAtSwap_ && (swapAt_ == 0 || local >= swapAt_)) swapScene(step, offset);
    }
    // Live launches due on this step, after the scene swap (armed later, they win).
    if (anyPending_) launchSlots(step, offset);
    // Lot D2: the remix column's passage keeps to the transport's beats (after the launches).
    if (onBeat && remixCell_ >= 0 && remixHeard_) remixCells_.sync(offset, static_cast<double>(localOf(kSlotRemix, step)));
    // Patterns count from the start of their slot (the scene's start unless the live grid launched
    // it on its own); the remix stems follow the transport.
    const int local = step - sceneStart_;
    acid_.onStep(offset, localOf(kSlotAcid, step), sequencer_.samplesPerStep());
    // Outside the song, no song position: song clips and song curves wait for the song.
    const int songStep = inSong_ ? step - songStart_ : -1;
    std::array<int, AudioTracks::kTracks> audioLocals{};
    for (int k = 0; k < AudioTracks::kTracks; ++k) audioLocals[static_cast<size_t>(k)] = localOf(audioSlot(k), step);
    // A punch-in: the clip being redone is heard up to the first bar sung again, then silent
    // (whatever the part playing says) until the recording ends.
    if (muteTrack_ >= 0 && record_) {
        const int at = muteSong_ ? songStep : audioLocals[static_cast<size_t>(muteTrack_)];
        if (at >= muteFrom_) {
            if (!muteApplied_) {
                muteApplied_ = true;
                muteWasOn_ = audio_.on(muteTrack_);
            }
            audio_.setOn(muteTrack_, false);
        }
    }
    audio_.onStep(offset, audioLocals, songStep, sequencer_.samplesPerStep(), sequencer_.swing(), songStart_, step);
    for (int k = 0; k < kTracks; ++k) {
        auto& t = tracks_[static_cast<size_t>(k)];
        if (t.on) t.notes.onStep(offset, localOf(kSlotInst + k, step), sequencer_.samplesPerStep(), sequencer_.swing());
        t.arpSync(offset, step, sequencer_.samplesPerStep(), sequencer_.swing());
        // The synth's slow cycle (CycleBars) counts the song's bars (the transport's outside the song).
        if (t.on) t.synth.syncCycle(songStep >= 0 ? songStep : step, offset, bar);
        for (int j = 0; t.on && j < kLayers; ++j) {
            if (layerTail_[static_cast<size_t>(k * kLayers + j)] > 0) sound(layerSound(k, j)).synth.syncCycle(songStep >= 0 ? songStep : step, offset, bar);
        }
    }
    // The drums' own step; loop curves follow the scene's.
    const int drumsLocal = localOf(kSlotDrums, step);
    const int patternStep = ((drumsLocal % patternSteps_) + patternSteps_) % patternSteps_;
    // The step's place for the hits' chances: in the song, else in the drums' loop since they started.
    const int chanceKey = inSong_ ? songStep : drumsLocal;
    songStep_.store(songStep, std::memory_order_relaxed);
    // Loop and per-scene curves run with the drum loop, or with their track where it carries on without it (curveStep).
    applyAutomation(step, offset, local);
    // Sidechain pumps follow the kick lane (pad 1) or every quarter note.
    // (the kick lane on its own loop when it has one, and only a hit that plays this pass).
    const int kickStep = laneStepOf(laneSteps_, 0, drumsLocal, patternSteps_);
    // A kick shifted off its step ducks when it is heard: playRolls does it (C18T-19).
    const bool kick = pattern_[0][kickStep] > 0.0f && stepExtra_[0][kickStep].offset == 0 && chancePlays(chanceSeed_, 0, chanceKey, skip_[0][kickStep]);
    mixer_.sidechainEvent(offset, kick, onBeat, step, bar);
    currentStep_.store(patternStep, std::memory_order_relaxed);
    absoluteStep_.store(local, std::memory_order_relaxed);
    lastLocal_ = local;
    stepOffset_ = offset;
    // This step's hits (the lanes whose early hit the step before already queued excepted), then
    // the early hits (a negative offset) of the next step, from the pattern it will play: the
    // waiting scene's when a swap lands on it, else this one's (the live grid's launches and edits
    // in between are not foreseen: that hit plays what was known).
    const uint32_t skip = lookaheadStep_ == step ? lookaheadLanes_ : 0u;
    for (int lane = 0; lane < kLanes; ++lane) {
        if ((skip >> lane) & 1u) continue;
        queueStepHits(lane, laneStepOf(laneSteps_, lane, drumsLocal, patternSteps_), offset, step, false, chanceKey);
    }
    lookaheadStep_ = step + 1;
    lookaheadLanes_ = 0;
    {
        const int nextLocal = step + 1 - sceneStart_;
        const bool swapNext = swapAt_ >= 0 && !stopAtSwap_ && nextLocal > 0 && nextLocal % bar == 0 && (swapAt_ == 0 || nextLocal >= swapAt_);
        // The song ends on that bar line (onStep then stops the transport): no early hit of a step
        // that never plays rings past the end.
        const bool stopNext = swapAt_ >= 0 && stopAtSwap_ && nextLocal > 0 && nextLocal % bar == 0 && (swapAt_ == 0 || nextLocal >= swapAt_);
        const int steps = swapNext ? staged_.drumSteps : patternSteps_;
        const int nextDrumsLocal = drumsLocal + 1;
        // After a swap the drums count from the swap, or from their place in a part started later in.
        const int swapLocal = slots_[kSlotDrums].stagedOffset;
        const int nextDrums = swapNext ? swapLocal : nextDrumsLocal;
        const int nextKey = chanceKeyAfter(step, swapNext, nextDrums);
        const int64_t nextBase = offset + static_cast<int64_t>(std::llround(stepFrames(step)));
        for (int lane = 0; lane < kLanes && !stopNext; ++lane) {
            // Each lane on its own loop (a polyrhythm), the waiting scene's when it takes over.
            const int nextStep = laneStepOf(swapNext ? staged_.laneSteps : laneSteps_, lane, nextDrums, std::max(1, steps));
            const float v = (swapNext ? staged_.drums : pattern_)[lane][nextStep];
            const DrumStepExtra& x = (swapNext ? staged_.extra : stepExtra_)[lane][nextStep];
            if (v <= 0.0f || x.offset >= 0) continue;
            queueStepHits(lane, nextStep, nextBase, step + 1, swapNext, nextKey);
            lookaheadLanes_ |= 1u << lane;
        }
    }
}

double Engine::stepFrames(int step) const {
    const double swing = sequencer_.swing();
    const double thisSwing = (step & 1) != 0 ? swing : 0.0;
    const double nextSwing = ((step + 1) & 1) != 0 ? swing : 0.0;
    return sequencer_.samplesPerStep() * (1.0 + nextSwing - thisSwing);
}

int Engine::chanceKeyAfter(int step, bool swapNext, int nextDrumsLocal) const {
    const int next = step + 1;
    if (swapNext) {
        // The swap that lands on it may (re)start the song, or leave it.
        if (songRestart_) return songRestartAt_;
        if (leaveSong_) return nextDrumsLocal;
    }
    return inSong_ ? next - songStart_ : nextDrumsLocal;
}

void Engine::queueStepHits(int lane, int patternStep, int64_t base, int step, bool fromStaged, int key) {
    const float v = (fromStaged ? staged_.drums : pattern_)[lane][patternStep];
    if (v <= 0.0f) return;
    // A hit with a chance: drawn once for the hit and its roll, the same for this place every time.
    if (!chancePlays(chanceSeed_, lane, key, (fromStaged ? staged_.skip : skip_)[lane][patternStep])) return;
    const float pan = (fromStaged ? staged_.pan : stepPan_)[lane][patternStep] * 0.01f;
    const float pitch = (fromStaged ? staged_.pitch : stepPitch_)[lane][patternStep];
    const DrumStepExtra& x = (fromStaged ? staged_.extra : stepExtra_)[lane][patternStep];
    const int glide = static_cast<int>(std::lround(x.glide * 2.0 * 0.001 * sampleRate_));
    const double offsetFrames = x.offset * 0.0001 * sampleRate_;
    // A roll: `n` hits share the span evenly, from this step's frame; a swung (odd) step is
    // shorter by the swing, so a roll inside it stays before the next step's hit.
    const int span = std::clamp(static_cast<int>(x.span), 1, kMaxRollSpan);
    // At most 8 a step: two hits of a pad stay more than a block (256 frames) apart up to 300 BPM.
    const int n = std::clamp(static_cast<int>((fromStaged ? staged_.repeats : repeats_)[lane][patternStep]), 1, kMaxRollHitsPerStep * span);
    // Over one step: the plain step's length (a roll on an even step leaves the swing's gap, as
    // before phase 34); over several: their true length.
    double spanFrames = sequencer_.samplesPerStep() * ((step & 1) != 0 ? 1.0 - sequencer_.swing() : 1.0);
    if (span > 1) {
        spanFrames = 0.0;
        for (int j = 0; j < span; ++j) spanFrames += stepFrames(step + j);
    }
    const double every = spanFrames / n;
    // The shuffle: every second hit later by a third of the gap, as long as two hits of the pad
    // stay a block apart (DrumKit takes one hit per block).
    const double shuffle = x.triplet != 0 && n > 1 ? std::min(every / 3.0, std::max(0.0, every - (kMaxBlock + 4))) : 0.0;
    const float amount = x.amount * 0.01f;
    for (int k = 0; k < n && rollCount_ < static_cast<int>(rolls_.size()); ++k) {
        float velocity = v;
        const float t = n > 1 ? static_cast<float>(k) / static_cast<float>(n - 1) : 1.0f;
        switch (x.ramp) {
            case 1: break;
            case 2: velocity = v * (1.0f - amount * (1.0f - t)); break;
            case 3: velocity = v * (1.0f - amount * t); break;
            default: velocity = v * std::pow(0.85f, static_cast<float>(k)); break;
        }
        const double at = base + offsetFrames + k * every + ((k & 1) != 0 ? shuffle : 0.0);
        const bool shiftedKick = lane == 0 && k == 0 && x.offset != 0;
        rolls_[static_cast<size_t>(rollCount_++)] = {shiftedKick ? kShiftedKick : lane, std::max(velocity, 0.01f), static_cast<int64_t>(std::llround(at)), pan, pitch, glide};
    }
}

void Engine::hitLane(int lane, float velocity, int offset, float pan, float pitch, int glideFrames) {
    laneTriggers_[static_cast<size_t>(lane)].fetch_add(1, std::memory_order_relaxed);
    triggerPad(lane, velocity, offset, pan + padPan_[static_cast<size_t>(lane)], pitch, glideFrames);
}

void Engine::startHit(const LaneHit& h, int offset) {
    if (sampler_.has(h.lane)) sampler_.trigger(h.lane, h.velocity, offset, h.pan, h.pitch);
    else drums_.trigger(h.lane, h.velocity, offset, h.pan, h.pitch, h.glide);
}

void Engine::triggerPad(int lane, float velocity, int offset, float pan, float pitch, int glideFrames) {
    if (lane < 0 || lane >= kLanes) return;
    LaneHit hit{lane, std::max(0, offset), velocity, pan, pitch, glideFrames};
    LaneHit& held = laneHit_[static_cast<size_t>(lane)];
    if (held.at >= 0 && held.at != hit.at && deferredCount_ < kDeferred) {
        // Both play: the earlier one now, the later one waits for its piece of the slice.
        if (hit.at < held.at) std::swap(hit, held);
        deferred_[static_cast<size_t>(deferredCount_++)] = hit;
        startHit(held, held.at);
        return;
    }
    held = hit;  // the same frame: the last one wins, as one hit
    startHit(hit, hit.at);
}

void Engine::measureKick(const float* left, const float* right, int numFrames) {
    // A new hit of lane 0 (this block or since the last measure) opens its window from this block on.
    const uint32_t hits = laneTriggers_[0].load(std::memory_order_relaxed);
    if (hits != kickSeen_) {
        kickSeen_ = hits;
        kickWindow_ = static_cast<int>(sampleRate_ * kKickWindowMs / 1000);
    }
    if (kickWindow_ <= 0) return;
    const int n = std::min(numFrames, kickWindow_);
    kickWindow_ -= n;
    float peak = 0.0f;
    double sum = 0.0;
    for (int i = 0; i < n; ++i) {
        const float l = left[i], r = right[i];
        peak = std::max(peak, std::max(std::fabs(l), std::fabs(r)));
        sum += 0.5 * (static_cast<double>(l) * l + static_cast<double>(r) * r);
    }
    kickSum_ += sum;
    kickCount_ += static_cast<uint64_t>(n);
    kickSumSquares_.store(kickSum_, std::memory_order_relaxed);
    kickFrames_.store(kickCount_, std::memory_order_release);
    float seen = kickPeak_.load(std::memory_order_relaxed);
    while (peak > seen && !kickPeak_.compare_exchange_weak(seen, peak, std::memory_order_relaxed)) {
    }
}

void Engine::renderPads(float* const* lefts, float* const* rights, int numFrames) {
    if (deferredCount_ == 0) {
        drums_.render(lefts, rights, numFrames);
        sampler_.render(lefts, rights, numFrames);
    } else {
        // In time order (insertion sort: a handful at most).
        for (int i = 1; i < deferredCount_; ++i) {
            for (int j = i; j > 0 && deferred_[static_cast<size_t>(j)].at < deferred_[static_cast<size_t>(j - 1)].at; --j)
                std::swap(deferred_[static_cast<size_t>(j)], deferred_[static_cast<size_t>(j - 1)]);
        }
        float* segL[kLanes];
        float* segR[kLanes];
        int from = 0, k = 0;
        while (from < numFrames) {
            const int to = k < deferredCount_ ? std::min(numFrames, deferred_[static_cast<size_t>(k)].at) : numFrames;
            if (to > from) {
                for (int lane = 0; lane < kLanes; ++lane) {
                    segL[lane] = lefts[lane] + from;
                    segR[lane] = rights[lane] + from;
                }
                drums_.render(segL, segR, to - from);
                sampler_.render(segL, segR, to - from);
                from = to;
            }
            // The hits due here start the next piece (on its first frame).
            while (k < deferredCount_ && deferred_[static_cast<size_t>(k)].at <= from) startHit(deferred_[static_cast<size_t>(k++)], 0);
            if (k >= deferredCount_ && from >= numFrames) break;
        }
    }
    deferredCount_ = 0;
    for (auto& h : laneHit_) h.at = -1;
}

void Engine::playRolls(int numFrames) {
    int kept = 0;
    for (int i = 0; i < rollCount_; ++i) {
        PendingHit h = rolls_[static_cast<size_t>(i)];
        if (h.at < numFrames) {
            // A hit due before this block (an early hit the start could not foresee): at once.
            const int at = static_cast<int>(std::max<int64_t>(0, h.at));
            if (h.lane == kShiftedKick) {
                h.lane = 0;
                kickPumps(mixer_, at);
            }
            hitLane(h.lane, h.velocity, at, h.pan, h.pitch, h.glide);
        } else {
            h.at -= numFrames;
            rolls_[static_cast<size_t>(kept++)] = h;
        }
    }
    rollCount_ = kept;
}

void Engine::swapScene(int step, int offset) {
    std::copy(&staged_.drums[0][0], &staged_.drums[0][0] + kLanes * kMaxSteps, &pattern_[0][0]);
    std::copy(&staged_.repeats[0][0], &staged_.repeats[0][0] + kLanes * kMaxSteps, &repeats_[0][0]);
    std::copy(&staged_.pan[0][0], &staged_.pan[0][0] + kLanes * kMaxSteps, &stepPan_[0][0]);
    std::copy(&staged_.pitch[0][0], &staged_.pitch[0][0] + kLanes * kMaxSteps, &stepPitch_[0][0]);
    std::copy(&staged_.extra[0][0], &staged_.extra[0][0] + kLanes * kMaxSteps, &stepExtra_[0][0]);
    std::copy(&staged_.skip[0][0], &staged_.skip[0][0] + kLanes * kMaxSteps, &skip_[0][0]);
    std::copy(staged_.laneSteps, staged_.laneSteps + kLanes, laneSteps_);
    int carried = 0;  // the furthest a track carries on: the master's curves go with it
    for (const auto& sl : slots_) carried = std::max(carried, sl.stagedOffset);
    const bool drumsAnew = slots_[kSlotDrums].stagedOffset == 0;
    for (int k = 0; k <= kSlots; ++k) {
        if (k != kSlotDrums) keepCurveClock(k, step, k < kSlots ? slots_[static_cast<size_t>(k)].stagedOffset : carried, drumsAnew);
    }
    curveStart_ = step - carried;
    patternSteps_ = staged_.drumSteps;
    for (int i = 0; i < AcidTrack::kMaxSteps; ++i) acid_.setStep(i, staged_.acid[static_cast<size_t>(i)]);
    acid_.setLength(staged_.acidLength);
    for (auto& t : tracks_) t.swapIn();
    for (int k = 0; k < AudioTracks::kTracks; ++k) {
        audio_.setOn(k, staged_.audioOn[static_cast<size_t>(k)]);
        auto& loop = staged_.audioLoop[static_cast<size_t>(k)];
        if (loop >= 0) audio_.setParam(k, AudioTracks::LoopSteps, static_cast<float>(loop));
        loop = -1;
    }
    // Effects that play in some scenes only switch on the swap's frame.
    for (size_t i = 0; i < staged_.insertOn.size(); ++i) {
        auto& on = staged_.insertOn[i];
        if (on >= 0) mixer_.scheduleInsertOn(static_cast<int>(i) / Mixer::kInserts, static_cast<int>(i) % Mixer::kInserts, on == 1, offset);
        on = -1;
    }
    for (auto& lane : automation_.lanes) {
        if (!lane.hasStaged) continue;
        lane.values = lane.staged;
        lane.hasStaged = false;
    }
    sceneStart_ = step;
    // Every slot takes the new scene from here (a part started later in: from its place in it).
    for (int k = 0; k < kSlots; ++k) {
        auto& sl = slots_[static_cast<size_t>(k)];
        sl.start = step - sl.stagedOffset;
        sl.stagedOffset = 0;
        sl.tag = kRowTag;
        publishSlot(k);
    }
    // The remix plays unless the part taking over mutes it (then for the next swap: played again):
    // the whole song, or the passage of the cell the part gives it (lot D2).
    remixHeard_ = staged_.remixOn;
    remixCell_ = staged_.remixCell;
    staged_.remixOn = true;
    staged_.remixCell = -1;
    applyRemix(offset, static_cast<double>(localOf(kSlotRemix, step)));
    if (songRestart_) {
        // A part that simply follows keeps the song running; a jump (back to the start, or to
        // another part, or into the song from a scene played on its own) moves it, and song
        // clips pick up there.
        const int start = step - songRestartAt_;
        if (start != songStart_ || !inSong_) audio_.songJump();
        moveStems(stems_, offset, step, songStart_, start, sequencer_.samplesPerStep());
        songStart_ = start;
        inSong_ = true;
    } else if (leaveSong_) {
        leaveSongNow();
    }
    songRestart_ = false;
    leaveSong_ = false;
    songRestartAt_ = 0;
    swapAt_ = -1;
    sceneSwaps_.fetch_add(1, std::memory_order_relaxed);
}

// --- Live grid ------------------------------------------------------------------------------

void Engine::resetSlots(int start) {
    for (int k = 0; k < kSlots; ++k) {
        auto& sl = slots_[static_cast<size_t>(k)];
        sl.start = start;
        sl.tag = kRowTag;
        publishSlot(k);
    }
    for (auto& clock : curveClocks_) clock.steps = 0;
    curveStart_ = start;
}

void Engine::publishSlot(int k) {
    const auto& sl = slots_[static_cast<size_t>(k)];
    slotTag_[static_cast<size_t>(k)].store(sl.tag, std::memory_order_relaxed);
    slotPending_[static_cast<size_t>(k)].store(sl.pending, std::memory_order_relaxed);
    slotStart_[static_cast<size_t>(k)].store(sl.start, std::memory_order_relaxed);
}

void Engine::cancelLaunches(int32_t mask, bool dropStaged) {
    bool any = false;
    for (int k = 0; k < kSlots; ++k) {
        auto& sl = slots_[static_cast<size_t>(k)];
        if ((mask & (1 << k)) != 0 && sl.pending != kNoLaunch) {
            sl.pending = kNoLaunch;
            // What it staged never applies later: its clip's loop and effects.
            if (!dropStaged) {
                publishSlot(k);
                continue;
            }
            if (audioOfSlot(k) >= 0) staged_.audioLoop[static_cast<size_t>(audioOfSlot(k))] = -1;
            for (int ch = 0; ch < Mixer::kChannels; ++ch) {
                if (slotOfChannel(ch) != k) continue;
                for (int i = 0; i < Mixer::kInserts; ++i) staged_.insertOn[static_cast<size_t>(ch * Mixer::kInserts + i)] = -1;
            }
            publishSlot(k);
        }
        any |= sl.pending != kNoLaunch;
    }
    anyPending_ = any;
}

int Engine::slotOfChannel(int ch) {
    if (ch == 0 || Mixer::isPad(ch)) return kSlotDrums;
    if (ch == 1) return kSlotAcid;
    if (ch == 2) return kSlotInst;
    if (ch == 3) return kSlotRemix;
    if (ch > Mixer::kMaster && ch < 12) return kSlotInst + (ch - Mixer::kMaster);
    if (Mixer::isLayer(ch)) return slotOfChannel(Mixer::layerParent(ch));  // a layer's effects go with its track
    if (audioOfChannel(ch) >= 0) return audioSlot(audioOfChannel(ch));
    return -1;  // the master: it changes with a whole row only
}

int Engine::slotOfTarget(int32_t target) {
    if (target < 0) return -1;
    const int kind = Automation::kindOf(target);
    if (kind == Automation::Acid) return kSlotAcid;
    if (kind == Automation::BusParam || kind == Automation::Live) return -1;
    return slotOfChannel(Automation::channelOf(target));
}

void Engine::launchSlots(int step, int offset) {
    int32_t fired = 0;
    bool waiting = false;
    for (int k = 0; k < kSlots; ++k) {
        const auto& sl = slots_[static_cast<size_t>(k)];
        if (sl.pending == kNoLaunch) continue;
        if (step % sl.quantum == 0 || sl.late >= 0) fired |= 1 << k;
        else waiting = true;
    }
    anyPending_ = waiting;
    if (fired == 0) return;
    // A whole row launched on one scene: the scene changes as with a swap (master curves and effects too).
    const int rowTag = slots_[0].pending;
    bool row = fired == kAllSlots && rowTag >= 0;
    for (int k = 1; row && k < kSlots; ++k) row = slots_[static_cast<size_t>(k)].pending == rowTag;
    int rowAt = step;
    const auto& drumsSlot = slots_[kSlotDrums];
    const bool drumsAnew = (fired & (1 << kSlotDrums)) != 0 && drumsSlot.stagedOffset == 0;
    const int drumsAt = step % drumsSlot.quantum == 0 || drumsSlot.late < 0 ? step : drumsSlot.late;
    int carried = 0;
    for (int k = 0; k < kSlots; ++k) {
        const auto& sl = slots_[static_cast<size_t>(k)];
        const bool launched = (fired & (1 << k)) != 0;
        carried = std::max(carried, sl.stagedOffset);
        if (k == kSlotDrums || (!launched && !drumsAnew)) continue;
        // One that is not launched carries on where it is.
        const int at = !launched ? drumsAt : step % sl.quantum == 0 || sl.late < 0 ? step : sl.late;
        keepCurveClock(k, at, launched ? sl.stagedOffset : at - sl.start, drumsAnew);
    }
    if (row || drumsAnew) keepCurveClock(kSlots, drumsAt, row ? carried : drumsAt - curveStart_, drumsAnew);
    for (int k = 0; k < kSlots; ++k) {
        if ((fired & (1 << k)) == 0) continue;
        auto& sl = slots_[static_cast<size_t>(k)];
        const int tag = sl.pending;
        // Launched within its grace: counted from the line just passed (its steps since, skipped).
        const int at = step % sl.quantum == 0 || sl.late < 0 ? step : sl.late;
        if (k == 0) rowAt = at;
        swapSlot(k, at, offset, tag < 0);
        sl.tag = tag < 0 ? -1 : tag;
        sl.pending = kNoLaunch;
        sl.late = -1;
        publishSlot(k);
        // A full queue (the app not reading): the app finds the state in slotTag() anyway.
        launchEvents_.push(LaunchEvent{static_cast<int16_t>(k), static_cast<int16_t>(sl.tag), at});
    }
    if (row) {
        for (auto& lane : automation_.lanes) {
            if (!lane.hasStaged || slotOfTarget(lane.target) >= 0) continue;
            lane.values = lane.staged;
            lane.hasStaged = false;
        }
        for (int i = 0; i < Mixer::kInserts; ++i) {
            auto& on = staged_.insertOn[static_cast<size_t>(Mixer::kMaster * Mixer::kInserts + i)];
            if (on >= 0) mixer_.scheduleInsertOn(Mixer::kMaster, i, on == 1, offset);
            on = -1;
        }
        sceneStart_ = rowAt;
        curveStart_ = rowAt - carried;
        sceneSwaps_.fetch_add(1, std::memory_order_relaxed);
    }
}

void Engine::swapSlot(int k, int step, int offset, bool empty) {
    if (k == kSlotDrums) {
        if (empty) {
            std::fill(&pattern_[0][0], &pattern_[0][0] + kLanes * kMaxSteps, 0.0f);
            std::fill(&repeats_[0][0], &repeats_[0][0] + kLanes * kMaxSteps, uint8_t{0});
            std::fill(&stepPan_[0][0], &stepPan_[0][0] + kLanes * kMaxSteps, int8_t{0});
            std::fill(&stepPitch_[0][0], &stepPitch_[0][0] + kLanes * kMaxSteps, int8_t{0});
            std::fill(&stepExtra_[0][0], &stepExtra_[0][0] + kLanes * kMaxSteps, DrumStepExtra{});
            std::fill(&skip_[0][0], &skip_[0][0] + kLanes * kMaxSteps, uint8_t{0});
        } else {
            std::copy(&staged_.drums[0][0], &staged_.drums[0][0] + kLanes * kMaxSteps, &pattern_[0][0]);
            std::copy(&staged_.repeats[0][0], &staged_.repeats[0][0] + kLanes * kMaxSteps, &repeats_[0][0]);
            std::copy(&staged_.pan[0][0], &staged_.pan[0][0] + kLanes * kMaxSteps, &stepPan_[0][0]);
            std::copy(&staged_.pitch[0][0], &staged_.pitch[0][0] + kLanes * kMaxSteps, &stepPitch_[0][0]);
            std::copy(&staged_.extra[0][0], &staged_.extra[0][0] + kLanes * kMaxSteps, &stepExtra_[0][0]);
            std::copy(&staged_.skip[0][0], &staged_.skip[0][0] + kLanes * kMaxSteps, &skip_[0][0]);
            std::copy(staged_.laneSteps, staged_.laneSteps + kLanes, laneSteps_);
            patternSteps_ = staged_.drumSteps;
        }
    } else if (k == kSlotAcid) {
        for (int i = 0; i < AcidTrack::kMaxSteps; ++i) acid_.setStep(i, empty ? AcidStep{} : staged_.acid[static_cast<size_t>(i)]);
        if (!empty) acid_.setLength(staged_.acidLength);
    } else if (k >= kSlotInst && k < kSlotInst + kTracks) {
        auto& t = tracks_[static_cast<size_t>(k - kSlotInst)];
        if (empty) t.notes.setCount(0);  // notes sounding still get their note-off
        else t.swapIn();
    } else if (audioOfSlot(k) >= 0) {
        const int a = audioOfSlot(k);
        audio_.setOn(a, !empty && staged_.audioOn[static_cast<size_t>(a)]);
        auto& loop = staged_.audioLoop[static_cast<size_t>(a)];
        if (!empty && loop >= 0) audio_.setParam(a, AudioTracks::LoopSteps, static_cast<float>(loop));
        if (!empty) loop = -1;
    } else if (k == kSlotRemix) {
        remixHeard_ = !empty;
        if (!empty) remixCell_ = staged_.remixCell;
        staged_.remixCell = -1;
        // Its passage counts from the launch (a part carrying on: from where it was).
        applyRemix(offset, static_cast<double>(slots_[static_cast<size_t>(k)].stagedOffset));
    }
    auto& sl = slots_[static_cast<size_t>(k)];
    sl.start = step - sl.stagedOffset;
    sl.stagedOffset = 0;
    if (empty) return;
    // The slot's own effects that play in some scenes only, and its per-scene curves.
    for (int ch = 0; ch < Mixer::kChannels; ++ch) {
        if (slotOfChannel(ch) != k) continue;
        for (int i = 0; i < Mixer::kInserts; ++i) {
            auto& on = staged_.insertOn[static_cast<size_t>(ch * Mixer::kInserts + i)];
            if (on >= 0) mixer_.scheduleInsertOn(ch, i, on == 1, offset);
            on = -1;
        }
    }
    for (auto& lane : automation_.lanes) {
        if (!lane.hasStaged || slotOfTarget(lane.target) != k) continue;
        lane.values = lane.staged;
        lane.hasStaged = false;
    }
}

// Lot D2: the remix slot plays the whole song, a passage of it, or nothing.
void Engine::applyRemix(int offset, double local) {
    if (!remixHeard_) {
        stems_.setLive(false, offset);
        remixCells_.stop(offset);
        return;
    }
    if (remixCell_ >= 0) {
        stems_.setLive(false, offset);
        if (sequencer_.running()) remixCells_.play(remixCell_, offset, local);
        else remixCells_.stop(offset);
        return;
    }
    remixCells_.stop(offset);
    stems_.setLive(true, offset);
}

double Engine::remixLocalNow() const {
    if (!sequencer_.running()) return 0.0;
    return sequencer_.position() - static_cast<double>(slots_[kSlotRemix].start);
}

// The scene playing goes on by itself, outside the song: song clips fade, song curves hold.
void Engine::leaveSongNow() {
    if (inSong_) audio_.songJump();
    inSong_ = false;
    // Except the whole mix's fades (AutoTarget.masterVolume, a song curve only): the scene going
    // on by itself plays at its level, not held where a fade or the silent beat before a Drop left
    // it (« ⟳ Partie » armed by an edit while the song plays would loop in silence).
    mixer_.setVolume(Mixer::kMaster, 0.8f);
}

namespace {

// A curve's value on a step, -1 where it says nothing. `flat`: it holds there until its next point.
template <class Step>
float curveValue(const Automation::Lane& lane, const Step& at, int bar, bool& flat) {
    flat = false;
    if (lane.mode == Automation::Song) {
        // From the transport start: bar by bar (or beat by beat), sliding from one point's value
        // to the next (or holding it: on/off controls).
        if (lane.songPoints <= 0 || at.song < 0) return -1.0f;
        const int unit = lane.perBeat ? Sequencer::kStepsPerBeat : bar;
        const int b = std::min(at.song / unit, lane.songPoints - 1);
        const float a = lane.song[static_cast<size_t>(b)];
        const float c = lane.song[static_cast<size_t>(std::min(b + 1, lane.songPoints - 1))];
        flat = lane.held || lane.flat[static_cast<size_t>(b)] != 0 || at.song / unit >= lane.songPoints - 1;
        const float t = flat ? 0.0f : static_cast<float>(at.song % unit) / static_cast<float>(unit);
        return a + t * (c - a);
    }
    // A loop of its own (the part's length): from its track's start (Engine::curveStep).
    if (lane.loopSteps > 0) return at.local >= 0 ? lane.values[static_cast<size_t>(at.local % lane.loopSteps)] : -1.0f;
    // Past the curves' 128 steps of a longer drum loop: the lanes on the drum loop wait (as ever).
    return at.pattern >= 0 && at.pattern < Automation::kSteps ? lane.values[static_cast<size_t>(at.pattern)] : -1.0f;
}

// Whether a curve slides an effect's setting between its points: not the choices and switches
// (types, note values), nor what would tick at each move (a pre-delay, the crusher's two grains).
bool curveSlides(int type, int param) {
    using I = InsertSlot;
    if (type == I::Comp) return param < 5 || param == 8;
    if (param >= I::kParams / 2) return false;
    switch (type) {
        case I::None: return false;
        case I::Saturation:
        case I::Chorus: return param < 4;
        case I::Filter:
        case I::TremoloFx:
        case I::DistortionFx:
        case I::ReverbFx: return param != 2;
        case I::Pump: return param < 2;
        case I::Crusher: return param >= 2;
        case I::ChopperFx:
        case I::WobbleFx: return param != 0 && param != 3;
        case I::EchoFx:
        case I::PingPongFx:
        case I::AutoPanFx:
        case I::TapeStopFx: return param != 0;
        default: return true;
    }
}

// The same for the echo and the reverb every track shares: the reverb's width, the echo's feedback
// and ping-pong. Their other settings glide by themselves or are choices (the echo's time), and a
// pre-delay would tick at each move.
bool busCurveSlides(int bus, int param) { return bus == 0 ? param == 2 : bus == 1 && (param == 1 || param == 2); }

bool slides(const Automation::Lane& lane, const Mixer& mixer) {
    const int ch = Automation::channelOf(lane.target), slot = (lane.target >> 8) & 0xF;
    if (Automation::kindOf(lane.target) == Automation::BusParam) return busCurveSlides(slot, lane.target & 0xFF);
    return Automation::kindOf(lane.target) == Automation::InsertParam && ch < Mixer::kChannels && slot < Mixer::kInserts &&
           curveSlides(mixer.insert(ch, slot).type(), lane.target & 0xFF);
}

// An effect's setting given a new value at once (a finger, play, a scene coming in): it slides there while the
// effect is heard, or it would click; otherwise it is set.
void turnInsert(Mixer& mixer, int ch, int slot, int param, float v) {
    const bool there = ch >= 0 && ch < Mixer::kChannels && slot >= 0 && slot < Mixer::kInserts && param >= 0;
    const bool slide = there && mixer.slotHeard(ch, slot) && !mixer.swapping(ch, slot) && curveSlides(mixer.insert(ch, slot).type(), param);
    mixer.setInsertParam(ch, slot, slide ? InsertSlot::kParams + param : param, v);
}

// Between two steps further apart than this, the curve is drawn as a jump and is heard as one.
constexpr float kCurveJump = 0.2501f;
// A jump is crossed just before its step, in this time: no click, and the step has its value.
constexpr double kCurveJumpSeconds = 0.005;

}  // namespace

// Where the curve on [target] is read on the transport's [step]. A curve goes with its own track: it carries on where
// that track does (a cut part, a part ended by a fill), whatever the others do (C18-rythme-453, 454).
Engine::CurveStep Engine::curveStep(int32_t target, int step) const {
    const int k = slotOfTarget(target);
    const auto& clock = curveClocks_[static_cast<size_t>(k < 0 ? kSlots : k)];
    const int length = clock.steps > 0 ? clock.steps : patternSteps_;
    const int drums = clock.steps > 0 ? step - clock.start : localOf(kSlotDrums, step);
    return {((drums % length) + length) % length, inSong_ ? step - songStart_ : -1, k < 0 ? step - curveStart_ : localOf(k, step)};
}

// Slot [k] (kSlots: the master, the shared effects) takes over on [step], [offset] steps already played: its curves on the
// drums' loop keep the loop they were on when the drums start anew without it. Before the slots and patternSteps_ move.
void Engine::keepCurveClock(int k, int step, int offset, bool drumsAnew) {
    auto& clock = curveClocks_[static_cast<size_t>(k)];
    const int from = k < kSlots ? slots_[static_cast<size_t>(k)].start : curveStart_;
    if (offset > 0 && from == step - offset) {  // carries on
        if (drumsAnew && clock.steps == 0) clock = {slots_[kSlotDrums].start, patternSteps_};
    } else if (offset > 0 && drumsAnew) {  // a jump further into its part: from its own place
        clock = {step - offset, clock.steps > 0 ? clock.steps : patternSteps_};
    } else {
        clock.steps = 0;
    }
}

// The effects' settings under a curve, on their way to the next step: where they are at the end of
// this block (the effect slides there, InsertSlot::setParam). `done`: the share of the step gone.
void Engine::slideCurves(int step) {
    const int bar = sequencer_.stepsPerBar();
    const double frames = stepFrames(step), done = sinceStep_ / frames;
    const double jump = std::min(1.0, kCurveJumpSeconds * sampleRate_ / frames);
    for (const auto& lane : automation_.lanes) {
        if (lane.target < 0 || !slides(lane, mixer_) || automation_.isHeld(lane.target)) continue;
        bool flat = false, after = false;
        const float a = curveValue(lane, curveStep(lane.target, step), bar, flat);
        if (a < 0.0f) continue;
        const float told = curveValue(lane, curveStep(lane.target, step + 1), bar, after);
        const float c = told < 0.0f ? a : told;
        const double t = flat || std::fabs(c - a) > kCurveJump ? (done - 1.0 + jump) / jump : done;
        const float v = a + static_cast<float>(std::clamp(t, 0.0, 1.0)) * (c - a);
        const int slot = (lane.target >> 8) & 0xF, param = lane.target & 0xFF;
        if (Automation::kindOf(lane.target) == Automation::BusParam) mixer_.setBusParam(slot, param, v);
        else mixer_.setInsertParam(Automation::channelOf(lane.target), slot, InsertSlot::kParams + param, v);
    }
}

void Engine::applyAutomation(int step, int offset, int local) {
    const int bar = sequencer_.stepsPerBar();
    for (const auto& lane : automation_.lanes) {
        bool flat = false;
        const float v = lane.target < 0 ? -1.0f : curveValue(lane, curveStep(lane.target, step), bar, flat);
        if (v < 0.0f) continue;
        // Touch take-over: the finger on it wins until let go.
        if (automation_.isHeld(lane.target)) continue;
        const int kind = Automation::kindOf(lane.target), ch = Automation::channelOf(lane.target), slot = (lane.target >> 8) & 0xF, param = lane.target & 0xFF;
        switch (kind) {
            case Automation::Volume: mixer_.setVolume(ch, v); break;
            case Automation::Pan: mixer_.setPan(ch, v * 2.0f - 1.0f); break;
            case Automation::Send: mixer_.setSend(ch, slot, v); break;
            case Automation::InsertParam:
                // Already on its way there (slideCurves), except where the curve starts or its scene comes in.
                if (slides(lane, mixer_) && lastLocal_ >= 0 && (local != 0 || lane.mode == Automation::Song)) break;
                turnInsert(mixer_, ch, slot, param, v);
                break;
            case Automation::BusParam:
                if (slides(lane, mixer_) && lastLocal_ >= 0 && (local != 0 || lane.mode == Automation::Song)) break;
                mixer_.setBusParam(slot, param, v);
                break;
            case Automation::Acid:
                if (param < AcidTrack::ParamCount) acid_.automate(static_cast<AcidTrack::Param>(param), v, offset);
                break;
            // The Live page's gestures, on their step's frame.
            case Automation::Macro: mixer_.scheduleSetting(Mixer::MacroSetting, ch, param, v, offset); break;
            case Automation::Synth:
            case Automation::Plaits: {
                const int track = trackOfChannel(ch);
                if (track < 0) break;
                auto& t = tracks_[static_cast<size_t>(track)];
                if (kind == Automation::Synth && param < Synth::ParamCount) t.automateSynth(static_cast<Synth::Param>(param), v, offset);
                // Plaits renders in 12-frame blocks: its knobs move from this block on (at most 5 ms early).
                if (kind == Automation::Plaits && param < PlaitsSynth::ParamCount && param != PlaitsSynth::Model) {
                    t.plaits.setParam(static_cast<PlaitsSynth::Param>(param), v);
                }
                break;
            }
            case Automation::Live:
                if (param == PerformanceFx::kReverbReturn || param == PerformanceFx::kEchoReturn) {
                    mixer_.scheduleSetting(Mixer::ReturnSetting, param - PerformanceFx::kReverbReturn, 0, v * 2.0f, offset);
                } else if (param < PerformanceFx::kParams) {
                    mixer_.scheduleSetting(Mixer::PerformanceSetting, param, 0, v, offset);
                }
                break;
            default: break;
        }
    }
}

// G1b: each layer of a track in use (on, or its release still ringing) into its own strip, which
// the mixer sums into the track's. A layer switched off fades out over the end of its tail.
void Engine::renderLayers(const float** channels, const float** rights, int numFrames) {
    const int fade = std::max(1, static_cast<int>(kLayerFadeMs * 0.001f * static_cast<float>(sampleRate_)));
    for (int k = 0; k < kTracks; ++k) {
        auto& t = tracks_[static_cast<size_t>(k)];
        if (!t.on) {
            // Just switched off: the track and its layers fade out, then their voices are dropped.
            int& tail = layerTail_[static_cast<size_t>(k * kLayers)];
            if (tail >= kStillSilent) {
                std::fill_n(&tail, kLayers, 0);
                continue;
            }
            const int fadeLeft = -tail - kRemovedDrainSeconds * sampleRate_;
            const float fadeFrames = static_cast<float>(removedFade(sampleRate_));
            bool rest = false;
            for (int j = -1; j < kLayers; ++j) {
                const auto i = static_cast<size_t>(k * kLayers + std::max(0, j));
                if (j > 0 && layerTail_[i] <= 0) continue;  // not heard when the track went: nothing to fade
                auto& sound = j < 0 ? t : (*layers_)[i];
                float* left = j < 0 ? trackBuf_[static_cast<size_t>(k)].data() : (*layerL_)[i].data();
                float* right = j < 0 ? trackBufR_[static_cast<size_t>(k)].data() : (*layerR_)[i].data();
                if (fadeLeft <= 0) {
                    rest = drainSound(sound, left, numFrames) || rest;
                    continue;
                }
                std::fill(left, left + numFrames, 0.0f);
                const bool stereo = sound.render(left, right, numFrames);
                for (int f = 0; f < numFrames; ++f) {
                    const float g = std::max(0.0f, static_cast<float>(fadeLeft - f) / fadeFrames);
                    left[f] *= g;
                    if (stereo) right[f] *= g;
                }
                const int ch = j < 0 ? trackChannel(k) : Mixer::layerChannel(k, j);
                channels[ch] = left;
                rights[ch] = stereo ? right : nullptr;
                if (fadeLeft <= numFrames) {
                    silenceSound(sound, sampleRate_);
                    // Plaits' own release would hold a rest for seconds: at its shortest (the app sends
                    // every setting again with a track given back).
                    sound.plaits.setParam(PlaitsSynth::Release, 0.0f);
                }
            }
            tail = fadeLeft > 0 || rest ? std::min(0, tail + (fadeLeft > 0 ? numFrames : kRemovedDrainSpeed * numFrames)) : 0;
            continue;
        }
        for (int j = 0; j < kLayers; ++j) {
            const auto i = static_cast<size_t>(k * kLayers + j);
            int& tail = layerTail_[i];
            const bool on = t.layers[static_cast<size_t>(j)].on;
            tail = std::max(tail, 0);  // kStillSilent: from here on it may sound
            if (on) tail = std::max(tail, static_cast<int>(kLayerTailSeconds * static_cast<float>(sampleRate_)));
            if (tail <= 0) continue;
            auto& l = (*layers_)[i];
            float* left = (*layerL_)[i].data();
            float* right = (*layerR_)[i].data();
            std::fill(left, left + numFrames, 0.0f);
            const bool stereo = l.render(left, right, numFrames);
            if (!on) {
                // Its last frames glide to silence: whatever still rings is cut without a click.
                for (int f = 0; f < numFrames; ++f) {
                    const float g = std::clamp(static_cast<float>(tail - f) / static_cast<float>(fade), 0.0f, 1.0f);
                    left[f] *= g;
                    if (stereo) right[f] *= g;
                }
                tail -= numFrames;
                if (tail <= 0) {
                    tail = 0;
                    l.allNotesOff();
                }
            }
            channels[Mixer::layerChannel(k, j)] = left;
            rights[Mixer::layerChannel(k, j)] = stereo ? right : nullptr;
        }
    }
}

void Engine::renderBlock(float* output, int numFrames, int outputChannels) {
    float* direct = mix_.data();  // metronome + test tone: straight to the master
    float* drums = drumsBuf_.data();
    float* drumsR = drumsRBuf_.data();
    std::fill(drumsR, drumsR + numFrames, 0.0f);
    float* acid = acidBuf_.data();
    std::fill(direct, direct + numFrames, 0.0f);
    std::fill(drums, drums + numFrames, 0.0f);
    std::fill(acid, acid + numFrames, 0.0f);
    float* stemsL = stemsL_.data();
    float* stemsR = stemsR_.data();
    std::fill(stemsL, stemsL + numFrames, 0.0f);
    std::fill(stemsR, stemsR + numFrames, 0.0f);

    stepOffset_ = -1;
    if (sequencer_.running() && sequencer_.oddStepWaits()) {
        for (auto& t : tracks_) t.notes.onOddStepWaiting(sequencer_.toGrid(), sequencer_.samplesPerStep());
    }
    sequencer_.advance(numFrames, [this](int offset, int step) { onStep(offset, step); });
    playRolls(numFrames);
    if (sequencer_.running() && (lastLocal_ >= 0 || countInStep_ < 0)) {
        sinceStep_ = stepOffset_ >= 0 ? static_cast<double>(numFrames - stepOffset_) : sinceStep_ + numFrames;
        const int from = lastLocal_ >= 0 ? lastLocal_ : countInStep_;
        playPosition_.store(from + sinceStep_ / sequencer_.samplesPerStep(), std::memory_order_relaxed);
        if (lastTransport_ >= 0) transportPosition_.store(lastTransport_ + sinceStep_ / sequencer_.samplesPerStep(), std::memory_order_relaxed);
        if (lastLocal_ >= 0 && lastTransport_ >= 0) {
            slideCurves(lastTransport_);
        }
    }
    for (auto& l : *layers_) l.synth.setBeatFrames(sequencer_.samplesPerStep() * 4.0);
    for (auto& t : tracks_) {
        if (!t.on) continue;
        // The tempo-locked filter sweep follows the beat (a plain store when the tempo is unchanged).
        t.synth.setBeatFrames(sequencer_.samplesPerStep() * 4.0);
        t.notes.advance(numFrames, t);
        t.arpAdvance(numFrames, sequencer_.samplesPerStep(), sequencer_.running());
    }
    metronome_.render(direct, numFrames);
    const float* channels[Mixer::kChannels] = {drums, acid, nullptr, stemsL};
    const float* rights[Mixer::kChannels] = {drumsR, nullptr, nullptr, stemsR};
    // Pads with effects of their own play into their strip; the others into the drums' one.
    static_assert(kLanes == Mixer::kPads && kLanes == DrumKit::kVoices && kLanes == Sampler::kSlots,
                  "one strip and one render target per pad");
    float* padLeft[kLanes];
    float* padRight[kLanes];
    for (int lane = 0; lane < kLanes; ++lane) {
        if (padStrip_[static_cast<size_t>(lane)]) {
            padLeft[lane] = (*padL_)[static_cast<size_t>(lane)].data();
            padRight[lane] = (*padR_)[static_cast<size_t>(lane)].data();
            std::fill(padLeft[lane], padLeft[lane] + numFrames, 0.0f);
            std::fill(padRight[lane], padRight[lane] + numFrames, 0.0f);
            channels[Mixer::kFirstPad + lane] = padLeft[lane];
            rights[Mixer::kFirstPad + lane] = padRight[lane];
        } else {
            padLeft[lane] = drums;
            padRight[lane] = drumsR;
        }
    }
    // S5: the sidechain's key pad, without a strip of its own: rendered apart (into its strip's
    // buffer), given to the mixer as the key, then added to the drums as before.
    const bool keyApart = keyPad_ >= 0 && !padStrip_[static_cast<size_t>(keyPad_)];
    if (keyApart) {
        padLeft[keyPad_] = (*padL_)[static_cast<size_t>(keyPad_)].data();
        padRight[keyPad_] = (*padR_)[static_cast<size_t>(keyPad_)].data();
        std::fill(padLeft[keyPad_], padLeft[keyPad_] + numFrames, 0.0f);
        std::fill(padRight[keyPad_], padRight[keyPad_] + numFrames, 0.0f);
    }
    // MS28-05: the kick meter wants lane 0 alone; without a strip or a key of its own, it is rendered
    // apart here, then added to the drums (only while the meter is on: off, the sound stays bit for bit).
    const bool kickMeter = kickMeterOn_.load(std::memory_order_relaxed);
    const bool kickApart = kickMeter && !padStrip_[0] && keyPad_ != 0;
    if (kickApart) {
        padLeft[0] = (*padL_)[0].data();
        padRight[0] = (*padR_)[0].data();
        std::fill(padLeft[0], padLeft[0] + numFrames, 0.0f);
        std::fill(padRight[0], padRight[0] + numFrames, 0.0f);
    }
    renderPads(padLeft, padRight, numFrames);
    if (kickMeter) measureKick(padLeft[0], padRight[0], numFrames);
    if (kickApart) {
        for (int i = 0; i < numFrames; ++i) {
            drums[i] += padLeft[0][i];
            drumsR[i] += padRight[0][i];
        }
    }
    if (keyApart) {
        for (int i = 0; i < numFrames; ++i) {
            drums[i] += padLeft[keyPad_][i];
            drumsR[i] += padRight[keyPad_][i];
        }
        mixer_.setKeyInput(padLeft[keyPad_], padRight[keyPad_]);
    } else {
        mixer_.setKeyInput(nullptr, nullptr);
    }
    acid_.render(acid, numFrames);
    // The multizone voices are shared by every track and layer playing one.
    int multiTracks = 0;
    for (int k = 0; k < kTracks; ++k) {
        const auto& t = tracks_[static_cast<size_t>(k)];
        if (!t.on) continue;
        multiTracks += t.source == InstrumentTrack::MultiSource && t.multi.active() ? 1 : 0;
        for (int j = 0; j < kLayers; ++j) {
            const auto& l = (*layers_)[static_cast<size_t>(k * kLayers + j)];
            multiTracks += layerTail_[static_cast<size_t>(k * kLayers + j)] > 0 && l.source == InstrumentTrack::MultiSource && l.multi.active() ? 1 : 0;
        }
    }
    const int multiLimit = std::min(MultiSampler::kVoices, kMultiVoices / std::max(1, multiTracks));
    for (int k = 0; k < kSounds; ++k) sound(k).multi.setVoiceLimit(multiLimit);
    for (int k = 0; k < kTracks; ++k) {
        auto& t = tracks_[static_cast<size_t>(k)];
        if (!t.on) continue;
        float* buf = trackBuf_[static_cast<size_t>(k)].data();
        float* bufR = trackBufR_[static_cast<size_t>(k)].data();
        std::fill(buf, buf + numFrames, 0.0f);
        // A stereo sound (a wide synth, an instrument in stereo) fills the right channel too.
        const bool stereo = t.render(buf, bufR, numFrames);
        channels[trackChannel(k)] = buf;
        rights[trackChannel(k)] = stereo ? bufR : nullptr;
    }
    renderLayers(channels, rights, numFrames);
    stems_.follow(sequencer_, numFrames);
    stems_.render(stemsL, stemsR, numFrames);
    remixCells_.setStepFrames(sequencer_.samplesPerStep());
    remixCells_.render(stemsL, stemsR, numFrames);
    // The stems listened to on the Remix page play apart from the project: added after the mixer,
    // so a strip left in solo (or the remix's strip muted) never silences them.
    float* previewL = previewL_.data();
    float* previewR = previewR_.data();
    std::fill(previewL, previewL + numFrames, 0.0f);
    std::fill(previewR, previewR + numFrames, 0.0f);
    const bool previewHeard = preview_.active();
    preview_.render(previewL, previewR, numFrames);
    clips_.setBeatFrames(sequencer_.samplesPerStep() * Sequencer::kStepsPerBeat);
    clips_.render(stemsL, stemsR, numFrames);
    // « Enregistrer ce que je joue »: the bar line as it will be heard (after the master's delay).
    if (resample_ && clips_.barAt() >= 0 && barCount_ < static_cast<int>(bars_.size())) {
        bars_[static_cast<size_t>(barCount_++)] = {blockOut_ + clips_.barAt() + mixer_.latency(),
                                                   clips_.barSounding() || (sequencer_.running() && lastTransport_ >= 0)};
    }
    // MIDI clock out: the ticks of the beat under way, up to the end of this block.
    flushClock(static_cast<double>(blockOut_ + numFrames));

    gain_.setTarget(playing_.load(std::memory_order_relaxed) ? volume_ : 0.0f);
    const double invRate = 1.0 / sampleRate_;
    for (int i = 0; i < numFrames; ++i) {
        direct[i] += static_cast<float>(std::sin(phase_)) * gain_.next();
        phase_ += kTwoPi * frequency_.next() * invRate;
        if (phase_ >= kTwoPi) phase_ -= kTwoPi;
    }

    mixer_.setStepFrames(sequencer_.samplesPerStep());
    mixer_.setSwing(sequencer_.swing());
    // Steps arrive (the count-in's do not count): the live effects wait for the grid's lines.
    mixer_.setClockRunning(sequencer_.running() && lastTransport_ >= 0, sequencer_.running());
    {
        float* lefts[AudioTracks::kTracks];
        float* rs[AudioTracks::kTracks];
        for (int k = 0; k < AudioTracks::kTracks; ++k) {
            lefts[k] = audioL_[static_cast<size_t>(k)].data();
            rs[k] = audioR_[static_cast<size_t>(k)].data();
            std::fill(lefts[k], lefts[k] + numFrames, 0.0f);
            std::fill(rs[k], rs[k] + numFrames, 0.0f);
            if (audio_.has(k) || (monitoring() && k == monitorTrack_)) {
                channels[audioChannel(k)] = lefts[k];
                rights[audioChannel(k)] = rs[k];
            }
        }
        audio_.render(lefts, rs, numFrames);
        // The singer hears the microphone on the strip of the track being recorded (its effects).
        if (monitoring()) {
            float* l = lefts[monitorTrack_];
            float* r = rs[monitorTrack_];
            const int n = std::min(numFrames, monitorCount_);
            for (int i = 0; i < n; ++i) {
                const float v = monitorGain_ * monitorFifo_[static_cast<size_t>(monitorRead_)];
                monitorRead_ = (monitorRead_ + 1) % kMonitorFifo;
                l[i] += v;
                r[i] += v;
            }
            monitorCount_ -= n;
        }
    }
    mixer_.process(channels, rights, direct, output, numFrames, outputChannels);
    // Only while it plays: an export without the limiter keeps its peaks over full scale.
    if (previewHeard || preview_.active()) {
        for (int i = 0; i < numFrames; ++i) {
            if (outputChannels == 1) {
                output[i] = std::clamp(output[i] + 0.5f * (previewL[i] + previewR[i]), -1.0f, 1.0f);
            } else {
                output[i * outputChannels] = std::clamp(output[i * outputChannels] + previewL[i], -1.0f, 1.0f);
                output[i * outputChannels + 1] = std::clamp(output[i * outputChannels + 1] + previewR[i], -1.0f, 1.0f);
            }
        }
    }
}

namespace {
// The share of a block's time a live callback gives to commands (MOTEUR-V21 E3).
constexpr double kCommandTimeShare = 0.2;
}  // namespace

void Engine::process(const float* input, int numInputFrames, int inputChannels,
                     float* output, int numFrames, int outputChannels) {
    DenormalGuard denormals;
    // A clock read (no lock, no allocation): how long this callback takes, for cpuLoad().
    const auto started = std::chrono::steady_clock::now();
    const bool cpuProbe = cpuProbe_.load(std::memory_order_relaxed);
    timespec cpuStarted{};
    if (cpuProbe) clock_gettime(CLOCK_THREAD_CPUTIME_ID, &cpuStarted);
    Command command;
    int budget = commandBudget_ > 0 ? commandBudget_ : std::numeric_limits<int>::max();
    // MOTEUR-V21 E3: a live stream also stops once the commands have used their share of the
    // block's time (a song load on a slow phone took most of a block in a few callbacks); the rest
    // waits for the next callback. A staged scene is still taken whole.
    const auto commandsUntil =
        started + std::chrono::nanoseconds(static_cast<int64_t>(kCommandTimeShare * 1e9 * numFrames / sampleRate_));
    int applied = 0;
    while ((budget > 0 || staging_) && commands_.pop(command)) {
        const bool heavy = command.type == CommandType::SetInsertType || command.type == CommandType::ClearInserts;
        budget -= heavy ? kHeavyCommand : 1;
        applyCommand(command);
        // The clock (about 25 ns, no lock) is read after the commands a song load is made of, as
        // measured: the transport and track switches (tens of us each on the phone) after each one,
        // steps and synth settings every 16. Effect switches are held back by their weight in the
        // budget; mixer settings keep the plain budget (engine_tests command_budget_per_callback).
        const bool slow = command.type == CommandType::SetTransport || command.type == CommandType::SetTrackOn;
        const bool many = command.type == CommandType::SetDrumHit || command.type == CommandType::SynthParam;
        if (commandBudget_ > 0 && !staging_ && (slow || (many && (++applied & 15) == 0)) &&
            std::chrono::steady_clock::now() >= commandsUntil)
            break;
    }

    // How the microphone lines up with the output (see align_): measured before this callback's input.
    const int64_t outBase = outTotal_;
    callbackNanos_.store(std::chrono::duration_cast<std::chrono::nanoseconds>(started.time_since_epoch()).count(), std::memory_order_release);
    callbackFrame_.store(outBase, std::memory_order_release);
    if (input && inputChannels > 0) {
        const double gap = static_cast<double>(inTotal_ - outBase);
        align_ = alignKnown_ ? std::max(gap, align_ - kAlignDecay * numFrames) : gap;
        alignKnown_ = true;
        inTotal_ += std::max(0, numInputFrames);
    } else {
        alignKnown_ = false;  // no microphone (being reopened): learnt again when it is back
    }
    outTotal_ += numFrames;
    if (meter_.state() == RoundTripMeter::State::Running) {
        meter_.process(input, numInputFrames, inputChannels, output, numFrames, outputChannels);
        gain_.snap(0.0f);
    } else {
        // The microphone heard on its track (monitoring): queued for the blocks below.
        if (monitoring() && input && inputChannels > 0) {
            for (int i = 0; i < numInputFrames; ++i) {
                if (monitorCount_ == kMonitorFifo) {
                    monitorRead_ = (monitorRead_ + 1) % kMonitorFifo;
                    --monitorCount_;
                }
                monitorFifo_[static_cast<size_t>((monitorRead_ + monitorCount_) % kMonitorFifo)] = input[i * inputChannels];
                ++monitorCount_;
            }
            // Never let it lag: what waits beyond the backlog (and a callback) goes.
            const int keep = kMonitorBacklog + numFrames;
            if (monitorCount_ > keep) {
                monitorRead_ = (monitorRead_ + monitorCount_ - keep) % kMonitorFifo;
                monitorCount_ = keep;
            }
        } else if (!monitoring()) {
            monitorRead_ = monitorCount_ = 0;
        }
        // Fixed-size scratch buffers: render long callbacks in chunks.
        for (int done = 0; done < numFrames;) {
            const int n = std::min(kMaxBlock, numFrames - done);
            blockOut_ = outBase + done;
            renderBlock(output + done * outputChannels, n, outputChannels);
            done += n;
        }
        recordInput(input, numInputFrames, inputChannels, numFrames, outBase);
        // Microphone (tuner): whatever arrived this callback.
        if (input && inputChannels > 0) {
            for (int i = 0; i < numInputFrames; ++i) scopeWrite(micScope_, micScopeAt_, input[i * inputChannels]);
        }
    }

    // Output (analyser): mono, after the finite check below has cleaned it, one frame behind is fine.
    for (int i = 0; i < numFrames; ++i) {
        float m = 0.0f;
        for (int c = 0; c < outputChannels; ++c) m += output[i * outputChannels + c];
        scopeWrite(outScope_, outScopeAt_, std::isfinite(m) ? m / static_cast<float>(outputChannels) : 0.0f);
    }
    float blockPeak = 0.0f;
    bool finite = true;
    const int total = numFrames * outputChannels;
    for (int i = 0; i < total; ++i) {
        const float v = output[i];
        if (!std::isfinite(v)) {
            finite = false;
            output[i] = 0.0f;
            continue;
        }
        blockPeak = std::max(blockPeak, std::fabs(v));
    }
    if (!finite || mixer_.takeBlewUp()) nonFinite_.store(true, std::memory_order_relaxed);
    captureResample(output, numFrames, outputChannels, outBase);
    // « Mode retours »: the cleaned output for the screen recording's sound (stereo; a mono output twice).
    if (tapOn_.load(std::memory_order_acquire)) {
        if (outputChannels == 2) {
            tap_.write(output, static_cast<std::size_t>(numFrames) * 2);
        } else if (outputChannels > 0) {
            for (int i = 0; i < numFrames; ++i) {
                const float frame[2] = {output[i * outputChannels], output[i * outputChannels + (outputChannels > 1 ? 1 : 0)]};
                tap_.write(frame, 2);
            }
        }
    }

    float previous = peak_.load(std::memory_order_relaxed);
    while (blockPeak > previous &&
           !peak_.compare_exchange_weak(previous, blockPeak, std::memory_order_acq_rel)) {
    }
    for (size_t k = 0; k < voicesSeen_.size(); ++k) voicesSeen_[k].store(tracks_[k].synth.activeVoices(), std::memory_order_relaxed);
    callbacks_.fetch_add(1, std::memory_order_relaxed);
    frames_.fetch_add(static_cast<uint64_t>(numFrames), std::memory_order_relaxed);
    if (numFrames > 0 && sampleRate_ > 0) {
        const float lasted = static_cast<float>(numFrames) / static_cast<float>(sampleRate_);
        const float took = std::chrono::duration<float>(std::chrono::steady_clock::now() - started).count();
        float cpuTook = -1.0f;
        timespec cpuEnded{};
        if (cpuProbe && clock_gettime(CLOCK_THREAD_CPUTIME_ID, &cpuEnded) == 0)
            cpuTook = static_cast<float>(static_cast<int64_t>(cpuEnded.tv_sec - cpuStarted.tv_sec) * 1000000000LL +
                                         (cpuEnded.tv_nsec - cpuStarted.tv_nsec)) * 1e-9f;
        load_.add(took, lasted, std::chrono::duration<double>(started.time_since_epoch()).count(), numFrames, cpuTook);
    }
}

void Engine::finishRecording() {
    if (record_) record_->state.store(2, std::memory_order_release);
    record_ = nullptr;
    recordOnStart_ = false;
    recordRunning_ = false;
    recordStartOut_ = -1;
    recordFrom_ = -1;
    prerollWritten_ = 0;
    restorePunchMute();
}

// Revue neuve (MOYEN 3): whatever becomes of the take (too short, silent, lost, failed), the clip
// the punch silenced sounds again as it did before; a punch kept is then pushed by the app.
void Engine::restorePunchMute() {
    if (muteTrack_ >= 0 && muteApplied_ && muteWasOn_) audio_.setOn(muteTrack_, true);
    muteTrack_ = -1;
    muteApplied_ = false;
    muteWasOn_ = false;
}

void Engine::writePreroll(float v) {
    const int64_t size = record_->preroll;
    if (size <= 0) return;
    record_->data[static_cast<size_t>(prerollWritten_ % size)] = v;
    ++prerollWritten_;
}

void Engine::recordInput(const float* input, int numInputFrames, int inputChannels, int numFrames, int64_t outBase) {
    if (!record_) return;
    const bool hasInput = input && inputChannels > 0;
    if (recordOnStart_) {
        // Counting in: only the pre-roll ring keeps it.
        if (hasInput) for (int i = 0; i < numInputFrames; ++i) writePreroll(input[i * inputChannels]);
        return;
    }
    const int64_t capacity = static_cast<int64_t>(record_->data.size());
    int64_t at = record_->written.load(std::memory_order_relaxed);
    float peak = 0.0f;
    auto begin = [&]() {
        recordRunning_ = true;
        const int64_t size = record_->preroll;
        record_->prerollHead.store(size > 0 ? prerollWritten_ % size : 0, std::memory_order_relaxed);
        at = size;
    };
    if (hasInput) {
        const int64_t inBase = inTotal_ - std::max(0, numInputFrames);
        // The first step's output frame, on the microphone's clock.
        if (!recordRunning_ && recordFrom_ < 0 && recordStartOut_ >= 0) recordFrom_ = recordStartOut_ + std::llround(align_);
        for (int i = 0; i < numInputFrames; ++i) {
            const float v = input[i * inputChannels];
            if (!recordRunning_) {
                if (inBase + i < recordFrom_) {
                    writePreroll(v);
                    continue;
                }
                begin();
            }
            if (at >= capacity) break;
            record_->data[static_cast<size_t>(at++)] = v;
            peak = std::max(peak, std::fabs(v));
        }
    } else {
        // No microphone this callback (the audio rerouted mid-take and it is being reopened):
        // silence for as long as the transport ran, so what is sung afterwards stays in time.
        int from = 0;
        if (!recordRunning_) {
            from = recordStartOut_ >= 0 ? static_cast<int>(std::clamp<int64_t>(recordStartOut_ - outBase, 0, numFrames)) : 0;
            begin();
        }
        for (int i = from; i < numFrames && at < capacity; ++i) record_->data[static_cast<size_t>(at++)] = 0.0f;
    }
    record_->peak.store(peak, std::memory_order_relaxed);
    record_->written.store(at, std::memory_order_release);
    if (at >= capacity) finishRecording();
}


// --- Lot B2: « Enregistrer ce que je joue » and the MIDI clock out ----------------------------

void Engine::finishResample() {
    if (resample_) resample_->state.store(2, std::memory_order_release);
    resample_ = nullptr;
    resampleStop_ = -1;
    barCount_ = 0;
    applySpeakerOutput();
}

void Engine::captureResample(const float* output, int numFrames, int outputChannels, int64_t outBase) {
    if (!resample_) {
        barCount_ = 0;
        return;
    }
    const int64_t end = outBase + numFrames;
    int state = resample_->state.load(std::memory_order_relaxed);
    int64_t from = outBase, until = end;
    bool done = false;
    int used = 0;
    for (int k = 0; k < barCount_; ++k) {
        const BarLine& line = bars_[static_cast<size_t>(k)];
        if (line.frame >= end) break;
        used = k + 1;
        if (state == 0) {
            if (line.frame >= resampleArmed_ && (line.sounding || !resampleWait_)) {
                state = 1;
                from = line.frame;
                resample_->state.store(1, std::memory_order_release);
            }
        } else if (resampleStop_ >= 0 && line.frame >= resampleStop_ && line.frame > from) {
            until = line.frame;
            done = true;
            break;
        }
    }
    // The bar lines reached are used up (those still ahead wait for their callback).
    for (int k = used; k < barCount_; ++k) bars_[static_cast<size_t>(k - used)] = bars_[static_cast<size_t>(k)];
    barCount_ -= used;
    if (state != 1) return;
    int64_t at = resample_->written.load(std::memory_order_relaxed);
    const int64_t capacity = resample_->capacity;
    float* data = resample_->data.get();
    const int right = outputChannels > 1 ? 1 : 0;
    for (int64_t f = std::max(from, outBase); f < until && at < capacity; ++f, ++at) {
        const auto i = static_cast<size_t>(f - outBase) * static_cast<size_t>(outputChannels);
        data[at * 2] = output[i];
        data[at * 2 + 1] = output[i + static_cast<size_t>(right)];
    }
    resample_->written.store(at, std::memory_order_release);
    if (done || at >= capacity) finishResample();
}

void Engine::clockEvent(int64_t frame, int32_t status) {
    if (!clockOut_.load(std::memory_order_relaxed)) return;
    const int64_t heard = frame + mixer_.latency();
    if (clockContinue_ && status == 0xF8) {
        clockContinue_ = false;
        clockEvents_.push({heard, 0xFB});
    }
    // Full (nobody reads): dropped, never waited for.
    clockEvents_.push({heard, status});
}

void Engine::clockBeat(int64_t frame, int beat) {
    const auto at = static_cast<double>(frame);
    if (clockBeat_ >= 0 && beat == clockBeat_ + 1) {
        flushClock(at, true);  // the last ticks of the beat before
    } else {
        // The transport's first beat (or a jump): a Start with its first tick.
        if (clockBeat_ < 0) clockEvent(frame, 0xFA);
        clockTick_ = static_cast<int64_t>(beat) * kClockTicksPerBeat;
    }
    clockBeat_ = beat;
    clockBeatFrame_ = at;
    clockBeatFrames_ = sequencer_.samplesPerStep() * Sequencer::kStepsPerBeat;
}

void Engine::flushClock(double limit, bool all) {
    if (clockBeat_ < 0) return;
    const int64_t first = static_cast<int64_t>(clockBeat_) * kClockTicksPerBeat;
    // The next beat's step sends its own ticks: at most one beat's worth here. `all`: that next
    // beat is here (the tempo rose meanwhile): the beat's last ticks go out just before it, none lost.
    while (clockTick_ < first + kClockTicksPerBeat) {
        double f = clockBeatFrame_ + static_cast<double>(clockTick_ - first) * clockBeatFrames_ / kClockTicksPerBeat;
        if (f >= limit) {
            if (!all) break;
            f = limit - 1.0;
        }
        clockEvent(std::llround(f), 0xF8);
        ++clockTick_;
    }
}

}  // namespace ps
