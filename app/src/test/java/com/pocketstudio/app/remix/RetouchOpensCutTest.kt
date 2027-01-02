package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.remix.WorkshopTestKit.BAR
import com.pocketstudio.app.remix.WorkshopTestKit.FRAMES
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.Remix
import com.pocketstudio.model.ShelfPiece
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.coroutines.EmptyCoroutineContext

/**
 * Remix audit 1215, X5: « « Retoucher dans la chanson › » rouvre la découpe sur les bornes du bout. »
 * A piece of the workshop could be heard, renamed, sent; to move its bounds, it had to be cut again from nothing.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class RetouchOpensCutTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val peaks = StemPeakSource { _ -> StemPeaks.of(FRAMES, 1) { _, count -> FloatArray(count) { 0.3f } } }

    /** The song « a » open on the Remix page, three phrases of the voice cut; the second one retouched from its sheet. */
    private fun retouchTheSecond(): Pair<WorkshopTestKit.ShelfBoard, ShelfPiece> {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 3)
        val piece = board.store.pieces("a").first { it.start == 2 * BAR }
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        val ui = StemBoardUi("a", "Chanson A", FRAMES, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)
        compose.setContent {
            PocketStudioTheme {
                RemixScreen(RemixUi(true, SeparationState.Idle, listOf(set), remix = Remix("a", "Chanson A", 120.0, 0.0), board = ui), RemixActions(board = board))
            }
        }
        compose.onNodeWithTag("workshop_door_a").performScrollTo().performClick()
        compose.onNodeWithTag("workshop_more_${piece.id}").performScrollTo().performClick()
        compose.onNodeWithTag("piece_sheet_retouch").performScrollTo().performClick()
        return board to piece
    }

    @Test
    fun retouchingAPieceOpensTheCutOnItsBoundsAndComesBackToTheWorkshop() {
        val (board, piece) = retouchTheSecond()
        compose.onNodeWithTag("cut_screen").assertExists()
        compose.onNodeWithTag("cut_stem_$VOCALS_STEM").assertIsSelected()
        compose.onNodeWithTag("cut_auto").assertTextContains("Un bout", substring = true)
        // « Un bout » is the piece itself: its bounds, its identity.
        val span = board.store.cutsOf("a")?.of(VOCALS_STEM)?.span
        assertNotNull("« Un bout » placed on the piece", span)
        span!!
        assertEquals(piece.start, span.start)
        assertEquals(piece.end, span.end)
        assertEquals(piece.id, span.id)
        compose.onNodeWithTag("cut_span_length", useUnmergedTree = true).assertTextContains("0:04", substring = true)
        // The workshop still has its three pieces, none more.
        assertEquals(3, board.store.pieces("a").size)
        // « Retour »: back where the retouch came from.
        compose.onNodeWithTag("cut_close").performClick()
        compose.onNodeWithTag("workshop").assertExists()
        compose.onNodeWithTag("workshop_tile_${piece.id}").assertExists()
    }

    @Test
    fun movingTheBarsChangesTheSamePiece() {
        val (board, piece) = retouchTheSecond()
        // The cut as the screen opens it, on the shelf the retouch prepared.
        val model = CutModel("a", FRAMES, 120.0, 0.0, board.savedCuts("a", FRAMES), {}, mode = AutoCut.Selection, shelf = board.store, title = "Chanson A")
            .also { it.stem = VOCALS_STEM }
        assertEquals(piece.id, model.span?.id)
        assertTrue(model.setSpanEdge(end = true, at = 5 * BAR))
        val pieces = board.store.pieces("a")
        assertEquals("no new piece: the same one moved", 3, pieces.size)
        val moved = pieces.first { it.id == piece.id }
        assertEquals(piece.start, moved.start)
        assertEquals(5 * BAR, moved.end)
        assertEquals(piece.name, moved.name)
        assertEquals(piece.color, moved.color)
    }
}
