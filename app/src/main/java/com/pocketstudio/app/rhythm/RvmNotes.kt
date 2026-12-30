package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import com.pocketstudio.model.sceneTitle
import com.pocketstudio.model.track
import kotlinx.coroutines.launch

// Notes of a track. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

// --- Piano roll ------------------------------------------------------------------------

/** The engine plays the clip as performed: arpeggios and strums expanded here. */
internal fun RhythmViewModel.pushNotes(clip: NoteClip, id: Int = track) {
    if (!NativeEngine.isAvailable || waitsFor(LiveSlots.INST + id)) return
    pushNotesNow(clip, id)
}

/** [clip] to track [id] in the engine, whatever scene is shown. */
internal fun RhythmViewModel.pushNotesNow(clip: NoteClip, id: Int) {
    if (!NativeEngine.isAvailable) return
    val played = clip.performance.expand(clip)
    NativeEngine.setSynthSteps(clip.steps, id)
    played.forEachIndexed { i, n -> NativeEngine.setSynthNote(i, n.start, n.length, n.pitch, n.velocity, id) }
    NativeEngine.setSynthNoteCount(played.size, id)
    followRoots(id)
}

/** A whole-clip edit from the piano roll's selection tools. */
internal fun RhythmViewModel.replaceNoteClipBody(clip: NoteClip, key: String?) = editNotes(key) { clip.sanitized() }

internal fun RhythmViewModel.addNoteBody(note: Note) {
    if (refusedFull(listOf(note))) return
    editNotes { it.add(note) }
    if (NativeEngine.isAvailable && !_transport.value.playing) previewNote(note.pitch)
}

/**
 * C18-rythme-39: [added] to a clip that has no room for all of it: nothing is written, and it is said (the notes
 * there never make way without a word). During a take nothing is said: the take's report has it. A frozen track
 * has its own words ([editNotes]).
 */
internal fun RhythmViewModel.refusedFull(added: List<Note>): Boolean {
    val p = project.value
    if (com.pocketstudio.model.Freeze.isFrozen(p, track) || p.track(track).notes.hasRoomFor(added)) return false
    if (_recording.value) takeDropped { "clip full: ${added.size} notes not added" }
    else _notice.value = fullLoopSaid()
    return true
}

/** The loop holds no more notes: its limit, through the plural rule as every count. */
internal fun fullLoopSaid(): String =
    tr("La boucle est pleine (%s) : efface des notes pour en ajouter.", trCount(NoteClip.MAX_NOTES, "1 note", "%d notes"))

internal fun RhythmViewModel.removeNoteBody(note: Note) = editNotes { it.remove(note) }

/** A note dragged elsewhere forgets where it was played (« Comme joué » would pull it back). */
internal fun RhythmViewModel.changeNoteBody(old: Note, new: Note) = editNotes { it.replace(old, if (new.start != old.start) new.copy(played = null) else new) }

internal fun RhythmViewModel.quantizeNotesBody(gridTicks: Int, strength: Float) = editNotes { it.quantized(gridTicks, strength) }

/** « Comme joué » in the piano roll: every note put in time back where it was played (one undo step). */
internal fun RhythmViewModel.notesAsPlayedBody() = editNotes { it.asPlayed { true } }

internal fun RhythmViewModel.setNoteClipStepsBody(steps: Int) {
    editNotes { it.withSteps(steps) }
    sendSongPlaces()
}

internal fun RhythmViewModel.clearNotesBody() {
    val id = track
    val before = project.value.track(id).notes.notes.size
    editNotes { it.cleared() }
    // T17-39: how many went, with « Annuler » (nothing to say over an empty clip or a frozen track).
    val gone = before - project.value.track(id).notes.notes.size
    if (gone > 0) saidDone(tr("Notes effacées : %d", gone))
}

/** A short note so the user hears what they placed. */
internal fun RhythmViewModel.previewNote(pitch: Int) {
    val id = track
    NativeEngine.synthNoteOn(pitch, 0.8f, id)
    viewModelScope.launch {
        kotlinx.coroutines.delay(250)
        if (NativeEngine.isAvailable) NativeEngine.synthNoteOff(pitch, id)
    }
}

/** Copies [board] (said as coming from the track and part shown). */
internal fun RhythmViewModel.copyNotesBody(board: com.pocketstudio.model.NoteClipboard) {
    val p = project.value
    _noteClipboard.value = board.copy(from = "${com.pocketstudio.model.DefaultNames.shown(p.track(track).name)} · ${p.sceneTitle(p.scene)}")
}
