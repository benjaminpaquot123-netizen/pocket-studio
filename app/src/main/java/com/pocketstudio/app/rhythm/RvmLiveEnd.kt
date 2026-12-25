package com.pocketstudio.app.rhythm

import com.pocketstudio.app.live.LiveFxUi
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MASTER
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.hasPoints
import kotlinx.coroutines.flow.map

// Live gestures let go. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Let go of [packed] in the engine unless something else still holds it (a finger, the Live page, a take). */
internal fun RhythmViewModel.releaseHold(packed: Int) {
    if (!liveEngine || packed in liveHeld || packed in takeHeld || heldSettings.any { it.pack() == packed }) return
    engineHold(packed, false)
}

/** The take ended: what it held goes back to its lanes. */
internal fun RhythmViewModel.releaseTakeHolds() {
    val held = takeHeld.toList()
    takeHeld.clear()
    held.forEach(this::releaseHold)
}

/** Stop: the grid, the mutes and the gestures of the Live page end; the project's sound comes back. */
internal fun RhythmViewModel.endLiveGestures() {
    endPerformanceOnStop()
    _liveGrid.value = null
    _liveClock.value = -1
    stagedFrom.fill(null)
    _liveMuted.value = emptySet()
    _liveAcid.value = emptyMap()
    // The whole-mix effects and the track choppers at rest (also where song curves left them).
    val curves = project.value.automation.filter { it.hasPoints }.map { it.target.kind }.toSet()
    if (liveEngine) {
        val held = liveHeld.toList()
        liveHeld.clear()
        held.forEach(this::releaseHold)
        // Always (it is cheap): one command, every live effect at rest, the kills, freeze and
        // throws of the buses too, and a Drop still waiting (the engine also settles it on Stop).
        enginePerformance(com.pocketstudio.model.LiveFxSettings.ENGINE_RESET_ALL, 1f)
        enginePerformance(com.pocketstudio.model.LiveFxSettings.ENGINE_RESET_ALL, 0f)
        AutoTarget.LIVE_GESTURES.forEach { enginePerformance(it, AutoTarget.liveRest(it)) }
        for (bus in 0..1) engineBusReturn(bus, 1f)
        if (AutoTarget.MACRO in curves || _liveChops.value.isNotEmpty()) {
            for (ch in Mixer.TRACK_STRIPS) if (ch != MASTER) engineMacro(ch, AutoTarget.MACRO_CHOP, 0f)
        }
    }
    liveHeld.clear()
    livePerf.indices.forEach { livePerf[it] = AutoTarget.liveRest(it) }
    livePressLine.clear()
    dropWatch?.cancel()
    dropAt = null
    _liveFx.value = LiveFxUi()
    _liveChops.value = emptySet()
    if (_liveReturns.value.any { it != 0.5f }) _liveReturns.value = listOf(0.5f, 0.5f)
}
