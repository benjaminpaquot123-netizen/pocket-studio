package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.pocketstudio.model.PieceUse
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Remix audit 1215, X4: « La fiche d'un bout me laisse le renommer, changer sa couleur, le dupliquer et le supprimer.
 * « Bout supprimé · Annuler », et rien n'est retiré d'un morceau qui l'utilise. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class PieceSheetTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private fun open(): Pair<WorkshopTestKit.ShelfBoard, String> {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 2)
        val sets = listOf(WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A"))
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, sets, onClose = {}) } }
        val id = board.store.pieces("a").first().id
        compose.onNodeWithTag("workshop_more_$id").performScrollTo().performClick()
        compose.onNodeWithTag("piece_sheet").assertIsDisplayed()
        return board to id
    }

    @Test
    fun theSheetRenamesRecolorsDuplicatesAndDeletesThenUndoes() {
        val (board, id) = open()
        val store = board.store
        fun piece() = store.pieces("a").firstOrNull { it.id == id }
        // The « ⋯ » corner opens the sheet, it plays nothing on its own.
        assertTrue(board.played.isEmpty())
        compose.onNodeWithTag("piece_sheet_name").performTextReplacement("Refrain")
        compose.onNodeWithTag("piece_sheet_name").performImeAction()
        assertEquals("Refrain", piece()?.name)
        compose.onNodeWithTag("piece_sheet_color_2").performClick()
        assertEquals(2, piece()?.color)
        compose.onNodeWithTag("piece_sheet_hear").performScrollTo().performClick()
        assertEquals(piece()!!.start, board.played.single().startFrame)
        compose.onNodeWithTag("piece_sheet_duplicate").performScrollTo().performClick()
        assertEquals(3, store.pieces("a").size)
        compose.onNodeWithTag("piece_sheet_delete").performScrollTo().performClick()
        assertNull(piece())
        assertEquals(2, store.pieces("a").size)
        compose.onNodeWithTag("piece_sheet").assertDoesNotExist()
        compose.onNodeWithTag("workshop_removed").assertTextContains("Bout supprimé", substring = true)
        compose.onNodeWithTag("workshop_removed_undo").performClick()
        assertNotNull(piece())
        assertEquals("Refrain", piece()?.name)
        compose.onNodeWithTag("workshop_removed").assertDoesNotExist()
    }

    @Test
    fun deletingAPieceASongUsesTakesNothingOutOfTheSong() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 2)
        val p = board.store.pieces("a").first()
        board.store.use("a", p.stem, p.start, p.end, PieceUse(PieceUse.PAD, pad = 4))
        val sets = listOf(WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A"))
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, sets, onClose = {}) } }
        compose.onNodeWithTag("workshop_more_${p.id}").performScrollTo().performClick()
        // Where it serves is said, and that deleting it here leaves it there.
        compose.onNodeWithTag("piece_sheet_uses").assertTextContains("Pad A5 du Live", substring = true)
        compose.onNodeWithTag("piece_sheet_uses").assertTextContains("Rien ne sera retiré de tes morceaux.", substring = true)
        compose.onNodeWithTag("piece_sheet_delete").performScrollTo().performClick()
        assertNull(board.store.pieces("a").firstOrNull { it.id == p.id })
        assertTrue(board.sent.isEmpty())
        assertEquals(0, board.undone)
    }

    @Test
    fun closingTheSheetKeepsATypedName() {
        val (board, id) = open()
        compose.onNodeWithTag("piece_sheet_name").performTextReplacement("Couplet")
        compose.onNodeWithTag("piece_sheet_close").performScrollTo().performClick()
        compose.onNodeWithTag("piece_sheet").assertDoesNotExist()
        assertEquals("Couplet", board.store.pieces("a").first { it.id == id }.name)
    }
}
