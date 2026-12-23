package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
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

/** Lot C18T-14, from the hunt CHERCHE-18 (C18-remix-25): the pieces the phone refuses to write are said, with a way out. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class C18t14GardeTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    /** A shelf whose storage refuses every write: its temporary file is a folder that is not empty. */
    private fun refusing(dir: File) = File(dir, "index.json.tmp/x").mkdirs()

    @Test
    fun piecesThatCouldNotBeSavedAreSaid() {
        val dir = tmp.newFolder("shelf")
        refusing(dir)
        val board = WorkshopTestKit.ShelfBoard(dir)
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 3)
        assertEquals("nothing was written", 0, CutShelfStore(dir).pieces("a").size)
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, emptyList(), onClose = {}) } }
        compose.onNodeWithTag("workshop_unsaved").assertIsDisplayed()
        // The list itself is sound: the clean-up of old songs, which frees room, must go on.
        assertEquals(ShelfHealth.Sound, board.store.health)
        // The storage writes again: asked again, the pieces are kept and nothing more is said.
        File(dir, "index.json.tmp").deleteRecursively()
        compose.onNodeWithTag("workshop_unsaved_retry").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("workshop_unsaved").assertDoesNotExist()
        assertEquals(3, CutShelfStore(dir).pieces("a").size)
    }

    @Test
    fun controlPiecesSavedSayNothing() {
        val dir = tmp.newFolder("shelf")
        val board = WorkshopTestKit.ShelfBoard(dir)
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 3)
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, emptyList(), onClose = {}) } }
        compose.onNodeWithTag("workshop_unsaved").assertDoesNotExist()
        assertEquals(3, CutShelfStore(dir).pieces("a").size)
    }
}
