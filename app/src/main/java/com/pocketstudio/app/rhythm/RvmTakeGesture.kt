package com.pocketstudio.app.rhythm

import com.pocketstudio.model.AutoTarget

// Gesture written in the live take. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.livePadTapped(pad: Int, velocity: Float = 1f, bar: Boolean = false, cut: Boolean = false) {
    // With the clip the pad holds now: it may be emptied or refilled before the take ends (C18-live-02).
    keepPadTap(com.pocketstudio.model.LivePadTake.Tap(pad, takePosition(), velocity, bar, project.value.live.at(pad), cut))
}

internal fun RhythmViewModel.keepPadTap(tap: com.pocketstudio.model.LivePadTake.Tap) {
    val playing = _transport.value.playing
    // Transport stopped: a loop starts again with it, from its first line; a hit is over by then.
    if (playing) padsHeld = com.pocketstudio.model.LivePadTake.after(padsHeld, tap.copy(at = tap.at.coerceAtLeast(0.0)), project.value.beatsPerBar)
    else if (tap.pad < 0 || tap.cut || tap.clip?.oneShot == false) padsHeld = com.pocketstudio.model.LivePadTake.after(padsHeld, tap.copy(at = 0.0), project.value.beatsPerBar)
    if (performance != null && _take.value.running) performancePadTaps += tap
}

/**
 * A gesture on [target] during a take (armed or recording): written into the song at [at]
 * (sixteenths since play; null: where it was heard).
 */
internal fun RhythmViewModel.takeGesture(target: AutoTarget, value: Float, before: Float, at: Double? = null, jump: Boolean = false) {
    val t = performance ?: return
    if (!_take.value.running) return
    t.gesture(target, value, at ?: takePosition(), before, jump)
    // Held to the take's end: no lane pulls it back between two gestures, so what is heard is
    // what the take writes (the setting stays where the finger left it).
    val packed = target.pack()
    if (takeHeld.add(packed) && liveEngine) engineHold(packed, true)
}
