package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.Executor

/**
 * Lot REMIX-BANC-V36, rest of CODE-REMIX: « L'Atelier et la Découpe s'ouvrent à froid sans saccade : rien n'est lu
 * du téléphone sur le fil de l'écran. » The workshop asked the shelf's health as it opened, and the cut screen its
 * song's cuts: both read the phone on the main thread when the read behind had not finished.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class ShelfOpensWithoutReadingTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private class Later : Executor {
        val queue = ArrayDeque<Runnable>()
        override fun execute(command: Runnable) { queue.addLast(command) }
        fun runAll() { while (queue.isNotEmpty()) queue.removeFirst().run() }
    }

    private fun seeded(): java.io.File {
        val dir = tmp.newFolder("shelf")
        WorkshopTestKit.seed(WorkshopTestKit.ShelfBoard(dir).store, "a", "Chanson A", 2)
        return dir
    }


    @Test
    fun theWorkshopOpensColdWithoutReadingThePhone() {
        val dir = seeded()
        val later = Later()
        val store = CutShelfStore(dir, later)
        val board = object : StemBoardActions by WorkshopTestKit.ShelfBoard(tmp.newFolder("other")) {
            override fun cutShelf() = store
        }
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, emptyList(), onClose = {}) } }
        compose.waitForIdle()
        assertNull("the shelf was read on the screen's thread", store.shelf.value.song("a"))
        compose.onNodeWithTag("shelf_loading").assertExists()
        compose.runOnIdle { later.runAll() }
        compose.waitForIdle()
        compose.onNodeWithTag("shelf_loading").assertDoesNotExist()
        assertEquals(2, store.shelf.value.song("a")?.pieces?.size)
    }

    @Test
    fun theCutWaitsForTheShelfWithoutReadingThePhone() {
        val dir = seeded()
        val later = Later()
        val store = CutShelfStore(dir, later)
        var shown = 0
        compose.setContent { PocketStudioTheme { WhenShelfRead(store) { shown++ } } }
        compose.waitForIdle()
        assertNull("the shelf was read on the screen's thread", store.shelf.value.song("a"))
        assertEquals("the cut opened before its shelf was read", 0, shown)
        compose.runOnIdle { later.runAll() }
        compose.waitForIdle()
        assertEquals(1, shown)
    }
}
