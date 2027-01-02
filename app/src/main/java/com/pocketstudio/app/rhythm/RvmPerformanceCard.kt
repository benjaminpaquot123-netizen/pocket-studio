package com.pocketstudio.app.rhythm

import com.pocketstudio.model.i18n.tr

// End of the live take: leave, close. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Leaving the Live page, or the full-screen live pads opened from Morceau: a take never goes on
 * unseen behind another page. Armed, it is cancelled; recording, it ends and is written (the
 * song before it kept as a version), and said, since its « Morceau écrit » line goes with the
 * page. Nothing the page set stays on ([leaveLive]).
 */
internal fun RhythmViewModel.leaveLiveEndingTakeBody() {
    padLive.played.endForCut()  // the take of what is played on the pads as well (C18-live-119)
    if (performanceTaking) {
        togglePerformance()
        if (_take.value is com.pocketstudio.app.live.TakeUi.Done && _notice.value == null) {
            _notice.value = tr("Prise terminée : le morceau est écrit (↶ pour l'annuler).")
        }
    }
    leaveLive()
    dismissPerformance()
}

/** The « Morceau écrit » line goes. */
internal fun RhythmViewModel.dismissPerformanceBody() {
    if (_take.value is com.pocketstudio.app.live.TakeUi.Done) _take.value = com.pocketstudio.app.live.TakeUi.Ready
}
