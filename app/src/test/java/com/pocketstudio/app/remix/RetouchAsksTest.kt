package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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

/**
 * Remix audit 1215, X6: « Si je retouche un bout qui sert ailleurs, on me le dit : « Il sert à 2 endroits · Mettre à
 * jour aussi ». Rien ne change en silence. »
 * Moving a piece's bars changed the shelf's piece; the pads it sat on kept the old sound, and nothing said so.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class RetouchAsksTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    private val peaks = StemPeakSource { _ -> StemPeaks.of(FRAMES, 1) { _, count -> FloatArray(count) { 0.3f } } }

    /** The second of three voice pieces, serving at [uses], opened in « Un bout » as « Retoucher » opens it. */
    private fun retouched(vararg uses: PieceUse): Pair<WorkshopTestKit.ShelfBoard, CutModel> {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 3)
        val piece = board.store.pieces("a").first { it.start == 2 * BAR }
        uses.forEach { board.store.use("a", piece.stem, piece.start, piece.end, it) }
        assertTrue(board.store.retouch("a", piece.id))
        val model = CutModel("a", FRAMES, 120.0, 0.0, board.savedCuts("a", FRAMES), {}, mode = AutoCut.Selection, shelf = board.store, title = "Chanson A")
            .also { it.stem = VOCALS_STEM }
        val ui = StemBoardUi("a", "Chanson A", FRAMES, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)
        compose.setContent { PocketStudioTheme { CutScreen(ui, board, onClose = {}, model = model) } }
        return board to model
    }

    @Test
    fun aPieceThatServesElsewhereSaysSoAndUpdatesItsPadsOnAsk() {
        val (board, model) = retouched(PieceUse(PieceUse.PAD, pad = 4), PieceUse(PieceUse.TRACK, part = "Refrain"))
        val id = model.span!!.id
        compose.onNodeWithTag("cut_span_uses").performScrollTo().assertTextContains("Il sert à 2 endroits", substring = true)
        // S-55-3 (lot P-55, replaces « Pad 5 »): « Les messages sur un pad du Live me disent sa page et son numéro (« pad B3 »), jamais « pad 19 » seul. »
        compose.onNodeWithTag("cut_span_uses").assertTextContains("Pad A5", substring = true)
        // Nothing moved yet: nothing to bring up to date.
        compose.onNodeWithTag("cut_span_update").assertDoesNotExist()

        compose.runOnIdle { assertTrue(model.setSpanEdge(end = true, at = 5 * BAR)) }
        // V2-046 (replaces the scroll to the button): « Je change un bout déjà posé : « Mettre à jour aussi » est visible sans défiler. »
        compose.onNodeWithTag("cut_span_update").assertIsDisplayed().assertTextContains("Mettre à jour aussi", substring = true)
        // The song's track cannot be changed in place: said, not hidden.
        compose.onNodeWithTag("cut_span_uses").assertTextContains("Refrain garde l'ancien", substring = true)
        assertTrue("nothing sent before the ask", board.sent.isEmpty())

        compose.onNodeWithTag("cut_span_update").performClick()
        compose.runOnIdle {
            val (sel, dest) = board.sent.single()
            assertEquals(StemDestination.LivePads(listOf(4)), dest)
            assertEquals(VOCALS_STEM, sel.stem)
            assertEquals(2 * BAR, sel.startFrame)
            assertEquals(5 * BAR, sel.endFrame)
            // Still « Un bout » on the same piece: an update is no new piece.
            assertEquals(id, model.span?.id)
        }
        // C18-remix-24 (C18T-39) replaces « the click alone takes the button away »: « Si la mise à jour est refusée, le
        // bouton reste et je peux le retoucher. » It leaves once the sound has landed, until the bars move again.
        compose.onNodeWithTag("cut_span_update").assertExists()
        compose.runOnIdle { board.state.value = board.state.value.copy(arrived = Arrival(board.sent.single().first)) }
        compose.onNodeWithTag("cut_span_update").assertDoesNotExist()
        compose.onNodeWithTag("cut_span_uses").assertExists()
    }

    @Test
    fun aPieceServingNowhereSaysNothing() {
        val (board, model) = retouched()
        compose.onNodeWithTag("cut_span_uses").assertDoesNotExist()
        compose.runOnIdle { assertTrue(model.setSpanEdge(end = true, at = 5 * BAR)) }
        compose.onNodeWithTag("cut_span_uses").assertDoesNotExist()
        compose.onNodeWithTag("cut_span_update").assertDoesNotExist()
        assertTrue(board.sent.isEmpty())
    }

    @Test
    fun theUpdateReplacesEachOfItsLivePadsInPlace() {
        val store = CutShelfStore(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(store, "a", "Chanson A", 2)
        val piece = store.pieces("a").first()
        val pad5 = PieceUse(PieceUse.PAD, pad = 4)
        val pad7 = PieceUse(PieceUse.PAD, pad = 6)
        store.use("a", piece.stem, piece.start, piece.end, pad5)
        store.use("a", piece.stem, piece.start, piece.end, pad7)
        val host = WorkshopTestKit.RouterHost(WorkshopTestKit.project("zz"), store)
        val r = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        r.send(StemSelection("a", piece.stem, piece.start, piece.end), StemDestination.LivePads(listOf(4, 6)))
        assertEquals(listOf(4, 6), host.livePuts.map { it.first })
        // Its places are the same two, said once each.
        assertEquals(setOf(pad5, pad7), store.pieces("a").first().uses.toSet())
        assertEquals(2, store.pieces("a").first().uses.size)
        assertTrue(r.state.value.message.orEmpty().contains("à jour"))
    }
}
