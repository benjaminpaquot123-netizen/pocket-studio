package com.pocketstudio.app.remix

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-14, from the hunt CHERCHE-18: a piece carried by one finger while another finger touches the workshop. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t14DeuxDoigtsTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private lateinit var board: WorkshopTestKit.ShelfBoard
    private lateinit var set: StemSet

    private fun seed() {
        board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 2)
        board.parts = listOf("Intro" to 0, "Refrain" to 64)
        set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
    }

    private fun tile() = "workshop_tile_${board.store.pieces("a").first().id}"

    private fun centre(tag: String): Offset {
        val n = compose.onNodeWithTag(tag).fetchSemanticsNode()
        return n.positionInRoot + Offset(n.size.width / 2f, n.size.height / 2f)
    }

    private fun tileOf(n: Int) = "workshop_tile_${board.store.pieces("a")[n].id}"

    /** Carries the first piece to « Dans le Live »; on the way, a second finger touches [other] briefly (null: no second finger). */
    private fun carryFirstToLive(other: (() -> String)?) {
        seed()
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, listOf(set), onClose = {}) } }
        val first = board.store.pieces("a").first()
        val from = centre(tileOf(0))
        val second = other?.let { centre(it()) }
        val origin = compose.onNodeWithTag("workshop").fetchSemanticsNode().positionInRoot
        fun touch(block: androidx.compose.ui.test.TouchInjectionScope.() -> Unit) {
            compose.onNodeWithTag("workshop").performTouchInput(block)
            compose.waitForIdle()
        }
        touch { down(0, from - origin); advanceEventTime(800); moveBy(0, Offset(0f, 2f)) }
        compose.onNodeWithTag("workshop_lifted").assertExists()
        if (second != null) {
            touch { down(1, second - origin); advanceEventTime(60) }
            touch { up(1) }
        }
        val live = centre("workshop_to_live")
        touch { moveTo(0, live - origin) }
        compose.onNodeWithTag("workshop_lifted").assertExists()
        touch { up(0) }
        assertEquals(StemSelection("a", first.stem, first.start, first.end) to StemDestination.Live, board.sent.single())
    }

    @Test
    fun thePieceCarriedIsTheOnePutEvenWhenAnotherFingerTouchesAnotherPiece() = carryFirstToLive { tileOf(1) }

    /** From the fresh review: the other finger on a target sent the carried piece too. */
    @Test
    fun aPieceCarriedIsPutOnceWhenAnotherFingerTouchesATarget() = carryFirstToLive { "workshop_to_live" }

    @Test
    fun thePieceCarriedIsTheOnePutWhenAnotherFingerTouchesNothing() = carryFirstToLive { "workshop_count" }

    @Test
    fun thePieceCarriedAloneIsTheOnePut() = carryFirstToLive(null)
}
