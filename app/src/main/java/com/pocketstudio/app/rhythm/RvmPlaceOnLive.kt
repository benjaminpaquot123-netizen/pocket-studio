package com.pocketstudio.app.rhythm

import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.flow.first

// Put a sound on the live pads. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** On the first free live pad, its length in beats fitted to the tempo. */
internal fun RhythmViewModel.placeOnLiveBody(pcm: Pcm, name: String) {
    if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return
    val pad = project.value.live.clips.indexOfFirst { it == null }
    if (pad < 0) {
        _sampleTask.value = SampleTask.Failed(tr("Les 16 pads live sont pris : vides-en un dans Live › Pads."))
        return
    }
    if (project.value.live.size <= pad) setLiveSize(LivePads.SIZES.first { it > pad })
    sampleJob(tr("Pose du son sur le pad live %d…", pad + 1), live = pad) { padSamples.add(pcm, name) }
}
