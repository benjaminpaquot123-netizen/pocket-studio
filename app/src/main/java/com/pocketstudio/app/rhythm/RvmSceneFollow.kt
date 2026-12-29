package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.removeEmptyScene
import kotlinx.coroutines.flow.map

// Remove an empty part and follow a moved one. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * REV-73: empty scene [index] taken out, the scenes after it closing up (one undo step). What plays goes
 * on: the scene heard, the one waiting and the song parts follow their scene's new place.
 */
internal fun RhythmViewModel.removeEmptySceneBody(index: Int) {
    if (!canRemoveScene(index)) return
    val liveTake = _take.value.let { it.running || it is com.pocketstudio.app.live.TakeUi.Writing }
    if (_recording.value || _audioRecording.value != null || _takeSaving.value || liveTake) {
        _notice.value = tr("Arrête d'abord l'enregistrement pour supprimer une partie.")
        return
    }
    val shown = (project.value.removeEmptyScene(index) ?: return).scene
    val map = { s: Int -> if (s > index) s - 1 else s }
    // C18-live-100: the brick taken out was the one playing: what plays is the one shown in its place.
    val follow = { s: Int -> if (s == index) shown else map(s) }
    val heard = sceneHeard()?.let(follow)
    followSceneMove(follow)
    // A Remix passage goes with its scene (REV-216, as for moveScene).
    session.edit(tag = EmptySceneGone(index)) { p ->
        val next = p.removeEmptyScene(index) ?: return@edit p
        next.copy(remix = next.remix.copy(cells = p.remix.cells.map { it.copy(scene = map(it.scene)) }.sortedBy { it.scene }))
    }
    if (heard != null && _sessionUi.value.songIndex >= 0) {
        syncEngine()
        stageSongPart()
    } else {
        followPlaybackAfterHistory(heard)
    }
}

/** What plays and waits follows a scene move (done, undone or redone): [map] gives each scene's new place. */
internal fun RhythmViewModel.followSceneMove(map: (Int) -> Int) {
    heardScene = heardScene?.let(map)
    val ui = _sessionUi.value
    _sessionUi.value = ui.copy(pending = ui.pending?.let(map), removed = ui.removed?.let { it.copy(scene = map(it.scene)) })
    // C18-live-21: the grid too; a cell waiting has its launch sent again under its new number ([rearmMoved]).
    val grid = _liveGrid.value ?: return
    fun moved(scene: Int) = if (scene >= 0) map(scene) else scene
    _liveGrid.value = grid.copy(
        row = moved(grid.row), pendingRow = grid.pendingRow?.let(::moved),
        slots = grid.slots.mapIndexed { k, s ->
            val pending = s.pending?.let(::moved)
            if (pending != s.pending) stagedFrom[k] = null
            s.copy(playing = moved(s.playing), pending = pending)
        },
    )
}

/** C18-live-21: the cells waiting whose scene moved ([followSceneMove]) wait for the same line under its new number. */
internal fun RhythmViewModel.rearmMoved() {
    val grid = _liveGrid.value ?: return
    if (!_transport.value.playing) return
    (0 until LiveSlots.COUNT).filter { (grid.slot(it).pending ?: -1) >= 0 && stagedFrom[it] == null }.groupBy { grid.slot(it).pending!! }.forEach { (scene, slots) ->
        val mask = slots.fold(0) { acc, k -> acc or (1 shl k) }
        if (scene in project.value.allScenes.indices) return@forEach armSlots(mask, scene)
        if (NativeEngine.isAvailable) NativeEngine.cancelLaunch(mask)
        _liveGrid.value = liveNow().cancelled(mask)
    }
}
