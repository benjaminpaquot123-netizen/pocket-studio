package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot REMIX-FABLE-V376, D5 (scenario « remix_autres »): one touch on « ↓ N autres » brings the hidden pieces up. Seen in
 * the robot's run against the real app: the chip was touched and the pieces stayed where they were.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xxhdpi")
class PiecesChipBringsThemUpV376Test {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun oneTouchOnTheChipShowsAPieceThatWasHidden() {
        val cuts = CutTestKit.cuts(8)
        compose.setContent { CutTestKit.Screen(CutTestKit.Board(cuts), CutTestKit.model(cuts), 640, 1f, widthDp = 360) }
        compose.waitForIdle()
        fun top() = compose.onNodeWithTag("cut_loop").fetchSemanticsNode().positionInRoot.y
        val before = top()
        assertTrue("no « ↓ N autres » to touch", compose.onAllNodesWithTag("scroll_hint", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        compose.onNodeWithTag("scroll_hint", useUnmergedTree = true).performClick()
        compose.mainClock.advanceTimeBy(2_000)
        compose.waitForIdle()
        val after = top()
        val density = compose.density.density
        assertTrue("the pieces went up by ${(before - after) / density} dp only after « ↓ N autres »", before - after > 48 * density)
        val piece = compose.onAllNodesWithTag("cut_piece_play_1", useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()?.boundsInRoot
        assertTrue("the second piece is still out of sight after « ↓ N autres »: $piece", piece != null && piece.height > 0f)
    }
}
