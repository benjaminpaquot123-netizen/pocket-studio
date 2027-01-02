package com.pocketstudio.app.rhythm

import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.audio.finishOrRelease
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Song turned into a sound. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Resampling: renders [bars] bars of the whole song (as heard, metronome off) and puts the
 * result on the selected pad, like recording the master output.
 */
internal fun RhythmViewModel.resampleSongBody(bars: Int) {
    if (!NativeEngine.isAvailable || _sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return
    fun length(p: Project) = OfflineExport.framesFor(bars, p.tempoBpm, p.beatsPerBar)
        .takeIf { it <= AudioDecoder.MAX_SECONDS * OfflineExport.SAMPLE_RATE }
    val tooLong = tr("Trop long à ce tempo : choisis moins de mesures.")
    if (length(project.value) == null) {
        _sampleTask.value = SampleTask.Failed(tooLong)
        return
    }
    val busy = tr("Enregistrement du morceau…")
    resampleCancelled = false
    sampleJob(busy, cancellable = true) {
        // C18-rythme-441: as an export, the instruments in first (no stand-in captured).
        // The project as it is then: its tempo may have changed meanwhile, and the length goes with it.
        val p = withContext(Dispatchers.Main) {
            awaitSoundsLoaded()
            project.value
        }
        val frames = length(p) ?: throw UserMessage(tooLong)
        // A private engine costs tens of milliseconds to build: here, off the main thread (this
        // work runs on IO); described on the main thread, like every other command.
        val job = finishOrRelease(Dispatchers.IO, OfflineExport::close) { OfflineExport() }!!
        val data = try {
            withContext(Dispatchers.Main) {
                // As the export of the same loop (C18-rythme-440): out of the song, its curves held where the part first plays.
                describe(job, p, song = false, soloChannel = null)
                resampling = job
            }
            kotlinx.coroutines.coroutineScope {
                val poll = launch {
                    while (!resampleCancelled) {
                        _sampleTask.value = SampleTask.Busy("$busy ${com.pocketstudio.model.i18n.percent((job.progress * 100).roundToInt())}", cancellable = true)
                        kotlinx.coroutines.delay(100)
                    }
                }
                try {
                    job.renderToArray(frames, 0)
                } finally {
                    poll.cancel()
                }
            }
        } finally {
            // Native instruments share reference counts: free them on the main thread only.
            withContext(kotlinx.coroutines.NonCancellable + Dispatchers.Main) {
                resampling = null
                job.close()
            }
        }
        if (resampleCancelled) throw kotlinx.coroutines.CancellationException("annulé")
        if (data.isEmpty()) throw UserMessage(tr("Le rendu a été interrompu."))
        AppLog.add("Rééchantillonnage : $bars mesures à ${p.tempoBpm.toInt()} BPM")
        padSamples.add(Pcm(data, 2, OfflineExport.SAMPLE_RATE), if (bars > 1) "Morceau $bars mesures" else "Morceau 1 mesure")  // shown translated (DefaultNames)
    }
}

/** « Annuler » while the song is recorded onto the pad: nothing is written. */
internal fun RhythmViewModel.cancelResampleBody() {
    if (resampleJob?.isActive != true) return
    resampleCancelled = true
    resampling?.cancel()
    resampleJob?.cancel()
    _sampleTask.value = SampleTask.Idle
}
