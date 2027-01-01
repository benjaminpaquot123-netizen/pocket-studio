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
 * scene track [id] played when the key went down (C18-live-123; counted from where its part was
 * launched), its length kept (half a sixteenth at least). A track stopped on the grid: nothing written. Folded into the take's
 * undo step; the song version kept before the take has the scene as it was.
 */
internal fun RhythmViewModel.writeLiveNote(id: Int, pitch: Int, from: Double, to: Double, velocity: Float) {
    val p = project.value
    if (p.instrumentTracks.none { it.id == id }) return
    val slot = LiveSlots.INST + id
    val (heard, start) = brickAt(slot, Math.round(from).toInt()) ?: ((sceneOfSlot(p, slot) ?: return) to (_liveGrid.value?.slot(slot)?.start ?: 0))
    val scene = heard.takeIf { it in p.allScenes.indices } ?: return
    val clip = p.sceneView(scene).track(id).notes
    val step = NoteClip.TICKS_PER_STEP
    val tick = Math.floorMod(Math.round(from - start).toInt() * step, clip.ticks.coerceAtLeast(step))
    val length = Math.round((to - from) * step).toInt().coerceIn(step / 2, NoteClip.MAX_TICKS)
    // C18-remix-93: on a full loop, one more note pushed another out without a word: it stays out, and it is said.
    if (clip.room == 0 && clip.notes.none { it.start == tick && it.pitch == pitch }) {
        _notice.value = fullWords(clip.hidden.isNotEmpty())
        return
    }
    session.editQuietly { q ->
        inScene(q, scene) { r ->
            val t = r.track(id)
            r.withTrack(t.copy(notes = t.notes.copy(notes = t.notes.notes.filterNot { it.start == tick && it.pitch == pitch } + Note(tick, length, pitch, velocity)).sanitized()))
        }
    }
    if (playsNow(slot, scene)) pushNotesNow(project.value.sceneView(scene).track(id).notes, id)
}

/**
 * C18-live-123: the scene (-1: stopped) grid slot [slot] played at transport step [at] of the Live take, and the step
 * it was launched on, when another launch came on that slot since. Null when none did: it still plays the same.
 */
private fun RhythmViewModel.brickAt(slot: Int, at: Int): Pair<Int, Int>? {
    val take = performance?.journal("", at, append = false) ?: return null
    val launches = take.launches.filter { it.slot == slot }.sortedBy { it.step }
    if (launches.none { it.step > at }) return null
    val then = launches.lastOrNull { it.step <= at } ?: return take.playing[slot] to take.starts[slot]
    return then.scene to then.step
}
