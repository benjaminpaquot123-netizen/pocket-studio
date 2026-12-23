package com.pocketstudio.app.remix

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.remix.WorkshopTestKit.BAR
import com.pocketstudio.app.remix.WorkshopTestKit.FRAMES
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.Cuts
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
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

/** C18T-46, from CHERCHE-18: « Mesures » asked for after a drum piece of an older project was retouched. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class C18t46RetouchBarsTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private class Board(real: WorkshopTestKit.ShelfBoard) : StemBoardActions by real {
        override suspend fun autoCuts(setId: String, stem: Int, mode: AutoCut, from: Long, to: Long): List<LongRange> =
            Cuts.bars(from, to, 24_000.0, 0L)
    }

    /** The pieces shown once « Coupes › Mesures » was touched on the drums, one of them [retouched] from the workshop first or not. */
    private fun barsOfTheDrums(retouched: Boolean): String {
        val real = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        val store = real.store
        WorkshopTestKit.seed(store, "a", "Chanson A", 3)
        // A project of before the workshop carries its own drum pieces, without identity: they come into the workshop.
        store.adopt(SongCuts("a", listOf(StemCuts(0, listOf(CutPiece(0, BAR), CutPiece(BAR, 2 * BAR)), auto = "Bars"))), "Chanson A", FRAMES)
        val drum = store.pieces("a").first { it.stem == 0 }
        if (retouched) assertTrue(store.retouch("a", drum.id))
        val model = CutModel("a", FRAMES, 120.0, 0.0, store.cutsOf("a")!!, {}, mode = AutoCut.Selection, shelf = store, title = "Chanson A")
            .also { it.stem = 0 }
        val peaks = StemPeakSource { _ -> StemPeaks.of(FRAMES, 1) { _, count -> FloatArray(count) { 0.3f } } }
        val ui = StemBoardUi("a", "Chanson A", FRAMES, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)
        val board = Board(real)
        compose.setContent { PocketStudioTheme { CutScreen(ui, board, onClose = {}, model = model) } }
        compose.waitForIdle()
        compose.onNodeWithTag("cut_auto").performClick()
        compose.onNodeWithTag("cut_auto_${AutoCut.Bars.ordinal}").performClick()
        compose.waitForIdle()
        assertEquals(AutoCut.Bars, model.mode)
        return compose.onNodeWithTag("cut_count").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString { it.text }
    }

    @Test
    fun theBarsAreThereWhenNothingWasRetouched() = assertEquals("TES BOUTS · 30", barsOfTheDrums(retouched = false))

    @Test
    fun theBarsAreThereAfterARetouch() = assertEquals("TES BOUTS · 30", barsOfTheDrums(retouched = true))

    /** The other way round: a stem emptied by hand stays empty, its first cuts are not made again behind one's back. */
    @Test
    fun aStemEmptiedByHandStaysEmpty() {
        // As a project of before the auto cuts' name was kept, or cuts made by hand where nothing was found.
        val cuts = SongCuts("a", listOf(StemCuts(0, listOf(CutPiece(0, BAR), CutPiece(BAR, 2 * BAR)))))
        val model = CutModel("a", FRAMES, 120.0, 0.0, cuts, {}, mode = AutoCut.Bars).also { it.stem = 0 }
        assertTrue("two pieces, cut", model.cutYet)
        model.pieces.indices.forEach { if (it !in model.chosen) model.toggleChosen(it) }
        assertTrue(model.remove())
        assertEquals(emptyList<CutPiece>(), model.pieces)
        assertTrue("« Enlever » is no first visit", model.cutYet)
        model.undo()
        assertEquals("↶ gives them back", 2, model.pieces.size)
    }
}
