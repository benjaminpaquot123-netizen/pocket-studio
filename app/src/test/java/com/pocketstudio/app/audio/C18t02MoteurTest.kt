package com.pocketstudio.app.audio

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.abs

/** Defect search 18, zone « moteur »: takes, their edits and the sounds' own rate. Red on the frozen code. */
class C18t02MoteurTest {
    private fun flat(frames: Int, rate: Int, v: Float = 0.5f) = Pcm(FloatArray(frames) { v }, 1, rate)

    /** Where [pcm] is loud, in seconds: first and last frame above [over]. */
    private fun heard(pcm: Pcm, over: Float = 0.1f): Pair<Double, Double> {
        val at = pcm.data.indices.filter { abs(pcm.data[it]) > over }
        return at.first() / pcm.channels / pcm.sampleRate.toDouble() to (at.last() / pcm.channels + 1) / pcm.sampleRate.toDouble()
    }

    @Test
    fun redoneBarsOfA44100SoundFallInTheirBars() {
        // Bar 2 at 120 BPM (from 2 s to 4 s) sung again over an import at 44.1 kHz, on the song's clock (48 kHz) as placePunch does.
        val old = flat(44_100 * 8, 44_100, 0f)
        val new = flat(48_000 * 6, 48_000)
        val out = AudioEdits.punch(old, new, oldAt = 0, newAt = 0, from = 96_000, until = 192_000)
        val (from, until) = heard(out)
        assertEquals("the new bar starts where it was sung", 2.0, from, 0.02)
        assertEquals("and ends there", 4.0, until, 0.02)
    }

    @Test
    fun redoneBarOfATakeThatStartsInsideItKeepsItsWholeStart() {
        // The old take starts half a second into the bar; the new one was sung from the bar line.
        val out = AudioEdits.punch(flat(1000, 1000, 0f), flat(1000, 1000), oldAt = 500, newAt = 0, from = 0, until = 1000)
        val (from, until) = heard(out)
        assertEquals("the whole second sung is kept", 1.0, until - from, 0.05)
    }
}
