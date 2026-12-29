package com.pocketstudio.app.rhythm

import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.i18n.tr

// Put a sound on a drum pad. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

// --- Generated sounds (text to sound): placed like an imported file -------------------------

/** On the selected drum pad (it plays once placed). */
/** False when another sound is still being placed or recorded (nothing done). */
internal fun RhythmViewModel.placeOnPadBody(pcm: Pcm, name: String, oneShot: Boolean): Boolean {
    if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return false
    // A library one-shot loses its silent tail; a loop or a phrase keeps its length.
    val lane = _transport.value.selectedPad
    val own = nameOfItsOwn(name, lane)
    // T17-44: said once it is there, with the sound it took the place of.
    val replaced = padName(project.value, lane)
    val said = { saidDone(tr("« %1\$s » est sur le pad %2\$d, à la place de « %3\$s ».", com.pocketstudio.model.DefaultNames.shownOnPad(own), lane + 1, replaced)) }
    sampleJob(tr("Pose du son sur le pad %d…", lane + 1), lane = lane, done = said) { padSamples.add(if (oneShot) pcm.withoutTail() else pcm, own) }
    return true
}
