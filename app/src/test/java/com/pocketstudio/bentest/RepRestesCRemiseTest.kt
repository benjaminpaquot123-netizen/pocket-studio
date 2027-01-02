package com.pocketstudio.bentest

import androidx.compose.ui.geometry.Rect
import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.journey.JourneyDriver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * REP-RESTES-C, REMISE-PRISE: the robot's reset closes the Pad Live's take sheet by « Jeter la prise ». « Retour » asks
 * there whether to keep the take and leaves the sheet open, so it blocked the recipes after it.
 */
class RepRestesCRemiseTest {
    /** The take's sheet over the home screen: only « Jeter la prise » closes it. */
    private class Prise : JourneyDriver {
        val tags = mutableSetOf("padlive_take_sheet", "padlive_take_drop", "padlive_take_pad", "padlive_take_brick", "launch")
        val touched = mutableListOf<String>()
        override fun count(tag: String, merged: Boolean) = if (tag in tags) 1 else 0
        override fun bounds(tag: String) = Rect(0f, 0f, 10f, 10f)
        override fun scrollTo(tag: String) = Unit
        override fun click(tag: String) {
            touched += tag
            if (tag == "padlive_take_drop") tags.removeAll { it.startsWith("padlive_take") }
        }
        override fun idle(ms: Long) = Unit
        override fun tags(pattern: Regex) = tags.filter { pattern.matches(it) }
    }

    @Test
    fun theTakeSheetIsClosedByItsOwnButtonAndKeepsNothing() {
        val ecran = Prise()
        var retours = 0
        assertEquals("padlive_take_sheet", Remise.fermerFeuilles(Journey(ecran)) { retours++ })
        assertEquals("closed by its own button, not « retour »", 0, retours)
        assertEquals("the take is thrown away, put nowhere", listOf("padlive_take_drop"), ecran.touched)
        assertTrue("left open: ${ecran.tags}", ecran.tags == mutableSetOf("launch"))
    }
}
