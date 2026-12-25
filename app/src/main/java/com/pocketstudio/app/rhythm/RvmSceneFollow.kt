package com.pocketstudio.app.rhythm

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
    val map = { s: Int -> if (s > index) s - 1 else s }
    val heard = sceneHeard()?.let(map)
    followSceneMove(map)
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
}
