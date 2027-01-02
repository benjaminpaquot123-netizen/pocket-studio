package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.songStepOf
import com.pocketstudio.model.Freeze
import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.track

// What is listened to: loop, part or song. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * The project keeps « ⟳ Partie » as set by hand (also after Annuler / Rétablir, which do not change it). A loop that
 * went on by itself (a part edited or shown while the song played) is of this session: not kept (C18-rythme-316).
 */
internal fun RhythmViewModel.keepListenChoice() {
    // Only while playing: taken off in silence, nothing plays on, and a part touched later is a choice.
    val cut = keepLoopChoice() && !_loopPart.value && _transport.value.playing
    if (cut) loopCutOn[this] = java.lang.ref.WeakReference(project.value) else loopCutOn.remove(this)
    followSinglePass()
}

/** True when « ⟳ Partie » changed, kept by the project or not. */
private fun RhythmViewModel.keepLoopChoice(): Boolean {
    val loop = _loopPart.value
    val changed = (loopWas.put(this, loop) ?: project.value.loopPart) != loop
    val kept = loop && !_loopArmedBySelf.value
    if (project.value.loopPart != kept) session.editQuietly { it.copy(loopPart = kept) }
    return changed
}

/** « ⟳ Partie » as last seen here, by itself or by hand (main thread only). */
private val loopWas = java.util.WeakHashMap<RhythmViewModel, Boolean>()

/** The project as « ⟳ Partie » turned off left it (main thread only): see [startPickedByLoopOff]. */
private val loopCutOn = java.util.WeakHashMap<RhythmViewModel, java.lang.ref.WeakReference<Project>>()

/**
 * True once, right after « ⟳ Partie » was turned off while its part looped: the song goes on from the part heard, which
 * [setLoopPartBody] picked, not a hand (C18-rythme-372). Any edit since, or the loop left by [loopPartOff]: false.
 */
internal fun RhythmViewModel.startPickedByLoopOff(): Boolean =
    loopCutOn.remove(this)?.get() === project.value && _transport.value.playing && _sessionUi.value.songIndex < 0

internal fun RhythmViewModel.setFollowSongBody(follow: Boolean) {
    followOffForNewPart = false
    _followSong.value = follow
    // Following again: the screens jump to what plays now.
    val heard = heardScene
    if (follow && heard != null && heard != project.value.scene && heard in project.value.allScenes.indices) {
        session.editQuietly { it.switchScene(heard) }
    }
}

/** At the song's end: stop (false) or start over (true). One undo step. */
internal fun RhythmViewModel.setSongLoopsBody(loops: Boolean) {
    session.edit { it.copy(songLoops = loops) }
    if (songPlaying()) stageSongPart()
    followSinglePass()
}

/**
 * The song stops following its parts: the scene playing goes on as a loop. Staying on another
 * scene, that one takes over at the next bar (the screens and the sound agree again).
 */
internal fun RhythmViewModel.endSongFollow() {
    val edited = project.value.scene
    val heard = heardScene
    if (NativeEngine.isAvailable && _transport.value.playing && heard != null && heard != edited) {
        _sessionUi.value = SessionUi(pending = edited)
        stageScene(edited, 0)
        return
    }
    _sessionUi.value = SessionUi()
    // The scene playing goes on by itself: song curves and song clips wait for the song.
    dropAloneEnd(); if (NativeEngine.isAvailable) NativeEngine.leaveSong()
    // REP-GEL-1: the sound of a frozen instrument goes with the song: the instrument itself plays on, in the loop too.
    Freeze.frozenIds(project.value).forEach { pushNotes(project.value.track(it).notes, it) }
}

/** Plays the song from its first part (or stops it); « ⟳ Partie » goes off (the song was asked for). */
internal fun RhythmViewModel.toggleSongBody() {
    if (_transport.value.playing) {
        toggleTransport()
        return
    }
    loopPartOff()
    _playFrom.value = 0
    playFromChosen = -1
    playStartsForTest?.add("song 0")
    playSongFrom(0)
}

/**
 * « Écouter » on « Ton morceau est prêt ! » (decision 2A, S6): stopped, the song plays from about
 * 8 bars before its first Drop (or Refrain, [com.pocketstudio.model.FirstListen.startPart]), on a
 * part's start: the Drop after about 15 s, even in a techno whose Drop is two minutes in. Playing
 * (the Guide's button, SEA-32), it starts again from there rather than only stopping. A song
 * without a Drop or Refrain plays from its start.
 */
internal fun RhythmViewModel.listenFromDropBody() {
    if (heldByVoiceTake()) return  // before the music is stopped under the voice
    if (_transport.value.playing) toggleTransport()
    val start = com.pocketstudio.model.FirstListen.startPart(project.value)
    playStartsForTest?.add("listen $start")
    if (start <= 0) toggleSong() else {
        playSongPart(start)
        // V1-159: not from bar 1: where from, and why.
        val p = project.value
        val main = com.pocketstudio.model.video.VideoPlanner.partLabel(p, p.song[com.pocketstudio.model.FirstListen.firstMain(p)].scene)
        _notice.value = com.pocketstudio.model.i18n.tr("Tu écoutes depuis la mesure %1\$d, un peu avant « %2\$s ».", p.songStepOf(start) / p.stepsPerBar + 1, main)
    }
    // The app picked this start, no hand did: « ▶ le morceau » still starts at bar 1 (C18-rythme-372).
    playFromChosen = -1
}

/** « Depuis le début », next to « Écouter »: the whole song from its first bar (playing: from there again). */
internal fun RhythmViewModel.listenFromStartBody() {
    if (heldByVoiceTake()) return
    if (_transport.value.playing) toggleTransport()
    toggleSong()
}

/** The song was asked for (« Jouer le morceau », a part touched): « ⟳ Partie » goes off. */
internal fun RhythmViewModel.loopPartOff() {
    _loopArmedBySelf.value = false
    partLoopRow = -1
    if (!_loopPart.value) return
    _loopPart.value = false
    keepLoopChoice()
}
