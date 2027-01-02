package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.remix.BoardTestKit.wholeBox
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot REMIX-RETOUCHES, R6 (audit remix 12-15, § 6.6: « la liste des bouts est coupée après une rangée et demie ») :
 * « Avec 8 bouts, j'en vois au moins 4 sans défiler, ou bien « ↓ N autres » me dit qu'il y en a plus. » A 640 dp phone, the
 * app's bars taken off (560 dp for the cut).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h640dp-xxhdpi")
class PiecesTwoRowsTest {
    @get:Rule
    val compose = createComposeRule()

    @Test fun atTheNormalSize() = check(1f)

    @Test fun atTheLargeText() = check(1.3f)

    private fun check(scale: Float) {
        val cuts = CutTestKit.cuts(8)
        val model = CutTestKit.model(cuts)
        compose.setContent { CutTestKit.Screen(CutTestKit.Board(cuts), model, 560, scale) }
        compose.waitForIdle()
        val frame = compose.onNodeWithTag("frame").wholeBox()
        val seen = (0 until 8).count { i ->
            val nodes = compose.onAllNodesWithTag("cut_piece_play_$i").fetchSemanticsNodes()
            nodes.isNotEmpty() && run {
                val n = nodes.single()
                val shown = n.boundsInRoot
                val whole = n.size
                shown.height >= whole.height - 1f && shown.width >= whole.width - 1f && shown.bottom <= frame.bottom + 0.5f
            }
        }
        if (seen >= 4) return
        val sign = compose.onAllNodesWithTag("scroll_hint_words", useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("$scale: $seen bouts seen of 8, no « ↓ N autres »", sign.isNotEmpty())
    }
}
