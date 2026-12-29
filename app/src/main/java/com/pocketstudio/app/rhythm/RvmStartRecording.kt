package com.pocketstudio.app.rhythm

import com.pocketstudio.app.audio.MicRecorder
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.model.i18n.tr

// Record a sound for a drum pad. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Records the microphone until [stopRecording] (or 30 s) and puts it on the selected pad. */
internal fun RhythmViewModel.startRecordingBody() {
    if (_sampleTask.value != SampleTask.Idle && _sampleTask.value !is SampleTask.Failed) return
    val rec = MicRecorder().also { recorder = it }
    _sampleTask.value = SampleTask.Recording(0f, 0f)
    sampleJob(null) {
        val pcm = rec.record { sec -> _sampleTask.value = SampleTask.Recording(sec, rec.level) }
        recorder = null
        if (pcm.frames < 480 || PadSamples.isSilent(pcm)) throw UserMessage(tr("Rien n'a été entendu : rapproche-toi du micro et réessaie."))
        AppLog.add("Enregistrement micro : ${"%.1f".format(pcm.seconds)} s")
        padSamples.add(pcm.withoutTail(), "Micro ${java.time.LocalTime.now().withNano(0)}")  // French, shown translated (DefaultNames)
    }
}
