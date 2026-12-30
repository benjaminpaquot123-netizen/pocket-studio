package com.pocketstudio.app.rhythm

import android.app.Application
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.audio.finishOrRelease
import com.pocketstudio.app.instruments.InstrumentLibrary
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.ExportHold
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.engine.SoundFont
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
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
        _notice.value = noSongToFreeze()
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
    // S-66-6: one « ❄ », however many the name already has (each one doubled the time a name takes to be translated).
    val name = SNOWFLAKE + com.pocketstudio.model.DefaultNames.shown(p.track(id).name.withoutSnowflakes())
    // What belongs to the whole mix stays on the mix, where the frozen sound plays: its general volume, its
    // curves (fades, the silence before a Drop) and the live effects drawn over the song (C18-rythme-438, 439).
    val rendered = p.copy(mixer = p.mixer.copy(masterDb = 0f), automation = p.automation.filterNot { it.target.isOfTheWholeMix })
    // S-74-7: what the frozen sound is made of, as it is rendered: a kick moved or a part made longer meanwhile makes it stale.
    val signature = com.pocketstudio.model.Freeze.signature(p, id)
    val context = com.pocketstudio.model.Freeze.context(p, id)
    val life = trackLives.of(TrackLives.instrument(id))
    _freezing.value = id
    audioJob(tr("Gel de la piste…"), always = true) {
        try {
            // Its multizone instrument still being read: the frozen sound would be the synth stand-in.
            // S-81-3: nor the track's next instrument, when another is chosen meanwhile: the one it had stays in memory.
            suspend fun render(tail: Long): FloatArray {
                val job = finishOrRelease(Dispatchers.IO, OfflineExport::close) { OfflineExport() }!!
                return try {
                    // Right before the render takes them: nothing can close them in between.
                    openBanksOf(p, id)
                    describe(job, rendered, song = true, soloChannel = InstrumentTrack.mixerChannel(id), limited = false, masterFx = false)
                    withContext(Dispatchers.Default) {
                        if (mono) job.renderToArrayMono(frames, tail) else job.renderToArray(frames, tail)
                    }
                } finally {
                    withContext(NonCancellable + Dispatchers.Main) { job.close() }
                }
            }
            // S-86-8: past a minute, eight seconds of nothing are not kept: rendered again without them, the first sound
            // let go before (both at once would run a phone out of memory).
            val whole = holdingSounds(p) {
                render(FREEZE_TAIL).takeUnless { com.pocketstudio.model.Freeze.endsWithinASecond(it, frames, if (mono) 1 else 2, OfflineExport.SAMPLE_RATE) }
                    ?: render(OfflineExport.SAMPLE_RATE.toLong())
            }
            if (whole.isEmpty()) throw UserMessage(tr("Le rendu a été interrompu."))
            // S-86-8: the last note rings to its end; the silence after it is not kept.
            val data = withContext(Dispatchers.Default) { com.pocketstudio.model.Freeze.withoutSilence(whole, frames, if (mono) 1 else 2, OfflineExport.SAMPLE_RATE) }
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
            session.edit { q ->
                com.pocketstudio.model.Freeze.frozen(q, id, sample.file, pcm.seconds, name)?.let { r ->
                    r.withAudioTrack(r.audioTracks.first { it.frozenFrom == id }.copy(frozenSignature = signature, frozenContext = context))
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
                    if (project.value.song.isEmpty()) noSongToFreeze()
                    else tr("Les huit pistes audio sont prises : libères-en une pour geler cette piste."),
                )
            }
        } finally {
            _freezing.value = null
        }
    }
}

private const val SNOWFLAKE = "❄ "

/** The longest end of a last note rendered after the song. */
private const val FREEZE_TAIL = com.pocketstudio.model.Freeze.MAX_TAIL_SECONDS.toLong() * OfflineExport.SAMPLE_RATE

private fun String.withoutSnowflakes(): String = trimStart { it == '❄' || it == ' ' }

/** S-16-1: the Mode simple has no « Structure »: its song area is « Mon morceau ». */
private fun RhythmViewModel.noSongToFreeze(): String =
    if (simpleMode()) tr("Le morceau est vide : ajoute des parties dans « Mon morceau ».")
    else tr("Pour geler une piste, il faut un morceau : ajoute tes parties dans Structure.")

/**
 * Every sound read, then [render], with the instruments and sounds [p] has kept in memory until it is over, whatever
 * the project plays by then. An export begun meanwhile keeps its own hold, and gives everything back itself.
 */
private suspend fun <T> RhythmViewModel.holdingSounds(p: Project, render: suspend () -> T): T {
    val hold = ExportHold(p)
    if (exportHold == null) exportHold = hold
    try {
        awaitSoundsLoaded()
        // An export over during the wait took the hold away with its own.
        if (exportHold == null) {
            exportHold = hold
            awaitSoundsLoaded()
        }
        return render()
    } finally {
        if (exportHold === hold) afterRender()
        releaseUnusedFonts()
    }
}

/** The SoundFont banks track [id] of [p] plays, opened again when the track left them while the freeze waited. */
private suspend fun RhythmViewModel.openBanksOf(p: Project, id: Int) {
    val app = getApplication<Application>()
    val track = p.track(id)
    val banks = (listOf(track.instrument) + track.layers.map { it.sound.instrument }).mapNotNull { it?.bankId }.distinct()
    for (bank in banks.filter { it !in fonts }.map { InstrumentLibrary.bank(it) }) {
        if (!InstrumentLibrary.isInstalled(app, bank) || InstrumentLibrary.memoryShortfall(app, bank) != null) continue
        val font = finishOrRelease(Dispatchers.IO, SoundFont::close) { SoundFont.load(InstrumentLibrary.file(app, bank)) } ?: continue
        if (fonts.containsKey(bank.id)) font.close() else fonts[bank.id] = font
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
