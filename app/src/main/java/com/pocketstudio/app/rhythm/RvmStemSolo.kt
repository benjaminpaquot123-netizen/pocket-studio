package com.pocketstudio.app.rhythm

// Volume, mute and solo of the stems. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.setStemVolumeBody(stem: Int, v: Float) = editRemix("stem-$stem-vol") { it.withStem(stem) { s -> s.copy(volume = v) } }

// Muted and alone at once means nothing (Benjamin, 2026-11-04): lighting one puts the other out.
internal fun RhythmViewModel.toggleStemMuteBody(stem: Int) {
    val before = remixPastEnd()
    editRemix(null) { it.withStem(stem) { s -> s.copy(mute = !s.mute, solo = s.solo && s.mute) } }
    // Tour 6, seat B a (A6): the song heard again past the project's end (a 1-bar loop) is said, with the offer to lengthen.
    if (before <= 0) sayRemixPastEnd()
}

internal fun RhythmViewModel.toggleStemSoloBody(stem: Int) {
    val before = remixPastEnd()
    editRemix(null) { it.withStem(stem) { s -> s.copy(solo = !s.solo, mute = s.mute && s.solo) } }
    // C18-rythme-193: the headphones bring the song back too.
    if (before <= 0) sayRemixPastEnd()
}
