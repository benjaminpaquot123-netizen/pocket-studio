package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project

// Tempo and swing. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.nudgeTempoBody(delta: Int) {
    session.edit("tempo") { it.copy(tempoBpm = (Math.round(it.tempoBpm).toDouble() + delta).coerceIn(Project.MIN_TEMPO, Project.MAX_TEMPO)) }
    pushTempo()
}

/** An exact tempo from outside (MIDI clock): one undo step while it keeps moving. */
internal fun RhythmViewModel.setTempoBody(bpm: Double) {
    session.edit("tempo") { it.copy(tempoBpm = bpm) }
    pushTempo()
}

/**
 * The tempo of the MIDI clock followed: not an undo step of its own (« Annuler » never steps
 * through the clock's small moves), saved with the project.
 */
internal fun RhythmViewModel.followClockTempoBody(bpm: Double) {
    if (bpm == project.value.tempoBpm) return
    session.editQuietly { it.copy(tempoBpm = bpm) }
    pushTempo()
}

internal fun RhythmViewModel.tapTempoBody() {
    val bpm = tapTempo.tap(System.currentTimeMillis()) ?: return
    session.edit("tempo") { it.copy(tempoBpm = Math.round(bpm).toDouble()) }
    pushTempo()
}

/** The project's tempo to the engine, and to what follows it (the remix, pads fitted to beats). */
internal fun RhythmViewModel.pushTempo() {
    if (NativeEngine.isAvailable) NativeEngine.setTempo(project.value.tempoBpm)
    // C18-remix-176: changed before the take's first step (count-in): the voice is sung on this tempo.
    if (_audioRecording.value?.waiting == true) takePlan = takePlan?.let { if (it.punch == null) it.at(project.value.tempoBpm) else it }
    // Loops following the tempo: their copies at the new one, then refitted (step 4e). A voice played once: the pass it comes back on (C18-rythme-370).
    if (project.value.audioTracks.any { it.clip?.follows == true || it.clip?.once == true } || project.value.live.all.any { it?.follows == true }) {
        pushAudio()
        pushLive()
    }
    val remix = project.value.remix
    if (remix.followTempo) pushRemix()
    else if (remix.setId != null) {
        // The song keeps its own tempo: its place in the project's time moves all the same (C18-remix-211), and the
        // Remix cells, which follow the tempo, are fitted to the new one (C18-remix-57).
        pushRemixStart()
        liveRemix.push(project.value)
    }
    if (project.value.drums.lanes.any { (it.sample?.fitBeats ?: 0) > 0 }) pushPads()
}

internal fun RhythmViewModel.setSwingBody(swing: Double) {
    session.edit("swing") { it.copy(swing = swing) }
    if (NativeEngine.isAvailable) NativeEngine.setSwing(project.value.swing)
}
