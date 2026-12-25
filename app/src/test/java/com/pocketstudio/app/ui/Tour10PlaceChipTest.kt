package com.pocketstudio.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.fadingHorizontalScroll
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 10, lot T10-PLACE, mo6/mo7: « Une rangée de puces coupée montre qu'il en reste d'autres » — a fade alone is
 * missed; the shared sideways row (fadingEdges, under every chip row of the app) draws an arrow at its cut end.
 * Read in pixels: chips are pure red on black, so a light grey pixel can only be the arrow.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Tour10PlaceChipTest {
    @get:Rule
    val compose = createComposeRule()

    private fun row(chips: Int, dir: LayoutDirection = LayoutDirection.Ltr) {
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides dir) {
                Box(Modifier.width(300.dp).background(Color.Black).testTag("row")) {
                    Row(Modifier.fadingHorizontalScroll()) {
                        repeat(chips) { Box(Modifier.size(width = 80.dp, height = 36.dp).background(Color.Red)) }
                        repeat(chips) { Box(Modifier.size(width = 6.dp, height = 36.dp)) }
                    }
                }
            }
        }
    }

    /** Grey arrow pixels in the left or right fifth of the row. */
    private fun arrowPixels(left: Boolean): Int {
        val map = compose.onNodeWithTag("row").captureToImage().toPixelMap()
        val band = map.width / 5
        var n = 0
        for (x in (if (left) 0 until band else map.width - band until map.width)) for (y in 0 until map.height) {
            val c = map[x, y]
            if (c.alpha > 0.5f && c.red > 0.45f && c.green > 0.45f && c.blue > 0.45f) n++
        }
        return n
    }

    @Test
    fun aCutRowShowsAnArrowAtItsEnd() {
        row(chips = 8)
        assertTrue("an arrow on the right of a cut row", arrowPixels(left = false) > 0)
        assertEquals("nothing waits before it: no arrow on the left", 0, arrowPixels(left = true))
    }

    @Test
    fun rightToLeftTheArrowIsOnTheLeft() {
        row(chips = 8, dir = LayoutDirection.Rtl)
        assertTrue("an arrow on the left in Arabic", arrowPixels(left = true) > 0)
        assertEquals(0, arrowPixels(left = false))
    }

    @Test
    fun aRowThatFitsShowsNoArrow() {
        row(chips = 2)
        assertEquals(0, arrowPixels(left = false) + arrowPixels(left = true))
    }
}
