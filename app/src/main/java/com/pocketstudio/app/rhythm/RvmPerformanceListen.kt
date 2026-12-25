package com.pocketstudio.app.rhythm

// Listen to the live take. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * « Écouter »: the song from the take's first part. Lot 6, U20 (seat G b #38: « plus aucune trace de la prise à
 * l'écran »): its line (« Perf gardée », « Partager », « Annuler ») stays while it plays; ✕ takes it away.
 */
internal fun RhythmViewModel.listenPerformanceBody() {
    val done = _take.value as? com.pocketstudio.app.live.TakeUi.Done ?: return
    if (_transport.value.playing) toggleTransport()
    loopPartOff()  // the song was asked for (C18-rythme-373)
    playSongFrom(done.firstPart.coerceIn(0, (project.value.song.size - 1).coerceAtLeast(0)))
}
