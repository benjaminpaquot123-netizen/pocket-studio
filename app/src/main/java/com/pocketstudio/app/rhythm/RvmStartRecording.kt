package com.pocketstudio.app.rhythm

import com.pocketstudio.app.audio.MicRecorder
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import androidx.lifecycle.viewModelScope
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Record a sound for a drum pad. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** The seconds counted before a pad's microphone listens. */
private const val COUNT_IN = 3

/**
 * Counts [COUNT_IN] seconds (V1-197: « Annuler » gives up), then records the microphone until [stopRecording]
 * (or 30 s) and puts it on the pad selected at the touch, said with « Annuler ».
 */
internal fun RhythmViewModel.startRecordingBody() {
    if (_sampleTask.value != SampleTask.Idle && _sampleTask.value !is SampleTask.Failed) return
    val lane = _transport.value.selectedPad
    fun count(n: Int) { _sampleTask.value = SampleTask.Busy(tr("La prise commence dans %d…", n), cancellable = true) }
    count(COUNT_IN)
    resampleJob = viewModelScope.launch {
        for (n in COUNT_IN downTo 1) {
            count(n)
            delay(1_000)
            // The app left while it counts (Home, a call): the microphone never opens behind another app.
            if (!visible) {
                _sampleTask.value = SampleTask.Idle
                return@launch
            }
        }
        recordOnto(lane)
    }
}

private fun RhythmViewModel.recordOnto(lane: Int) {
    val rec = MicRecorder().also { recorder = it }
    _sampleTask.value = SampleTask.Recording(0f, 0f)
    val said = { saidDone(tr("Ta prise est sur le pad %d.", lane + 1)) }
    sampleJob(null, lane = lane, done = said) {
        val pcm = rec.record { sec -> _sampleTask.value = SampleTask.Recording(sec, rec.level) }
        recorder = null
        if (pcm.frames < 480 || PadSamples.isSilent(pcm)) throw UserMessage(tr("Rien n'a été entendu : rapproche-toi du micro et réessaie."))
        AppLog.add("Enregistrement micro : ${"%.1f".format(pcm.seconds)} s")
        padSamples.add(pcm.withoutTail(), "Micro ${java.time.LocalTime.now().withNano(0)}")  // French, shown translated (DefaultNames)
    }
}

/** The « Micro » of live pad [pad]. */
internal fun RhythmViewModel.recordOntoLivePad(pad: Int) = startLiveRecording(pad)
