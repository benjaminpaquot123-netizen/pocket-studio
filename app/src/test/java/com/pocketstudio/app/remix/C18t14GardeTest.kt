package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.ShelfHealth
import com.pocketstudio.model.SongCuts
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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

    /** « Tout de suite »: on the cut screen too, whose messages are the board's; told again to a board made later. */
    @Test
    fun theCutScreenSaysItWithItsNextGesture() {
        val dir = tmp.newFolder("shelf")
        refusing(dir)
        val store = CutShelfStore(dir)
        WorkshopTestKit.seed(store, "a", "Chanson A", 3)
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        repeat(2) { n ->
            val board = StemBoardRouter(scope, WorkshopTestKit.RouterHost(WorkshopTestKit.project("a"), store), WorkshopTestKit.Edits(), WorkshopTestKit.Player())
            board.saveCuts(SongCuts("a"))
            val said = board.state.value.message.orEmpty()
            assertTrue("board $n says: $said", said.contains("ne sont pas gardés"))
            board.saveCuts(SongCuts("a"))
            assertEquals("said once", said, board.state.value.message)
        }
        scope.cancel()
    }

    /** From the fresh review: a send hid the warning while it worked, then covered it; the next cuts said nothing. */
    @Test
    fun aSendNeverCoversThatThePiecesAreNotKept() {
        for (several in listOf(false, true)) {
            val dir = tmp.newFolder("shelf$several")
            refusing(dir)
            val store = CutShelfStore(dir)
            val song = CompletableDeferred<Unit>()
            val real = WorkshopTestKit.RouterHost(WorkshopTestKit.project("a"), store)
            val host = object : StemBoardHost by real {
                override suspend fun <T> withSong(setId: String, block: (StemSource) -> T): T? {
                    song.await()
                    return real.withSong(setId, block)
                }
            }
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
            val board = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
            board.saveCuts(SongCuts("a"))
            val sels = listOf(StemSelection("a", 0, 0, 48_000), StemSelection("a", 0, 48_000, 96_000))
            if (several) board.sendPieces(sels, StemDestination.Live) else board.send(sels[0], StemDestination.Live)
            assertTrue("the send works", board.state.value.busy != null)
            WorkshopTestKit.seed(store, "a", "Chanson A", 1)
            song.complete(Unit)
            assertEquals(null, board.state.value.busy)
            val said = board.state.value.message.orEmpty()
            assertEquals("said once, after the send: $said", 2, said.split("ne sont pas gardés").size)
            assertTrue("the send is still said: $said", said.lines().size > 1)
            // Closed, then another cut: its pieces are lost too, and it is said again.
            board.dismissMessage()
            WorkshopTestKit.seed(store, "b", "Chanson B", 1)
            assertTrue("said again", board.state.value.message.orEmpty().contains("ne sont pas gardés"))
            scope.cancel()
        }
    }
}
