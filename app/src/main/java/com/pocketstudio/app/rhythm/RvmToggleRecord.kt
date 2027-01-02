package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.playback.PlaybackService
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.sceneSteps
import com.pocketstudio.model.sceneView
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// Record button: notes. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Starts (with a bar of count-in when stopped) or ends a take; the whole take is one undo step. */
/**
 * ● on the top bar. [notes]: armed from the synth, where a phrase is played on the keyboard (a
 * one-bar loop grows to four bars first, see [TakeLoop]).
 */
internal fun RhythmViewModel.toggleRecordBody(notes: Boolean) {
    if (_recording.value) {
        stopRecordingTake()
        return
    }
    // A microphone take is on: the notes wait (one recording at a time).
    if (_audioRecording.value != null) return
    // C18-notes-15: a frozen track plays its audio, its notes wait for « Dégeler ».
    if (notes && refusedFrozen(track, tr("Piste gelée : « Dégeler » pour modifier ses notes."))) return
    _takeLoopGrown.value = false
    _takeLoopSong.value = false
    if (notes) {
        // Its own undo step, before the take's: « Annuler » after the take gives the bar back.
        // C18T-80: in the part heard, where the take goes, not the one shown.
        val before = project.value
        val into = sceneOfSlot(before, LiveSlots.INST + track) ?: engineScene(before)
        com.pocketstudio.app.synth.TakeLoop.grown(before.sceneView(into).track(track).notes, before.stepsPerBar)?.let { grown ->
            if (into == before.scene) editNotes { grown } else growHeard(into, grown)
            _takeLoopGrown.value = project.value != before
            // A longer scene makes its song parts longer too: said, never silently.
            _takeLoopSong.value = before.song.any { it.scene == into } &&
                project.value.sceneSteps(into) != before.sceneSteps(into)
        }
    }
    // « ▶ le morceau » without a song plays one pass: the take goes on past its end (C18-rythme-401).
    if (_transport.value.playing && aloneEndWatch != null) {
        dropAloneEnd()
        if (NativeEngine.isAvailable) NativeEngine.armSceneSwap(-1)
    }
    recordBefore = project.value
    recordDepth = session.undoDepth
    heldNotes.clear()
    frozenSaid.clear()
    heldKeys.clear()
    if (!_transport.value.playing) beforeSwap = null
    val countIn = com.pocketstudio.app.settings.SettingsStore.state.value.recordCountIn
    val countsIn = !_transport.value.playing && countIn > 0 && (NativeEngine.isAvailable || liveCountInForTest)
    _recording.value = true
    if (!countsIn) _liveTaking.value = true
    takeStartedPlay = !_transport.value.playing
    AppLog.add("Enregistrement en direct")
    if (!_transport.value.playing) {
        val at = playedClock()
        _transport.value = _transport.value.copy(playing = true)
        playedClockChanged(true, at)
        if (NativeEngine.isAvailable) {
            applySongCurves(project.value, project.value.scene)
            enginePlay(countIn, aloneSongStep())
        }
        if (countsIn) watchLiveCountIn()
        PlaybackService.start(getApplication())
    }
}

/** The shown track's notes in scene [scene], heard but not shown, become [grown] (as [editNotes] does in the scene shown). */
internal fun RhythmViewModel.growHeard(scene: Int, grown: NoteClip) {
    val id = track
    if (com.pocketstudio.model.Freeze.isFrozen(project.value, id)) {
        _notice.value = tr("Piste gelée : « Dégeler » pour modifier ses notes.")
        return
    }
    session.edit { p ->
        inScene(p, scene) { q -> com.pocketstudio.model.LinkedNotes.sync(q, q.withTrack(q.track(id).copy(notes = grown).sanitized()), id) }
    }
    val now = project.value.sceneView(scene)
    (listOf(id) + com.pocketstudio.model.LinkedNotes.followers(now, id).map { it.id }).forEach {
        if (playsNow(LiveSlots.INST + it, scene)) pushNotesNow(now.track(it).notes, it)
    }
}

internal fun RhythmViewModel.watchLiveCountIn() {
    liveCountInJob?.cancel()
    liveCountInJob = viewModelScope.launch {
        // The transport counts in below step 0 (the engine takes the ▶ within a buffer).
        do kotlinx.coroutines.delay(20) while (_recording.value && takeClock() < 0)
        if (_recording.value) _liveTaking.value = true
    }
}

internal fun RhythmViewModel.dismissTakeLoopBody() {
    _takeLoopGrown.value = false
    _takeLoopSong.value = false
}

/** Keys still down when the take ends (or the music starts over under it) keep the length they have so far. */
internal fun RhythmViewModel.endHeldNotes() {
    sustained.clear()
    heldNotes.keys.toList().forEach { writeNoteOff(it) }
}

internal fun RhythmViewModel.stopRecordingTake() {
    endHeldNotes()
    if (takeSpreads) spreadMelody()
    _recording.value = false
    liveCountInJob?.cancel()
    _liveTaking.value = false
    val before = recordBefore
    before?.let { followTakeNotes(it) }
    val top = session.undoTop
    before?.let { session.commitQuietEdits(it, recordDepth) }
    if (session.undoTop !== top) markTakeStep()
    recordBefore = null
    takeEnded(before)
}
