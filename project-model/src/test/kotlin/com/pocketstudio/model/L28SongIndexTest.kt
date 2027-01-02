package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot L28, REV-81 and REV-82: where a song part is after an insertion, and across Annuler / Rétablir. */
class L28SongIndexTest {
    private fun song(vararg s: Int) = s.map { SongPart(it) }

    @Test
    fun anInsertionPushesOnThePartsAtAndAfterIt() {
        assertEquals(1, songIndexAfterInsert(0, 0))
        assertEquals(2, songIndexAfterInsert(1, 1))
        assertEquals(1, songIndexAfterInsert(1, 2))
        // The part playing, followed: one inserted right at its place comes after it.
        assertEquals(1, songIndexAfterInsert(1, 1, explicit = false))
        assertEquals(2, songIndexAfterInsert(1, 0, explicit = false))
    }

    @Test
    fun aPartIsFoundAcrossAnInsertionOrARemoval() {
        val before = song(0, 1, 2)
        val after = song(1, 0, 1, 2)
        assertEquals(3, songIndexAcross(before, after, 2))
        assertEquals(1, songIndexAcross(before, after, 0))
        assertEquals(2, songIndexAcross(after, before, 3))
        assertEquals("the part inserted is not in the song before", -1, songIndexAcross(after, before, 0))
        assertEquals(0, songIndexAcross(song(0, 1, 2), song(0, 2), 0))
        assertEquals(1, songIndexAcross(song(0, 1, 2), song(0, 2), 2))
        assertEquals(-1, songIndexAcross(song(0, 1, 2), song(0, 2), 1))
        assertEquals(-1, songIndexAcross(before, after, 5))
    }
}
