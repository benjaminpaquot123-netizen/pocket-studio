package com.pocketstudio.app.rhythm

import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.model.Macros
import com.pocketstudio.model.i18n.tr
import java.util.WeakHashMap
import kotlin.math.abs

// Reset of the live effects. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * « Tout remettre »: every live effect back at rest now (one command to the engine: the whole
 * mix's, the returns, the tracks' kills and choppers, the 303 back to its saved settings),
 * locks let go; written into a take as it is heard.
 */
internal fun RhythmViewModel.liveResetAllBody() {
    liveEffectsToRest()
    val apart = tracksSetApart()
    // S-47b-1: said once for the same settings, and again only when they have moved.
    if (apart == adviceSaidFor[this]) return
    adviceSaidFor[this] = apart
    if (apart.isNotEmpty()) _notice.value = tr("Les effets du Live sont remis. Les réglages des pistes (Égaliseur, Brillant, Espace) restent : ils sont dans Mix.")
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
    forgetPressesWaiting()
    livePressLine.clear()
    liveBackToRest(null, releaseHolds = true)
    livePerformance(AutoTarget.LIVE_RESET_ALL, 1f)
    livePerformance(AutoTarget.LIVE_RESET_ALL, 0f)
    _liveChops.value.toList().forEach { liveTrackChop(it, false) }
    _liveAcid.value.keys.toList().forEach { resetLiveAcid(it) }
    publishLiveFx(dropArmed = false)
}

/**
 * C18-live-12: what still waits for its line of the grid was never heard, and the engine's reset drops it:
 * the take forgets it, and there is no let-go to write for it.
 */
private fun RhythmViewModel.forgetPressesWaiting() {
    if (!_transport.value.playing) return
    val now = takePositionNow()
    fun waits(target: AutoTarget): Boolean {
        val line = livePressLine[target.pack()]?.takeIf { now < it } ?: return false
        performance?.forget(target, line)
        return true
    }
    for (param in AutoTarget.LIVE_GESTURES) if (waits(AutoTarget.live(param))) livePerf[param] = AutoTarget.liveRest(param)
    val kills = _liveFx.value.trackKills.mapValues { (ch, bands) ->
        bands.filterNot { waits(AutoTarget.macro(ch, AutoTarget.MACRO_KILL_LOW + it)) }.toSet()
    }.filterValues { it.isNotEmpty() }
    _liveFx.value = _liveFx.value.copy(trackKills = kills)
    // Pressed and let go at once, a riser or a throw waits too.
    val beat = if (liveGridSteps > 0) 4 else 0
    val waiting = listOf(AutoTarget.LIVE_RISER to project.value.stepsPerBar, AutoTarget.LIVE_DOWNLIFTER to project.value.stepsPerBar,
        AutoTarget.LIVE_THROW_REVERB to beat, AutoTarget.LIVE_THROW_ECHO to beat)
    for ((param, grid) in waiting) gesturePosition(grid).let { if (it > now) performance?.forget(AutoTarget.live(param), it) }
}

/** A track has an equaliser, a knob or a send of its own: « Tout remettre » leaves them (V1-113). */
private fun RhythmViewModel.tracksSetApart(): List<Any> = project.value.mixer.channels.flatMapIndexed { ch, c ->
    val eq = c.inserts.filter { it.effect == EffectType.PARAM_EQ && !it.bypass && !it.flatEq() }.map { it.params }
    val sends = c.sends.takeIf { s -> s.any { it > 0f } }
    val macros = c.macros.takeIf { m -> m.withIndex().any { (i, v) -> v != (Macros.DEFAULTS.getOrNull(i) ?: 0f) } }
    if (eq.isEmpty() && sends == null && macros == null) emptyList() else listOf(listOf(ch, eq, sends, macros))
}

/** An equaliser that changes nothing: no gain and no low cut. */
private fun Insert.flatEq(): Boolean = abs((params.getOrNull(1) ?: 0.5f) - 0.5f) < 0.005f && (params.getOrNull(3) ?: 0f) < 0.01f

/** The settings [liveResetAllBody] last gave its advice for, per open project (main thread only). */
private val adviceSaidFor = WeakHashMap<RhythmViewModel, List<Any>>()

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
