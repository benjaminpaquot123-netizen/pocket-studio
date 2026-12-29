package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.rhythm.RhythmViewModel.Waiting
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.songNextIndexLooped
import com.pocketstudio.model.songStepOf
import com.pocketstudio.model.switchScene
import kotlinx.coroutines.launch

// Next part made ready again when it is edited. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * C18-rythme-140, 141, 262, 456, 458, 472: any edit may change what waits (a scene's drums played by the next part,
 * a track removed or copied everywhere, a melody spread, where a voice plays), whatever scene is shown: it is sent
 * again when it is no longer what the engine was given ([waitingSent]).
 */
internal fun RhythmViewModel.restageIfEditingUpcoming() {
    if (!somethingWaits()) return
    restageJob?.cancel()
    restageJob = viewModelScope.launch {
        kotlinx.coroutines.delay(150)  // one resend after a burst of edits
        // Swapped, not seen yet by the 40 ms watch: sent now, it would play twice.
        if (somethingWaits() && NativeEngine.sceneSwaps() != swapsSeen) {
            swapsSeen = NativeEngine.sceneSwaps()
            onSceneSwapped()
            return@launch
        }
        val ui = _sessionUi.value
        if (somethingWaits() && waitingAsItShouldBe(ui) != waitingSent) restageWaiting(ui)
    }
}

internal fun RhythmViewModel.somethingWaits(): Boolean =
    (_sessionUi.value.pending != null || _sessionUi.value.ending) && _transport.value.playing && NativeEngine.isAvailable

/** What [stageSongPart] or [stageScene] would send for [ui] now. */
internal fun RhythmViewModel.waitingAsItShouldBe(ui: SessionUi): Waiting? {
    val p = project.value
    if (ui.songIndex < 0) {
        val scene = ui.pending ?: return null
        val part = p.song.getOrNull(ui.queued) ?: return Waiting(0, 0, p.stepsPerBar, partContent(p, scene, null))
        return Waiting(0, p.songStepOf(ui.queued), p.stepsPerBar, partContent(p, part.scene, part))
    }
    val steps = stepsToEnd(ui.removed ?: p.song.getOrNull(ui.songIndex) ?: return null)
    val next = nextSongIndex(ui)
    val part = p.song.getOrNull(next) ?: return Waiting(steps, 0, p.stepsPerBar, null)
    return Waiting(steps, p.songStepOf(next), p.stepsPerBar, partContent(p, part.scene, part))
}

/** The song part that follows the one on now (-1: the song ends). Recording a take over the whole song: no loop, it ends with the song. */
internal fun RhythmViewModel.nextSongIndex(ui: SessionUi): Int =
    songNextIndexLooped(ui.songIndex, ui.queued, project.value.song.size, project.value.songLoops && !recordingSong, if (recordingSong) null else loopNow())

/** The song part waiting for its swap (null: a scene on its own). */
internal fun RhythmViewModel.waitingPart(ui: SessionUi): SongPart? =
    project.value.song.getOrNull(if (ui.songIndex >= 0) nextSongIndex(ui) else ui.queued)?.takeIf { it.scene == ui.pending }

/** Sends what waits for its swap ([ui]) again, as the project is now. */
internal fun RhythmViewModel.restageWaiting(ui: SessionUi) {
    when {
        ui.songIndex >= 0 -> stageSongPart()
        ui.queued >= 0 -> project.value.song.getOrNull(ui.queued)?.let { stageScene(it.scene, 0, it, restartsSong = true, songStep = project.value.songStepOf(ui.queued)) }
        else -> ui.pending?.let { stageScene(it, 0) }
    }
}

/**
 * AIL-03: cell [key] of [scene] changed (the Live grid): the part sent ahead that plays it is sent
 * again, whatever scene is shown.
 */
internal fun RhythmViewModel.restageIfWaitingFor(key: String, scene: Int) {
    val ui = _sessionUi.value
    val pending = ui.pending ?: return
    if (!_transport.value.playing || !NativeEngine.isAvailable) return
    val p = project.value
    val part = p.song.getOrNull(ui.upcoming(p.song.size, p.songLoops && !recordingSong, if (recordingSong) null else loopNow()))
    if ((part?.sceneFor(key) ?: pending) == scene) restageWaiting(ui)
}

/** The engine swapped scenes but the 40 ms watch had not seen it yet: follow it now. */
internal fun RhythmViewModel.catchUpMissedSwap() {
    if (!NativeEngine.isAvailable) return
    val ui = _sessionUi.value
    if (ui.pending != null && NativeEngine.sceneSwaps() != swapsSeen) {
        swapsSeen = NativeEngine.sceneSwaps()
        ui.pending.let { now -> if (screensFollow(ui)) session.showQuietly { it.switchScene(now) } }
    }
}
