package com.pocketstudio.app.rhythm

import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.audio.finishOrRelease
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.track
import com.pocketstudio.model.withAudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

// Frozen tracks. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * « Geler la piste »: track [id] rendered offline over the whole song (its strip alone: its
 * effects, sends and curves, not the master's) onto a new audio track; its notes stay, silent in
 * the song (the CPU of its sound is saved). One undo step; « Dégeler » brings it back.
 */
internal fun RhythmViewModel.freezeTrackBody(id: Int) {
    val p = project.value
    if (com.pocketstudio.model.Freeze.isFrozen(p, id) || p.instrumentTracks.none { it.id == id }) return
    if (_freezing.value != null) {
        _notice.value = tr("Gel en cours…")
        return
    }
    if (p.song.isEmpty()) {
        _notice.value = tr("Pour geler une piste, il faut un morceau : ajoute tes parties dans Structure.")
        return
    }
    if (p.audioTracks.size >= AudioTrack.MAX) {
        _notice.value = tr("Les huit pistes audio sont prises : libères-en une pour geler cette piste.")
        return
    }
    val frames = songFrames(p)
    val seconds = frames.toDouble() / OfflineExport.SAMPLE_RATE
    if (!com.pocketstudio.model.Freeze.fits(seconds)) {
        _notice.value = tr("Morceau trop long pour geler une piste (%d minutes au plus).", com.pocketstudio.model.Freeze.MAX_SECONDS / 60)
        return
    }
    // Past two minutes, rendered straight to mono (the stereo never held in full: memory).
    val mono = com.pocketstudio.model.Freeze.mono(seconds)
    if (!NativeEngine.isAvailable) {
        _notice.value = tr("Le moteur audio n'a pas démarré : ferme l'appli puis rouvre-la.")
        return
    }
    val name = "❄ " + com.pocketstudio.model.DefaultNames.shown(p.track(id).name)
    // What belongs to the whole mix stays on the mix, where the frozen sound plays: its general volume, its
    // curves (fades, the silence before a Drop) and the live effects drawn over the song (C18-rythme-438, 439).
    val rendered = p.copy(mixer = p.mixer.copy(masterDb = 0f), automation = p.automation.filterNot { it.target.isOfTheWholeMix })
    val life = trackLives.of(TrackLives.instrument(id))
    _freezing.value = id
    audioJob(tr("Gel de la piste…"), always = true) {
        try {
            // Its multizone instrument still being read: the frozen sound would be the synth stand-in.
            awaitSoundsLoaded()
            val job = finishOrRelease(Dispatchers.IO, OfflineExport::close) { OfflineExport() }!!
            val data = try {
                describe(job, rendered, song = true, soloChannel = InstrumentTrack.mixerChannel(id), limited = false, masterFx = false)
                withContext(Dispatchers.Default) {
                    if (mono) job.renderToArrayMono(frames, OfflineExport.SAMPLE_RATE.toLong()) else job.renderToArray(frames, OfflineExport.SAMPLE_RATE.toLong())
                }
            } finally {
                withContext(NonCancellable + Dispatchers.Main) { job.close() }
            }
            if (data.isEmpty()) throw UserMessage(tr("Le rendu a été interrompu."))
            // Like an audio track's file: mono past two minutes (half the memory).
            val pcm = Pcm(data, if (mono) 1 else 2, OfflineExport.SAMPLE_RATE)
            val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, name) }
            // C18-rythme-466: another track may bear its number now: the frozen sound never goes on it.
            if (!stillThere(TrackLives.instrument(id), life)) {
                prepared.native.close()
                throw UserMessage(tr("La piste a été supprimée entre-temps : rien n'a changé."))
            }
            padSamples.register(prepared)
            val heard = sceneHeard()
            val songBefore = project.value
            val signature = com.pocketstudio.model.Freeze.signature(p, id)
            session.edit { q ->
                com.pocketstudio.model.Freeze.frozen(q, id, sample.file, pcm.seconds, name)?.let { r ->
                    r.withAudioTrack(r.audioTracks.first { it.frozenFrom == id }.copy(frozenSignature = signature))
                } ?: q
            }
            pushMixer()
            followPlaybackAfterHistory(heard, songBefore)
            if (com.pocketstudio.model.Freeze.isFrozen(project.value, id)) {
                _done.value = tr("Fait : piste gelée (%s)", name)
                AppLog.add("Piste gelée : $name, ${"%.1f".format(pcm.seconds)} s")
            } else {
                // The song or the last free audio track went away during the render: said, never silent.
                pruneSounds()
                throw UserMessage(
                    if (project.value.song.isEmpty()) tr("Pour geler une piste, il faut un morceau : ajoute tes parties dans Structure.")
                    else tr("Les huit pistes audio sont prises : libères-en une pour geler cette piste."),
                )
            }
        } finally {
            _freezing.value = null
        }
    }
}

/** Curves heard on the whole mix: the master's own, and the live effects over it (the reverb's and echo's returns belong to the tracks that feed them). */
private val AutoTarget.isOfTheWholeMix: Boolean get() = isMasterVolume || when (kind) {
    AutoTarget.VOLUME, AutoTarget.PAN, AutoTarget.SEND, AutoTarget.INSERT_PARAM, AutoTarget.MACRO -> ch == Mixer.MASTER
    AutoTarget.LIVE -> param != AutoTarget.LIVE_REVERB_RETURN && param != AutoTarget.LIVE_ECHO_RETURN
    else -> false
}

/** Audio track [id] holds a frozen sound: a passage sung into it would be lost at « Dégeler ». Refused, and said, before the microphone opens (C18-rythme-327). */
internal fun RhythmViewModel.refusedPassage(id: Int): Boolean {
    val from = project.value.audioTracks.firstOrNull { it.id == id }?.frozenFrom ?: return false
    return refusedFrozen(from, tr("Piste gelée : « Dégeler » pour refaire un passage."))
}

/** « Dégeler »: the frozen sound's audio track goes, the notes play again. One undo step. */
internal fun RhythmViewModel.unfreezeTrackBody(id: Int) {
    val p = project.value
    if (!com.pocketstudio.model.Freeze.isFrozen(p, id)) return
    val heard = sceneHeard()
    session.edit { com.pocketstudio.model.Freeze.unfrozen(it, id) }
    pushMixer()
    followPlaybackAfterHistory(heard, p)
    _done.value = tr("Fait : piste dégelée (%s)", com.pocketstudio.model.DefaultNames.shown(p.track(id).name))
}
