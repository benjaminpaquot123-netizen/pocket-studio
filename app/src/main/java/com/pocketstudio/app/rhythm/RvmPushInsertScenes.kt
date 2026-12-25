package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MASTER
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.insertOnCommands
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Insert

// Inserts of each part. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * « Joue dans »: whether each effect of [ch] plays in the scene the engine plays now, and in
 * the scene waiting to take over (its copy in the engine was sent before this change).
 */
internal fun RhythmViewModel.pushInsertScenes(ch: Int, inserts: List<Insert>) {
    // The scene this strip's track plays (on the live grid, its own; stopped: left as it is).
    sceneOfSlot(pushedProject ?: project.value, if (ch == MASTER) null else liveSlotOfChannel(ch))?.let { scene ->
        insertOnCommands(inserts, scene) { slot, on -> NativeEngine.setInsertOn(ch, slot, on) }
    }
    val waiting = _sessionUi.value.pending
    if (waiting != null && _transport.value.playing && !NativeEngine.isCapturing && inserts.any { it.heardType != 0 }) {
        NativeEngine.setStaging(true)
        // C18-rythme-457: the scene this strip's track plays in the part waiting (its drums may be another scene's).
        insertOnCommands(inserts, stripSceneIn(ch, waiting, waitingPart(_sessionUi.value))) { slot, on -> NativeEngine.setInsertOn(ch, slot, on) }
        NativeEngine.setStaging(false)
    }
}
