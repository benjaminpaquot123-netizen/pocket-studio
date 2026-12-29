package com.pocketstudio.app.rhythm

import com.pocketstudio.model.partSteps
import com.pocketstudio.model.sceneSteps
import kotlinx.coroutines.flow.first

// Loop of the song. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** The loop if it still fits the song (parts removed since: none). */
internal fun RhythmViewModel.loopNow(): IntRange? {
    partLoopRow.takeIf { _loopPart.value && it in project.value.song.indices }?.let { return it..it }
    return _songLoop.value?.takeIf { !it.isEmpty() && it.first >= 0 && it.last < project.value.song.size }
}

/** The song row of the scene open that lasts longer than the scene (the one ▶ starts from first), else -1. */
internal fun RhythmViewModel.longPartRow(): Int {
    val p = project.value
    val rows = p.song.indices.filter { p.song[it].scene == p.scene && p.partSteps(p.song[it]) > p.sceneSteps(p.scene) }
    return rows.firstOrNull { it == _playFrom.value } ?: rows.firstOrNull() ?: -1
}

/** Loops the song over parts [range] (null: plays on to the end again); the part that comes next follows at once. */
internal fun RhythmViewModel.setSongLoopBody(range: IntRange?) {
    val r = range?.takeIf { !it.isEmpty() && it.first >= 0 && it.last < project.value.song.size }
    if (r == _songLoop.value) return
    if (r != null && heldByVoiceTake()) return
    _songLoop.value = r
    if (songPlaying() && removedPlaying == null) stageSongPart()
}
