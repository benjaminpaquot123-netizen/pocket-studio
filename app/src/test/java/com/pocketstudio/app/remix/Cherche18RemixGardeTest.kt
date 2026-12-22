package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.remix.WorkshopTestKit.BAR
import com.pocketstudio.app.remix.WorkshopTestKit.FRAMES
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.PieceUse
import com.pocketstudio.model.ShelfHealth
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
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
import kotlin.coroutines.EmptyCoroutineContext

/** CHERCHE-18, zone remix (red tests, nothing repaired): what is said kept or updated, and is not. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixGardeTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    private class Busy(val real: WorkshopTestKit.RouterHost) : StemBoardHost by real {
        override fun busy() = true
    }

    private class Board(router: StemBoardRouter, val shelf: CutShelfStore) : StemBoardActions by router {
        override fun cutShelf() = shelf
        override fun savedCuts(setId: String, frames: Long) = shelf.cutsOf(setId)!!
    }

    @Test
    fun anUpdateRefusedCanBeAskedAgain() {
        val store = CutShelfStore(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(store, "a", "Chanson A", 3)
        val piece = store.pieces("a").first { it.start == 2 * BAR }
        store.use("a", piece.stem, piece.start, piece.end, PieceUse(PieceUse.PAD, pad = 4))
        assertTrue(store.retouch("a", piece.id))
        val host = Busy(WorkshopTestKit.RouterHost(WorkshopTestKit.project("a"), store))
        val board = Board(StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player()), store)
        val model = CutModel("a", FRAMES, 120.0, 0.0, store.cutsOf("a")!!, {}, mode = AutoCut.Selection, shelf = store, title = "Chanson A")
            .also { it.stem = VOCALS_STEM }
        val peaks = StemPeakSource { _ -> StemPeaks.of(FRAMES, 1) { _, count -> FloatArray(count) { 0.3f } } }
        val ui = StemBoardUi("a", "Chanson A", FRAMES, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)
        compose.setContent { PocketStudioTheme { CutScreen(ui, board, onClose = {}, model = model) } }
        compose.runOnIdle { assertTrue(model.setSpanEdge(end = true, at = 5 * BAR)) }
        compose.onNodeWithTag("cut_span_update").performScrollTo().performClick()
        compose.waitForIdle()
        assertTrue("another sound was being made: refused", host.real.livePuts.isEmpty())
        assertEquals(
            "« Mettre à jour aussi » was refused (« ${board.state.value.message} ») and left: the pad keeps the old sound",
            1, compose.onAllNodesWithTag("cut_span_update").fetchSemanticsNodes().size,
        )
    }

    @Test
    fun piecesThatCouldNotBeSavedAreSaid() {
        val dir = tmp.newFolder("shelf")
        // The storage refuses the write (full): the temporary file cannot be made.
        assertTrue(File(dir, "index.json.tmp").mkdir())
        val store = CutShelfStore(dir)
        WorkshopTestKit.seed(store, "a", "Chanson A", 3)
        assertEquals(3, store.pieces("a").size)
        val reopened = CutShelfStore(dir)
        assertTrue(
            "three pieces shown as kept, none after a restart, and the shelf says ${store.health}",
            reopened.pieces("a").size == 3 || store.health != ShelfHealth.Sound,
        )
    }
}
