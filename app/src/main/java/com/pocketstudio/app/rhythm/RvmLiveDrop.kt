package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.model.AutoTarget
import kotlinx.coroutines.launch
import com.pocketstudio.model.i18n.tr

// Riser, drop and the noise it cuts. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** A noise riser ([down]: a downlifter) over the project's [com.pocketstudio.model.LiveFxSettings.riserBars], from the next bar line. */
internal fun RhythmViewModel.liveRiserBody(down: Boolean) {
    settleDropIfPassed()
    // C18-live-118: it starts on the bar line the Drop waits for, which cuts it: said, never a silent button.
    if (cutByDrop(gesturePosition(project.value.stepsPerBar))) {
        _notice.value = tr("Le Drop arrive : ce bruit ne part pas. Retouche-le après.")
        return
    }
    val param = if (down) AutoTarget.LIVE_DOWNLIFTER else AutoTarget.LIVE_RISER
    livePerformance(param, 1f)
    livePerformance(param, 0f)
}

/**
 * The one-knob « Montée » (0 rest .. 1): a high-pass rising over the whole mix, more reverb and
 * echo, noise rising under it and, past the middle, rolls getting faster (1/4 to 1/32). Written
 * as one song curve during a take.
 */
internal fun RhythmViewModel.setLiveBuildUpBody(value: Float) = livePerformance(AutoTarget.LIVE_BUILD_UP, value)

/**
 * « Drop »: on the next bar line, every whole-mix effect back at rest at once (the Montée, held
 * effects, kills, freeze, throws, returns, the tracks' kills); locks are let go. A take writes
 * each of them at rest on that bar.
 */
internal fun RhythmViewModel.liveDropBody() {
    settleDropIfPassed()
    if (dropAt != null) return  // already armed: it drops on that bar line
    val bar = project.value.stepsPerBar
    val at = gesturePosition(bar)
    val playing = _transport.value.playing
    // Playing, the engine keeps what it holds until the bar line (a song curve does not take
    // over before the drop); stopped, everything is at rest at once.
    liveBackToRest(at, releaseHolds = !playing)
    // One press to the engine (written into a take too: the song drops on the same bar line).
    livePerformance(AutoTarget.LIVE_DROP, 1f)
    livePerformance(AutoTarget.LIVE_DROP, 0f)
    publishLiveFx(dropArmed = playing)
    if (playing) {
        dropAt = at
        // The armed Drop lights until its bar line has passed; then what was pressed meanwhile
        // shows as the engine cut it.
        dropWatch?.cancel()
        dropWatch = viewModelScope.launch {
            while (_transport.value.playing && takePositionNow() < at) kotlinx.coroutines.delay(50)
            settleDrop()
        }
    }
}

/**
 * An on/off [target] (an effect held, a kill: [held]) [pressed] for grid line [at], or let go.
 * True when this let-go comes before the line its press waits for: the engine drops both, and
 * so does the take ([com.pocketstudio.model.PerformanceTake.forget]); nothing to write.
 */
internal fun RhythmViewModel.pressedThenLetGoEarly(target: AutoTarget, pressed: Boolean, at: Double?, held: Boolean): Boolean {
    val packed = target.pack()
    if (!held) return false
    if (pressed) {
        if (at != null) livePressLine[packed] = at else livePressLine.remove(packed)
        return false
    }
    val line = livePressLine.remove(packed) ?: return false
    if (!_transport.value.playing || takePositionNow() >= line) return false
    performance?.forget(target, line)
    return true
}

/**
 * A press starting at [at] (sixteenths) is cleared by the Drop waiting: it would be written on
 * the Drop's beat or later (the nearest beat), where everything is at rest.
 */
internal fun RhythmViewModel.cutByDrop(at: Double): Boolean = dropAt?.let { at >= it - 2.0 } == true

/** A gesture comes after the Drop's bar line, before the watch saw it pass: settled first. */
internal fun RhythmViewModel.settleDropIfPassed() {
    val at = dropAt ?: return
    if (takePositionNow() >= at) settleDrop()
}

/**
 * The Drop's bar line has passed: the engine cleared everything there, what was pressed
 * between the Drop and that line too. The page shows it so, a take writes it at rest on that
 * line (as heard), and the engine's holds are let go (song curves drive them again).
 */
internal fun RhythmViewModel.settleDrop() {
    val at = dropAt ?: return
    dropAt = null
    dropWatch?.cancel()
    dropWatch = null
    liveBackToRest(at, releaseHolds = true)
    publishLiveFx(dropArmed = false)
}
