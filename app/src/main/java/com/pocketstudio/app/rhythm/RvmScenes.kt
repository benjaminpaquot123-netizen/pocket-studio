package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.clearCurrentScene
import com.pocketstudio.model.copySceneWithVoicesTo
import com.pocketstudio.model.firstEmptyScene
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.longFxLimitNotice
import com.pocketstudio.model.longFxOverLimit
import com.pocketstudio.model.removeEmptyScene
import com.pocketstudio.model.renameScene
import com.pocketstudio.model.sceneTitle
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.togglePartTrack
import com.pocketstudio.model.withBeatsPerBar
import com.pocketstudio.model.withPartScene

// Parts: choose, name, make, clear, copy. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Stopped: shows and edits [index]. Playing: [index] takes over at the next bar (or, staying on a scene during the song, is just shown). */
internal fun RhythmViewModel.selectSceneBody(index: Int) {
    if (index !in 0 until Scene.MAX) return
    if (_audioRecording.value != null && pickChangesMusic()) {
        if (index != project.value.scene || _sessionUi.value.pending != null) heldByVoiceTake()
        return
    }
    if (!_transport.value.playing || !NativeEngine.isAvailable) {
        followEditedScene(index)
        _sessionUi.value = SessionUi()
        session.edit { it.switchScene(index) }
        syncEngine()
        return
    }
    if (!_followSong.value && songPlaying()) {
        // The song plays on; the screens show [index] (its edits wait for its turn).
        if (index != project.value.scene) session.edit { it.switchScene(index) }
        return
    }
    if (index == project.value.scene && _sessionUi.value.pending == null) return
    // Following the song, the scene picked loops from the next bar: « ⟳ Partie » says so, and
    // the editors say above their grids that it went on by itself.
    if (songPlaying() && !_loopPart.value) {
        _loopPart.value = true
        _loopArmedBySelf.value = true
        keepListenChoice()
    }
    _sessionUi.value = SessionUi(pending = index)
    stageScene(index, 0)
}

/** Names scene [index] after a song section ("Refrain"; blank: back to its letter). One undo step. */
internal fun RhythmViewModel.renameSceneBody(index: Int, label: String) {
    if (index !in project.value.allScenes.indices) return
    session.edit("scene-name-${OneTouch.id(index)}") { it.renameScene(index, label) }
}

/** REV-73: whether scene [index] can be taken out (empty, not the only one, nothing names it). */
internal fun RhythmViewModel.canRemoveSceneBody(index: Int): Boolean =
    project.value.removeEmptyScene(index) != null && project.value.remix.cells.none { it.scene == index }

/**
 * True (and the warning shown) when [next] has more long effects of a pool (echoes, reverbs,
 * tape stops) than the engine holds and more than now: the edit must not happen, or the last
 * one would stay silent with nothing said.
 */
internal fun RhythmViewModel.longFxRefused(next: Project): Boolean {
    val over = next.mixer.longFxOverLimit(project.value.mixer) ?: return false
    _notice.value = longFxLimitNotice(over)
    return true
}

/** After a project opens, or Annuler/Rétablir: more long effects than the engine holds are said, not left silent. */
internal fun RhythmViewModel.warnLongFxOverLimit(before: Project? = null) {
    project.value.mixer.longFxOverLimit(before?.mixer)?.let { _notice.value = longFxLimitNotice(it) }
}

/** Shows a new, empty scene (the first free slot), to start something else. */
internal fun RhythmViewModel.newSceneBody() {
    val target = project.value.firstEmptyScene()
    if (target == null) {
        _notice.value = tr("Les %d parties sont déjà prises : vide-en une pour recommencer.", Scene.MAX)
        return
    }
    val held = _audioRecording.value != null && pickChangesMusic()
    selectScene(target)
    if (held) return
    // V2-106: the song does not play it yet.
    val title = project.value.sceneTitle(target)
    _notice.value = if (simpleMode()) tr("« %s » est prête, vide. Pour l'ajouter au morceau : « Mon morceau ».", title)
    else tr("« %s » est prête, vide. Pour l'ajouter au morceau : Structure › Parties.", title)
}

/** Empties the scene shown (one undo step): its notes and hits go, its sounds stay. */
internal fun RhythmViewModel.clearSceneBody() {
    session.edit { it.clearCurrentScene() }
    syncEngine()
}

/** Copies the current scene to the first empty slot and shows it (one undo step): the usual way to make a variation. */
internal fun RhythmViewModel.duplicateSceneBody() {
    if (pickChangesMusic() && heldByVoiceTake()) return
    // Relecture tour 1, M5: never onto a scene holding an audio take or played by the song.
    val from = project.value.scene
    val target = project.value.firstEmptyScene()
    if (target == null) {
        _notice.value = tr("Les %d parties sont déjà prises : plus de place pour une copie.", Scene.MAX)
        return
    }
    if (!_transport.value.playing || !NativeEngine.isAvailable || (!_followSong.value && songPlaying())) {
        if (!_transport.value.playing || !NativeEngine.isAvailable) _sessionUi.value = SessionUi()
        session.edit { it.copySceneWithVoicesTo(target).switchScene(target) }
        syncEngine()
        sayVoiceLeftOut(from, target)
        return
    }
    // Playing: the copy takes over at the next bar, and the screens follow it then (no second step).
    session.edit { it.copySceneWithVoicesTo(target) }
    // AIL-13: the copy's voice is on a track of its own, which the engine does not know yet.
    pushMixer()
    pushAudio()
    selectScene(target)
    sayVoiceLeftOut(from, target)
}

/** AIL-13: a voice of scene [from] that found no audio track free for scene [to], its copy, is said. */
private fun RhythmViewModel.sayVoiceLeftOut(from: Int, to: Int) {
    fun voices(scene: Int) = project.value.audioTracks.count { t -> t.frozenFrom == null && t.clip?.let { !it.song && it.scene == scene } == true }
    if (voices(to) < voices(from)) _notice.value = tr("La copie n'a pas l'enregistrement : les huit pistes audio sont déjà occupées.")
}

/** Time signature [beats]/4: the drum loop keeps its number of bars (up to 64 steps). */
internal fun RhythmViewModel.setBeatsPerBarBody(beats: Int) {
    // S-78-3: a change of part the watch has not seen yet is followed first, or the edit would go to the part just left.
    sceneHeard()
    session.edit { it.withBeatsPerBar(beats) }
    syncEngine()
    // C18-rythme-140: what waits for its turn was sent, and its swap armed, in the old metre.
    if (NativeEngine.isAvailable && _transport.value.playing) restageWaiting(_sessionUi.value)
}

/** The timeline's long press: track [key] plays scene [scene] in song part [index] (one undo step). */
internal fun RhythmViewModel.setPartSceneBody(index: Int, key: String, scene: Int) {
    val before = project.value
    session.edit { it.withPartScene(index, key, scene) }
    if (project.value == before) return
    val ui = _sessionUi.value
    val song = project.value.song
    if (!NativeEngine.isAvailable || !_transport.value.playing || ui.songIndex < 0 || song.isEmpty()) return
    // The part on now waits for its next turn (its tracks carry on); the next one is sent again.
    stageSongPart()
}

/** The timeline: track [key] plays or stays silent in song part [index]. */
internal fun RhythmViewModel.togglePartTrackBody(index: Int, key: String) {
    val before = project.value
    session.edit { it.togglePartTrack(index, key).sanitized() }
    // T17-38: a touch on the song's drawing turns a track off without a sound to tell it: said, with « Annuler ».
    project.value.song.getOrNull(index)?.takeIf { project.value.song != before.song }?.let { part ->
        val name = if (key == SongPart.REMIX) project.value.remix.name.ifBlank { tr("Remix") } else liveColumnName(project.value, key)
        // S-annuler-3: a part laid several times says which of its places.
        val where = com.pocketstudio.app.session.partSaid(project.value, index)
        saidDone(if (part.plays(key)) tr("« %1\$s » rejoue dans « %2\$s ».", name, where) else tr("« %1\$s » ne joue plus dans « %2\$s ».", name, where))
    }
    // Playing the song: the part on now changes at once, the next one is sent again.
    val ui = _sessionUi.value
    val song = project.value.song
    if (!NativeEngine.isAvailable || !_transport.value.playing || ui.songIndex < 0 || song.isEmpty()) return
    if (ui.songIndex == index && removedPlaying == null) {
        // C18-rythme-469: the grid too, so that what is added next goes to a track on, not to one off.
        val now = underWay(song[index])
        _liveGrid.value = gridOfPart(now, now.scene, liveTransportStep(), slotStatesNow())
        pushPart(project.value, now.scene, now)
    }
    stageSongPart()
}
