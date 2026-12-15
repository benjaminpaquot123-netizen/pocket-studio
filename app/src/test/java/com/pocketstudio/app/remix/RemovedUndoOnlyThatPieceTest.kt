package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Remix code 1215, R3/R4: « Le « Annuler » d'un bout supprimé ne ramène que ce bout : si j'ai changé autre chose
 * dans l'atelier depuis, ou retiré une chanson, il s'en va au lieu de défaire autre chose ou de ne rien faire. »
 * The banner undid the shelf's last act, whatever it was (a rename made since went instead), and stayed after a song
 * was taken out, its history gone: « Annuler » then did nothing.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class RemovedUndoOnlyThatPieceTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    /** The workshop with two pieces of « a » and one of « b »; the first piece of « a » deleted from its sheet. */
    private fun deleteOne(): CutShelfStore {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 2)
        WorkshopTestKit.seed(board.store, "b", "Chanson B", 1)
        val sets = listOf(WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A"))
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, sets, onClose = {}, first = "a") } }
        val id = board.store.pieces("a").first().id
        compose.onNodeWithTag("workshop_more_$id").performScrollTo().performClick()
        compose.onNodeWithTag("piece_sheet_delete").performScrollTo().performClick()
        compose.onNodeWithTag("workshop_removed").assertIsDisplayed()
        assertEquals(1, board.store.pieces("a").size)
        return board.store
    }

    @Test
    fun anotherChangeSinceTakesTheOfferAway() {
        val store = deleteOne()
        val other = store.pieces("a").single()
        compose.runOnIdle { store.rename("a", other.id, "Couplet") }
        compose.onNodeWithTag("workshop_removed").assertDoesNotExist()
        assertEquals("Couplet", store.pieces("a").single().name)
    }

    @Test
    fun aSongTakenOutLeavesNoUndoThatDoesNothing() {
        val store = deleteOne()
        compose.runOnIdle { store.removeSong("b") }
        compose.onNodeWithTag("workshop_removed").assertDoesNotExist()
        assertNull(store.cutsOf("b")?.stems?.firstOrNull()?.pieces?.firstOrNull())
    }
}
