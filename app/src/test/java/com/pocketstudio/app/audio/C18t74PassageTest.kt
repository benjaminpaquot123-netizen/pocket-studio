package com.pocketstudio.app.audio

import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.PunchIn
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.ceil

/**
 * Lot C18T-74, sent back: « Refaire » up to the last bar of a two-bar loop left the loop 10 ms longer (the room
 * of a fade out): 33 steps, a third bar offered, and a loop played once per part silent every other pass.
 */
class C18t74PassageTest {
    private val rate = 48_000
    private val tempos = listOf(100.0, 110.0, 120.0)

    private fun flat(frames: Int, level: Float) = Pcm(FloatArray(frames) { level }, 1, rate)
    private fun framesOf(steps: Int, bpm: Double) = (steps * 15.0 / bpm * rate + 1e-6).toInt()

    /** Two bars at [bpm], a loop played once per part. */
    private fun loop(bpm: Double) = AudioClip("a.wav", "Boucle", framesOf(32, bpm) / rate.toDouble(), bpm = bpm, fit = true, once = true)

    /** The sound once the steps [from] to 32 are sung again, by a take half a second longer than the loop. */
    private fun redone(bpm: Double, from: Int): Pcm =
        AudioEdits.passage(flat(framesOf(32, bpm), 0.1f), PunchIn(loop(bpm), from, 32), flat(framesOf(32, bpm) + rate / 2, 0.2f), 0, bpm)!!.pcm

    private fun after(bpm: Double, from: Int) = loop(bpm).copy(seconds = redone(bpm, from).seconds)

    @Test
    fun redoneToItsLastBarALoopKeepsItsSteps() {
        assertEquals("two bars before", tempos.map { 32 }, tempos.map { loop(it).steps(it) })
        assertEquals("the whole loop sung again", tempos.map { 32 }, tempos.map { after(it, 0).steps(it) })
        assertEquals("its second bar sung again", tempos.map { 32 }, tempos.map { after(it, 16).steps(it) })
    }

    @Test
    fun aLoopOncePerPartIsStillHeardAtEachPass() {
        assertEquals(tempos.map { 32 }, tempos.map { after(it, 16).engineLoopSteps(32, it) })
    }

    /** As « Refaire un passage » counts the bars it offers. */
    @Test
    fun noThirdBarIsOffered() {
        assertEquals(tempos.map { 2 }, tempos.map { ceil(after(it, 16).steps(it) / 16.0).toInt() })
    }

    /** Heard 40 ms early (« Décaler la prise ») or stopped just before its last bar line: the same loop, the same fault. */
    @Test
    fun aLoopHeardEarlyOrAShortOneKeepsItsStepsToo() {
        fun steps(bpm: Double, frames: Int, offsetMs: Float): Int {
            val clip = loop(bpm).copy(seconds = frames / rate.toDouble()).withOffset(offsetMs)
            assertEquals("before at $bpm", 32, clip.steps(bpm))
            val out = AudioEdits.passage(flat(frames, 0.1f), PunchIn(clip, 16, 32), flat(framesOf(32, bpm) + rate / 2, 0.2f), 0, bpm)!!.pcm
            assertEquals("sung again to its end at $bpm", 0.2f, out.data[out.frames - rate / 50], 0f)
            return clip.copy(seconds = out.seconds).engineLoopSteps(32, bpm)
        }
        assertEquals("40 ms early", tempos.map { 32 }, tempos.map { steps(it, framesOf(32, it), -40f) })
        assertEquals("30 ms short", tempos.map { 32 }, tempos.map { steps(it, framesOf(32, it) - 1440, 0f) })
    }

    /** In the song nothing waits for a loop: a voice heard early still gets its last word whole. */
    @Test
    fun control_aVoiceOfTheSongHeardEarlyKeepsItsLastWord() {
        val clip = loop(120.0).copy(once = false, fit = false, song = true).withOffset(-40f)
        val out = AudioEdits.passage(flat(192_000, 0.1f), PunchIn(clip, 16, 32), flat(216_000, 0.2f), 0, 120.0)!!.pcm
        assertEquals("up to its bar line", 0.2f, out.data[192_000 + 1920 - 480], 0f)
    }

    @Test
    fun control_theNewSoundIsInItsBarAndTheOldOneBefore() {
        for (bpm in tempos) {
            val data = redone(bpm, 16).data
            assertEquals("bar 1 kept at $bpm", 0.1f, data[framesOf(8, bpm)], 0f)
            assertEquals("bar 2 sung again at $bpm", 0.2f, data[framesOf(24, bpm)], 0f)
            assertEquals("to its end at $bpm", 0.2f, data[framesOf(32, bpm) - rate / 100], 0f)
        }
    }

    /** A take that stops half a bar short, sung again to the bar line: it grows as before, with the room of its fade out. */
    @Test
    fun control_aPassagePastTheEndStillMakesTheTakeLonger() {
        for (bpm in tempos) {
            val clip = AudioClip("a.wav", "Prise", framesOf(24, bpm) / rate.toDouble(), bpm = bpm)
            val out = AudioEdits.passage(flat(framesOf(24, bpm), 0.1f), PunchIn(clip, 16, 32), flat(framesOf(32, bpm) + rate / 2, 0.2f), 0, bpm)!!.pcm
            assertEquals("at $bpm", Math.round(32 * 15.0 / bpm * rate) + rate / 100, out.frames.toLong())
            assertEquals("sung past the old end at $bpm", 0.2f, out.data[framesOf(30, bpm)], 0f)
        }
    }
}
