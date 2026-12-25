package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18T-N2, point 14e: a name typed in a piece's sheet, then the piece deleted and brought back. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18tN2PieceNameTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private lateinit var board: WorkshopTestKit.ShelfBoard

    private fun typeAName(typed: String = "Couplet"): String {
        board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 2)
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        compose.setContent { PocketStudioTheme { MyPiecesHost(board, listOf(set), onGo = {}) { Box(Modifier.fillMaxSize()) } } }
        compose.onNodeWithTag("my_pieces").performClick()
        val piece = board.store.pieces("a").first().id
        compose.onNodeWithTag("workshop_more_$piece").performScrollTo().performClick()
        compose.onNodeWithTag("piece_sheet_name").performTextReplacement(typed)
        return piece
    }

    private fun nameOf(id: String) = board.store.pieces("a").firstOrNull { it.id == id }?.name

    @Test
    fun aNameTypedThenDeletedComesBackWithThePiece() {
        val piece = typeAName()
        compose.onNodeWithTag("piece_sheet_delete").performScrollTo().performClick()
        assertEquals("deleted", null, nameOf(piece))
        compose.onNodeWithTag("workshop_removed_undo").performClick()
        compose.waitForIdle()
        assertEquals("Couplet", nameOf(piece))
    }

    /** The field wiped out, then the piece deleted: it comes back with the name it had. */
    @Test
    fun aNameWipedOutThenDeletedComesBackAsItWas() {
        val piece = typeAName("")
        val had = nameOf(piece)
        compose.onNodeWithTag("piece_sheet_delete").performScrollTo().performClick()
        compose.onNodeWithTag("workshop_removed_undo").performClick()
        compose.waitForIdle()
        assertEquals(had, nameOf(piece))
    }

    @Test
    fun controlANameTypedThenDuplicatedIsKept() {
        val piece = typeAName()
        compose.onNodeWithTag("piece_sheet_duplicate").performScrollTo().performClick()
        assertEquals("Couplet", nameOf(piece))
    }
}
