package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.ShelfHealth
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
 * Remix audit 1215, lot 4 (`health`): the shelf's list, found broken, was quietly an empty workshop: « Aucun bout »,
 * as if nothing had ever been cut. Now the workshop says it, and what to do; taken back from its backup, it says so.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class WorkshopLostSaysTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private fun open(board: WorkshopTestKit.ShelfBoard) {
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, listOf(set), onClose = {}) } }
    }

    @Test
    fun aBrokenListWithNoBackupIsSaidLost() {
        val dir = tmp.newFolder("shelf")
        File(dir, "index.json").writeText("{ broken")
        val board = WorkshopTestKit.ShelfBoard(dir)
        assertEquals(ShelfHealth.Lost, board.store.health)
        open(board)
        compose.onNodeWithTag("workshop_lost").assertExists()
        compose.onNodeWithTag("workshop_empty").assertExists()
        compose.onNodeWithTag("workshop_from_backup").assertDoesNotExist()
    }

    @Test
    fun aBrokenListTakenBackFromItsBackupIsSaidSoWithItsPieces() {
        val sound = tmp.newFolder("sound")
        val before = CutShelfStore(sound)
        WorkshopTestKit.seed(before, "a", "Chanson A", 2)
        val dir = tmp.newFolder("shelf")
        File(sound, "index.json").copyTo(File(dir, "index.bak"))
        File(dir, "index.json").writeText("{ broken")
        val board = WorkshopTestKit.ShelfBoard(dir)
        assertEquals(ShelfHealth.FromBackup, board.store.health)
        open(board)
        compose.onNodeWithTag("workshop_from_backup").assertExists()
        compose.onNodeWithTag("workshop_lost").assertDoesNotExist()
        board.store.pieces("a").forEach { compose.onNodeWithTag("workshop_tile_${it.id}").assertExists() }
        assertEquals(2, board.store.pieces("a").size)
    }

    @Test
    fun aSoundListSaysNothing() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 1)
        open(board)
        compose.onNodeWithTag("workshop_lost").assertDoesNotExist()
        compose.onNodeWithTag("workshop_from_backup").assertDoesNotExist()
    }
}
