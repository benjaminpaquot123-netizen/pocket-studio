package com.pocketstudio.app.synth

import com.pocketstudio.model.NoteClip

/**
 * Before a live take on the keyboard: a phrase played over a one-bar loop folds onto that bar (each
 * new note over the one placed a bar earlier), so the loop first grows to [TAKE_BARS] bars.
 */
object TakeLoop {
    const val TAKE_BARS = 4

    /**
     * The clip to record over, or null when [clip] is already longer than a bar of [stepsPerBar]. Notes the loop
     * hid when it was shortened come back; otherwise the loop is repeated to the end of the four bars, so it sounds the
     * same (the last time is cut there when they are not a whole number of loops: a bar of 4/4 in 5/4).
     */
    fun grown(clip: NoteClip, stepsPerBar: Int = 16): NoteClip? {
        val bar = stepsPerBar.coerceIn(1, NoteClip.MAX_STEPS / TAKE_BARS)
        if (clip.steps > bar) return null
        // Bars of the time signature (12 steps in 3/4): the take stays on the drums' bars.
        val steps = TAKE_BARS * bar
        if (clip.hidden.isNotEmpty() || clip.notes.isEmpty()) return clip.copy(steps = steps).sanitized()
        val end = steps * NoteClip.TICKS_PER_STEP
        val loop = clip.ticks.coerceAtLeast(1)
        val times = (end + loop - 1) / loop
        val repeated = (0 until times).flatMap { k -> clip.notes.map { it.copy(start = it.start + k * loop, played = it.played?.plus(k * loop)) } }
            .let { all ->
                if (end % loop == 0) all
                else all.filter { it.start < end }.map { it.copy(length = minOf(it.length, end - it.start), played = it.played?.takeIf { at -> at < end }) }
            }
        return clip.copy(steps = steps, notes = repeated).sanitized()
    }
}
