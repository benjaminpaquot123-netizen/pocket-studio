package com.pocketstudio.app.audio

import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.PendingTake
import com.pocketstudio.model.Project
import com.pocketstudio.model.PunchIn
import com.pocketstudio.model.withPassage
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

    /** The steps the scene of two bars loops [clip] on, once its steps [from] to [until] are sung again and put on its track. */
    private fun loopAfter(clip: AudioClip, voice: Pcm, from: Int, until: Int, bpm: Double): Int {
        val punch = PunchIn(clip, from, until)
        val out = AudioEdits.passage(voice, punch, flat(framesOf(32, bpm) + rate / 2, 0.2f), 0, bpm)!!
        val p = Project(name = "p", tempoBpm = bpm, audioTracks = listOf(AudioTrack(0, "Voix", clip = clip)))
        val take = PendingTake(0, "b.wav", "Prise 2", 4.5, bpm, replaces = clip.file, punch = punch)
        return p.withPassage(take, clip, "c.wav", out.pcm.seconds, out.leadSeconds).audioTracks[0].clip!!.engineLoopSteps(32, bpm)
    }

    /** Heard 40 ms late, its first bar sung again: the silence put before the voice made it a step longer. */
    @Test
    fun aLoopHeardLateIsStillHeardAtEachPass() {
        fun late(bpm: Double, until: Int) = loopAfter(loop(bpm).withOffset(40f), flat(framesOf(32, bpm), 0.1f), 0, until, bpm)
        assertEquals("both bars", tempos.map { 32 }, tempos.map { late(it, 32) })
        assertEquals("the first bar", tempos.map { 32 }, tempos.map { late(it, 16) })
    }

    /** The bars before its first word sung again: rounded, the whole was a hair past the bar line at some tempos. */
    @Test
    fun aVoiceThatBeginsInsideTheBarsIsStillHeardAtEachPass() {
        val all = (60..200).map { it.toDouble() }
        assertEquals(emptyList<Double>(), all.filter { bpm ->
            val n = framesOf(26, bpm)
            loopAfter(loop(bpm).copy(start = 6, seconds = n / rate.toDouble()), flat(n, 0.1f), 0, 32, bpm) != 32
        })
    }

    @Test
    fun aVoiceAt44100IsStillHeardAtEachPass() {
        val all = listOf(100.0, 105.0, 129.0, 135.0, 136.0)
        assertEquals(emptyList<Double>(), all.filter { bpm ->
            val n = (32 * 15.0 / bpm * 44_100 + 1e-6).toInt()
            loopAfter(loop(bpm).copy(seconds = n / 44_100.0), Pcm(FloatArray(n) { 0.1f }, 1, 44_100), 16, 32, bpm) != 32
        })
    }

    /** A take stopped half a bar early, the usual one (« une fois par partie »), completed up to the bar line. */
    @Test
    fun aTakeCompletedToTheBarLineIsStillHeardAtEachPass() {
        assertEquals(tempos.map { 32 }, tempos.map { bpm ->
            val n = framesOf(24, bpm)
            loopAfter(loop(bpm).copy(seconds = n / rate.toDouble(), fit = false), flat(n, 0.1f), 16, 32, bpm)
        })
    }

    /** A late voice loses nothing of what is not sung again, whether it stops before its bar line or on it. */
    @Test
    fun theEndOfALateVoiceIsKept() {
        for (steps in listOf(17, 20, 32)) for (ms in listOf(40f, 100f)) {
            val clip = loop(120.0).copy(seconds = steps * 6000 / 48_000.0).withOffset(ms)
            val out = AudioEdits.passage(flat(steps * 6000, 0.1f), PunchIn(clip, 0, 16), flat(216_000, 0.2f), 0, 120.0)!!
            assertEquals("$steps steps, $ms ms", steps * 6000, out.pcm.frames - Math.round(out.leadSeconds * rate).toInt())
            assertEquals("its last word, $steps steps", 0.1f, out.pcm.data.last(), 0f)
            assertEquals("$steps steps, $ms ms", 32, loopAfter(clip, flat(steps * 6000, 0.1f), 0, 16, 120.0))
        }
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
