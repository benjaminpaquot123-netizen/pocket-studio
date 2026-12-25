package com.pocketstudio.app.rhythm

import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.sceneView
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack

// Note written in a live cell. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * A note of the Live page's keys into the take: on the nearest sixteenth of the loop of the
 * scene track [id] plays (counted from where its part was launched), its length kept (half a
 * sixteenth at least). A track stopped on the grid: nothing written. Folded into the take's
 * undo step; the song version kept before the take has the scene as it was.
 */
internal fun RhythmViewModel.writeLiveNote(id: Int, pitch: Int, from: Double, to: Double, velocity: Float) {
    val p = project.value
    if (p.instrumentTracks.none { it.id == id }) return
    val slot = LiveSlots.INST + id
    val scene = sceneOfSlot(p, slot)?.takeIf { it in p.allScenes.indices } ?: return
    val start = _liveGrid.value?.slot(slot)?.start ?: 0
    val clip = p.sceneView(scene).track(id).notes
    val step = NoteClip.TICKS_PER_STEP
    val tick = Math.floorMod(Math.round(from - start).toInt() * step, clip.ticks.coerceAtLeast(step))
    val length = Math.round((to - from) * step).toInt().coerceIn(step / 2, NoteClip.MAX_TICKS)
    session.editQuietly { q ->
        inScene(q, scene) { r ->
            val t = r.track(id)
            r.withTrack(t.copy(notes = t.notes.copy(notes = t.notes.notes.filterNot { it.start == tick && it.pitch == pitch } + Note(tick, length, pitch, velocity)).sanitized()))
        }
    }
    if (playsNow(slot, scene)) pushNotesNow(project.value.sceneView(scene).track(id).notes, id)
}
