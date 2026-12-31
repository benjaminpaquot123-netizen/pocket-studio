package com.pocketstudio.app.rhythm

import com.pocketstudio.app.audio.MicRecorder
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.LiveTempo
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.i18n.tr

// Record a sound for a live pad. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Lot 4a: records the microphone until [stopRecording] (or 30 s) onto live pad [pad], played once. */
internal fun RhythmViewModel.startLiveRecordingBody(pad: Int) {
    if (pad !in 0 until LivePads.MAX) return
    if (_sampleTask.value != SampleTask.Idle && _sampleTask.value !is SampleTask.Failed) return
    val rec = MicRecorder().also { recorder = it }
    _sampleTask.value = SampleTask.Recording(0f, 0f)
    AppLog.add("Pad live ${pad + 1} : enregistrement micro")
    // V1-080: a voice plays once (« En boucle » is the pad's own choice, on a length fitted to the tempo as ever).
    sampleJob(null, live = pad, liveTempo = LiveTempo(0.0, oneShot = true, shot = true)) {
        val pcm = rec.record { sec -> _sampleTask.value = SampleTask.Recording(sec, rec.level) }
        recorder = null
        if (pcm.frames < 480 || PadSamples.isSilent(pcm)) throw UserMessage(tr("Rien n'a été entendu : rapproche-toi du micro et réessaie."))
        padSamples.add(pcm.withoutTail(), "Micro ${java.time.LocalTime.now().withNano(0)}")  // French, shown translated (DefaultNames)
    }
    onceOnLivePad(pad) { clip ->
        val seconds = padSamples.info.value[clip.file]?.seconds ?: return@onceOnLivePad
        session.editQuietly { p ->
            val on = p.live.at(pad)?.takeIf { it.file == clip.file } ?: return@editQuietly p
            p.copy(live = p.live.withAt(pad, on.copy(beats = LivePads.beatsFor(seconds, p.tempoBpm, p.beatsPerBar))))
        }
        pushLive()
    }
}
