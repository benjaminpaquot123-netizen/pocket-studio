package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.STEM_LABELS
import com.pocketstudio.app.rhythm.RhythmViewModel.RemixCut
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// A piece of the song in the live grid. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** [bars] bars of one stem onto the first empty live pad: switch the parts on and off in time. */
internal fun RhythmViewModel.stemToLiveBody(stem: Int, bars: Int) {
    if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return
    _remixCut.value = null  // the answer about the sound sent before
    val source = songStems() ?: return whenSongRead { stemToLiveBody(stem, bars) }
    val pad = project.value.live.clips.indexOfFirst { it == null }
    if (pad < 0) {
        _sampleTask.value = SampleTask.Failed(tr("Les 16 pads live sont pris : vides-en un dans Live › Pads."))
        return
    }
    val r = project.value.remix
    val count = r.barFrames(OfflineExport.SAMPLE_RATE, project.value.beatsPerBar) * bars
    if (count <= 0) return
    if (count > AudioDecoder.MAX_SECONDS * OfflineExport.SAMPLE_RATE) {
        _sampleTask.value = SampleTask.Failed(tr("Trop long pour un pad : choisis moins de mesures."))
        return
    }
    val label = tr(STEM_LABELS.getOrElse(stem) { "Piste" })
    // C18-remix-96: the grid grows with the sound that lands on it ([putOnLivePad]), so one « Annuler » takes both back.
    _sampleTask.value = SampleTask.Busy(tr("%1\$s vers le pad %2\$s…", label, com.pocketstudio.app.padlive.padName(pad)), false)
    viewModelScope.launch {
        try {
            val audio = withContext(Dispatchers.IO) { source.extract(stem, r.startFrame(OfflineExport.SAMPLE_RATE), count) }
            if (audio.isEmpty()) throw UserMessage(tr("Ce passage est après la fin du morceau."))
            // C18-remix-94: the way of the stem board, so the loop follows the project's tempo wherever it is sent from.
            stemBoardHost.putOnLivePad(
                Pcm(audio, 2, OfflineExport.SAMPLE_RATE),
                DefaultNames.stemPad(STEM_LABELS.getOrElse(stem) { "Piste" }, r.name),  // French, shown translated
                pad, r.songBpm,
            )
            // V2-051: said on the Remix page too, beside the button touched.
            project.value.live.at(pad)?.let {
                _remixCut.value = RemixCut(-1, tr("« %1\$s » est sur le pad %2\$s.", DefaultNames.shownSample(it.name), com.pocketstudio.app.padlive.padName(pad)), live = pad)
            }
            _sampleTask.value = SampleTask.Idle
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: OutOfMemoryError) {
            AppLog.add("Son du pad live : mémoire insuffisante")
            failedPlacing(tr("Pas assez de mémoire pour ce son : essaie plus court."), pad)
        } catch (e: Throwable) {
            AppLog.add("Son du pad live : échec (${e.message ?: e.javaClass.simpleName})")
            failedPlacing(failedWords(e), pad)
        }
    }
}
