package com.pocketstudio.app.remix

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.library.PiecesFolderUi
import com.pocketstudio.model.ShelfPiece
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Remix audit 1215, X2: the « Mes bouts » folder holds the workshop's real pieces, song by song. A touch hears one,
 * a second touch stops it, « Poser » hands it over; an empty shelf shows no folder at all.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class MyPiecesFolderContentTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    @Composable
    private fun Show(folder: PiecesFolderUi?) {
        PocketStudioTheme { folder?.content?.invoke() }
    }

    @Test
    fun theFolderShowsThePiecesHearsThemAndPutsThem() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "s1", "Ma chanson", 2)
        val put = mutableListOf<Pair<StemSelection, ShelfPiece>>()
        var folder: PiecesFolderUi? = null
        compose.setContent {
            folder = rememberPiecesFolder(board, "t") { sel, p -> put += sel to p }
            Show(folder)
        }
        assertEquals("two pieces counted", 2, folder?.count)
        compose.onNodeWithTag("t_pieces").assertIsDisplayed()
        assertTrue("the song is named", compose.onAllNodesWithText("Ma chanson").fetchSemanticsNodes().isNotEmpty())
        val first = board.store.shelf.value.pieces("s1").first()
        compose.onNodeWithTag("t_piece_${first.id}").performClick()
        assertEquals("a touch hears it", listOf(StemSelection("s1", first.stem, first.start, first.end)), board.played)
        compose.onNodeWithTag("t_piece_${first.id}").performClick()
        assertEquals("a second touch stops it", 1, board.stops)
        compose.onNodeWithTag("t_piece_put_${first.id}").performClick()
        assertEquals("« Poser » hands this piece over", first.id, put.single().second.id)
        assertEquals(first.start, put.single().first.startFrame)
    }

    @Test
    fun anEmptyShelfShowsNoFolder() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        var folder: PiecesFolderUi? = PiecesFolderUi(1) {}
        compose.setContent { folder = rememberPiecesFolder(board, "t") { _, _ -> } }
        compose.waitForIdle()
        assertNull("no piece, no folder", folder)
    }
}
