package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.remix.BoardTestKit.wholeBox
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot CODE-REMIX (v36), D1: the « ↓ 6 autres » chip sat on « Boucle ». « Boucle » is always seen whole, never under the
 * chip, without unfolding anything, on a 360 dp phone (the app's bars taken off: 560 dp for the cut), at 100 % and 130 %.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class LoopNotUnderChipTest {
    @get:Rule
    val compose = createComposeRule()

    @Test fun atTheNormalSize() = check(1f, "normal")

    @Test fun atTheLargeText() = check(1.3f, "large")

    private fun check(scale: Float, name: String) {
        val cuts = CutTestKit.cuts(8)
        compose.setContent { CutTestKit.Screen(CutTestKit.Board(cuts), CutTestKit.model(cuts), 560, scale, widthDp = 360) }
        compose.waitForIdle()
        compose.onNodeWithTag("frame").captureRoboImage("screenshots/remix/loop_not_under_chip_$name.png")
        val frame = compose.onNodeWithTag("frame").wholeBox()
        val loop = compose.onNodeWithTag("cut_loop").fetchSemanticsNode()
        val box = loop.boundsInRoot
        assertTrue("$scale: « Boucle » cut by the frame: $box in $frame", box.height >= loop.size.height - 1f && box.bottom <= frame.bottom + 0.5f)
        compose.onAllNodesWithTag("scroll_hint", useUnmergedTree = true).fetchSemanticsNodes().forEach { chip ->
            assertTrue("$scale: « ↓ N autres » ${chip.boundsInRoot} on « Boucle » $box", !chip.boundsInRoot.overlaps(box))
        }
    }
}
