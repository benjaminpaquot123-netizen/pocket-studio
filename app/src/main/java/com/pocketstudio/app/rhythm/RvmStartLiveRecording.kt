package com.pocketstudio.app.rhythm

import com.pocketstudio.app.audio.MicRecorder
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.i18n.tr

// Record a sound for a live pad. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Lot 4a: records the microphone until [stopRecording] (or 30 s) onto live pad [pad], its loop length fitted to the tempo. */
internal fun RhythmViewModel.startLiveRecordingBody(pad: Int) {
    if (pad !in 0 until LivePads.MAX) return
    if (_sampleTask.value != SampleTask.Idle && _sampleTask.value !is SampleTask.Failed) return
    val rec = MicRecorder().also { recorder = it }
    _sampleTask.value = SampleTask.Recording(0f, 0f)
    AppLog.add("Pad live ${pad + 1} : enregistrement micro")
    sampleJob(null, live = pad) {
        val pcm = rec.record { sec -> _sampleTask.value = SampleTask.Recording(sec, rec.level) }
        recorder = null
        if (pcm.frames < 480 || PadSamples.isSilent(pcm)) throw UserMessage(tr("Rien n'a été entendu : rapproche-toi du micro et réessaie."))
        padSamples.add(pcm.withoutTail(), "Micro ${java.time.LocalTime.now().withNano(0)}")  // French, shown translated (DefaultNames)
    }
}
