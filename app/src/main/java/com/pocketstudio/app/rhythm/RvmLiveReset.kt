package com.pocketstudio.app.rhythm

import com.pocketstudio.model.AutoTarget

// Reset of the live effects. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * « Tout remettre »: every live effect back at rest now (one command to the engine: the whole
 * mix's, the returns, the tracks' kills and choppers, the 303 back to its saved settings),
 * locks let go; written into a take as it is heard.
 */
internal fun RhythmViewModel.liveResetAllBody() {
    settleDropIfPassed()
    // A Drop still waiting is cancelled (the engine's reset drops it too): nothing more happens
    // on its bar line, and a take has everything at rest from now rather than from there.
    dropAt?.let { at ->
        dropAt = null
        dropWatch?.cancel()
        dropWatch = null
        performance?.dropCancelled(at, takePosition())
    }
    livePressLine.clear()
    liveBackToRest(null, releaseHolds = true)
    livePerformance(AutoTarget.LIVE_RESET_ALL, 1f)
    livePerformance(AutoTarget.LIVE_RESET_ALL, 0f)
    _liveChops.value.toList().forEach { liveTrackChop(it, false) }
    _liveAcid.value.keys.toList().forEach { resetLiveAcid(it) }
    publishLiveFx(dropArmed = false)
}
