package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Put a sound on the live pads. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** On the first free live pad, its length in beats fitted to the tempo. */
internal fun RhythmViewModel.placeOnLiveBody(pcm: Pcm, name: String) {
    if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return
    val pad = project.value.live.clips.indexOfFirst { it == null }
    if (pad < 0) {
        _sampleTask.value = SampleTask.Failed(tr("Les 16 pads live sont pris : vides-en un dans Live › Pads."))
        return
    }
    if (project.value.live.size <= pad) {
        placeOnGrownLive(pcm, name, pad)
        return
    }
    sampleJob(tr("Pose du son sur le pad %s…", com.pocketstudio.app.padlive.padName(pad)), live = pad) { padSamples.add(pcm, name) }
}

/**
 * C18-rythme-277: the grid is full, a bigger one opens for the sound. Grid and sound land together, in one undo step
 * (the grid used to grow first, in a step of its own, and stayed bigger when the sound failed). Otherwise as [sampleJob].
 */
private fun RhythmViewModel.placeOnGrownLive(pcm: Pcm, name: String, pad: Int) {
    _sampleTask.value = SampleTask.Busy(tr("Pose du son sur le pad %s…", com.pocketstudio.app.padlive.padName(pad)), false)
    viewModelScope.launch {
        try {
            val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, name) }
            padSamples.register(prepared)
            session.edit { p ->
                val clip = LiveClip(sample.file, sample.name, LivePads.beatsFor(prepared.info.seconds, p.tempoBpm, p.beatsPerBar)).sanitized()
                val grown = p.live.copy(size = maxOf(p.live.size, LivePads.SIZES.first { it > pad }))
                p.copy(live = grown.withAt(pad, clip.onPadOf(grown.at(pad))))
            }
            pushLive()
            _sampleTask.value = SampleTask.Idle
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: OutOfMemoryError) {
            AppLog.add("Son du pad : mémoire insuffisante")
            failedPlacing(tr("Pas assez de mémoire pour ce son : essaie plus court."), pad)
        } catch (e: Throwable) {
            AppLog.add("Son du pad : échec (${e.message ?: e.javaClass.simpleName})")
            failedPlacing(failedWords(e), pad)
        }
    }
}
