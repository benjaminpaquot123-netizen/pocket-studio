package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MASTER
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.LiveDivision
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project

// Live effects. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.enginePerformance(param: Int, v: Float) {
    liveCommandsForTest?.add("perf $param $v")
    if (NativeEngine.isAvailable) NativeEngine.setPerformance(param, v)
}

internal fun RhythmViewModel.engineHold(packed: Int, on: Boolean) {
    liveCommandsForTest?.add("hold $packed $on")
    if (NativeEngine.isAvailable) NativeEngine.setAutomationHold(packed, on)
}

internal fun RhythmViewModel.engineMacro(ch: Int, macro: Int, v: Float) {
    liveCommandsForTest?.add("macro $ch $macro $v")
    if (NativeEngine.isAvailable) NativeEngine.setMacro(ch, macro, v)
}

internal fun RhythmViewModel.engineBusReturn(bus: Int, gain: Float) {
    liveCommandsForTest?.add("return $bus $gain")
    if (NativeEngine.isAvailable) NativeEngine.setBusReturn(bus, gain)
}

internal fun RhythmViewModel.publishLiveFx(dropArmed: Boolean = _liveFx.value.dropArmed) {
    val values = AutoTarget.LIVE_GESTURES.filter { livePerf[it] != AutoTarget.liveRest(it) }.associateWith { livePerf[it] }
    _liveFx.value = _liveFx.value.copy(values = values, dropArmed = dropArmed)
}

/**
 * Where the engine starts a gesture of the whole-mix effects (sixteenths since play): the next
 * line of [gridSteps] after what it has rendered, as it waits for it (a take writes the gesture
 * there, so the song plays it where it was heard); with no grid, where it was heard.
 */
internal fun RhythmViewModel.gesturePosition(gridSteps: Int): Double {
    if (gridSteps <= 0 || !_transport.value.playing) return takePosition()
    val rendered = if (NativeEngine.isAvailable) NativeEngine.transportPosition() else takeClockForTest.toDouble()
    return com.pocketstudio.model.nextGridLine(rendered, gridSteps)
}

/**
 * The whole-mix effects of the Live page ([AutoTarget.LIVE_GESTURES]: DJ filter, Répéter,
 * Freinage, Hachoir, Rembobinage, À l'envers, Demi-tempo, Sortie en écho, the kills, Réverbe
 * figée, the throws, the risers, the Montée): heard at once (a held effect from the next line of
 * the grid), written into the song during a take. Away from its rest, a song curve leaves it
 * alone. A locked effect ([setLiveLock]) ignores being let go (its rest value).
 */
internal fun RhythmViewModel.livePerformanceBody(param: Int, value: Float) {
    if (param !in AutoTarget.LIVE_GESTURES) return
    val v = value.coerceIn(0f, 1f)
    val rest = AutoTarget.liveRest(param)
    if (v == rest && param in _liveFx.value.locks) return
    settleDropIfPassed()
    // Already at rest (a press refused while a Drop waited, let go): nothing to do.
    if (v == rest && livePerf[param] == rest) return
    // On/off effects start on the grid's next line (the kills and the freeze stop there too, the
    // brake restarts there): written there, so the song plays them where they were heard.
    val quantised = param in AutoTarget.LIVE_ON_OFF && param != AutoTarget.LIVE_DIVISION &&
        (v != rest || param in AutoTarget.LIVE_KILL_LOW..AutoTarget.LIVE_KILL_HIGH || param == AutoTarget.LIVE_FREEZE ||
            (param == AutoTarget.LIVE_TAPE_STOP && project.value.liveFx.restart > 0))
    val at = when (param) {
        AutoTarget.LIVE_RISER, AutoTarget.LIVE_DOWNLIFTER, AutoTarget.LIVE_DROP -> gesturePosition(project.value.stepsPerBar)
        AutoTarget.LIVE_THROW_REVERB, AutoTarget.LIVE_THROW_ECHO -> gesturePosition(if (liveGridSteps > 0) 4 else 0)
        AutoTarget.LIVE_RESET_ALL -> null
        else -> if (quantised) gesturePosition(liveGridSteps) else null
    }
    // A Drop waits for its bar line: a press that would start in the last half beat before it
    // (written on that bar's beat, where the Drop clears it) is not played, nor written: the
    // engine and the song agree. The next press after the bar line plays.
    if (v != rest && cutByDrop(at ?: takePositionNow())) return
    // Let go before the grid line its press waits for: the engine never plays it, the take
    // forgets it (else the song would play a beat the performer never heard).
    if (!pressedThenLetGoEarly(AutoTarget.live(param), v != rest, at, param in AutoTarget.LIVE_ON_OFF && !AutoTarget.isTrigger(param))) {
        // Back to rest: at once (a let-go, unlocked), written as a jump rather than a slide.
        takeGesture(AutoTarget.live(param), v, livePerf[param], at, jump = v == rest)
    }
    livePerf[param] = v
    publishLiveFx()
    if (!liveEngine) return
    val target = AutoTarget.live(param).pack()
    val away = v != rest
    if (away && liveHeld.add(target)) engineHold(target, true)
    enginePerformance(param, v)
    if (!away && liveHeld.remove(target)) releaseHold(target)
}

/** A held button of the whole mix ([AutoTarget.LIVE_ON_OFF]: Freinage, Hachoir, Rembobinage…): on while held. */
internal fun RhythmViewModel.liveHoldBody(param: Int, on: Boolean) {
    if (param !in AutoTarget.LIVE_ON_OFF || param == AutoTarget.LIVE_DIVISION || AutoTarget.isTrigger(param)) return
    if (param == AutoTarget.LIVE_REPEAT) {
        if (on) liveRoll(project.value.liveFx.repeat) else liveRoll(null)
        return
    }
    livePerformance(param, if (on) 1f else 0f)
}

/**
 * The roll pads: the whole mix repeats [division] (a slice from its own line of the grid) while
 * held; another pad slid to takes over at the end of the slice playing; null: let go (the
 * division back at rest too, else its song curve would stay « held »).
 */
internal fun RhythmViewModel.liveRollBody(division: LiveDivision?) {
    if (division == null) {
        livePerformance(AutoTarget.LIVE_REPEAT, 0f)
        if (AutoTarget.LIVE_REPEAT !in _liveFx.value.locks) livePerformance(AutoTarget.LIVE_DIVISION, AutoTarget.liveRest(AutoTarget.LIVE_DIVISION))
        return
    }
    livePerformance(AutoTarget.LIVE_DIVISION, division.engineValue)
    livePerformance(AutoTarget.LIVE_REPEAT, 1f)
}

/** The division the roll plays (null: none held). */
internal fun RhythmViewModel.liveRollDivisionBody(): LiveDivision? =
    if (livePerf[AutoTarget.LIVE_REPEAT] > 0.5f) LiveDivision.ofValue(livePerf[AutoTarget.LIVE_DIVISION]) else null

/**
 * A kill: [band] (0 bass, 1 mids, 2 highs) of the whole mix ([ch] = [MASTER]) or of track strip
 * [ch] cut while [on], switching on the grid's lines both ways.
 */
internal fun RhythmViewModel.liveKillBody(band: Int, on: Boolean, ch: Int) {
    if (band !in 0..2) return
    if (ch == MASTER) {
        livePerformance(AutoTarget.liveKill(band), if (on) 1f else 0f)
        return
    }
    if (ch !in 0 until Mixer.CHANNELS || Mixer.isPad(ch)) return
    settleDropIfPassed()
    val kills = _liveFx.value.trackKills
    val now = kills[ch].orEmpty()
    if ((band in now) == on) return
    val target = AutoTarget.macro(ch, AutoTarget.MACRO_KILL_LOW + band)
    val at = gesturePosition(liveGridSteps)
    // Starting where a waiting Drop clears it: not played (see livePerformance).
    if (on && cutByDrop(at)) return
    if (!pressedThenLetGoEarly(target, on, at, true)) takeGesture(target, if (on) 1f else 0f, if (on) 0f else 1f, at)
    val next = if (on) now + band else now - band
    _liveFx.value = _liveFx.value.copy(trackKills = if (next.isEmpty()) kills - ch else kills + (ch to next))
    if (!liveEngine) return
    val packed = target.pack()
    if (on && liveHeld.add(packed)) engineHold(packed, true)
    engineMacro(ch, AutoTarget.MACRO_KILL_LOW + band, if (on) 1f else 0f)
    if (!on && liveHeld.remove(packed)) releaseHold(packed)
}

/**
 * A dub « throw »: the whole mix ([ch] = [MASTER]) or track [ch] sent into the reverb ([bus] 0)
 * or the echo (1) for one beat, from the next beat line (written there during a take).
 */
internal fun RhythmViewModel.liveThrowBody(bus: Int, ch: Int) {
    if (bus !in 0..1) return
    if (ch == MASTER) {
        livePerformance(AutoTarget.LIVE_THROW_REVERB + bus, 1f)
        livePerformance(AutoTarget.LIVE_THROW_REVERB + bus, 0f)
        return
    }
    if (ch !in 0 until Mixer.CHANNELS || Mixer.isPad(ch)) return
    val target = AutoTarget.macro(ch, AutoTarget.MACRO_THROW_REVERB + bus)
    val at = gesturePosition(if (liveGridSteps > 0) 4 else 0)
    // Pressed and let go at once: the take writes one beat (an on/off lasts at least a beat).
    if (cutByDrop(at)) return  // the waiting Drop would clear it on its line
    takeGesture(target, 1f, 0f, at)
    takeGesture(target, 0f, 1f, at)
    if (!liveEngine) return
    engineMacro(ch, AutoTarget.MACRO_THROW_REVERB + bus, 1f)
    engineMacro(ch, AutoTarget.MACRO_THROW_REVERB + bus, 0f)
}

internal fun RhythmViewModel.takePositionNow(): Double = if (NativeEngine.isAvailable) NativeEngine.transportPosition() else takeClockForTest.toDouble()

/**
 * The whole mix's effects, returns and tracks' kills at rest in the ViewModel (the engine resets
 * its own with one command), each written into a take at [at] (null: as heard now); holds let go.
 */
internal fun RhythmViewModel.liveBackToRest(at: Double?, releaseHolds: Boolean) {
    val position = at ?: takePosition()
    // Each at rest at once: written as a jump (the Montée stays up to the Drop's bar line).
    for (param in AutoTarget.LIVE_GESTURES) {
        val rest = AutoTarget.liveRest(param)
        if (livePerf[param] == rest) continue
        takeGesture(AutoTarget.live(param), rest, livePerf[param], position, jump = true)
        livePerf[param] = rest
    }
    _liveReturns.value.forEachIndexed { bus, v ->
        if (v != 0.5f) takeGesture(AutoTarget.live(AutoTarget.LIVE_REVERB_RETURN + bus), 0.5f, v, position, jump = true)
    }
    _liveReturns.value = listOf(0.5f, 0.5f)
    _liveFx.value.trackKills.forEach { (ch, bands) ->
        bands.forEach { b -> takeGesture(AutoTarget.macro(ch, AutoTarget.MACRO_KILL_LOW + b), 0f, 1f, position) }
    }
    _liveFx.value = _liveFx.value.copy(locks = emptySet(), trackKills = emptyMap())
    if (releaseHolds && liveEngine) {
        val held = liveHeld.filter { (it shr 16) == AutoTarget.LIVE || ((it shr 16) == AutoTarget.MACRO && (it and 0xFF) in AutoTarget.MACRO_KILL_LOW..AutoTarget.MACRO_KILL_HIGH) }
        liveHeld.removeAll(held.toSet())
        held.forEach(this::releaseHold)
    }
    publishLiveFx()
}

/**
 * Leaving the Live page: nothing it set stays on unseen. The tracks muted with M play again; the
 * whole-mix effects (the Montée, the DJ filter, what the lock kept), the returns, the tracks' kills and choppers go back to rest
 * (written into a take as heard, at once); a Drop already waiting still drops on its bar line.
 */
internal fun RhythmViewModel.leaveLiveBody() {
    // Lot 4b: a cell recording keeps what was played (as if touched again).
    stopCellRecording()
    // M of the Live page: heard again (it was never written in the project, nothing else shows it).
    _liveMuted.value.toList().forEach(this::toggleLiveMute)
    _liveFx.value.locks.toList().forEach { setLiveLock(it, false) }
    for (param in AutoTarget.LIVE_GESTURES) {
        if (AutoTarget.isTrigger(param)) continue
        val rest = AutoTarget.liveRest(param)
        if (livePerf[param] != rest) livePerformance(param, rest)
    }
    for (bus in 0..1) if (_liveReturns.value[bus] != 0.5f) setLiveReturn(bus, 0.5f)
    _liveFx.value.trackKills.forEach { (ch, bands) -> bands.forEach { liveKill(it, false, ch) } }
    _liveChops.value.toList().forEach { liveTrackChop(it, false) }
    // The 303 as the page's sliders left it: back to the sound saved (Sons › Acid 303 shows it).
    _liveAcid.value.keys.toList().forEach(this::resetLiveAcid)
}

/**
 * « Verrou »: a locked whole-mix effect stays as it is when let go (the DJ filter where the
 * finger left it, a held effect on) until unlocked; unlocked, it goes back to its rest.
 */
internal fun RhythmViewModel.setLiveLockBody(param: Int, locked: Boolean) {
    if (param !in AutoTarget.LIVE_GESTURES || AutoTarget.isTrigger(param)) return
    settleDropIfPassed()
    val locks = _liveFx.value.locks
    if ((param in locks) == locked) return
    _liveFx.value = _liveFx.value.copy(locks = if (locked) locks + param else locks - param)
    if (!locked) {
        when (param) {
            AutoTarget.LIVE_REPEAT -> liveRoll(null)
            AutoTarget.LIVE_FILTER, AutoTarget.LIVE_RESONANCE -> {
                livePerformance(AutoTarget.LIVE_FILTER, AutoTarget.liveRest(AutoTarget.LIVE_FILTER))
                livePerformance(AutoTarget.LIVE_RESONANCE, AutoTarget.liveRest(AutoTarget.LIVE_RESONANCE))
            }
            else -> livePerformance(param, AutoTarget.liveRest(param))
        }
    }
}

/** The Live page's effect settings (grid, release effect, lengths), kept with the project (no undo step). */
internal fun RhythmViewModel.setLiveFxSettingsBody(settings: com.pocketstudio.model.LiveFxSettings) {
    val s = settings.sanitized()
    if (s == project.value.liveFx) return
    session.editQuietly { it.copy(liveFx = s) }
    pushLiveFxSettings(project.value)
}

/** The settings to the engine (an export's too: it is part of the project's description). */
internal fun RhythmViewModel.pushLiveFxSettings(p: Project) {
    if (!NativeEngine.isAvailable) return
    p.liveFx.engineParams().forEach { (param, v) -> NativeEngine.setPerformance(param, v) }
}

/** « Hachoir de voie »: track strip [ch] chopped in sixteenths while held (written during a take). */
internal fun RhythmViewModel.liveTrackChopBody(ch: Int, on: Boolean) {
    if (ch !in 0 until Mixer.CHANNELS || Mixer.isPad(ch) || ch == MASTER || (ch in _liveChops.value) == on) return
    takeGesture(AutoTarget.macro(ch, AutoTarget.MACRO_CHOP), if (on) 1f else 0f, if (on) 0f else 1f)
    _liveChops.value = if (on) _liveChops.value + ch else _liveChops.value - ch
    if (!liveEngine) return
    val target = AutoTarget.macro(ch, AutoTarget.MACRO_CHOP).pack()
    if (on && liveHeld.add(target)) engineHold(target, true)
    engineMacro(ch, AutoTarget.MACRO_CHOP, if (on) 1f else 0f)
    if (!on && liveHeld.remove(target)) releaseHold(target)
}
