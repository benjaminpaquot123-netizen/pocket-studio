package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.remix.WorkshopTestKit.BAR
import com.pocketstudio.app.remix.WorkshopTestKit.FRAMES
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.PieceUse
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
import kotlin.coroutines.EmptyCoroutineContext

/** C18-remix-24: « Si la mise à jour est refusée, le bouton reste et je peux le retoucher. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t39UpdateRefusedTest {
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
        // V2-046 (replaces the scroll to the button): « Je change un bout déjà posé : « Mettre à jour aussi » est visible sans défiler. »
        compose.onNodeWithTag("cut_span_update").assertIsDisplayed().performClick()
        compose.waitForIdle()
        assertTrue("another sound was being made: refused", host.real.livePuts.isEmpty())
        assertEquals(
            "« Mettre à jour aussi » was refused (« ${board.state.value.message} ») and left: the pad keeps the old sound",
            1, compose.onAllNodesWithTag("cut_span_update").fetchSemanticsNodes().size,
        )
    }
}
