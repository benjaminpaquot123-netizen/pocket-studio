package com.pocketstudio.app.remix

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.remix.WorkshopTestKit.BAR
import com.pocketstudio.app.remix.WorkshopTestKit.FRAMES
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.PieceUse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** V2-045: « Après « Mettre à jour aussi », l'écran dit encore que la partie garde l'ancien bout. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xhdpi")
class T1803GardeAncienTest {
    @get:Rule
    val compose = createComposeRule()

    @get:Rule
    val tmp = TemporaryFolder()

    private var shown by mutableStateOf(true)

    /** A piece on pad 5 and in the « Refrain » part, its « Fin » pulled from bar 4 to 5, then the pad brought up to date. */
    private fun updated(): Pair<WorkshopTestKit.ShelfBoard, CutModel> {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 3)
        val piece = board.store.pieces("a").first { it.start == 2 * BAR }
        listOf(PieceUse(PieceUse.PAD, pad = 4), PieceUse(PieceUse.TRACK, part = "Refrain"))
            .forEach { board.store.use("a", piece.stem, piece.start, piece.end, it) }
        assertTrue(board.store.retouch("a", piece.id))
        val model = CutModel("a", FRAMES, 120.0, 0.0, board.savedCuts("a", FRAMES), {}, mode = AutoCut.Selection, shelf = board.store, title = "Chanson A")
            .also { it.stem = VOCALS_STEM }
        compose.setContent { if (shown) T1803Kit.Screen(board, model, 800, 1f, 411) }
        compose.runOnIdle { assertTrue(model.setSpanEdge(end = true, at = 5 * BAR)) }
        compose.onNodeWithTag("cut_span_update").performClick()
        compose.runOnIdle { board.state.value = board.state.value.copy(arrived = Arrival(board.sent.single().first)) }
        compose.onNodeWithTag("cut_span_update").assertDoesNotExist()
        return board to model
    }

    private fun saysTheOldIsKept() = compose.onNodeWithTag("cut_span_uses").assertTextContains("Refrain garde l'ancien", substring = true)

    @Test
    fun thePartStillKeepsTheOldPieceOnceThePadsAreUpToDate() {
        updated()
        saysTheOldIsKept()
    }

    @Test
    fun itStillSaysSoWhenTheScreenOpensAgain() {
        updated()
        compose.runOnIdle { shown = false }
        compose.waitForIdle()
        compose.runOnIdle { shown = true }
        saysTheOldIsKept()
    }

    /** Back on the bounds the part plays, nothing is old any more there: only the pad is behind. */
    @Test
    fun backOnTheOldBoundsNothingIsKeptOld() {
        val (_, model) = updated()
        compose.runOnIdle { assertTrue(model.setSpanEdge(end = true, at = 4 * BAR)) }
        val texts = compose.onNodeWithTag("cut_span_uses").fetchSemanticsNode().config.toString()
        assertTrue(texts, "garde l'ancien" !in texts)
        compose.onNodeWithTag("cut_span_update").assertExists()
    }

    /** Put again in the part from the workshop, as the line asks: the part plays the piece as it is now. */
    @Test
    fun putAgainFromTheWorkshopThePartIsNoLongerOld() {
        val (board, model) = updated()
        val sp = model.span!!
        val sel = StemSelection("a", VOCALS_STEM, sp.start, sp.end)
        compose.runOnIdle { shown = false }
        compose.waitForIdle()
        compose.runOnIdle {
            board.store.use("a", VOCALS_STEM, sp.start, sp.end, PieceUse(PieceUse.TRACK, part = "Refrain"))
            board.state.value = board.state.value.copy(arrived = Arrival(sel), landed = Landing(sel, Landing.Kind.TRACK, part = "Refrain"))
            shown = true
        }
        compose.waitForIdle()
        compose.runOnIdle { board.state.value = board.state.value.copy(landed = null) }
        val texts = compose.onNodeWithTag("cut_span_uses").fetchSemanticsNode().config.toString()
        assertTrue(texts, "garde l'ancien" !in texts)
    }
}
