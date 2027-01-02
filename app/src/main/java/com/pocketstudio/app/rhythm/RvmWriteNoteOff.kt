package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.TakeGesture
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.sceneView
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import kotlin.math.roundToInt

// End of a recorded note. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.writeNoteOff(pitch: Int) {
    // Written on the track and in the scene it started on, even if another one came meanwhile.
    val (start, velocity, id, scene) = heldNotes.remove(pitch) ?: return
    if (project.value.instrumentTracks.none { it.id == id } || scene !in project.value.allScenes.indices) {
        takeDropped { "key $pitch: track $id or scene $scene gone" }
        return
    }
    // C18-notes-15: ● armed elsewhere, or a frozen track chosen during the take.
    if (com.pocketstudio.model.Freeze.isFrozen(project.value, id)) {
        if (frozenSaid.add(id)) refusedFrozen(id, tr("Piste gelée : « Dégeler » pour modifier ses notes."))
        takeDropped { "key $pitch: track $id frozen" }
        return
    }
    val ticks = clipTicks(id, scene)
    val step = NoteClip.TICKS_PER_STEP
    // Released after a part change into another scene: held to its loop's end.
    val up = recordAt(LiveSlots.INST + id) { clipTicks(id, it) }
    // ■ with the key still down: no place any more, but how long it was held is known.
    val atStop = played.heldBefore[pitch].takeIf { up == null && it > 0.0 }?.let { (it * step).roundToInt().coerceIn(1, ticks) }
    val end = up?.let { (s, t) -> if (s == scene) t else ticks } ?: (start + (atStop ?: step))
    // C18-remix-46: held a whole turn of the loop or more: the place alone would only give what is past it.
    val turned = atStop == ticks || up?.first == scene && playedClock() - played.downAt[pitch] >= ticks.toDouble() / step
    played.downAt[pitch] = Double.NaN
    played.heldBefore[pitch] = Double.NaN
    // Kept where it was played (« Remettre en rythme » puts it on the sixteenths afterwards,
    // without losing that); the length too (at least half a sixteenth). The same key played
    // again on a later pass of the loop (within half a sixteenth) replaces the one before.
    val at = Math.floorMod(start, ticks)
    val length = if (turned) ticks else maxOf(step / 2, Math.floorMod(end - start, ticks).let { if (it == 0 && end != start) ticks else it })
    // As the clean-up of the clip leaves it: « Refaire » finds it again by what it is.
    val note = Note(at, minOf(length, NoteClip.MAX_TICKS), pitch, velocity.coerceIn(0.05f, 1f))
    val near = { n: Note -> n.pitch == pitch && kotlin.math.abs(n.playedStart - at).let { d -> minOf(d, ticks - d) } < step / 2 }
    // C18-rythme-39: a full loop keeps every note it has; the one played is left out (nothing is said while a take runs).
    val clip = project.value.sceneView(scene).track(id).notes
    if (clip.room == 0 && clip.notes.none(near)) {
        takeFull(clip, "key $pitch")
        return
    }
    val gone = clip.notes.filter(near)
    // Notes there before the take that this one replaces: kept aside for « Refaire » (not the take's own).
    if (_noteTake.value != null) {
        val key = scene to id
        val mine = takeNotes[key].orEmpty()
        val replaced = gone.filter { it !in mine }
        if (replaced.isNotEmpty()) takeReplaced[key] = takeReplaced[key].orEmpty() + replaced
        takeGestures += TakeGesture.Key(scene, id, note, gone, replaced)
    }
    session.editQuietly { p ->
        inScene(p, scene) { q ->
            val t = q.track(id)
            q.withTrack(t.copy(notes = t.notes.copy(notes = t.notes.notes.filterNot(near) + note).sanitized()))
        }
    }
    noteTaken(scene, id, note, gone)
    if (playsNow(LiveSlots.INST + id, scene)) pushNotesNow(project.value.sceneView(scene).track(id).notes, id)
}
