package com.pocketstudio.app.rhythm

import com.pocketstudio.app.report.AppLog
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.chooseTake
import com.pocketstudio.model.forgetTake
import com.pocketstudio.model.partAt
import com.pocketstudio.model.switchScene

// Choose, hear and forget the takes of an audio track. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * « Prise précédente »: the take the last one replaced comes back (one undo step), and the
 * newer one becomes the previous (a second touch swaps them back).
 */
internal fun RhythmViewModel.restorePreviousTakeBody(id: Int) = chooseTake(id, 0)

/**
 * Audit ultra round 3 (n° 25, seat C a: a take touched was chosen in silence): take [other] of audio track [id]'s
 * other takes (null: the one playing) plays on it, and the track is heard alone in a loop, to compare takes.
 */
internal fun RhythmViewModel.hearTakeBody(id: Int, other: Int?) {
    if (other != null) chooseTake(id, other)
    val target = com.pocketstudio.app.rhythm.AloneTarget.ofSongKey(com.pocketstudio.model.SongPart.audio(id))
    if (_alone.value?.target != target) toggleAlone(target, from = "audio_takes")
}

/** « Écouter seule » of audio track [id]'s takes: alone in a loop, or everything again. */
internal fun RhythmViewModel.listenToTakesAloneBody(id: Int) =
    toggleAlone(com.pocketstudio.app.rhythm.AloneTarget.ofSongKey(com.pocketstudio.model.SongPart.audio(id)), from = "audio_takes")

/**
 * The take picker: take [index] of the track's other takes ([AudioTrack.otherTakes], newest
 * first) plays, and the one it replaces is kept first among them. One undo step.
 */
internal fun RhythmViewModel.chooseTakeBody(id: Int, index: Int) {
    val t = project.value.audioTracks.firstOrNull { it.id == id } ?: return
    if (index !in t.otherTakes.indices || _audioRecording.value != null || _takeSaving.value) return
    val place = alonePlaceInSong()
    session.edit { it.chooseTake(id, index) }
    // Its sound is on disk only: read again, then sent to the engine; the other one leaves memory.
    reloadMissingSamples()
    pushAudio()
    pruneSounds()
    aloneFollowsTake(id, place)
}

/** « Prises »: take [index] of track [id]'s other takes left out (Annuler brings it back). */
internal fun RhythmViewModel.forgetTakeBody(id: Int, index: Int) {
    val t = project.value.audioTracks.firstOrNull { it.id == id } ?: return
    if (index !in t.otherTakes.indices || _audioRecording.value != null || _takeSaving.value) return
    session.edit { it.forgetTake(id, index) }
    AppLog.add("Prise retirée de la piste audio ${id + 1}")
}

/**
 * « ▶ Depuis ma prise »: the song plays from the part the clip of track [id] starts in (a
 * scene clip: the first part where it is heard), without count-in; no song: its scene plays.
 */
internal fun RhythmViewModel.playFromTakeBody(id: Int) {
    val clip = project.value.audioTracks.firstOrNull { it.id == id }?.clip ?: return
    if (!NativeEngine.isAvailable || _audioRecording.value != null) return
    if (_transport.value.playing) toggleTransport()
    val p = project.value
    val part = if (clip.song) p.partAt(clip.start) else p.firstPartHeard(id) { clip.belongsTo(it.scene) }
    if (part >= 0) {
        loopPartOff()  // the song was asked for (C18-rythme-373)
        playSongFrom(part, countInBars = 0)
    } else {
        clip.scene?.takeIf { it != p.scene && it in p.allScenes.indices }?.let { scene ->
            session.editQuietly { it.switchScene(scene) }
            syncEngine()
        }
        heardScene = project.value.scene
        pushAudio()
        toggleTransport(countInBars = 0, songStep = aloneSongStep())
    }
}
