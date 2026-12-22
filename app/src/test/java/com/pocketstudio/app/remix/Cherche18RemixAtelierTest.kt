package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.Remix
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.coroutines.EmptyCoroutineContext

/** CHERCHE-18, zone remix (red tests, nothing repaired): a piece heard once its place is left or it is deleted. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixAtelierTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    /** The Remix page over a shelf of two pieces, its workshop opened, the first piece heard. */
    private fun heard(): Pair<WorkshopTestKit.ShelfBoard, String> {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 2)
        val sets = listOf(WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A"))
        compose.setContent { PocketStudioTheme { RemixScreen(RemixUi(true, SeparationState.Idle, sets), RemixActions(board = board)) } }
        compose.onNodeWithTag("workshop_door_a").performScrollTo().performClick()
        val piece = board.store.pieces("a").first().id
        compose.onNodeWithTag("workshop_tile_$piece").performScrollTo().performClick()
        compose.waitForIdle()
        assertNotNull("the piece is heard", board.state.value.playing)
        return board to piece
    }

    @Test
    fun leavingTheWorkshopStopsThePieceHeard() {
        val (board, _) = heard()
        compose.onNodeWithTag("workshop_back").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("workshop").assertDoesNotExist()
        assertNull("the workshop is closed and its piece still sounds", board.state.value.playing)
    }

    @Test
    fun deletingThePieceHeardStopsIt() {
        val (board, piece) = heard()
        compose.onNodeWithTag("workshop_more_$piece").performClick()
        compose.onNodeWithTag("piece_sheet_delete").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("the piece is gone", 1, board.store.pieces("a").size)
        assertNull("the piece is deleted and still sounds", board.state.value.playing)
    }

    @Test
    fun leavingTheTracksBoardStopsThePassageHeard() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        val frames = 60L * BOARD_RATE
        val peaks = StemPeakSource { StemPeaks.of(frames, 1) { _, count -> FloatArray(count) { 0.3f } } }
        val ui = StemBoardUi("song", "Ma chanson", frames, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)
        val remix = Remix("song", "Ma chanson", 120.0, 0.0)
        compose.setContent { PocketStudioTheme { RemixScreen(RemixUi(true, SeparationState.Idle, emptyList(), remix = remix, board = ui), RemixActions(board = board)) } }
        compose.onNodeWithTag("remix_open_board").performScrollTo().performClick()
        compose.onNodeWithTag("board").assertExists()
        compose.runOnIdle { board.play(StemSelection("song", VOCALS_STEM, 0, 20L * BOARD_RATE)) }
        compose.onNodeWithTag("board_close").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("board").assertDoesNotExist()
        assertNull("the board is closed and its passage still sounds", board.state.value.playing)
    }
}
