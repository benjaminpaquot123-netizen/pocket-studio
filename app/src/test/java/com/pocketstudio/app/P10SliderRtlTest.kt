package com.pocketstudio.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.ProSlider
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** Lot P-10, V2-309: « En arabe, la partie colorée d'un curseur va du bord droit jusqu'à la poignée. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class P10SliderRtlTest {
    @get:Rule
    val compose = createComposeRule()

    /** How many coloured pixels in the left and in the right fifth of a slider at a quarter. */
    private fun coloured(direction: LayoutDirection): Pair<Int, Int> {
        compose.setContent {
            PocketStudioTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Box(Modifier.width(300.dp).testTag("box")) { ProSlider(0.25f, {}, accent = Neon.Cyan) }
                }
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/p10/slider-$direction.png")
        val px = compose.onNodeWithTag("box").captureToImage().toPixelMap()
        fun count(xs: IntRange) = xs.sumOf { x -> (0 until px.height).count { y -> px[x, y].let { it.red - it.blue > 0.25f } } }
        val fifth = px.width / 5
        return count(0 until fifth) to count(px.width - fifth until px.width)
    }

    @Test
    fun inArabicTheColourRunsFromTheRightEdge() {
        val (left, right) = coloured(LayoutDirection.Rtl)
        assertTrue("left $left, right $right", left == 0 && right > 0)
    }

    @Test
    fun control_inFrenchItRunsFromTheLeftEdge() {
        val (left, right) = coloured(LayoutDirection.Ltr)
        assertTrue("left $left, right $right", left > 0 && right == 0)
    }
}
