package com.pocketstudio.app.synth

import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import org.junit.Assert.assertEquals
import org.junit.Test

/** C18T-67 (C18-rythme-432): ● on the keyboard over a melody loop shorter than the song's bar, grown to four bars. */
class C18t67ShortLoopTest {
    /** The steps with no note sounding, once a melody held all along its loop is grown to four bars of [bar] steps. */
    private fun silentSteps(loop: Int, bar: Int): List<Int> {
        val clip = NoteClip(loop, listOf(Note(0, loop * NoteClip.TICKS_PER_STEP, 60)))
        val grown = TakeLoop.grown(clip, bar)!!
        assertEquals("four bars", 4 * bar, grown.steps)
        return (0 until grown.steps).filter { s -> grown.notes.none { n -> s * NoteClip.TICKS_PER_STEP >= n.start && s * NoteClip.TICKS_PER_STEP < n.start + n.length } }
    }

    @Test
    fun control_aMelodyOfOneBarSoundsTheSameOnceGrown() {
        assertEquals(emptyList<Int>(), silentSteps(16, 16))
        assertEquals(emptyList<Int>(), silentSteps(20, 20))
    }

    @Test
    fun aMelodyShorterThanTheBarOfFiveFourSoundsTheSameOnceGrown() = assertEquals(emptyList<Int>(), silentSteps(16, 20))

    @Test
    fun aHalfBarMelodySoundsTheSameOnceGrown() = assertEquals(emptyList<Int>(), silentSteps(8, 16))

    /** 12 steps in 5/4: six whole loops and two thirds of a seventh; nothing hidden, nothing past the end. */
    @Test
    fun theLastLoopIsCutAtTheEndOfTheFourBars() {
        val t = NoteClip.TICKS_PER_STEP
        val clip = NoteClip(12, listOf(Note(0, 2 * t, 60), Note(6 * t, 6 * t, 64, played = 6 * t + 3), Note(10 * t, t, 67)))
        val grown = TakeLoop.grown(clip, 20)!!
        assertEquals((0 until 6).map { it * 12 } + 72, grown.notes.filter { it.pitch == 60 }.map { it.start / t })
        assertEquals((0 until 6).map { it * 12 + 10 }, grown.notes.filter { it.pitch == 67 }.map { it.start / t })
        val held = grown.notes.filter { it.pitch == 64 }
        assertEquals((0 until 7).map { it * 12 + 6 }, held.map { it.start / t })
        assertEquals(List(7) { it * 12 * t + 6 * t + 3 }, held.map { it.played })
        assertEquals("the last one ends with the four bars", 80 * t, held.last().end)
        assertEquals(emptyList<Note>(), grown.hidden)
    }

    /** A note ringing over the loop's end keeps its length, as before, when whole loops fill the four bars. */
    @Test
    fun control_aNoteRingingOverTheLoopKeepsItsLength() {
        val t = NoteClip.TICKS_PER_STEP
        val grown = TakeLoop.grown(NoteClip(16, listOf(Note(12 * t, 8 * t, 60))), 16)!!
        assertEquals(List(4) { (12 + it * 16) * t to 8 * t }, grown.notes.map { it.start to it.length })
    }
}
