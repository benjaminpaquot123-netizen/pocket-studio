package com.pocketstudio.app.remix

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.model.Remix
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.coroutines.EmptyCoroutineContext

/**
 * Remix audit 1215, P6: « Dans le tableau des pistes, un bouton « Découper » ouvre la découpe sur la piste que je
 * regarde. » The board and the cut screen were two doors off the Remix page with no way from one to the other.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class BoardOpensCutTest {
    @get:Rule
    val compose = createComposeRule()

    private val frames = 60L * BOARD_RATE

    private class Actions : StemBoardActions {
        override val state = kotlinx.coroutines.flow.MutableStateFlow(StemBoardState())
        override fun play(sel: StemSelection) {}
        override fun stop() {}
        override fun send(sel: StemSelection, dest: StemDestination) {}
        override fun chop(setId: String, stem: Int, max: Int) {}
    }

    private val peaks = StemPeakSource { stem -> StemPeaks.of(frames, 1) { start, count -> FloatArray(count) { i -> 0.2f + 0.1f * (((start + i) / 5000 + stem) % 7) } } }

    private fun show() {
        val board = StemBoardUi("song", "Ma chanson", frames, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)
        val remix = Remix("song", "Ma chanson", 120.0, 0.0)
        val actions = RemixActions(board = Actions())
        compose.setContent {
            PocketStudioTheme { RemixScreen(RemixUi(true, SeparationState.Idle, emptyList(), remix = remix, board = board), actions) }
        }
        compose.onNodeWithTag("remix_open_board").performScrollTo().performClick()
        compose.onNodeWithTag("board").assertExists()
    }

    @Test
    fun theBoardsCutButtonOpensTheCutOnTheTrackLookedAtAndBackReturnsToTheBoard() {
        show()
        // Looking at the drums: a stretch chosen on their track.
        compose.onNodeWithTag("board_track_0").performTouchInput {
            down(Offset(width * 0.2f, centerY))
            moveTo(Offset(width * 0.4f, centerY))
            up()
        }
        compose.onNodeWithTag("board_cut").performScrollTo().performClick()
        compose.onNodeWithTag("cut_screen").assertExists()
        compose.onNodeWithTag("cut_stem_0").assertIsSelected()
        compose.onNodeWithTag("cut_stem_3").assertIsNotSelected()
        // Back from the cut: the board again, not the Remix page.
        compose.onNodeWithTag("cut_close").performClick()
        compose.onNodeWithTag("cut_screen").assertDoesNotExist()
        compose.onNodeWithTag("board").assertExists()
    }

    @Test
    fun withNothingChosenTheCutButtonIsThereAndOpensTheCut() {
        show()
        compose.onNodeWithTag("board_cut").performScrollTo().performClick()
        compose.onNodeWithTag("cut_screen").assertExists()
    }
}
