package com.pocketstudio.model

import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

/** Lot C18T-N7, rest of C18T-74: « Un nom long coupé ne casse jamais un emoji. » */
class C18tN7RemixNameTest {
    @Test
    fun aLongCellNameNeverCutsAnEmoji() {
        val long = "a".repeat(PadSample.MAX_NAME - 1) + "\uD83C\uDFB5" + "fin"
        val name = RemixCell(0, "x.wav", long).sanitized()!!.name
        assertEquals("a".repeat(PadSample.MAX_NAME - 1), name)
        assertTrue(RemixCell(0, "x.wav", "\uD83C\uDFB5".repeat(40)).sanitized()!!.name == "\uD83C\uDFB5".repeat(PadSample.MAX_NAME / 2))
    }
}
