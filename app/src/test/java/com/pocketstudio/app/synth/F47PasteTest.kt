package com.pocketstudio.app.synth

import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.NoteClipboard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot F47, the piano roll's paste:
 * - SONS-42: at bar 2, the edit bar speaks of bar 2 (not of a free bar far out of sight).
 * - SONS-43: a paste goes where the ruler shows (a bar in sight) and never lands on the notes already there.
 */
class F47PasteTest {
    private val t = NoteClip.TICKS_PER_STEP
    private val bar = 16 * t
    /** Four notes in each of bars 1 to 5 (index 0 to 4). */
    private val fiveBars = (0 until 5).flatMap { b -> (0 until 4).map { Note(b * bar + it * 4 * t, 2 * t, 60 + it) } }

    @Test
    fun atBar2WithEveryBarInSightTakenThePasteStaysOnBar2() {
        val clip = NoteClip(steps = 16 * 8, notes = fiveBars)
        val board = NoteClipboard(fiveBars, bars = 5, fromBar = 0)
        // The roll shows bar 2 only (one bar wide, the default zoom), the copy asked for bar 6.
        val asked = pasteBarFor(-1, 5, 100f, 200f, 100f, 15)
        assertEquals("the bar in sight", 1, asked)
        assertEquals("« Coller mes. 2 », not mes. 6 out of sight", 1, pasteBarInSight(clip, board, asked, 100f, 200f, 100f, bar, 15))
    }

    @Test
    fun aFreeBarInSightIsPreferredToATakenOne() {
        val clip = NoteClip(steps = 16 * 8, notes = fiveBars.filter { it.start < 2 * bar })
        val board = NoteClipboard(fiveBars.filter { it.start < bar }, bars = 1, fromBar = 0)
        // Bars 2 to 4 in sight (index 1 to 3), bar 2 taken: bar 3, the next free one in sight.
        assertEquals(2, pasteBarInSight(clip, board, 1, 100f, 400f, 100f, bar, 15))
        // Bars 1 and 2 in sight, both taken, bar 3 just out of sight. L03 (SONS-44): the copied bar pasted on itself
        // took the place of the same notes (none more): bar 3, the first free one past the sight.
        assertEquals(2, pasteBarInSight(clip, board, 0, 0f, 200f, 100f, bar, 15))
        // A paste that is not the notes already there stays on the bar asked (its replacing said before the touch).
        val other = NoteClipboard(listOf(Note(t, 2 * t, 60)), bars = 1, fromBar = 4)
        assertEquals(0, pasteBarInSight(clip, other, 0, 0f, 200f, 100f, bar, 15))
    }

    @Test
    fun aPasteOnATakenBarNeverLandsOnTheNotesThere() {
        val one = listOf(Note(0, 4 * t, 60), Note(4 * t, 4 * t, 62))
        // Bar 2 holds notes of the same pitches, shifted by a step: pasted there they would overlap.
        val there = listOf(Note(bar + t, 4 * t, 60), Note(bar + 5 * t, 4 * t, 62), Note(bar + 8 * t, 2 * t, 70))
        val clip = NoteClip(steps = 32, notes = one + there)
        val r = pasteReplacing(clip, NoteClipboard(one, bars = 1, fromBar = 0), 1, bar)
        val pasted = one.map { it.copy(start = it.start + bar) }
        assertTrue("the pasted notes are there: ${r.clip.notes}", r.clip.notes.containsAll(pasted))
        val overlaps = r.clip.notes.groupBy { it.pitch }.values.sumOf { ns ->
            ns.sumOf { a -> ns.count { b -> a !== b && a.start < b.end && b.start < a.end } } }
        assertEquals("notes on top of each other: ${r.clip.notes}", 0, overlaps)
        assertTrue("a note elsewhere stays", Note(bar + 8 * t, 2 * t, 70) in r.clip.notes)
        assertTrue("bar 1 untouched", r.clip.notes.containsAll(one))
    }
}
