package com.pocketstudio.app.rhythm

import com.pocketstudio.model.Scene
import com.pocketstudio.model.SceneMove
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.moveScene
import kotlinx.coroutines.flow.map

// Move a part. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Scene [from] dragged onto slot [to] (one undo step): moved to an empty slot, or swapped
 * with the scene there, or put in its place ([replace]). What plays goes on: the scene heard,
 * the one waiting and the song parts follow their scene's new place.
 */
internal fun RhythmViewModel.moveSceneBody(from: Int, to: Int, replace: Boolean) {
    if (from == to || from !in project.value.allScenes.indices || to !in 0 until Scene.MAX) return
    // A take records into its scene's slot (as for Annuler, the take ends first). A Live take
    // names its launches by scene: moved in the middle, it would write the wrong music (REV-114).
    val liveTake = _take.value.let { it.running || it is com.pocketstudio.app.live.TakeUi.Writing }
    if (_recording.value || _audioRecording.value != null || _takeSaving.value || liveTake) {
        _notice.value = tr("Arrête d'abord l'enregistrement pour déplacer une partie.")
        return
    }
    val move = SceneMove(from, to, replace)
    val heard = sceneHeard()?.let(move::forward)
    followSceneMove(move::forward)
    // REV-216: a brick's Remix passage goes with it (the one of a brick replaced goes; Annuler brings it back).
    session.edit(tag = move) { p ->
        val cells = p.remix.cells.filter { !(replace && it.scene == to) }.map { it.copy(scene = move.forward(it.scene)) }
        p.moveScene(from, to, replace).let { it.copy(remix = it.remix.copy(cells = cells.sortedBy { c -> c.scene })) }
    }
    // The engine gets the scenes as they are now, and the waiting one is sent again (the song
    // keeps its order and the part chosen to come next; outside the song, as after Annuler).
    if (heard != null && _sessionUi.value.songIndex >= 0) {
        syncEngine()
        stageSongPart()
    } else {
        followPlaybackAfterHistory(heard)
    }
}
