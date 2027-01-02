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

    @Test
    fun theVoiceAfterTheRedoneBarStaysAtItsPlace() {
        // The voice starts on step 8 at 120 BPM (1 s); steps 0 to 12 (1.5 s) are sung again, softer.
        val clip = com.pocketstudio.model.AudioClip("a.wav", "a", 1.0, start = 8, bpm = 120.0)
        val out = AudioEdits.passage(flat(44_100, 44_100, 0.8f), com.pocketstudio.model.PunchIn(clip, 0, 12), flat(96_000, 48_000, 0.3f), 0, 120.0)
        assertEquals(1.0, out!!.leadSeconds, 1e-6)
        assertEquals("nothing longer than the bar and the voice", 2.0, out.pcm.seconds, 0.01)
        assertEquals("sung again", 0.3f, out.pcm.data[48_000], 0.01f)
        assertEquals("the voice kept", 0.8f, out.pcm.data[84_000], 0.01f)
    }

    /** C18-remix-196: bars 1 and 2 sung again, the app gone half a second into bar 2: the old voice goes on from there, never a hole. */
    @Test
    fun theOldVoiceGoesOnWhereAPassageLeftEarlyStops() {
        val clip = com.pocketstudio.model.AudioClip("a.wav", "a", 4.0, bpm = 120.0)
        val out = AudioEdits.passage(flat(192_000, 48_000, 0.8f), com.pocketstudio.model.PunchIn(clip, 0, 32), flat(120_000, 48_000, 0.3f), 0, 120.0)
        assertEquals("sung again", 0.3f, out!!.pcm.data[96_000], 0.01f)
        assertEquals("the voice after the last word", 0.8f, out.pcm.data[121_000], 0.01f)
        assertEquals("no hole", 0.0, (0 until 192_000).count { abs(out.pcm.data[it]) < 0.2f }.toDouble(), 0.0)
    }

    /** Left before the first bar to sing again: nothing goes into the voice. */
    @Test
    fun aPassageLeftBeforeItsBarsChangesNothing() {
        val clip = com.pocketstudio.model.AudioClip("a.wav", "a", 4.0, bpm = 120.0)
        org.junit.Assert.assertNull(AudioEdits.passage(flat(192_000, 48_000, 0.8f), com.pocketstudio.model.PunchIn(clip, 16, 32), flat(48_000, 48_000, 0.3f), 0, 120.0))
    }

    @Test
    fun aSoundAtAnotherRateKeepsItsLengthItsPitchAndItsLevel() {
        fun sine(rate: Int) = Pcm(FloatArray(rate * 2) { i -> (0.5 * kotlin.math.sin(2 * Math.PI * 440 * (i / 2) / rate)).toFloat() }, 2, rate)
        for ((from, to) in listOf(44_100 to 48_000, 48_000 to 44_100, 96_000 to 48_000)) {
            val out = AudioEdits.resample(sine(from), to)
            assertEquals(to, out.frames)
            val want = sine(to)
            val off = (2000 until out.data.size - 2000).maxOf { abs(out.data[it] - want.data[it]) }
            org.junit.Assert.assertTrue("$from to $to: $off", off < 0.005f)
        }
    }
}
