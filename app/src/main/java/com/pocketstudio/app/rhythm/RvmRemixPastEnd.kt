package com.pocketstudio.app.rhythm

import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.remixEndBars
import com.pocketstudio.model.remixOverrunSeconds
import com.pocketstudio.model.remixSteps
import com.pocketstudio.model.sceneSteps

// Start bar of the song, and the message past its end. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Tour 6, seat B a (A6): seconds of the remix's song heard past the project's end: its song's, or, when it has none
 * (a loop, the song kept as a store of sounds), the loop's; 0 when it ends in time or is not heard.
 */
internal fun RhythmViewModel.remixPastEnd(p: Project = project.value): Int {
    p.remixOverrunSeconds().let { if (it > 0) return it }
    val seconds = remixSecondsNow(p)
    if (p.song.isNotEmpty() || p.tempoBpm <= 0 || p.remixEndBars(seconds) == 0) return 0
    val over = p.remix.atStep.toLong() + p.remixSteps(seconds) - p.sceneSteps(p.scene)
    return if (over > 1) kotlin.math.ceil(over * 15.0 / p.tempoBpm - 1e-6).toInt().coerceAtLeast(1) else 0
}

/** Lot 6, R4 / tour 6 A6: « sa fin sera coupée », with « Allonger le morceau » in the same window. */
internal fun RhythmViewModel.sayRemixPastEnd() {
    remixPastEnd().takeIf { it > 0 }?.let {
        val clock = com.pocketstudio.app.export.shareClock(it)
        // Fresh review (grave): a loop lets the song ring on (nothing is cut): said as such, the offer the same.
        val said = if (project.value.song.isEmpty()) tr("La chanson dure %s de plus que ta boucle : elle continue de jouer pendant que la boucle se répète.", clock)
        else tr("La chanson dépasse la fin du morceau de %s : sa fin sera coupée.", clock)
        _notice.value = said
        _noticeLengthen.value = said
    }
}

internal fun RhythmViewModel.setRemixStartBarBody(bar: Int) = editRemix("remix-start") { it.copy(startBar = bar.coerceIn(0, Remix.MAX_START_BAR)) }
