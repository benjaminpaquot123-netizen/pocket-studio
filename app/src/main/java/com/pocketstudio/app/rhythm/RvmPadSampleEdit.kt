package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.i18n.tr

// Edit the sound of a pad. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Changes the selected pad's sound settings; the same [key] in a quick burst is one undo step. */
internal fun RhythmViewModel.editPadSampleBody(key: String?, transform: (PadSample) -> PadSample) = editPadSampleOf(_transport.value.selectedPad, key, transform)

/** As [editPadSample], for pad [lane]. */
internal fun RhythmViewModel.editPadSampleOfBody(lane: Int, key: String?, transform: (PadSample) -> PadSample) {
    if (lane !in 0 until DrumPattern.PAD_COUNT) return
    val current = project.value.drums.lanes[lane].sample ?: return
    session.edit(key?.let { "pad-$lane-$it" }) { p -> p.copy(drums = p.drums.withSample(lane, transform(current))) }
    val updated = project.value.drums.lanes[lane].sample ?: return
    if (updated.fitBeats > 0 || current.fitBeats > 0) pushPads()
    else if (NativeEngine.isAvailable) NativeEngine.setPadParams(lane, updated.engineParams())
}

internal fun RhythmViewModel.failedWords(e: Throwable): String = when (e) {
    is UserMessage -> e.message!!
    // Fix 2, n° 3: the sound could not be written (a full phone, most likely), in plain words.
    is java.io.IOException -> tr("Le son n'a pas pu être rangé sur le téléphone : il manque peut-être de la place.")
    else -> tr("Ça n'a pas marché : %s", e.message ?: e.javaClass.simpleName)
}
