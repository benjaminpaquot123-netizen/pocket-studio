package com.pocketstudio.app.live

import com.pocketstudio.model.RemixCell
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** C18T-AILLEURS, point 03c: two pieces with their own names in the Live's remix column. */
class C18tAilleursGridLabelTest {
    private fun label(name: String) = LiveRemixCells.gridLabel(RemixCell(0, "a.wav", name, 1, 120.0, 3, 0.0))

    @Test
    fun twoPiecesWithTheirOwnNamesAreToldApart() = assertNotEquals(label("Phrase 3"), label("Phrase 4"))

    @Test
    fun controlNumberedPiecesAreToldApart() {
        assertEquals("Voix 2 · 1", label("Voix 2"))
        assertNotEquals(label("Voix 2"), label("Voix 3"))
    }
}
