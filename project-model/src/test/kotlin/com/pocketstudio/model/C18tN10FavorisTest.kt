package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-N10, point 5 (rest of 433): the stars of a deleted pack take no room among the 200, and are not lost. */
class C18tN10FavorisTest {
    private val gone = List(SoundMarks.MAX_FAVORITES) { "pack:gone/s$it" }

    @Test
    fun starsNotHereLeaveTheirRoom() {
        val here = { key: String -> !key.startsWith("pack:gone/") }
        assertTrue("control: they fill the list when their pack is there", SoundMarks.isFull(gone))
        assertEquals("not full", false, SoundMarks.isFull(gone, here))
        val more = SoundMarks.toggled(gone, "kit:3", here)
        assertEquals("the new one first, none of the others lost", listOf("kit:3") + gone, more)
        assertEquals("kept once written and read", more, SoundMarks.read(SoundMarks.write(more), SoundMarks.MAX_KEPT))
    }
}
