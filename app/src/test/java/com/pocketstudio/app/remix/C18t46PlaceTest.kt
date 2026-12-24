package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.remix.BoardTestKit.wholeBox
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18T-46, V1-073 and V1-077: a message or a ticked tile never moves what the thumb is about to touch. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class C18t46PlaceTest {
    @get:Rule
    val compose = createComposeRule()

    private class Song : StemBoardActions by NoStemBoardActions {
        override val state = MutableStateFlow(StemBoardState())
        val sent = mutableListOf<StemDestination>()
        override fun send(sel: StemSelection, dest: StemDestination) { sent += dest }
        override fun sendPieces(sels: List<StemSelection>, dest: StemDestination) { sent += dest }
    }

    private val long = "« Voix 1 » est sur une nouvelle piste audio, à la mesure 5, au début de « Refrain »."

    private fun box(tag: String): Rect = compose.onNodeWithTag(tag, useUnmergedTree = true).wholeBox()

    // --- V1-077: « Un message apparaît : « Sur un pad » reste à sa place et reçoit mon toucher. » ---

    @Test fun aMessageLeavesTheBoardsPadButtonInItsPlace() = board(411, 700, 1f)

    @Test fun aMessageLeavesTheBoardsPadButtonInItsPlaceOnAShortScreen() = board(360, 520, 1f)

    @Test fun aMessageLeavesTheBoardsPadButtonInItsPlaceInLargeText() = board(411, 640, 1.3f)

    @Test fun aMessageLeavesTheBoardsPadButtonInItsPlaceInTheLargestText() = board(411, 700, 2f)

    @Test
    @Config(qualifiers = "w891dp-h411dp-land-xxhdpi")
    fun aMessageLeavesTheBoardsPadButtonInItsPlaceLyingDown() = board(891, 340, 1f)

    private fun board(width: Int, height: Int, scale: Float) {
        val view = StemBoardView(BoardTestKit.FRAMES)
        val song = Song()
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, scale)) {
                PocketStudioTheme {
                    Box(Modifier.size(width.dp, height.dp).testTag("frame")) {
                        StemBoard(BoardTestKit.ui(), song, onClose = {}, view = view, onCut = {})
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.runOnIdle { view.select(3, 4 * 48_000L, 12 * 48_000L) }
        compose.onNodeWithTag("board_to_pad").performScrollTo()
        compose.waitForIdle()
        val before = box("board_to_pad")
        compose.runOnIdle { song.state.value = StemBoardState(message = long) }
        compose.waitForIdle()
        assertEquals("« Sur un pad » moved under the message", before, box("board_to_pad"))
        val said = box("board_answer")
        assertTrue("the message $said covers « Sur un pad » $before", !said.overlaps(before))
        compose.onNodeWithTag("frame").performTouchInput { click(before.center) }
        compose.waitForIdle()
        assertEquals("the touch did not reach « Sur un pad »", 1, song.sent.size)
    }

    @Test
    fun aMessageLeavesTheCutsPadButtonInItsPlace() {
        val song = Song()
        val model = CutTestKit.model(CutTestKit.cuts(6))
        compose.setContent {
            PocketStudioTheme { Box(Modifier.size(411.dp, 700.dp).testTag("frame")) { CutScreen(BoardTestKit.ui(), song, onClose = {}, model = model) } }
        }
        compose.runOnIdle { if (0 !in model.chosen) model.toggleChosen(0) }
        compose.waitForIdle()
        val before = box("cut_to_pads")
        compose.runOnIdle { song.state.value = StemBoardState(message = long) }
        compose.waitForIdle()
        assertEquals(before, box("cut_to_pads"))
        assertTrue(!box("cut_message").overlaps(before))
        compose.onNodeWithTag("frame").performTouchInput { click(before.center) }
        compose.waitForIdle()
        assertEquals(1, song.sent.size)
    }

    // --- V1-073: « Je coche une tuile en bas : elle reste visible au-dessus du message et de la barre. » ---

    @Test fun aTileTickedAtTheBottomStaysInSight() = tick(640, 1f)

    @Test fun aTileTickedAtTheBottomStaysInSightInLargeText() = tick(700, 1.3f)

    private fun tick(height: Int, scale: Float) {
        val board = CutTestKit.Board(CutTestKit.cuts(8))
        val model = CutTestKit.model(CutTestKit.cuts(8))
        compose.setContent { CutTestKit.Screen(board, model, height, scale) }
        compose.runOnIdle { model.chosen.toList().forEach { model.toggleChosen(it) } }
        compose.onNodeWithTag("cut_piece_7", useUnmergedTree = true).performScrollTo()
        // The list inside the column went to its end; the column too.
        val all = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange), useUnmergedTree = true)
        for (i in all.fetchSemanticsNodes().indices) all[i].performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, 5000f) }
        compose.waitForIdle()
        val before = box("cut_piece_play_7")
        val bar = box("cut_chosen")
        assertTrue("the tile $before is not above the bar $bar to begin with", before.bottom <= bar.top)
        compose.onNodeWithTag("cut_piece_7", useUnmergedTree = true).performTouchInput { click(center) }
        compose.runOnIdle { board.state.value = StemBoardState(message = long) }
        compose.waitForIdle()
        assertTrue("the tile was not ticked", 7 in model.chosen)
        val after = box("cut_piece_play_7")
        val seen = compose.onNodeWithTag("cut_piece_play_7", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertEquals("the tile moved away from the finger", before, after)
        assertEquals("the bar covers the tile just ticked", after.height, seen.height, 1f)
        assertTrue("the bar ${box("cut_chosen")} covers the tile $after", after.bottom <= box("cut_chosen").top + 0.5f)
        assertTrue("the message covers the tile", !box("cut_message").overlaps(after))
    }
}
