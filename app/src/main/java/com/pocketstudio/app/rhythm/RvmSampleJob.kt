package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.LiveTempo
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Background job of the pads. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Runs [work] off the main thread and puts the sound it makes on the selected drum pad,
 * or on live pad [live] (looping every [beats] beats, or as long as the sound lasts).
 */
internal fun RhythmViewModel.sampleJob(
    busy: String?, live: Int? = null, beats: Int? = null, cancellable: Boolean = false, liveTempo: LiveTempo? = null,
    lane: Int = _transport.value.selectedPad, done: () -> Unit = {},
    /** Where the sound goes on the drum pad (null: it becomes the pad's own sound). */
    place: ((Project, PadSample) -> Project)? = null,
    work: suspend () -> Pair<PadSample, PadSamples.Prepared>,
) {
    if (busy != null) _sampleTask.value = SampleTask.Busy(busy, cancellable)
    // The one that can be cancelled is the song recorded onto the pad ([cancelResample]).
    val job = viewModelScope.launch {
        try {
            val (sample, prepared) = withContext(Dispatchers.IO) { work() }
            padSamples.register(prepared)
            if (live != null) {
                val seconds = prepared.info.seconds
                val bpm = liveTempo?.let { tempoOfPlaced(sample.file, seconds, it.known, it.oneShot) } ?: 0.0
                val before = project.value
                // T18-13, V2-144: the pad stays a « Coup »: played as it is, the sound does not give its tempo to the project.
                val lead = if (before.live.at(live)?.oneShot == true) null else com.pocketstudio.model.AutoTempo.leadFor(before, sample.name, bpm)
                val follows = bpm > 0.0 && com.pocketstudio.model.AutoTempo.canFit(bpm, lead?.bpm ?: before.tempoBpm)
                val clip = when {
                    follows -> LiveClip(sample.file, sample.name, LivePads.beatsFor(seconds, bpm, before.beatsPerBar), bpm = bpm)
                    liveTempo?.shot == true -> LiveClip(sample.file, sample.name, 1, oneShot = true)
                    else -> LiveClip(sample.file, sample.name, beats ?: LivePads.beatsFor(seconds, before.tempoBpm, before.beatsPerBar))
                }.sanitized()
                session.edit { p -> (lead?.let { com.pocketstudio.model.AutoTempo.led(p, it) } ?: p).let { q -> q.copy(live = q.live.withAt(live, clip.onPadOf(q.live.at(live)))) } }
                if (lead != null) tempoLed(lead, before.tempoBpm)
                pushLive()
                _sampleTask.value = SampleTask.Idle
                return@launch
            }
            session.edit { p ->
                place?.invoke(p, sample) ?: p.copy(
                    // C18-rythme-399: the pad's new sound keeps its choke group (the closed hat still cuts the open one).
                    drums = p.drums.withSample(lane, sample.copy(choke = p.drums.lanes[lane].sample?.choke ?: sample.choke)),
                )
            }
            pushPads()
            _sampleTask.value = SampleTask.Idle
            if (NativeEngine.isAvailable) NativeEngine.triggerPad(lane, if (place != null) 1f else 0.9f)
            done()
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: OutOfMemoryError) {
            recorder = null
            AppLog.add("Son du pad : mémoire insuffisante")
            failedPlacing(tr("Pas assez de mémoire pour ce son : essaie plus court."), live)
        } catch (e: Throwable) {
            // Audit ultra round 2, zone 1, n° 1: any failure (an engine that cannot take the sound too) is said and
            // ends here: the coroutine never dies with the pad left « busy » for good and nothing said.
            recorder = null
            AppLog.add("Son du pad : échec (${e.message ?: e.javaClass.simpleName})")
            failedPlacing(failedWords(e), live)
        }
    }
    if (cancellable) resampleJob = job
}

/** The file's name as the phone shows it; for plain file links, the last part of the path. */
internal fun RhythmViewModel.displayName(app: Application, uri: Uri): String? = runCatching {
    app.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
        if (c.moveToFirst()) c.getString(0) else null
    }
}.getOrNull() ?: uri.lastPathSegment
