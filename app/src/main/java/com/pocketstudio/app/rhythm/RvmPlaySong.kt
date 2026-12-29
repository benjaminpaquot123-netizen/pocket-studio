package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.automationBefore
import com.pocketstudio.model.songStepOf
import com.pocketstudio.model.switchScene
import kotlinx.coroutines.launch

// Play a part or the song from a place. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * A touch on song part [index] (Morceau, « Jouer depuis… »): stopped, the song plays from there;
 * playing the song, that part comes next (a touch on the part already chosen goes back to the
 * usual order); playing a scene, the song starts from that part at the next bar. « ⟳ Partie »
 * goes off, and ▶ starts from there next time.
 */
internal fun RhythmViewModel.playSongPartBody(index: Int) {
    val song = project.value.song
    if (index !in song.indices) return
    if (heldByVoiceTake()) return
    // The loop turned off picks the part itself: « ▶ le morceau » keeps its own start (C18-rythme-372).
    val picked = startPickedByLoopOff()
    loopPartOff()
    _playFrom.value = index
    if (!picked) playFromChosen = index
    playFromByEditing = false
    if (!NativeEngine.isAvailable) return
    val ui = _sessionUi.value
    when {
        !_transport.value.playing -> playSongFrom(index)
        ui.songIndex >= 0 -> {
            _sessionUi.value = ui.copy(queued = if (ui.queued == index && ui.removed == null) -1 else index)
            stageSongPart()
        }
        else -> {
            _sessionUi.value = SessionUi(pending = song[index].scene, queued = index)
            stageScene(song[index].scene, 0, song[index], restartsSong = true, songStep = project.value.songStepOf(index))
        }
    }
}

/**
 * Starts the song from part [index] (the screens go to its scene, unless they stay on theirs),
 * after [countInBars] (null: the count-in switch). The song position starts at the part's place
 * in the song, with the automation as the parts before it left it: what plays is what the
 * export has there, and song automation records on the right bar.
 */
internal fun RhythmViewModel.playSongFrom(index: Int, countInBars: Int? = null) {
    val song = project.value.song
    if (index !in song.indices || !NativeEngine.isAvailable) return
    val part = song[index]
    // Playing is not an edit: no undo step for the screens going to the part's scene.
    if (_followSong.value) session.showQuietly { it.switchScene(part.scene) }
    forgetOtherDrive()
    syncEngine()
    partOffset = 0
    pushPart(project.value, part.scene, part)  // the part's scene without its muted tracks
    applyAutomationState(project.value, project.value.automationBefore(index))
    heardScene = part.scene
    _sessionUi.value = SessionUi(songIndex = index)
    // S6 (G5): another song made in this project is estimated again (applied when found); the drive
    // found is given once more with the target syncEngine just sent (a target left by another
    // project would have moved it).
    estimateLiveDrive()
    // Only a gain found for what the song aims at now (C18-rythme-464), an export's own too once forgotten.
    val toGive = liveDriveGiven == null || (!liveDriveFromExport && liveDriveKey != null && liveDrivePlayedKey != liveDriveKey)
    if (toGive && liveDriveAim == loudnessAim(project.value)) {
        liveDriveDb?.let { giveKnownDrive(project.value, it, liveDriveLevel) }
        liveDrivePlayedKey = liveDriveKey
    }
    toggleTransport(countInBars, project.value.songStepOf(index))
    // The whole project just went to the engine: let the queue drain before the next scene.
    viewModelScope.launch {
        kotlinx.coroutines.delay(150)
        val ui = _sessionUi.value
        if (_transport.value.playing && ui.songIndex == index && ui.pending == null && !ui.ending) stageSongPart()
    }
}
