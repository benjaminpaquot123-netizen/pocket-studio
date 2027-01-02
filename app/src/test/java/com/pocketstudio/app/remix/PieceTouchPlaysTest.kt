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
 * Lot REMIX-RETOUCHES, R5 (audit remix 12-15): « Je touche un bout : je l'entends, et un second toucher l'arrête. Pour le
 * choisir, je touche sa case, d'au moins 48 dp. » The tile's body (cut_piece_play_N) plays; the box (cut_piece_N, as the
 * robot's CMA-06 taps it) chooses.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class PieceTouchPlaysTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun touchPlaysAndTheBoxChooses() {
        val cuts = CutTestKit.cuts(3)
        val board = CutTestKit.Board(cuts)
        val model = CutTestKit.model(cuts)
        compose.setContent { CutTestKit.Screen(board, model, 900) }
        compose.waitForIdle()
        val dp = compose.density.density
        val body = compose.onNodeWithTag("cut_piece_play_0").wholeBox()
        assertTrue("the body that plays is a finger's whole tile (${body.width / dp} × ${body.height / dp} dp)", body.width / dp >= 96f && body.height / dp >= 64f)
        compose.onNodeWithTag("cut_piece_play_0").performClick()
        compose.waitForIdle()
        assertEquals("a touch plays the bout", 1, board.played.size)
        compose.onNodeWithTag("cut_piece_play_0").performClick()
        compose.waitForIdle()
        assertEquals("a second touch stops it", 1, board.stops)
        val box = compose.onNodeWithTag("cut_piece_0").wholeBox()
        assertTrue("the box is at least 48 dp (${box.width / dp} × ${box.height / dp})", box.width / dp >= 47.5f && box.height / dp >= 47.5f)
        compose.onNodeWithTag("cut_piece_0").performClick()
        compose.waitForIdle()
        assertEquals("the box chooses", listOf(0), model.chosen)
        assertEquals("the box does not play", 1, board.played.size)
    }
}
