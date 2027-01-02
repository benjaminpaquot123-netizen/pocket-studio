package com.pocketstudio.app.remix

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot C18T-14, from the hunt CHERCHE-18: « Mes bouts » emptied, or a song deleted from it.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class C18t14MesBoutsTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    // --- « Mes bouts » ---------------------------------------------------------------------------

    private fun openMyPieces() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 1)
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A", bytes = 1_000)
        compose.setContent { PocketStudioTheme { MyPiecesHost(board, listOf(set), onGo = {}) { Text("le morceau") } } }
        compose.waitForIdle()
        compose.onNodeWithTag("my_pieces").performClick()
        compose.onNodeWithTag("workshop_song_delete_a").performClick()
        compose.waitForIdle()
    }

    private fun there(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun myPiecesEmptiedNeverOffersADeadButton() {
        openMyPieces()
        compose.onNodeWithTag("workshop_delete_confirm").performClick()
        compose.waitForIdle()
        if (!there("workshop_empty_cut")) return
        compose.onNodeWithTag("workshop_empty_cut").performClick()
        compose.waitForIdle()
        assertTrue("« Découper une chanson » did nothing: the same empty sheet, the same button", !there("workshop_empty_cut"))
    }

    /** Nothing in [MyPiecesHost] can delete the separated tracks: it must not promise it. */
    @Test
    fun myPiecesNeverPromisesToEraseTheTracksItKeeps() {
        openMyPieces()
        val promised = compose.onAllNodes(
            hasText("pistes séparées seront effacés", substring = true) and hasAnyAncestor(hasTestTag("workshop_delete_dialog")), useUnmergedTree = true,
        ).fetchSemanticsNodes().isNotEmpty()
        compose.onNodeWithTag("workshop_delete_confirm").performClick()
        compose.waitForIdle()
        val left = java.io.File(tmp.root, "stems").walkTopDown().count { it.isFile }
        assertTrue("« ses pistes séparées seront effacés », and $left files of them are still there", !promised || left == 0)
    }

}
