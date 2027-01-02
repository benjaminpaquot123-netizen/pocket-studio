package com.pocketstudio.app.synth

import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import org.junit.Assert.assertEquals
import org.junit.Test

/** P-33 (S-67-6): ● on the keyboard over a loop shortened to a bar, with notes hidden past it. */
class P33TakeLoopTest {
    private val t = NoteClip.TICKS_PER_STEP
    private fun shortened(vararg notes: Note, steps: Int = 16) = NoteClip(64, notes.toList()).copy(steps = steps).sanitized()

    /** The steps of the four bars with no note sounding. */
    private fun silentSteps(clip: NoteClip) = (0 until clip.steps).filter { s -> clip.notes.none { s * t >= it.start && s * t < it.end } }

    @Test
    fun theTakeOverAShortenedLoopHasNoGap() {
        // Bars 1 and 3 hold a note each; bars 2 and 4 play the loop, as it was heard.
        val clip = shortened(Note(0, 16 * t, 60), Note(32 * t, 16 * t, 67))
        assertEquals("one note hidden", 1, clip.hidden.size)
        val grown = TakeLoop.grown(clip)!!
        assertEquals(emptyList<Int>(), silentSteps(grown))
        assertEquals(listOf(0 to 60, 16 to 60, 32 to 67, 48 to 60), grown.notes.map { it.start / t to it.pitch })
        assertEquals(emptyList<Note>(), grown.hidden)
    }

    @Test
    fun aNoteHeldFromAHiddenBarIsNotCovered() {
        // The hidden note lasts from bar 2 into bar 3: only bar 4 is free.
        val grown = TakeLoop.grown(shortened(Note(0, 16 * t, 60), Note(16 * t, 24 * t, 67)))!!
        assertEquals(listOf(0 to 60, 16 to 67, 48 to 60), grown.notes.map { it.start / t to it.pitch })
    }

    @Test
    fun aShortLoopIsRepeatedAroundItsHiddenNotes() {
        // A loop of half a bar: each half bar without a hidden note plays it.
        val grown = TakeLoop.grown(shortened(Note(0, 8 * t, 60), Note(8 * t, 8 * t, 67), steps = 8))!!
        assertEquals(listOf(60, 67) + List(6) { 60 }, grown.notes.map { it.pitch })
        assertEquals(emptyList<Int>(), silentSteps(grown))
    }

    @Test
    fun hiddenNotesAloneComeBackAsTheyWere() {
        val grown = TakeLoop.grown(shortened(Note(20 * t, 4 * t, 67)))!!
        assertEquals(listOf(20 to 67), grown.notes.map { it.start / t to it.pitch })
    }
}
