package com.pocketstudio.model

import kotlin.math.roundToInt

/** A note heard in a recording (seconds from its start), as audio-to-notes gives it. */
data class HeardNote(val start: Double, val end: Double, val pitch: Int, val amplitude: Float)

object Transcription {
    /**
     * The heard notes as a piano-roll clip at [bpm]: starts on the sixteenth grid when [snap],
     * lengths rounded to the grid (never under half a sixteenth), the clip as long as needed
     * (1, 2, 4, 8 or 16 bars of [barSteps], as many whole ones as fit; later notes are left out: [fullAtBar]). Silence before the first note is dropped.
     */
    fun toClip(heard: List<HeardNote>, bpm: Double, snap: Boolean = true, base: NoteClip = NoteClip(), barSteps: Int = barOf(base)): NoteClip {
        if (heard.isEmpty()) return base.copy(notes = emptyList(), hidden = emptyList())
        val ticksPerSecond = bpm / 60.0 * 4 * NoteClip.TICKS_PER_STEP
        val step = NoteClip.TICKS_PER_STEP
        // The first note lands on the first beat of the clip.
        val offset = heard.minOf { it.start }
        val notes = heard.map { h ->
            val rawStart = (h.start - offset) * ticksPerSecond
            val rawLength = (h.end - h.start) * ticksPerSecond
            val start = if (snap) (rawStart / step).roundToInt() * step else rawStart.roundToInt()
            val length = if (snap) maxOf(step / 2, (rawLength / step).roundToInt() * step) else maxOf(1, rawLength.roundToInt())
            Note(start, length, h.pitch.coerceIn(0, 127), (0.4f + 0.6f * h.amplitude).coerceIn(0.05f, 1f))
        }.distinctBy { it.start to it.pitch }
        val lastEnd = notes.maxOf { it.end }
        val steps = listOf(1, 2, 4, 8, 16).map { it * barSteps }.firstOrNull { it <= NoteClip.MAX_STEPS && it * step >= lastEnd }
            ?: (NoteClip.MAX_STEPS / barSteps * barSteps)
        return base.copy(steps = steps, hidden = emptyList(), notes = notes.filter { it.start < steps * step }.map { it.copy(length = minOf(it.length, steps * step - it.start)) }).sanitized()
    }

    /**
     * The bar (from 1) the loop [clip] made of [heard] is full at, when some notes heard found no place in it: past its
     * longest length, or over the notes a clip holds. Null: they are all there.
     */
    fun fullAtBar(heard: List<HeardNote>, clip: NoteClip, bpm: Double, barSteps: Int): Int? {
        val offset = heard.minOfOrNull { it.start } ?: return null
        val steps = heard.map { ((it.start - offset) * bpm / 60.0 * 4).roundToInt() to it.pitch.coerceIn(0, 127) }.distinct()
        if (steps.any { (at, _) -> at >= clip.steps }) return clip.steps / barSteps
        if (steps.size <= NoteClip.MAX_NOTES) return null
        return (clip.notes.maxOfOrNull { it.start } ?: 0) / (barSteps * NoteClip.TICKS_PER_STEP) + 1
    }

    /** The bar of a [clip] whose song is not said: 16 steps, else the 12 or 20 its length is made of. */
    private fun barOf(clip: NoteClip): Int = listOf(16, 12, 20).firstOrNull { clip.steps % it == 0 } ?: 16
}
