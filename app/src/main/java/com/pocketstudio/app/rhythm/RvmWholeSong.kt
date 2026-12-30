package com.pocketstudio.app.rhythm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.sceneSteps
import kotlinx.coroutines.launch

// Whole song or the loop, and one pass alone. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * « ▶ le morceau »: the song, from where ▶ starts it (« Jouer depuis… »; « ⟳ Partie » off). Playing it, a touch
 * stops; a part looping, the song starts again from there. No song yet: the part open, as ▶ always did.
 */
internal fun RhythmViewModel.toggleWholeSongBody() {
    if (_transport.value.playing) {
        // During a take (notes or microphone) it stops, as « ▶ cette partie » does: both show ■ (C18-rythme-398).
        val takeOn = _recording.value || _audioRecording.value != null
        if (takeOn || !_loopPart.value || project.value.song.isEmpty()) {
            togglePlay()
            return
        }
        // Lot RESTES, R1 (C11): a part looping, the song starts again from its start (bar 1, or the part chosen
        // in « Jouer depuis… »), not from where the loop happens to be.
        togglePlay()
    }
    if (project.value.song.isNotEmpty()) loopPartOff()
    // Tour 7, lot 4, D1: the button says the song; a part picked to edit is not where it starts.
    _playFrom.value = playFromChosen.takeIf { it in project.value.song.indices } ?: 0
    playFromByEditing = false
    togglePlay()
    waitAsWholeSong()
    endPartAloneAfterOnePass()
}

/** V1-069: the part playing alone stops after one pass ([endAloneAfterOnePass]): the top bar must not say « en boucle ». */
internal var partPlaysOnce by mutableStateOf(false)
    private set

/**
 * T12-71: no song yet and « À la fin : arrêter » (the song's loop off): the part open plays once, then stops,
 * as a song does at its end; never a loop without end.
 */
internal fun RhythmViewModel.endPartAloneAfterOnePass() {
    val p = project.value
    if (p.song.isEmpty() && !p.songLoops && _transport.value.playing && NativeEngine.isAvailable) endAloneAfterOnePass(p.sceneSteps(p.scene))
}

/** The one pass's end is dropped by any other engine swap (a part picked, a Live row, a stop): its count is no end. */
internal fun RhythmViewModel.dropAloneEnd() {
    partPlaysOnce = false
    aloneEndWatch?.cancel()
    aloneEndWatch = null
    // A song position still on its way ([alignSongPosition]) goes with what it was for.
    if (songMarked) { songMarked = false; NativeEngine.markSong(0, 0) }
}

/** Arms the end of the scene playing alone after [steps] steps: the engine stops on that bar line, the app follows. */
internal fun RhythmViewModel.endAloneAfterOnePass(steps: Int) {
    aloneEndWatch?.cancel()
    val seen = NativeEngine.sceneSwaps()
    NativeEngine.armSongEnd(steps)
    partPlaysOnce = true
    aloneEndWatch = viewModelScope.launch {
        while (_transport.value.playing) {
            if (NativeEngine.sceneSwaps() != seen) {
                partPlaysOnce = false
                songEnded()
                return@launch
            }
            kotlinx.coroutines.delay(40)
        }
        partPlaysOnce = false
    }
}

/**
 * A MIDI Start ([fromTop]) or Continue from the machine whose clock is followed: never a count-in
 * (it is already on its first beat). Start plays from the top, the song's first part (while
 * playing too: both machines line up again on the 1); Continue carries on from the part it stopped in.
 */
internal fun RhythmViewModel.midiStartBody(fromTop: Boolean) {
    if (_transport.value.playing) {
        if (!fromTop) return
        // C18-rythme-395: the music starts over, the take of notes goes on. A microphone take is one stretch of sound, that the
        // engine ends with the music: kept now, or its end, seen a moment later, stopped the music started again.
        if (_audioRecording.value?.waiting == false) stopAudioRecording()
        if (_recording.value) endHeldNotes()
        if (_transport.value.playing) toggleTransport(songStep = aloneSongStep(), keepTake = true)
    }
    if (fromTop) _playFrom.value = 0
    startPlaying(countInBars = 0)
}

/**
 * The song position a scene played on its own starts with: outside the song once there is one
 * (song curves and song clips wait for it); without a song, song curves follow the bars from
 * the start of playback, as the Automation card says.
 */
internal fun RhythmViewModel.aloneSongStep(): Int = if (project.value.song.isEmpty()) 0 else NativeEngine.OUTSIDE_SONG
