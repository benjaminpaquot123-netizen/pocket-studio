package com.pocketstudio.app.rhythm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.sceneSteps
import com.pocketstudio.model.sceneTitle
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Whole song or the loop, and one pass alone. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** What « ▶ le morceau » itself started without a song, until it stops: a second touch stops it (main thread only). */
private val startedWithoutSong = java.util.WeakHashMap<RhythmViewModel, kotlinx.coroutines.Job>()

/**
 * « ▶ le morceau »: the song, from where ▶ starts it (« Jouer depuis… »; « ⟳ Partie » off). Playing it, a touch
 * stops; a part looping, the song starts again from there. No song yet: the part open, as ▶ always did, and said;
 * another ▶ playing it goes on (V2-105).
 */
internal fun RhythmViewModel.toggleWholeSongBody() {
    if (_transport.value.playing) {
        // During a take (notes or microphone) it stops, as « ▶ cette partie » does: both show ■ (C18-rythme-398).
        val takeOn = _recording.value || _audioRecording.value != null
        // V2-105: a part plays and there is no song to go to: the part goes on, how to make a song is said.
        if (!takeOn && project.value.song.isEmpty() && startedWithoutSong[this]?.isActive != true) {
            _notice.value = if (simpleMode()) tr("Le morceau est vide : ajoute des parties dans « Mon morceau ».")
            else tr("Le morceau est vide : ajoute des parties dans Structure.")
            return
        }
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
    dropWholeSongAsked()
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
    if (p.song.isEmpty() && _transport.value.playing) {
        startedWithoutSong.remove(this)?.cancel()
        startedWithoutSong[this] = viewModelScope.launch { _transport.first { !it.playing } }
        // V2-086: it is not the song that is heard.
        _notice.value = tr("Le morceau est vide : c'est la partie « %s » qui joue.", p.sceneTitle(p.scene))
    }
    if (p.song.isEmpty() && !p.songLoops && _transport.value.playing && NativeEngine.isAvailable) endAloneAfterOnePass(p.sceneSteps(p.scene))
}

/** The one pass's end is dropped by any other engine swap (a part picked, a Live row, a stop): its count is no end. */
internal fun RhythmViewModel.dropAloneEnd() {
    partPlaysOnce = false
    aloneEndWatch?.cancel()
    aloneEndWatch = null
    passHeld.remove(this)?.cancel()
    // A song position still on its way ([alignSongPosition]) goes with what it was for.
    if (songMarked) { songMarked = false; NativeEngine.markSong(0, 0) }
}

/** Arms the end of the scene playing alone after [steps] steps: the engine stops on that bar line, the app follows. */
internal fun RhythmViewModel.endAloneAfterOnePass(steps: Int) {
    aloneEndWatch?.cancel()
    passHeld.remove(this)?.cancel()
    var watched = project.value
    val seen = NativeEngine.sceneSwaps()
    passArmed[this] = PassArmed(heardSteps(watched), seen)
    NativeEngine.armSongEnd(steps)
    partPlaysOnce = true
    aloneEndWatch = viewModelScope.launch {
        while (_transport.value.playing) {
            if (NativeEngine.sceneSwaps() != seen) {
                partPlaysOnce = false
                songEnded()
                return@launch
            }
            // The part made longer or shorter, by its drums, its notes or « Annuler »: this watch leaves its place to a new one.
            val now = project.value
            if (now !== watched) {
                watched = now
                followSinglePass()
            }
            kotlinx.coroutines.delay(40)
        }
        partPlaysOnce = false
    }
}

/** A single pass when its end was last armed: the length of its part, in [steps], and the engine's [swaps] then. */
private class PassArmed(val steps: Int, val swaps: Int)

/** The length of the part heard: « Annuler » may show another one for a moment. */
private fun RhythmViewModel.heardSteps(p: Project): Int = p.sceneSteps(heardScene?.takeIf { it in p.allScenes.indices } ?: p.scene)

/** The last one armed (main thread only). */
private val passArmed = java.util.WeakHashMap<RhythmViewModel, PassArmed>()

/** The single pass « Recommencer » turned into a loop, until the music stops (main thread only). */
private val passHeld = java.util.WeakHashMap<RhythmViewModel, kotlinx.coroutines.Job>()

/**
 * C18-rythme-319: the single pass going on follows what is chosen meanwhile, « Annuler » included. « Recommencer »: the
 * part goes on as a loop; « Arrêter » again: it stops at the end of the pass heard; its length changed: that end moves.
 */
internal fun RhythmViewModel.followSinglePass() {
    val held = passHeld[this]?.isActive == true
    if (!held && aloneEndWatch?.isActive != true) return
    val p = project.value
    if (p.song.isNotEmpty() || !_transport.value.playing || !NativeEngine.isAvailable) return
    // The engine has just ended it, the watch is about to say so: nothing left to follow.
    if (!held && NativeEngine.sceneSwaps() != passArmed[this]?.swaps) return
    val steps = heardSteps(p)
    if (p.songLoops) {
        if (held) return
        partPlaysOnce = false
        aloneEndWatch?.cancel()
        aloneEndWatch = null
        NativeEngine.armSceneSwap(-1)
        passHeld[this] = viewModelScope.launch { while (_transport.value.playing) kotlinx.coroutines.delay(40) }
    } else if (if (held) !_recording.value && _audioRecording.value == null else steps != passArmed[this]?.steps) {
        // During a take nothing is armed: it goes on past the end (C18-rythme-401).
        val heard = NativeEngine.songStep().coerceAtLeast(0)
        endAloneAfterOnePass((heard / steps + 1) * steps)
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

/** V2-314: the whole song plays as « Écoute tout le morceau… » asked: that message goes, and no other. */
internal fun RhythmViewModel.dropWholeSongAsked() {
    if (_notice.value == tr("Écoute tout le morceau pour enregistrer sur la ligne du morceau.")) _notice.value = null
}
