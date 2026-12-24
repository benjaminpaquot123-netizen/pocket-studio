package com.pocketstudio.app.rhythm

import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Macros
import com.pocketstudio.model.i18n.tr

// Reset of the live effects. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * « Tout remettre »: every live effect back at rest now (one command to the engine: the whole
 * mix's, the returns, the tracks' kills and choppers, the 303 back to its saved settings),
 * locks let go; written into a take as it is heard.
 */
internal fun RhythmViewModel.liveResetAllBody() {
    liveEffectsToRest()
    if (tracksSetApart()) _notice.value = tr("Les effets du Live sont remis. Les réglages des pistes (Égaliseur, Brillant, Espace) restent : ils sont dans Mix.")
}

/** The reset itself, without a word: « Tout remettre » and « Tout couper ». */
internal fun RhythmViewModel.liveEffectsToRest() {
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

/** A track has an equaliser, a knob or a send of its own: « Tout remettre » leaves them (V1-113). */
private fun RhythmViewModel.tracksSetApart(): Boolean = project.value.mixer.channels.any { c ->
    c.inserts.any { it.effect == EffectType.PARAM_EQ } || c.sends.any { it > 0f } ||
        c.macros.withIndex().any { (i, v) -> v != (Macros.DEFAULTS.getOrNull(i) ?: 0f) }
}

/** Leaving the page would put back something left on, cut (M) or moved (the 303): said by [RhythmViewModel.leaveLive] (V1-057). */
internal fun RhythmViewModel.liveLeftOn(): Boolean {
    settleDropIfPassed()
    val fx = _liveFx.value
    val acid = project.value.acid.sound.values()
    return fx.locks.isNotEmpty() || _liveMuted.value.isNotEmpty() || _liveAcid.value.any { (param, v) -> v != acid[param] } || fx.trackKills.any { it.value.isNotEmpty() } || _liveChops.value.isNotEmpty() ||
        (0..1).any { _liveReturns.value[it] != 0.5f } ||
        AutoTarget.LIVE_GESTURES.any { !AutoTarget.isTrigger(it) && livePerf[it] != AutoTarget.liveRest(it) }
}

/** A padlock asked on an effect that is silent (the Drop refused it, or it just ended): none (C18-live-27). The filter is its two knobs. */
internal fun RhythmViewModel.lockWouldBeMute(param: Int): Boolean {
    if (param !in AutoTarget.LIVE_GESTURES) return false
    settleDropIfPassed()
    val pair = if (param == AutoTarget.LIVE_FILTER || param == AutoTarget.LIVE_RESONANCE) listOf(AutoTarget.LIVE_FILTER, AutoTarget.LIVE_RESONANCE) else listOf(param)
    return pair.all { livePerf[it] == AutoTarget.liveRest(it) }
}
