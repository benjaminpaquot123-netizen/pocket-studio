package com.pocketstudio.app.rhythm

import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.audio.finishOrRelease
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.InstrumentTrack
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
    if (com.pocketstudio.model.Freeze.isFrozen(p, id) || p.instrumentTracks.none { it.id == id } || _freezing.value != null) return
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
    if (!NativeEngine.isAvailable) return
    val name = "❄ " + com.pocketstudio.model.DefaultNames.shown(p.track(id).name)
    // The whole mix's volume (fades, the silence before a Drop) is the master's: it stays on the mix.
    val rendered = p.copy(automation = p.automation.filterNot { it.target.isMasterVolume })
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
            }
        } finally {
            _freezing.value = null
        }
    }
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
