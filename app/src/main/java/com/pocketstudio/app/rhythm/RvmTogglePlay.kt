package com.pocketstudio.app.rhythm

import com.pocketstudio.app.report.AppLog
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.isActive

// Play button. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * ▶ / ■, the same on every tab: plays the song from [playFrom] once there is one, unless
 * « ⟳ Partie » loops the scene shown ([listensToSong]); without a song, the scene shown.
 */
internal fun RhythmViewModel.togglePlayBody() {
    auditionStartedPlay = false
    // A few lines a minute at most: what ▶ found, for a bug report saying « ▶ does nothing ».
    AppLog.add(if (_transport.value.playing) "■ (arrêt)" else "▶ (moteur ${if (NativeEngine.isNative) "natif, pas ${NativeEngine.currentStep()}" else if (NativeEngine.isAvailable) "de test" else "absent"})")
    if (_transport.value.playing) {
        // ● started while a ▶ waited for the song: this ■ is the last word (C18-remix-180).
        if (playWhenStemsReady) cancelPlayWhenStemsReady()
        toggleTransport(songStep = aloneSongStep())
    } else if (playWhenStemsReady && remixStillLoading()) {
        // ▶ again while it waits for the song: the wait is called off.
        cancelPlayWhenStemsReady()
    } else if (remixStillLoading()) {
        // Remix v37.4, n° 1: the engine starts the stems only on a ▶ that finds them in it; a ▶ during the load
        // played silence for good. It waits for the song, says so, and starts by itself once it is ready.
        playWhenStemsReady = true
        waitingPlays[this] = WaitingPlay(part = partPlayAsked)
        AppLog.add("Remix : ▶ attend la fin du chargement")
        _notice.value = tr("Chargement des pistes…")
    } else {
        // A wait left over from a song changed during its load: this ▶ plays, it does not call anything off.
        if (playWhenStemsReady) cancelPlayWhenStemsReady()
        startPlaying(null)
    }
}

/** Which button the ▶ waiting for the song came from: « ▶ cette partie » ([part]), « ▶ le morceau » ([wholeSong]). */
private data class WaitingPlay(val part: Boolean = false, val wholeSong: Boolean = false)

/** The ▶ waiting for the song of each project open (main thread only). */
private val waitingPlays = java.util.WeakHashMap<RhythmViewModel, WaitingPlay>()

/** « ▶ le morceau » was touched: if its ▶ waits for the song, it is remembered as such. */
internal fun RhythmViewModel.waitAsWholeSong() {
    if (playWhenStemsReady) waitingPlays[this] = WaitingPlay(wholeSong = true)
}

/** The project's remix song is still being read into the engine (its ▶ would play it never). */
internal fun RhythmViewModel.remixStillLoading(): Boolean =
    NativeEngine.isAvailable && project.value.remix.setId != null && stemsId != project.value.remix.setId && stemsJob?.isActive == true

/** A ▶ waiting for the song is called off (■, another ▶, the song changed): its « chargement » goes with it. */
internal fun RhythmViewModel.cancelPlayWhenStemsReady() {
    playWhenStemsReady = false
    waitingPlays.remove(this)
    if (_notice.value == tr("Chargement des pistes…")) _notice.value = null
}

/** The app is left: a ▶ still waiting for the song must not start the music later on its own (C18-rythme-259). */
internal fun RhythmViewModel.forgetWaitingPlay() {
    if (playWhenStemsReady) cancelPlayWhenStemsReady()
}

/** The song's load ended ([loaded]: in the engine): a ▶ waiting for it starts now. */
internal fun RhythmViewModel.stemsLoadEnded(loaded: Boolean) {
    if (!playWhenStemsReady) return
    playWhenStemsReady = false
    if (_notice.value == tr("Chargement des pistes…")) _notice.value = null
    val asked = waitingPlays.remove(this)
    if (!loaded || _transport.value.playing) return
    // The button touched does what it does without a wait (C18-rythme-317).
    partPlayAsked = asked?.part == true
    try { startPlaying(null) } finally { partPlayAsked = false }
    if (asked?.wholeSong == true) endPartAloneAfterOnePass()
}

/** ▶ from where it starts: the song from its part ([playFromNow]), else the scene on its own; [countInBars] null: the switch. */
internal fun RhythmViewModel.startPlaying(countInBars: Int?) {
    if (listensToSong) {
        dropWholeSongAsked()
        val from = playFromNow()
        playStartsForTest?.add("song $from")
        if (NativeEngine.isAvailable) {
            playSongFrom(from, countInBars)
            return
        }
    }
    partLoopRow = -1
    // CS-9 is « ▶ cette partie »'s alone: the general ▶ (Remix, Rythme…) with « ⟳ Partie » on still loops the scene.
    val wholeRow = partPlayAsked
    partPlayAsked = false
    if (_loopPart.value && wholeRow) {
        val row = longPartRow()
        if (row >= 0) {
            playStartsForTest?.add("part ${project.value.scene} row $row")
            if (NativeEngine.isAvailable) {
                partLoopRow = row
                playSongFrom(row, countInBars)
                return
            }
        }
    }
    if (!listensToSong) playStartsForTest?.add("part ${project.value.scene}")
    heardScene = project.value.scene
    // The scene on its own: song curves hold the value they have where it first plays.
    if (NativeEngine.isAvailable) applySongCurves(project.value, project.value.scene)
    toggleTransport(countInBars, songStep = aloneSongStep())
}

/**
 * « ▶ cette partie » (tour 5, chantier 4, Benjamin's 2B): the part open, looped (« ⟳ Partie » on). Looping it (or no
 * song: the part is all that plays), a touch stops; the song playing, the part open takes over and loops.
 */
internal fun RhythmViewModel.togglePartBody() {
    if (_transport.value.playing) {
        // Tour 5, moyens M2: during a take (notes or microphone) it stops, as « ▶ le morceau » does (both show ■).
        val takeOn = _recording.value || _audioRecording.value != null
        if (takeOn || _loopPart.value || project.value.song.isEmpty()) togglePlay() else setLoopPart(true)
        return
    }
    setLoopPart(true)
    partPlayAsked = true
    try { togglePlay() } finally { partPlayAsked = false }
}

/**
 * Before a microphone take, a part touched and still waiting for its bar line is shown (C18-rythme-400): the take stops the
 * music anyway, and its track, or the part it is sung over, is chosen on the part it will really record.
 */
private fun RhythmViewModel.stopOnPartPicked() {
    if (_audioRecording.value != null || _sessionUi.value.pending == null || !_transport.value.playing) return
    if (_recording.value) stopRecordingTake()
    if (_transport.value.playing) togglePlay()
}

/** The top bar's ● on the microphone: the track its take goes on (null: said why). */
internal fun RhythmViewModel.trackForMicTake(): Int? {
    stopOnPartPicked()
    return micTakeTrack()
}

/** « Refaire mes. [fromBar]-[toBar] » of the take on track [id]. */
internal fun RhythmViewModel.redoBarsOfTake(id: Int, fromBar: Int, toBar: Int) {
    if (refusedPassage(id)) return
    stopOnPartPicked()
    recordPunch(id, fromBar, toBar)
}
