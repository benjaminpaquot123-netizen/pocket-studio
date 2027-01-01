package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.SONG_MARK_AHEAD
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.editedShownScene
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.sceneSteps
import com.pocketstudio.model.songStepOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// Playback follows the edits of the song. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Playing the song while it was edited: the part on now and the one chosen to come next keep
 * their place ([map]: an old index to the new one; its flag: an index the user chose, not
 * just "the part that follows"), then the next part is sent again. [now]: the part playing, when
 * the edit already told it.
 */
internal fun RhythmViewModel.followSongEdit(now: Int? = null, map: (Int, Boolean) -> Int) {
    val ui = _sessionUi.value
    val playing = now ?: if (ui.removed == null) map(ui.songIndex, true) else ui.songIndex
    val queued = if (ui.queued < 0) -1 else map(ui.queued, ui.removed == null)
    _sessionUi.value = ui.copy(songIndex = playing.coerceIn(0, (project.value.song.size - 1).coerceAtLeast(0)), queued = queued)
    sendSongPlaces()
}

/**
 * C18-rythme-250, 368, 452, 470: the length or the order of the parts changed. Everything placed from them goes to
 * the engine again: the voices (their place in the song, or their pass of the part), the song's curves, and while
 * the song plays the end of the part on now, what follows it and the song position ([alignSongPosition]).
 */
internal fun RhythmViewModel.sendSongPlaces() {
    lengthsSent = lengthsOf(project.value)
    if (!NativeEngine.isAvailable) return
    placesJob?.cancel()
    // A part taken out of the song plays to its end: the voices moved onto its time would sound over it.
    // While singing, the engine's place is left alone until the next part ([alignSongPosition]): they wait with it.
    placesWait = removedPlaying != null || songPlaying() && _audioRecording.value != null
    if (songPlaying()) stageSongPart()
    if (placesWait || removedPlaying != null) return
    if (!songMarked) { pushPlaces(); return }
    // The voice heard would jump if its place moved before the engine's: sent during the step before the mark, both
    // take effect on the mark's own step (AudioTracks.cpp picks a start up on the next step).
    val swaps = NativeEngine.sceneSwaps()
    placesJob = viewModelScope.launch {
        while (songMarked && _transport.value.playing && NativeEngine.sceneSwaps() == swaps && NativeEngine.transportStep() < songMarkStep - 1) kotlinx.coroutines.delay(5)
        pushPlaces()
    }
}

internal fun RhythmViewModel.lengthsOf(p: Project) = listOf(p.allScenes.indices.map(p::sceneSteps), p.song.map(p::partSteps))

/**
 * S-85-1: a track without a note, added or taken away, changes nothing heard in the part: the edit is counted as seen
 * before [loopOnEdit] looks at it, so the song goes on. Runs on every edit, just before it. Only while the part shown
 * is the one heard: a take on a melody of its own makes such a track, and must still bring the sound to the part shown.
 */
private fun RhythmViewModel.skipEmptyTracks() {
    val before = lastEdited
    val now = project.value
    if (before === now || before.tracks.size == now.tracks.size) return
    if (now.song.getOrNull(_sessionUi.value.songIndex)?.scene != now.scene) return
    fun Project.without(other: Project): Project {
        val ids = other.tracks.map { it.id }.toSet()
        return copy(tracks = tracks.filter { it.id in ids || it.notes.notes.isNotEmpty() })
    }
    if (!editedShownScene(before.without(now), now.without(before))) lastEdited = now
}

/** C18-rythme-368: whatever made a part longer or shorter while it plays (a take that makes room, « Annuler »...). */
internal fun RhythmViewModel.followLengths() {
    skipEmptyTracks()
    if (lengthsOf(project.value) == lengthsSent) return
    // Posted: this runs inside the edit, before its gesture has said which part plays now ([followSongEdit]).
    viewModelScope.launch(Dispatchers.Main) {
        val lengths = lengthsOf(project.value)
        if (lengths == lengthsSent) return@launch
        if (lengthsSent != null && _transport.value.playing) sendSongPlaces() else lengthsSent = lengths
    }
}

internal fun RhythmViewModel.pushPlaces() {
    placesWait = false
    val p = project.value
    pushAudio(p)
    p.automation.forEachIndexed { i, lane -> if (lane.mode == AutomationLane.SONG) pushSongCurve(p, i, lane) }
}

/**
 * The engine counts the song position from where the part on now began: a part before it made longer, moved or
 * removed leaves that count behind until the next part. It is put right two steps ahead.
 */
internal fun RhythmViewModel.alignSongPosition() {
    val ui = _sessionUi.value
    val p = project.value
    val part = p.song.getOrNull(ui.songIndex) ?: return
    if (ui.removed != null || !_transport.value.playing || !NativeEngine.isAvailable || _take.value.running || _audioRecording.value != null) return
    fun read() = listOf(NativeEngine.sceneSwaps(), NativeEngine.transportStep(), NativeEngine.absoluteStep(), NativeEngine.songStep())
    // The audio thread writes them one by one: the same twice, or left to the next change.
    val now = read()
    if (now != read() || now[0] != swapsSeen || now.drop(1).any { it < 0 }) return
    val (_, step, local, songStep) = now
    if (partOffset + local + SONG_MARK_AHEAD >= p.partSteps(part)) return  // the next part puts it right
    val place = p.songStepOf(ui.songIndex) + partOffset + local
    if (place == songStep) return
    songMarked = true
    songMarkStep = step + SONG_MARK_AHEAD
    NativeEngine.markSong(songMarkStep, place + SONG_MARK_AHEAD)
}

/**
 * R56: « Exporter › Partie N » names a part of the song by its place. The place chosen is kept
 * for each version of the song it was followed through ([exportPartFor]): an edit here maps it
 * ([map]: its place in [before] to the one in the song now, null: the whole song), Annuler and
 * Rétablir bring a known version (and its place) back, a part changed in place (its repeats,
 * its tracks: as many parts as before) keeps it, and any other change of the song (another
 * project, a scene deleted, a part added by an intent) exports the whole song, never another
 * part without a word.
 */
internal fun RhythmViewModel.followExportPart(before: List<SongPart>, moved: Int? = null, places: (Int) -> List<Int>? = { null }, map: (Int) -> Int?) {
    followChosenPart(before, map)
    fun become(k: Int) = places(k) ?: listOfNotNull(map(k))
    followSongPlaces(before, part = { become(it).firstOrNull() }, loop = { loopThrough(it, moved, ::become) })
    if (_export.value.pro.part == null) return
    val k = exportPartIn(before) ?: return  // already the whole song (an unknown version)
    recordExportPart(project.value.song, map(k)?.takeIf { it in project.value.song.indices })
    // The card may have read the new song before this edit's place was known: it reads it again.
    exportPartTick.value++
}

/**
 * Whatever names a part of the song by its place goes where that part went: where ▶ starts,
 * where a take starts, the part played on its own, and « Boucle » (gone with its parts).
 * ▶ at the top of the song, no part chosen, stays at the top. [undone]: a song seen before brings back
 * what was chosen in it, unless it was chosen anew since ([PlaceMemory]).
 */
internal fun RhythmViewModel.followSongPlaces(before: List<SongPart>, undone: Boolean = false, part: (Int) -> Int?, loop: (IntRange) -> IntRange?) {
    val song = project.value.song
    // A part that is gone: the one that took its place.
    fun start(k: Int) = (part(k) ?: k).coerceIn(0, (song.size - 1).coerceAtLeast(0))
    val chosen = playFromChosen >= 0
    // ▶ only went with the part shown, which the step takes away again: back where it started before.
    val shown = undone && playFromByEditing && part(_playFrom.value) == null
    _playFrom.value = playPlaces.follow(before, song, undone, _playFrom.value, chosen = !shown) { if (shown || it == 0 && !chosen) 0 else start(it) }
    val take = _recordChoice.value?.fromPart
    val takeNow = takePlaces.follow(before, song, undone, take) { k -> k?.let(::start) }
    if (take != null && takeNow != null) _recordChoice.value = _recordChoice.value?.copy(fromPart = takeNow)
    if (partLoopRow >= 0) partLoopRow = part(partLoopRow) ?: -1
    _songLoop.value = loopPlaces.follow(before, song, undone, _songLoop.value) { it?.let(loop) }
}

/** [followSongPlaces] after Annuler, Rétablir and the edits that only leave a new song: it was [before]. */
internal fun RhythmViewModel.followSongPlaces(before: List<SongPart>) {
    val song = project.value.song
    if (before == song) return
    val change = SongChange(before, song)
    followSongPlaces(before, undone = true, part = change::place, loop = change::loop)
}

internal fun RhythmViewModel.recordExportPart(song: List<SongPart>, k: Int?) {
    exportPartFor[song] = k
    exportPartLast = song
}

/** The chosen part's place in [song] (null: the whole song; see [followExportPart]). */
internal fun RhythmViewModel.exportPartIn(song: List<SongPart>): Int? {
    if (exportPartFor.containsKey(song)) return exportPartFor[song]?.takeIf { it in song.indices }
    val last = exportPartLast ?: return null
    // Parts added or removed elsewhere: the whole song from this version on (until Annuler brings a known one back).
    if (last.size != song.size) return null.also { recordExportPart(song, null) }
    // A part changed in place since: the same place, this version recorded for the edits after it.
    return exportPartFor[last].also { recordExportPart(song, it) }
}

/** [e] with its chosen part as it is in [p]'s song now (null: the whole song; see [followExportPart]). */
internal fun RhythmViewModel.withExportPart(e: ExportUi, p: Project): ExportUi {
    if (e.pro.part == null) return e
    val k = exportPartIn(p.song)
    return if (k == e.pro.part) e else e.copy(pro = e.pro.copy(part = k))
}
