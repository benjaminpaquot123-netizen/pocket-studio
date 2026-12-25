package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.VOICE_LABEL
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.VOICE_STEM
import com.pocketstudio.app.rhythm.RhythmViewModel.RemixCut
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.RemixVoice
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Voice split. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * « Découper la voix en phrases »: each sung phrase from the remix start (the voice's silences
 * part them) on a free pad, up to 8, with a short fade on each end. One undo step. The kick
 * and the pads the beat plays are never covered.
 */
internal fun RhythmViewModel.splitVoiceBody() {
    val source = stems ?: return
    if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return
    val p = project.value
    val free = RemixVoice.freePads(p)
    if (free.isEmpty()) {
        _sampleTask.value = SampleTask.Failed(
            if (simpleMode()) tr("Pads 9 à 16 tous pris : dans Rythme, vide un de ces pads (son et coups, partout).")
            else tr("Pads 9 à 16 tous pris : dans Batterie, vide un de ces pads (son et coups, partout)."),
        )
        return
    }
    val from = p.remix.startFrame(OfflineExport.SAMPLE_RATE).coerceAtLeast(0L)
    val left = source.frames - from
    if (left <= 0) {
        _sampleTask.value = SampleTask.Failed(tr("Ce passage est après la fin du morceau."))
        return
    }
    _remixCut.value = null
    _sampleTask.value = SampleTask.Busy(tr("Découpe de la voix en phrases…"))
    val first = RemixVoice.cutName(p, VOICE_LABEL).substringAfterLast(' ').toIntOrNull() ?: 1
    viewModelScope.launch {
        try {
            val made = withContext(Dispatchers.IO) {
                // The voice's loudness every 10 ms, from the remix start.
                val slice = OfflineExport.SAMPLE_RATE / 100
                val all = source.peaks(VOICE_STEM, (source.frames / slice).toInt().coerceIn(1, 200_000))
                val perSlice = source.frames.toDouble() / all.size
                val skip = (from / perSlice).toInt().coerceIn(0, all.size)
                val peaks = all.copyOfRange(skip, all.size)
                val found = RemixVoice.phrases(
                    peaks, minGapSlices = 35, minSlices = 30, padBefore = 3, padAfter = 12, max = minOf(8, free.size),
                )
                found.mapIndexed { k, (a, b) ->
                    val start = Math.round((skip + a) * perSlice)
                    val count = minOf(Math.round((b - a) * perSlice), AudioDecoder.MAX_SECONDS.toLong() * OfflineExport.SAMPLE_RATE)
                    val audio = source.extract(VOICE_STEM, start, count)
                    val (sample, prepared) = padSamples.add(Pcm(audio, 2, OfflineExport.SAMPLE_RATE), "$VOICE_LABEL ${first + k}")
                    Triple(free[k], sample.copy(attack = RemixVoice.CUT_ATTACK, release = RemixVoice.CUT_RELEASE), prepared)
                }
            }
            if (made.isEmpty()) {
                _sampleTask.value = SampleTask.Failed(tr("Aucune phrase chantée trouvée après le trait vert."))
                return@launch
            }
            made.forEach { padSamples.register(it.third) }
            session.edit { q -> q.copy(drums = made.fold(q.drums) { d, (lane, sample, _) -> d.withSample(lane, sample) }) }
            pushPads()
            _sampleTask.value = SampleTask.Idle
            selectPad(made.first().first)
            val pads = made.map { it.first + 1 }
            AppLog.add("Remix : ${made.size} phrases de la voix sur les pads $pads")
            _remixCut.value = RemixCut(
                made.first().first,
                if (simpleMode()) {
                    if (made.size == 1) tr("1 phrase sur le pad %s. Pose-la dans Rythme, sur la partie de ton choix.", pads.joinToString(", "))
                    else tr("Tes phrases sont sur les pads %s. Pose-les dans Rythme, sur la partie de ton choix.", pads.joinToString(", "))
                } else trCount(made.size, "1 phrase sur le pad %2\$s. Pose-la dans Batterie, sur la partie de ton choix.", "%1\$d phrases sur les pads %2\$s. Pose-les dans Batterie, sur la partie de ton choix.", made.size, pads.joinToString(", ")),
            )
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            AppLog.add("Remix : découpe en phrases impossible (${e.message})")
            _sampleTask.value = SampleTask.Failed(tr("Ça n'a pas marché : %s", e.message ?: e.javaClass.simpleName))
        }
    }
}

// --- Step 5d: « Piocher dans la chanson » (the song's stems as material of the project) -------

/** Stereo floats to mono. */
internal fun RhythmViewModel.monoOf(stereo: FloatArray) = FloatArray(stereo.size / 2) { (stereo[it * 2] + stereo[it * 2 + 1]) * 0.5f }
