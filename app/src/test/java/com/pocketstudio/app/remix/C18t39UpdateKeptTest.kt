package com.pocketstudio.app.remix

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.remix.WorkshopTestKit.BAR
import com.pocketstudio.app.remix.WorkshopTestKit.FRAMES
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.PieceUse
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.coroutines.EmptyCoroutineContext

/** C18-remix-62: « Tant que le pad joue l'ancien bout, l'écran me propose de le mettre à jour, même si je suis sorti entre-temps. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t39UpdateKeptTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun theUpdateIsStillOfferedAfterLeavingTheCut() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 3)
        val piece = board.store.pieces("a").first { it.start == 2 * BAR }
        board.store.use("a", piece.stem, piece.start, piece.end, PieceUse(PieceUse.PAD, pad = 4))
        assertTrue(board.store.retouch("a", piece.id))
        val model = CutModel("a", FRAMES, 120.0, 0.0, board.savedCuts("a", FRAMES), {}, mode = AutoCut.Selection, shelf = board.store, title = "Chanson A")
            .also { it.stem = VOCALS_STEM }
        val peaks = StemPeakSource { _ -> StemPeaks.of(FRAMES, 1) { _, count -> FloatArray(count) { 0.3f } } }
        val ui = StemBoardUi("a", "Chanson A", FRAMES, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)
        val shown = mutableStateOf(true)
        compose.setContent { PocketStudioTheme { if (shown.value) CutScreen(ui, board, onClose = {}, model = model) } }
        compose.runOnIdle { assertTrue(model.setSpanEdge(end = true, at = 5 * BAR)) }
        compose.onNodeWithTag("cut_span_update").assertExists()
        // « Retour », then « Retoucher » again: the pad still plays the old bounds.
        compose.runOnIdle { shown.value = false }
        compose.waitForIdle()
        compose.runOnIdle { shown.value = true }
        compose.waitForIdle()
        compose.onNodeWithTag("cut_span_uses").assertExists()
        assertTrue("nothing was sent to the pad", board.sent.isEmpty())
        compose.onNodeWithTag("cut_span_update").assertExists()
    }
}
