package com.pocketstudio.app.rhythm

import android.app.Application
import com.pocketstudio.app.playback.PlaybackService
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.switchScene
import kotlinx.coroutines.launch

// Transport. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Starts or stops the transport, whatever it plays. Starting: [countInBars] (null: the count-in
 * switch), the first step being song step [songStep] ([NativeEngine.OUTSIDE_SONG]: a scene on its own).
 * Stopping: [keepTake], the music starts over at once and the take goes on over it. [goesOn]: it starts again at once,
 * nothing is over for the ear (« Suivre » put off for a new part stays off).
 */
internal fun RhythmViewModel.toggleTransport(countInBars: Int? = null, songStep: Int = NativeEngine.OUTSIDE_SONG, keepTake: Boolean = false, goesOn: Boolean = keepTake) {
    dropAloneEnd(); val t = _transport.value
    val playing = !t.playing
    stopAllArmed = false
    if (!playing) {
        // « ⟳ Partie » the app turned on by itself (a part picked or written in while the song played) ends with the
        // music: ▶ then plays the song again, never that part in a loop (SEA-26). One chosen by hand stays.
        if (_loopArmedBySelf.value) loopPartOff()
        _loopArmedBySelf.value = false
        // ■ ends « Écouter seul » too: the sync below gives the engine the project's mixer back.
        _alone.value?.let { a ->
            _alone.value = null
            aloneCheck?.cancel()
            releaseAlone(a)
        }
        // A take ends before the transport does: its last launches are read while they still count.
        endPerformanceOnStop()
        // So does a cell of the Live that records: kept as if touched again, but nothing starts (C18-live-15).
        endCellRecording(launch = false)
        // Stopped during the song: plain ▶ goes on from the part it stopped in (the song's end sets the start again);
        // « ▶ le morceau » (toggleWholeSong) starts from bar 1 or the « Jouer depuis… » choice (lot RESTES, R1).
        _sessionUi.value.songIndex.takeIf { it >= 0 && _sessionUi.value.removed == null }?.let {
            _playFrom.value = it
            playFromByEditing = false
        }
        _playBar.value = -1
    }
    val playedAt = playedClock()
    _transport.value = t.copy(playing = playing)
    playedClockChanged(playing, playedAt)
    beforeSwap = null
    // The live grid starts from the scene heard (a song part: as it plays it, each track from
    // where it carries on); Stop ends what the Live page did.
    if (playing) {
        val part = _sessionUi.value.songIndex.takeIf { it >= 0 }?.let { project.value.song.getOrNull(it) }
        _liveGrid.value = gridOfPart(part, heardScene ?: project.value.scene, 0, null)
        countInForTest = countInBars ?: if (t.countIn) 1 else 0
    } else {
        endLiveGestures()
    }
    // A stop (■, a call taking the sound, the headphones out) ends the take, engine or not (Audit stage 2).
    if (!playing && !keepTake && _recording.value) stopRecordingTake()
    // So does a microphone take still in its count-in: left armed, the next ▶ recorded it (C18-rythme-397).
    if (!playing && !keepTake && _audioRecording.value?.waiting == true) cancelAudioRecording()
    if (!playing) padsHeld = emptyMap()  // Stop means silence, for the pads too
    if (!NativeEngine.isAvailable) {
        if (!playing && !goesOn) followAgainAfterNewPart()
        return
    }
    if (playing) {
        drainLaunches(apply = false)  // what an earlier run left
        enginePlay(countInBars ?: if (t.countIn) 1 else 0, songStep)
    } else {
        NativeEngine.stopTransport()
        NativeEngine.toggleClip(-1)  // live pads too: Stop means silence
        catchUpMissedSwap()
        // A part picked or copied, still waiting for its bar line, is the one shown (C18-rythme-400); a song part queued is not.
        val waiting = _sessionUi.value
        waiting.pending?.takeIf { waiting.songIndex < 0 && waiting.queued < 0 && it != project.value.scene }?.let { picked ->
            session.showQuietly { it.switchScene(picked) }
        }
        _sessionUi.value = SessionUi()
        heardScene = null
        // Engine and screens agree again on the scene, whatever the swaps did.
        syncEngine()
        if (!goesOn) followAgainAfterNewPart()
    }
    val app = getApplication<Application>()
    AppLog.add(if (playing) "Lecture (${project.value.tempoBpm.toInt()} BPM)" else "Stop")
    if (playing) PlaybackService.start(app) else PlaybackService.stopAfterTakes(app)
}

/** « Suivre », put off by a new part made while the song played, comes back however the music stops (C18-rythme-311), not when it only starts again at once. */
private fun RhythmViewModel.followAgainAfterNewPart() {
    if (!followOffForNewPart) return
    followOffForNewPart = false
    _followSong.value = true
}

/**
 * Silence: the transport stops if it plays (opening the assistant: its previews must not play over the song), and live
 * pads looping on their own too (audit ultra round 3, zone 1, n° 1: ← out of Pad Live left its loops playing on the
 * home screen, Défis, Remix, with no ■ anywhere there).
 */
internal fun RhythmViewModel.stopBody() {
    // A ▶ still waiting for the remix's song must not start it later on another screen.
    if (playWhenStemsReady) cancelPlayWhenStemsReady()
    if (_transport.value.playing) togglePlay()
    else if (_padsAlone.value || padsSoundingNow().isNotEmpty()) stopLive()
}

/** The app is away and nothing plays any more: the engine stops. */
internal fun RhythmViewModel.stopEngineAway() {
    // The phone's engine only (a test's stand-in has no audio stream to stop).
    engineStopForTest?.let { return it() }
    if (NativeEngine.isNative) NativeEngine.stop()
}

internal fun RhythmViewModel.toggleMetronomeBody() {
    val on = !_transport.value.metronome
    _transport.value = _transport.value.copy(metronome = on)
    if (NativeEngine.isAvailable) NativeEngine.setMetronome(on)
}

internal fun RhythmViewModel.toggleCountInBody() {
    _transport.value = _transport.value.copy(countIn = !_transport.value.countIn)
}
