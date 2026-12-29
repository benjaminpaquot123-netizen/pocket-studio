package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.followSongIndex
import com.pocketstudio.model.switchScene
import kotlinx.coroutines.flow.first

// Playback after an undo. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * After undo or redo: the step brought back may show another scene, or another song, than
 * what plays. While playing, the screens stay on the scene [heard] (quietly), the engine gets
 * its content as it is now, and the waiting scene or song part is sent again (or dropped
 * when the song no longer has it). [before]: the project until then (null: its song did not
 * change), to find the part on now and the places chosen in the new song ([SongChange]).
 */
internal fun RhythmViewModel.followPlaybackAfterHistory(sceneHeard: Int?, before: Project? = null) {
    val songBefore = before?.song
    if (songBefore != null) followSongPlaces(songBefore)
    if (sceneHeard == null) {
        syncEngine()
        rearmMoved()
        return
    }
    val ui = _sessionUi.value
    // The part on now, by its place in the song (another part may play the same scene, a variation gives it a new one).
    val at = stepsIntoPart()
    // A part removed while it plays finishes, whatever the step changes, until one gives it back its place.
    val finishing = ui.removed != null && project.value.song.isNotEmpty() && removedFrom?.first != project.value.song
    val change = songBefore?.let { SongChange(it, project.value.song) }
    val place = when {
        ui.songIndex < 0 -> null
        finishing -> (change?.place(ui.songIndex) ?: ui.songIndex).coerceIn(project.value.song.indices) to at
        ui.removed != null -> removedFrom?.takeIf { it.first == project.value.song }?.let { it.second to at }
        before == null -> null
        else -> songPlaceAcross(before, project.value, ui.songIndex, at)
    }
    val heard = place?.takeIf { !finishing }?.let { project.value.song[it.first].scene } ?: sceneHeard
    if (heard != sceneHeard) heardScene = heard
    // Staying on a scene during the song: the screens keep the scene the step brought back.
    if (screensFollow(ui) && project.value.scene != heard && heard in project.value.allScenes.indices) session.showQuietly { it.switchScene(heard) }
    if (ui.songIndex >= 0) {
        val index = place?.first ?: followSongIndex(project.value.song, ui.songIndex, heard)
        if (index < 0) {
            endSongFollow()
            syncEngine()
            return
        }
        // The part chosen to come next (« ensuite ») stays chosen, at its place in the song the step
        // brought back (REV-82: Annuler gives back exactly the state before); one the step changed
        // or took away: the usual order again.
        val song = project.value.song
        val queued = if (songBefore == null || songBefore == song) ui.queued.takeIf { it in song.indices } ?: -1
        else if (ui.queued < 0 || (ui.removed != null && !finishing)) -1
        else change?.place(ui.queued)?.takeIf { finishing || song[it] == songBefore[ui.queued] } ?: -1
        if (place != null) {
            if (partLoopRow >= 0 && ui.removed == null && partLoopRow == change?.place(ui.songIndex)) partLoopRow = index
            partOffset += place.second - at
        } else if (index != ui.songIndex || ui.removed != null) partOffset = 0
        _sessionUi.value = SessionUi(songIndex = index, removed = ui.removed.takeIf { finishing }, queued = queued)
        // C18-rythme-469: a track the step turned on or off is so on the grid as well.
        if (NativeEngine.isAvailable) _liveGrid.value = (ui.removed.takeIf { finishing } ?: song[index]).let { gridOfPart(underWay(it), it.scene, liveTransportStep(), slotStatesNow()) }
        syncEngine()  // the part on now, with its muted tracks
        if (NativeEngine.isAvailable) stageSongPart()
    } else {
        syncEngine()
        rearmMoved()
        // A waiting scene that undo took away (a duplicate) is dropped, not played empty.
        // C18-rythme-402: one that was there and empty before it was filled comes back empty: dropped too.
        ui.pending?.let {
            val now = project.value.allScenes.getOrNull(it)
            val emptied = now?.isEmpty == true && before?.allScenes?.getOrNull(it)?.isEmpty == false
            if (now != null && !emptied) stageScene(it, 0) else endSongFollow()
        }
    }
}
