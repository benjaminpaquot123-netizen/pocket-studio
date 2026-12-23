package com.pocketstudio.app.synth

import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import org.junit.Assert.assertEquals
import org.junit.Test

/** CHERCHE-18, zone « rythme »: ● on the keyboard over a melody loop shorter than the song's bar, grown to four bars. */
class Cherche18RythmeBoucleCourteTest {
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
}
