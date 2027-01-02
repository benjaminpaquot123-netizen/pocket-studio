package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.remix.WorkshopTestKit.BAR
import com.pocketstudio.model.PieceUse
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * V1-035, what T18-03 left: the pieces an earlier version shelved by itself stayed in the list of « Mes bouts ».
 * Nothing says which ones the user asked for: those that serve nowhere are put away under the others, none is lost.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xhdpi")
class RepRestesPlancheAnciensBoutsTest {
    @get:Rule
    val compose = createComposeRule()

    @get:Rule
    val tmp = TemporaryFolder()

    /** The shelf an earlier version left: three pieces, the first one on a pad. Only its index is there. */
    private fun oldShelf(): WorkshopTestKit.ShelfBoard {
        val from = tmp.newFolder("before")
        val before = WorkshopTestKit.ShelfBoard(from)
        WorkshopTestKit.seed(before.store, "a", "Chanson A", 3)
        before.store.use("a", VOCALS_STEM, 0L, 2 * BAR, PieceUse(PieceUse.PAD, pad = 4))
        val dir = tmp.newFolder("shelf")
        File(from, "index.json").copyTo(File(dir, "index.json"))
        return WorkshopTestKit.ShelfBoard(dir)
    }

    private fun show(board: WorkshopTestKit.ShelfBoard) {
        val sets = listOf(WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A"))
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, sets, onClose = {}) } }
        compose.waitForIdle()
    }

    private fun tiles(p: com.pocketstudio.model.ShelfPiece, n: Int) = compose.onAllNodesWithTag("workshop_tile_${p.id}").assertCountEquals(n)

    @Test
    fun theOldPiecesThatServeNowhereAreUnderTheOthers() {
        val board = oldShelf()
        val (placed, one, two) = board.store.pieces("a").sortedBy { it.start }
        show(board)
        tiles(placed, 1)
        listOf(one, two).forEach { tiles(it, 0) }
        compose.onNodeWithTag("workshop_older_a").performScrollTo().assertTextContains("2", substring = true)
        compose.onRoot().captureRoboImage("build/rep-restes-planche/atelier_range.png")
        compose.onNodeWithTag("workshop_older_a").performClick()
        compose.onRoot().captureRoboImage("build/rep-restes-planche/atelier_ouvert.png")
        listOf(placed, one, two).forEach { compose.onNodeWithTag("workshop_tile_${it.id}").performScrollTo().assertIsDisplayed() }
        assertEquals("nothing is lost", 3, board.store.pieces("a").size)
    }

    /** Put somewhere, an old piece is one of the user's own again. */
    @Test
    fun anOldPiecePutSomewhereComesBackWithTheOthers() {
        val board = oldShelf()
        val one = board.store.pieces("a").first { it.start == 2 * BAR }
        show(board)
        tiles(one, 0)
        compose.runOnIdle { board.store.use("a", one.stem, one.start, one.end, PieceUse(PieceUse.PAD, pad = 6)) }
        compose.waitForIdle()
        tiles(one, 1)
        compose.onNodeWithTag("workshop_older_a").performScrollTo().assertTextContains("1", substring = true)
    }

    /** Named or coloured by the user, an old piece is one of their own again, also once the app starts again. */
    @Test
    fun anOldPieceNamedOrColouredComesBackWithTheOthers() {
        val board = oldShelf()
        val (_, one, two) = board.store.pieces("a").sortedBy { it.start }
        board.store.rename("a", one.id, "Mon refrain")
        board.store.recolor("a", two.id, two.color + 1)
        val again = WorkshopTestKit.ShelfBoard(File(tmp.root, "shelf"))
        show(again)
        listOf(one, two).forEach { tiles(it, 1) }
        compose.onNodeWithTag("workshop_older_a").assertDoesNotExist()
    }

    /** What is made from now on is in sight, on this shelf and on a new one, also once the app starts again. */
    @Test
    fun thePiecesMadeSinceAreInSight() {
        val board = oldShelf()
        val old = board.store.pieces("a").map { it.id }
        board.store.duplicate("a", old.last())
        val again = WorkshopTestKit.ShelfBoard(File(tmp.root, "shelf"))
        val made = again.store.pieces("a").single { it.id !in old }
        show(again)
        tiles(made, 1)
        compose.onNodeWithTag("workshop_older_a").performScrollTo().assertTextContains("2", substring = true)
    }

    @Test
    fun aNewShelfPutsNothingAway() {
        val dir = tmp.newFolder("shelf")
        WorkshopTestKit.seed(WorkshopTestKit.ShelfBoard(dir).store, "a", "Chanson A", 3)
        val again = WorkshopTestKit.ShelfBoard(dir)
        show(again)
        again.store.pieces("a").forEach { tiles(it, 1) }
        compose.onNodeWithTag("workshop_older_a").assertDoesNotExist()
    }
}
