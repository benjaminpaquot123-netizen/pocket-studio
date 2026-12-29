package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.SynthPatch
import com.pocketstudio.model.track

// Synth settings and push. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.setSynthParamBody(index: Int, value: Float) {
    val id = track
    if (refusedFrozen(id)) return
    editTrack("synth-$index-$id", id) { it.copy(synth = it.synth.with(index, value)) }
    if (hasTrack(id)) tunedSynth.tuned(id, project.value.track(id).synth, "synth-$index")
    if (NativeEngine.isAvailable) NativeEngine.setSynthParam(index, project.value.track(id).synth.get(index), id)
    if (index in AutoTarget.SYNTH_PARAMS) recordAutomation(AutoTarget.synth(id, index), value.coerceIn(0f, 1f)) else sayNotRecorded()
}

internal fun RhythmViewModel.pushSynth(patch: SynthPatch, id: Int = track) {
    if (!NativeEngine.isAvailable) return
    patch.sanitized().values.forEachIndexed { i, v -> NativeEngine.setSynthParam(i, v, id) }
}
