package com.pocketstudio.app.synth

import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Lot F47 (CMA-31, guard): the tutorial's dotted note half off the grid's right edge (bass, bar 4 of 8): a touch on
 * its sliver, or a hair beside it, writes that note, never a parasite one beside it.
 */
class F47DottedEdgeTest {
    private val t = NoteClip.TICKS_PER_STEP
    private val bar = 16 * t
    /** Bar 4's last dotted note (its second half past the right edge) and another one still to write. */
    private val edge = Note(3 * bar + 14 * t, 4 * t, 36)
    private val left = listOf(Note(3 * bar + 8 * t, 2 * t, 38), edge)

    @Test
    fun aTouchOnTheSliverWritesTheDottedNote() {
        assertEquals(edge, tutoTapTarget(3 * bar + 14 * t + 1, 36, left))
    }

    @Test
    fun aTouchAHairBesideTheSliverWritesItToo() {
        assertEquals("a step before it", edge, tutoTapTarget(3 * bar + 13 * t, 36, left))
        assertEquals("a row above it", edge, tutoTapTarget(3 * bar + 14 * t, 37, left))
        assertEquals("a row below it", edge, tutoTapTarget(3 * bar + 15 * t, 35, left))
    }

    @Test
    fun aTouchFarFromAnyDottedNoteIsAFreeOne() {
        assertNull(tutoTapTarget(3 * bar, 48, left))
    }
}
