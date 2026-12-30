package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.heardEnd
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.remixEndBars
import com.pocketstudio.model.remixOverrunSeconds
import com.pocketstudio.model.remixSteps
import com.pocketstudio.model.sceneSteps
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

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
        // V1-037: however the song comes to end in time (the Structure, the tempo, « Annuler »), the message goes.
        viewModelScope.launch {
            project.first { p -> _notice.value != said || remixPastEnd(p) <= 0 }
            if (_notice.value == said) dropPastEndNotice()
        }
    }
}

internal fun RhythmViewModel.setRemixStartBarBody(bar: Int) {
    editRemix("remix-start") { it.copy(startBar = bar.coerceIn(0, it.lastStartBar(remixSecondsNow()))) }
    dropPastEndNotice()
}

/**
 * C18-remix-17: the last bar of the song that still has something to play, the song [seconds] long (or as long as its
 * last piece, once cut); any bar when its length or its tempo is not known.
 */
internal fun Remix.lastStartBar(seconds: Double): Int {
    val rate = OfflineExport.SAMPLE_RATE
    val bar = barFrames(rate)
    if (bar <= 0 || seconds <= 0) return Remix.MAX_START_BAR
    val end = heardEnd(seconds).takeIf { it > 0 } ?: seconds
    val left = Math.round(end * rate) - Math.round(firstBeat * rate)
    return ((left - 1).coerceAtLeast(0) / bar).toInt().coerceAtMost(Remix.MAX_START_BAR)
}

/** V1-037: « La chanson dépasse… » goes once the song ends in time. */
internal fun RhythmViewModel.dropPastEndNotice() {
    if (_notice.value != null && _notice.value == _noticeLengthen.value && remixPastEnd() <= 0) dismissNotice()
}
