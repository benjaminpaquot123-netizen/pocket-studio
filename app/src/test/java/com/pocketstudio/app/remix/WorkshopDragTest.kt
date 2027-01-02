package com.pocketstudio.app.remix

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Remix audit 1215, X1: « Un appui long sur un bout le soulève ; la cible que je survole s'allume ; je lâche, c'est
 * posé. » The touch then the dock (W6, W7) stay: this is the same places, in one gesture.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class WorkshopDragTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private lateinit var board: WorkshopTestKit.ShelfBoard

    private fun open(): String {
        board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 2)
        board.parts = listOf("Intro" to 0, "Refrain" to 64)
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, listOf(set), onClose = {}) } }
        val tile = "workshop_tile_${board.store.pieces("a").first().id}"
        compose.onNodeWithTag(tile).performScrollTo()
        return tile
    }

    private fun centre(tag: String): Offset {
        val n = compose.onNodeWithTag(tag).fetchSemanticsNode()
        return n.positionInRoot + Offset(n.size.width / 2f, n.size.height / 2f)
    }

    private fun lit(tag: String, on: Boolean = true) = compose.onNodeWithTag(tag).assert(SemanticsMatcher.expectValue(DropHover, on))

    /** Holds [tile] down long enough to lift it, then moves the finger a hair. */
    private fun lift(tile: String) = compose.onNodeWithTag(tile).performTouchInput { down(center); advanceEventTime(800); moveBy(Offset(0f, 2f)) }

    /** Moves the finger (still down on [tile]) to the middle of [tag]. */
    private fun over(tile: String, tag: String) {
        val to = centre(tag) - centre(tile)
        compose.onNodeWithTag(tile).performTouchInput { moveTo(center + to) }
    }

    @Test
    fun aLongPressLiftsThePieceTheLiveLightsUnderTheFingerAndTheDropPutsItThere() {
        val tile = open()
        val piece = board.store.pieces("a").first()
        lift(tile)
        compose.onNodeWithTag("workshop_lifted").assertExists()
        over(tile, "workshop_to_live")
        lit("workshop_to_live")
        lit("workshop_to_pads", on = false)
        compose.onNodeWithTag(tile).performTouchInput { up() }
        assertEquals(StemSelection("a", piece.stem, piece.start, piece.end) to StemDestination.Live, board.sent.single())
        compose.onNodeWithTag("workshop_lifted").assertDoesNotExist()
        assertTrue("a long press lifts, it does not play", board.played.isEmpty())
    }

    @Test
    fun heldOverSurUnPadTheSixteenPadsOpenAndTheOneUnderTheFingerTakesThePiece() {
        val tile = open()
        lift(tile)
        over(tile, "workshop_to_pads")
        lit("workshop_to_pads")
        // A while over « Sur un pad » opens its pads, as a folder opens under a file held over it.
        compose.onNodeWithTag(tile).performTouchInput { advanceEventTime(1_000); moveBy(Offset(1f, 0f)) }
        compose.onNodeWithTag("workshop_pad_3").assertExists()
        over(tile, "workshop_pad_3")
        lit("workshop_pad_3")
        lit("workshop_pad_2", on = false)
        compose.onNodeWithTag(tile).performTouchInput { up() }
        assertEquals(StemDestination.LivePad(3), board.sent.single().second)
    }

    @Test
    fun heldOverDansLeMorceauThePartsOpenAndThePieceGoesAtTheStartOfTheOneDroppedOn() {
        val tile = open()
        lift(tile)
        over(tile, "workshop_to_track")
        compose.onNodeWithTag(tile).performTouchInput { advanceEventTime(1_000); moveBy(Offset(1f, 0f)) }
        over(tile, "workshop_part_1")
        lit("workshop_part_1")
        compose.onNodeWithTag(tile).performTouchInput { up() }
        assertEquals(StemDestination.Track(atStep = 64), board.sent.single().second)
    }

    @Test
    fun droppedWhereNothingTakesItThePieceGoesBackAndNothingIsPut() {
        val tile = open()
        lift(tile)
        over(tile, "workshop_count")
        compose.onNodeWithTag(tile).performTouchInput { up() }
        assertTrue(board.sent.isEmpty())
        compose.onNodeWithTag("workshop_lifted").assertDoesNotExist()
        compose.onNodeWithTag(tile).assertExists()
    }
}
