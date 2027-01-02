package com.pocketstudio.app.remix

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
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
 * Lot CODE-REMIX (v36), D1: the « ↓ 6 autres » chip sat on « Boucle ». On a 360 dp phone, at 100 % and 130 %, whatever
 * the room the app's bars leave to the cut (560 to 700 dp), the chip never sits on « Boucle »; where the room shows the
 * tools (680 dp, a 360 x 800 phone, normal font), « Boucle » is seen whole on arrival, without touching the chip.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xxhdpi")
class LoopNotUnderChipTest {
    @get:Rule
    val compose = createComposeRule()

    @Test fun atTheNormalSize() = check(1f, "normal")

    @Test fun atTheLargeText() = check(1.3f, "large")

    private fun check(scale: Float, name: String) {
        val cuts = CutTestKit.cuts(8)
        var height by mutableIntStateOf(560)
        compose.setContent { CutTestKit.Screen(CutTestKit.Board(cuts), CutTestKit.model(cuts), height, scale, widthDp = 360) }
        for (h in 560..700 step 10) {
            height = h
            compose.waitForIdle()
            val loop = compose.onNodeWithTag("cut_loop").fetchSemanticsNode()
            val box = loop.boundsInRoot
            compose.onAllNodesWithTag("scroll_hint", useUnmergedTree = true).fetchSemanticsNodes().forEach { chip ->
                assertTrue("$scale, $h dp: « ↓ N autres » ${chip.boundsInRoot} on « Boucle » $box", !chip.boundsInRoot.overlaps(box))
            }
        }
        height = 680
        compose.waitForIdle()
        compose.onNodeWithTag("frame").captureRoboImage("screenshots/remix/loop_not_under_chip_$name.png")
        val frame = compose.onNodeWithTag("frame").wholeBox()
        val loop = compose.onNodeWithTag("cut_loop").fetchSemanticsNode()
        val box = loop.boundsInRoot
        if (scale == 1f) assertTrue("$scale: « Boucle » not seen whole: $box (${loop.size}) in $frame", box.height >= loop.size.height - 1f && box.bottom <= frame.bottom + 0.5f)
    }
}
