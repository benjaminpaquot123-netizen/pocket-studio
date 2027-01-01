package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.Metrics
import com.pocketstudio.app.audio.finishOrRelease
import com.pocketstudio.app.playback.PlaybackService
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MAX_AUDIO_SECONDS
import com.pocketstudio.app.rhythm.RhythmViewModel.MadeForTake
import com.pocketstudio.app.rhythm.RhythmViewModel.TakePlan
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.PunchIn
import com.pocketstudio.model.TakeAnchor
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.micTrackFor
import com.pocketstudio.model.partAt
import com.pocketstudio.model.removeAudioTrack
import com.pocketstudio.model.songBars
import com.pocketstudio.model.songStepOf
import com.pocketstudio.model.takeStart
import com.pocketstudio.model.track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Record an audio track. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * The audio track the top bar's ● records the microphone on (see [micTrackFor]): the one
 * recorded on last when this take is a retake of the same passage (or it is empty), else an
 * empty one, else a new « Voix » track. It never replaces another passage's take: with four
 * tracks holding takes, it says so and records nothing (null).
 */
internal fun RhythmViewModel.micTakeTrackBody(): Int? {
    // A track made for an earlier take is no longer this take's own (C01 review).
    trackMadeForTake = null
    val p = project.value
    p.micTrackFor(lastRecordTrack, takeAnchor(p, currentRecordTarget()), p.scene)?.let { return it }
    val next = p.addAudioTrack(com.pocketstudio.model.voiceName(p)) ?: run {
        _notice.value = tr("Les huit pistes audio ont déjà une prise : touche « Nouvelle prise » sur celle à refaire.")
        return null
    }
    session.edit { next }
    pushMixer()
    val id = next.audioTracks.first { t -> p.audioTracks.none { it.id == t.id } }.id
    trackMadeForTake = MadeForTake(id, session.undoDepth, project.value)
    return id
}

/** Lot A, SONS-77: the microphone refused for the ● take: the track made for it goes. */
internal fun RhythmViewModel.micTakeRefusedBody() = dropTrackMadeForTake()

/**
 * SONS-77: a take cancelled takes away the track made for it, while still empty. Its undo
 * step goes with it when it is still the last one, else it comes off as a step of its own.
 */
internal fun RhythmViewModel.dropTrackMadeForTake(made: MadeForTake? = trackMadeForTake) {
    if (made == null) return
    if (trackMadeForTake == made) trackMadeForTake = null
    // Never under a take recording on it now (a second ● while the first is still being written).
    if (_audioRecording.value?.track == made.id) return
    val track = project.value.audioTracks.firstOrNull { it.id == made.id } ?: return
    if (track.clip != null) return
    if (session.undoDepth == made.depth && project.value == made.after) stepBack()
    else session.edit { it.removeAudioTrack(made.id) }
    trackLives.removed(TrackLives.audio(made.id))
    if (lastRecordTrack == made.id) lastRecordTrack = -1
    pushAudio()
    pushMixer()
    pushAutomation()
}

/** The target the next take uses now (the flow may not have caught up yet). */
internal fun RhythmViewModel.currentRecordTarget(): RecordTarget = _recordChoice.value ?: defaultRecordTarget(project.value)

internal fun RhythmViewModel.setRecordTargetBody(target: RecordTarget) {
    _recordChoice.value = target
}

/** Where a take is anchored for [target] (the song from its part, or the scene shown). */
internal fun RhythmViewModel.takeAnchor(p: Project, target: RecordTarget): TakeAnchor {
    val songPart = if (target.song && p.song.isNotEmpty()) target.fromPart.coerceIn(0, p.song.lastIndex) else -1
    return if (songPart >= 0) TakeAnchor(song = true, from = p.songStepOf(songPart)) else TakeAnchor()
}

/**
 * « Refaire mes. [fromBar]-[toBar] » on audio track [id]: the song starts from the part holding
 * the bar before (a clip's part: from its start), after the count-in, the take records and stops by itself after bar [toBar]; only
 * those bars of the take replace the clip's (crossfaded), the whole take before is kept in the
 * take picker. Bars of the song for a song clip, of the part otherwise (from 1).
 */
internal fun RhythmViewModel.recordPunchBody(id: Int, fromBar: Int, toBar: Int) {
    val p = project.value
    val clip = p.audioTracks.firstOrNull { it.id == id }?.clip ?: return
    if (toBar < fromBar || fromBar < 1 || clip.tempoDiffers(p.tempoBpm)) return
    if (_audioRecording.value != null) return
    val spb = p.stepsPerBar
    // C18-remix-111: while the song plays, another part only comes on at the next bar: stopped first.
    if (NativeEngine.isAvailable) {
        if (_recording.value) stopRecordingTake()
        if (_transport.value.playing) togglePlay()
    }
    // Read again once stopped: the engine may just have changed part, the screens follow it only now (S-02-2).
    val now = project.value
    val again = now.audioTracks.firstOrNull { it.id == id }?.clip ?: return
    if (!again.song) again.scene?.takeIf { it != now.scene && it in now.allScenes.indices }?.let { selectScene(it) }
    recordAudio(id, PunchIn(again, (fromBar - 1) * spb, toBar * spb))
}

/**
 * Records the microphone onto audio track [id]: the scene shown (or the whole song, see
 * [recordTarget]) starts after the count-in and the take begins exactly on its first step.
 * The track's own clip is silent meanwhile. [stopAudioRecording] ends it.
 */
internal fun RhythmViewModel.recordAudioBody(id: Int) = recordAudio(id, null)

internal fun RhythmViewModel.recordAudio(id: Int, punch: PunchIn?) {
    if (_audioRecording.value != null) return
    // Audit ultra round 1 (n° 29): never a silent « Enregistrer »: why, and what to do.
    if (!NativeEngine.isAvailable) {
        // The voice's track stays (made, the microphone asked for on it): the take starts once the engine is back.
        _notice.value = tr("Le moteur audio n'a pas démarré : ferme l'appli puis rouvre-la.")
        return
    }
    if (_recording.value) stopRecordingTake()
    if (_transport.value.playing) togglePlay()
    val p = project.value
    val target = currentRecordTarget()
    // A punch-in starts with the part holding the bar before its first one (a song clip), or the part from its start.
    val songPart = when {
        punch != null && punch.clip.song && p.song.isNotEmpty() -> p.partAt((punch.from - p.stepsPerBar).coerceAtLeast(0)).coerceAtLeast(0)
        punch != null -> -1
        target.song && p.song.isNotEmpty() -> target.fromPart.coerceIn(0, p.song.lastIndex)
        else -> -1
    }
    val anchor = if (songPart >= 0) TakeAnchor(song = true, from = p.songStepOf(songPart)) else TakeAnchor()
    val previous = p.audioTracks.firstOrNull { it.id == id }?.clip
    lastRecordTrack = id
    // A punch keeps the whole take from where it began (only its bars are used): nothing cut.
    val start = if (punch != null) anchor.from else p.takeStart(previous, anchor, p.scene)
    takePlan = TakePlan(id, anchor, start, p.tempoBpm, p.stepsPerBar, previous?.file, scene = if (anchor.song) null else p.scene, punch = punch, songPart = songPart, songSize = p.song.size)
    _audioRecording.value = AudioRecordingUi(id, waiting = true, song = songPart >= 0)
    // C18-rythme-42: this take's own mark: another one may have started on the same track meanwhile.
    val mine = Any()
    takeToken = mine
    viewModelScope.launch {
        // Opening the microphone can take up to a second: never on the main thread.
        // No longer than a track can loop at this tempo (64 bars): the rest would never play.
        // A song take may last the whole song (up to the longest take).
        val bars = if (songPart >= 0) maxOf(64, p.songBars - p.songStepOf(songPart) / p.stepsPerBar) else 64
        // S-13-4: counted at the tempo heard, which may change in the count-in: the microphone opens for the longest take, the loop below ends this one.
        fun room() = minOf(MAX_AUDIO_SECONDS, (bars * p.stepsPerBar * 15.0 / project.value.tempoBpm).toInt() + 1)
        var seconds = 0
        // A microphone opened while the project closes is closed again, not left armed.
        // Two beats of the count-in kept in front of the take: a word sung ahead of the « 1 »
        // (03 M1). A punch keeps only its own bars.
        val preroll = if (punch == null) prerollFrames(p.tempoBpm) else 0
        // A microphone that throws (its stream closed under it) is one that did not open: said, never a take stuck « waiting ».
        val handle = try {
            finishOrRelease(Dispatchers.IO, { h: Long -> TakeVault.app.discard(h) }) {
                NativeEngine.micStart(onStart = true, seconds = MAX_AUDIO_SECONDS, prerollFrames = preroll)
            } ?: 0L
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            AppLog.add("Micro : ouverture impossible (${e.javaClass.simpleName}: ${e.message})")
            0L
        }
        if (takeToken !== mine) {  // cancelled meanwhile (another take may already wait on this track)
            TakeVault.app.discard(handle)
            return@launch
        }
        if (handle == 0L) {
            _audioRecording.value = null
            takeToken = null
            takePlan = null
            // Lot A, SONS-77: the take never started: the empty track made for it goes.
            dropTrackMadeForTake()
            AppLog.add("Micro : la prise n'a pas pu commencer")
            _notice.value = tr("Le micro n'a pas pu être ouvert. Vérifie l'autorisation du micro et qu'aucune autre appli ne l'utilise.")
            return@launch
        }
        TakeVault.app.opened(handle)
        recordHandle = handle
        takePreroll = preroll
        // The output the take is heard on now (a headset unplugged later must not change it).
        takeLatencyMs = Metrics.recordLatencyMs()
        if (punch != null) {
            // A punch-in: the take is heard up to the first bar sung again, as in a studio (03 M4).
            NativeEngine.recordMuteAt(id, punch.from, punch.clip.song)
        } else {
            // The previous take of this track stays silent (no double voice, nothing in the microphone).
            takeMuted = id
            NativeEngine.setAudioOn(id, false)
        }
        monitorOn = false
        updateMonitor(id)
        // The microphone needs at least a bar to start on time (and to keep what is sung before the « 1 »).
        val countIn = com.pocketstudio.app.settings.SettingsStore.state.value.recordCountIn.coerceAtLeast(1)
        if (songPart >= 0) {
            recordingSong = true
            playSongFrom(songPart, countIn)
        } else {
            val at = playedClock()
            _transport.value = _transport.value.copy(playing = true)
            playedClockChanged(true, at)
            heardScene = project.value.scene
            // The scene on its own: song curves and song clips wait for the song.
            enginePlay(countIn, aloneSongStep())
            PlaybackService.start(getApplication())
        }
        AppLog.add("Prise audio sur la piste ${id + 1}" + if (songPart >= 0) " (morceau, partie ${songPart + 1})" else "")
        recordPoll = launch {
            while (true) {
                val st = NativeEngine.micStatus(handle)
                val ui = _audioRecording.value ?: break
                // Headphones unplugged (or the choice changed): the voice in the headphones follows.
                updateMonitor(id)
                val waiting = st[0] < 0.5f
                // The beats of count-in left, as the editors' takes show them (03 M6).
                val pos = if (waiting) NativeEngine.playPosition() else 0.0
                val beatsLeft = if (waiting && pos < 0) kotlin.math.ceil(-pos / 4.0).toInt().coerceAtLeast(1) else 0
                _audioRecording.value = ui.copy(waiting = waiting, seconds = st[1] / OfflineExport.SAMPLE_RATE.toFloat(), level = st[2], beatsLeft = beatsLeft)
                // A punch-in ends by itself a beat after its last bar.
                val punchEnd = punch?.let { (it.until - anchor.from + 4) * 15.0 / p.tempoBpm * OfflineExport.SAMPLE_RATE }
                if (punchEnd != null && st[0] > 0.5f && st[1] >= punchEnd) {
                    stopAudioRecording()
                    break
                }
                // Sung already, never shorter than it was: a tempo sped up cuts nothing.
                seconds = if (waiting) room() else maxOf(seconds, room())
                // Full (or the transport stopped): the take ends by itself, its last bar whole.
                if (st[0] > 1.5f || (!waiting && st[1] >= seconds * OfflineExport.SAMPLE_RATE.toFloat())) {
                    endTake(full = seconds.takeIf { st[1] >= (seconds - 1) * OfflineExport.SAMPLE_RATE.toFloat() })
                    break
                }
                kotlinx.coroutines.delay(50)
            }
        }
    }
}

/** What [TakeVault] needs to place take [handle] (also when the screen is gone). */
internal fun RhythmViewModel.takeRequest(handle: Long, waiting: Boolean): TakeVault.Request {
    val plan = takePlan ?: (_audioRecording.value?.track ?: 0).let { id ->
        TakePlan(id, TakeAnchor(), 0, project.value.tempoBpm, project.value.stepsPerBar, project.value.audioTracks.firstOrNull { it.id == id }?.clip?.file, project.value.scene)
    }
    val sixteenth = 15.0 / plan.bpm * OfflineExport.SAMPLE_RATE
    val start = (plan.start + plan.movedIn(project.value)).coerceAtLeast(0)
    return TakeVault.Request(
        handle = handle,
        projectFolder = store.folder(projectId),
        track = plan.track,
        // Saved in French, shown in the interface's language (DefaultNames).
        name = "Prise " + java.text.SimpleDateFormat("HH:mm", java.util.Locale.FRANCE).format(java.util.Date()),
        bpm = plan.bpm,
        song = plan.anchor.song,
        start = start,
        // What the microphone hears lags what was played by the round trip (speaker → micro).
        latencyFrames = (takeLatencyMs / 1000.0 * OfflineExport.SAMPLE_RATE).toInt(),
        // A retake that keeps a later start: what was sung before it is cut.
        cutFrames = Math.round((plan.start - plan.anchor.from) * sixteenth).toInt(),
        waiting = waiting,
        // C18-remix-110: the clip as it is now (its sound normalised, another take chosen while singing).
        replaces = project.value.audioTracks.firstOrNull { it.id == plan.track }?.let { it.clip?.file } ?: plan.replaces,
        scene = plan.scene,
        prerollFrames = takePreroll,
        // Sung ahead of the « 1 »: a song take from its anchor may start up to two beats
        // earlier. A scene clip cannot (before its scene's first step is the previous pass).
        leadInSteps = if (plan.punch == null && plan.anchor.song && plan.start == plan.anchor.from) minOf(com.pocketstudio.model.LEAD_IN_STEPS, start) else 0,
        punch = plan.punch,
    )
}

/** Frames of count-in kept in front of a take at [bpm]: two beats (at most 4 s). */
internal fun RhythmViewModel.prerollFrames(bpm: Double): Int =
    (2 * 60.0 / bpm.coerceAtLeast(30.0) * OfflineExport.SAMPLE_RATE).toInt().coerceAtMost(4 * OfflineExport.SAMPLE_RATE)

/**
 * « M'entendre dans le casque » (03 G1): during a take on track [id], the voice comes back in
 * wired headphones (or USB), through the track's effects. Never on the speaker (it would
 * howl) nor in Bluetooth (far too late to sing with).
 */
internal fun RhythmViewModel.updateMonitor(id: Int) {
    // Revue neuve (MOYEN 4): the engine cut the voice when its output reopened (the headphones
    // unplugged, the speaker now): on again only if the outputs, read again, still say headphones.
    if (monitorOn && NativeEngine.monitorTrack() == -1) {
        monitorOn = false
        com.pocketstudio.app.audio.Headphones.refresh()
    }
    val wanted = com.pocketstudio.app.settings.SettingsStore.state.value.monitorVoice &&
        com.pocketstudio.app.audio.Headphones.state.value == com.pocketstudio.app.audio.Listening.Wired
    if (wanted == monitorOn) return
    monitorOn = wanted
    NativeEngine.setMonitor(if (wanted) id else -1)
}

internal fun RhythmViewModel.stopMonitor() {
    if (!monitorOn) return
    monitorOn = false
    NativeEngine.setMonitor(-1)
}

/** Ends the take: the song stops and the recording becomes the track's clip (Annuler possible). */
internal fun RhythmViewModel.stopAudioRecordingBody() = endTake(full = null)

/** Before another project opens (or a song is shared): a take in progress is stopped and kept on its track. */
internal suspend fun RhythmViewModel.keepTakeBody() {
    if (_audioRecording.value != null) stopAudioRecording()
    takeJob?.join()
}

/** Leaves the take without keeping it. */
internal fun RhythmViewModel.cancelAudioRecordingBody() {
    val handle = recordHandle
    recordHandle = 0L
    recordPoll?.cancel()
    _audioRecording.value = null
    takeToken = null
    recordingSong = false
    val punched = takePlan?.punch != null
    takePlan = null
    stopMonitor()
    if (_transport.value.playing) togglePlay()
    endTakeMute()
    TakeVault.app.discard(handle)
    // Revue neuve (MOYEN 3): the clip the punch silenced sounds again (after the take's end).
    if (punched) pushAudio()
    dropTrackMadeForTake()
}
