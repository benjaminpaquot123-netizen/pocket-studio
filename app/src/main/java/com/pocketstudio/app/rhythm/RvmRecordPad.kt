package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.TakeGesture
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Hit
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.sceneView

// Pad hit written while recording. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** A pad hit while recording becomes a step of the drum loop (nearest sixteenth) of the scene heard. */
internal fun RhythmViewModel.recordPad(lane: Int, velocity: Float) {
    // C18T-80: a pad with its own loop is written in that loop, where it is heard.
    fun steps(scene: Int) = project.value.sceneView(scene).drums.let { it.lanes[lane].loopSteps(it.steps) }.coerceAtLeast(1)
    val (scene, tick) = recordAt(LiveSlots.DRUMS) { steps(it) * NoteClip.TICKS_PER_STEP } ?: return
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
