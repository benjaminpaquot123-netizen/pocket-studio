package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project

// What follows an undo: kept choices, words and playback. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * « Lancer à » and the Live page's effect settings are not undo steps: Annuler / Rétablir of
 * something else keep them as they were ([before]: the project before the step). The same for
 * Pad Live's page shown and the challenges' stars, won for good (C18-live-07).
 */
internal fun RhythmViewModel.keepLiveSettings(before: Project) {
    val pads = before.padLive.stars.foldIndexed(project.value.padLive.copy(page = before.padLive.page)) { i, set, got -> set.withStars(i + 1, got) }
    if (pads != project.value.padLive) session.editQuietly { it.copy(padLive = pads) }
    val p = project.value
    if (p.liveQuantum == before.liveQuantum && p.liveQuantumFine == before.liveQuantumFine && p.liveFx == before.liveFx) return
    session.editQuietly { it.copy(liveQuantum = before.liveQuantum, liveQuantumFine = before.liveQuantumFine, liveFx = before.liveFx) }
    pushLiveFxSettings(project.value)
}

/** The undo or redo just made changed the song's cuts ([before]: the project before it): [cutsBack] moves on. */
internal fun RhythmViewModel.followCutsBack(before: Project) {
    if (project.value.songCuts != before.songCuts) _cutsBack.value++
    followTempoSet()
}

/** The last undo step is a take just written. */
internal fun RhythmViewModel.markTakeStep() {
    takeSteps.removeAll { it > session.undoDepth }
    takeSteps += session.undoDepth
}

/** While playing: the scene the engine plays now (a swap the 40 ms watch missed is followed first); else null. */
internal fun RhythmViewModel.sceneHeard(): Int? {
    if (playingForTest) return heardScene ?: project.value.scene
    if (!_transport.value.playing || !NativeEngine.isAvailable) return null
    if ((_sessionUi.value.pending != null || _sessionUi.value.ending) && NativeEngine.sceneSwaps() != swapsSeen) {
        swapsSeen = NativeEngine.sceneSwaps()
        onSceneSwapped()
        if (!_transport.value.playing) return null  // the song just ended
    }
    return heardScene ?: project.value.scene
}
