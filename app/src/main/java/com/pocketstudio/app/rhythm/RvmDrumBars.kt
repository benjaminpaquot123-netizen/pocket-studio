package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine

// Length of the drum pattern. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Drum loop length in bars (1 to 4). */
internal fun RhythmViewModel.setDrumBarsBody(bars: Int) {
    session.edit { it.copy(drums = it.drums.withSteps(bars * it.stepsPerBar)) }
    if (NativeEngine.isAvailable) pushDrumPattern(project.value.drums)
    sendSongPlaces()
    followSinglePass()
}
