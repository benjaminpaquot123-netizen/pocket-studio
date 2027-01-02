package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.TakeGesture
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Hit
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.sceneView
import com.pocketstudio.model.allScenes

// Pad hit written while recording. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** A pad hit while recording becomes a step of the drum loop (nearest sixteenth) of the scene heard. */
internal fun RhythmViewModel.recordPad(lane: Int, velocity: Float) {
    // C18T-80: a pad with its own loop is written in that loop, where it is heard.
    fun steps(scene: Int) = project.value.sceneView(scene).drums.let { it.lanes[lane].loopSteps(it.steps) }.coerceAtLeast(1)
    val at = recordAt(LiveSlots.DRUMS) { steps(it) * NoteClip.TICKS_PER_STEP }
    if (at == null) {
        sayTooEarly()
        takeDropped { "pad $lane: ${whyNotRecorded()}" }
        return
    }
    val (scene, tick) = nextPartsFirstStep() ?: at
    val steps = steps(scene)
    val step = Math.floorMod(Math.round(tick.toDouble() / NoteClip.TICKS_PER_STEP).toInt(), steps)
    // Inside a triplet the grid has no hit of its own there: the triplet stays, nothing is written nor counted.
    if (project.value.sceneView(scene).drums.lanes[lane].covering(step) != null) {
        takeCovered = true
        return
    }
    val old = project.value.sceneView(scene).drums.lanes[lane].hits[step]
    val fresh = old == null
    // A hit there before the take: its strength kept aside for « Refaire » (not one the take added).
    val where = Triple(scene, lane, step)
    val firstReplace = old != null && _noteTake.value != null && where !in takeHits && where !in takeReplacedHits
    if (firstReplace) takeReplacedHits[where] = old!!
    if (_noteTake.value != null) takeGestures += TakeGesture.Pad(where, old, firstReplace)
    session.editQuietly { p ->
        inScene(p, scene) { q ->
            val l = q.drums.lanes[lane]
            // A hit already there keeps its roll, pitch, glide…: only its strength is played again.
            val hit = l.hits[step]?.copy(velocity = velocity) ?: Hit(velocity)
            q.copy(drums = q.drums.copy(lanes = q.drums.lanes.toMutableList().also { it[lane] = l.copy(hits = l.hits + (step to hit)) }))
        }
    }
    if (fresh) hitTaken(scene, lane, step) else takeCounted()
    if (playsNow(LiveSlots.DRUMS, scene) && NativeEngine.isAvailable) {
        val drums = project.value.sceneView(scene).drums
        val hits = drums.lanes[lane].hits
        for (s in 0 until drums.engineReach) pushHitNow(lane, s, hits[s], loopOf(drums, lane))
    }
}

/**
 * C18-remix-91: a pad hit less than half a sixteenth before the song's next part is that part's « 1 »: the scene the
 * drums play there and the tick they start on. Null: no part comes right then (the song ends), or the drums do not
 * play the song's part (launched on their own in the Live).
 */
private fun RhythmViewModel.nextPartsFirstStep(): Pair<Int, Int>? {
    val ui = _sessionUi.value
    val part = partHeard() ?: return null
    val pos = recordPosition() ?: return null
    if (ui.ending || Math.round(pos) < stepsToEnd(part)) return null
    val key = LiveSlots.key(LiveSlots.DRUMS)
    val p = project.value
    if (sceneOfSlot(p, LiveSlots.DRUMS).let { it != null && it != part.sceneFor(key) }) return null
    val next = p.song.getOrNull(nextSongIndex(ui)) ?: return null
    val scene = next.sceneFor(key).takeIf { it in p.allScenes.indices } ?: return null
    return scene to next.fromBars(key) * p.stepsPerBar * NoteClip.TICKS_PER_STEP
}
