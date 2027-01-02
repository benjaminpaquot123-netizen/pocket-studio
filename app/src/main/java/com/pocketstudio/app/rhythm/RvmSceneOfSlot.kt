package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project

// Part played by a slot of the engine. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * The scene whose per-scene curves and « Joue dans » effects [slot]'s track hears now: on a
 * grid where tracks play different scenes, its own (null: stopped, left alone); else the
 * scene the engine plays ([engineScene]). Null [slot]: the master, the buses, the whole mix.
 */
internal fun RhythmViewModel.sceneOfSlot(p: Project, slot: Int?): Int? {
    val g = _liveGrid.value
    if (slot == null || g == null || !g.diverged || pushingPart || NativeEngine.isCapturing || !_transport.value.playing) return engineScene(p)
    return g.slot(slot).playing.takeIf { it >= 0 }
}
