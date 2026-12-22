package com.pocketstudio.app.remix

import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.remix.WorkshopTestKit.BAR
import com.pocketstudio.app.remix.WorkshopTestKit.FRAMES
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.PieceUse
import com.pocketstudio.ui.PocketStudioTheme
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

/** CHERCHE-18, zone remix (red test, nothing repaired): an update still owed to its pad, after a look at another track. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixMiseAJourPisteTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    /** « Un bout », moved while a pad plays it, then the drums shown and the voice again when [aside]. */
    private fun updatesOffered(aside: Boolean): Int {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 3)
        val piece = board.store.pieces("a").first { it.start == 2 * BAR }
        board.store.use("a", piece.stem, piece.start, piece.end, PieceUse(PieceUse.PAD, pad = 4))
        assertTrue(board.store.retouch("a", piece.id))
        val model = CutModel("a", FRAMES, 120.0, 0.0, board.savedCuts("a", FRAMES), {}, mode = AutoCut.Selection, shelf = board.store, title = "Chanson A")
            .also { it.stem = VOCALS_STEM }
        val peaks = StemPeakSource { _ -> StemPeaks.of(FRAMES, 1) { _, count -> FloatArray(count) { 0.3f } } }
        val ui = StemBoardUi("a", "Chanson A", FRAMES, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)
        compose.setContent { PocketStudioTheme { CutScreen(ui, board, onClose = {}, model = model) } }
        compose.runOnIdle { assertTrue(model.setSpanEdge(end = true, at = 5 * BAR)) }
        compose.waitForIdle()
        if (aside) {
            compose.onNodeWithTag("cut_stem_0").performClick()
            compose.waitForIdle()
            compose.onNodeWithTag("cut_stem_$VOCALS_STEM").performClick()
            compose.waitForIdle()
        }
        assertEquals("the same piece is shown again, its end moved", 5 * BAR, model.span?.end)
        assertTrue("nothing was sent to the pad", board.sent.isEmpty())
        compose.onNodeWithTag("cut_span_uses").assertExists()
        return compose.onAllNodes(hasTestTag("cut_span_update")).fetchSemanticsNodes().size
    }

    @Test
    fun theUpdateIsOfferedOnceThePieceIsMoved() = assertEquals(1, updatesOffered(aside = false))

    @Test
    fun theUpdateIsStillOfferedAfterALookAtTheDrums() = assertEquals(1, updatesOffered(aside = true))
}
