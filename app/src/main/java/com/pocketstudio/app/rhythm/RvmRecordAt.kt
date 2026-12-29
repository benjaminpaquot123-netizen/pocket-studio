package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.EARLY_STEPS
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.NoteClip

// Step on which a played hit is written. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * The scene a gesture of grid slot [slot]'s track is written into and its tick in that scene's
 * loop ([loopTicks] of a scene), or null when nothing is recorded (not armed, stopped, counting
 * in). The scene is the one the engine plays for that track (staying on another scene during
 * the song: the scene heard, not the one shown). Heard more than half a sixteenth before a part
 * change the engine already made: the part before's scene, at its end.
 */
internal fun RhythmViewModel.recordAt(slot: Int, loopTicks: (scene: Int) -> Int): Pair<Int, Int>? {
    sceneHeard()  // a swap the 40 ms watch has not seen yet is followed first
    val pos = recordPosition() ?: return null
    val step = NoteClip.TICKS_PER_STEP
    val before = beforeSwap
    val old = before?.scenes?.getOrNull(slot)?.takeIf { it >= 0 }
    if (pos < -0.5 && before != null && old != null) {
        val ticks = loopTicks(old).coerceAtLeast(1).toLong()
        return old to Math.floorMod(((before.from[slot] + before.steps + pos) * step).toLong(), ticks).toInt()
    }
    val p = project.value
    val scene = sceneOfSlot(p, slot) ?: engineScene(p)
    // Before the first step (end of the count-in, or the latency pulling a note played on the
    // "1" just before it): up to a sixteenth early lands on the "1", earlier is not recorded.
    if (pos < -EARLY_STEPS) return null
    // C18T-80: a part that carries on inside its loop (« Fill à la fin ») is heard from there.
    val heard = slotFrom(p, slot, scene) + pos.coerceAtLeast(0.0)
    return scene to Math.floorMod((heard * step).toLong(), loopTicks(scene).coerceAtLeast(1).toLong()).toInt()
}

/** The engine plays scene [scene] for grid slot [slot]'s track now: an edit there is heard at once. */
internal fun RhythmViewModel.playsNow(slot: Int, scene: Int): Boolean = !NativeEngine.isCapturing && sceneOfSlot(project.value, slot) == scene
