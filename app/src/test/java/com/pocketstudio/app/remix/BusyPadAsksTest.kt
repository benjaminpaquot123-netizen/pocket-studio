package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.LiveClip
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Remix audit 1215, W6: « Si je lâche un bout sur un pad déjà pris, on me demande « Remplacer » ou « Mettre sur le
 * suivant libre ». Si je ne vise rien, il va sur le premier pad libre. »
 * The workshop could only play its pieces: nothing put them anywhere, and no pad could be aimed at.
 */
// S-55-3 (REP-GEL): a Live pad is said by its page and number (« pad A1 »), no more « pad live 1 ».
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class BusyPadAsksTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    private fun open(board: WorkshopTestKit.ShelfBoard) {
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, listOf(set), onClose = {}) } }
    }

    @Test
    fun aBusyPadAsksReplaceOrNextAFreeOneTakesItAndNoneAimedTakesTheFirstFree() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 3)
        board.pads = List(16) { when (it) { 0 -> "Kick"; 1 -> "Voix 1"; else -> null } }
        open(board)
        val piece = board.store.pieces("a").first()
        val sel = StemSelection("a", piece.stem, piece.start, piece.end)
        // Nothing chosen yet: the dock says how, and puts nothing anywhere.
        compose.onNodeWithTag("workshop_dock_hint", useUnmergedTree = true).assertExists()
        compose.onNodeWithTag("workshop_to_pads").assertIsNotEnabled()
        compose.onNodeWithTag("workshop_tile_${piece.id}").performScrollTo().performClick()
        // A busy pad asks first.
        compose.onNodeWithTag("workshop_to_pads").performClick()
        compose.onNodeWithTag("workshop_pad_0").performClick()
        compose.onNodeWithTag("workshop_pad_busy").assertExists()
        // Was « Le pad 1 a déjà « Kick ». »: reworded so the pad number is not read as a count (CountWordsTest).
        // S-55-3 (P-55) replaces « pad 1 »: « Les messages sur un pad du Live me disent sa page et son numéro (« pad B3 ») ».
        compose.onNodeWithText("Déjà sur le pad A1 : « Kick ».").assertExists()
        assertEquals(0, board.sent.size)
        compose.onNodeWithTag("workshop_pad_replace").performClick()
        assertEquals(sel to StemDestination.LivePad(0), board.sent.last())
        compose.onNodeWithTag("workshop_pad_busy").assertDoesNotExist()
        // Pad 2 is taken too: « Mettre sur le suivant libre » is pad 3.
        compose.onNodeWithTag("workshop_to_pads").performClick()
        compose.onNodeWithTag("workshop_pad_1").performClick()
        compose.onNodeWithTag("workshop_pad_next").performClick()
        assertEquals(StemDestination.LivePad(2), board.sent.last().second)
        // A free pad: straight on, no question.
        compose.onNodeWithTag("workshop_to_pads").performClick()
        compose.onNodeWithTag("workshop_pad_5").performClick()
        compose.onNodeWithTag("workshop_pad_busy").assertDoesNotExist()
        assertEquals(StemDestination.LivePad(5), board.sent.last().second)
        // Nothing aimed: the first free pad.
        compose.onNodeWithTag("workshop_to_pads").performClick()
        compose.onNodeWithTag("workshop_pad_first").performClick()
        assertEquals(StemDestination.Pad(), board.sent.last().second)
        assertEquals(4, board.sent.size)
    }

    @Test
    fun allPadsTakenOffersToReplaceOnly() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 1)
        board.pads = List(16) { "Son ${it + 1}" }
        open(board)
        val piece = board.store.pieces("a").single()
        compose.onNodeWithTag("workshop_tile_${piece.id}").performScrollTo().performClick()
        compose.onNodeWithTag("workshop_to_pads").performClick()
        compose.onNodeWithTag("workshop_pad_3").performClick()
        compose.onNodeWithText("Déjà sur le pad A4 : « Son 4 ».").assertExists()
        compose.onNodeWithTag("workshop_pad_next").assertDoesNotExist()
        compose.onNodeWithTag("workshop_pad_replace").performClick()
        assertEquals(StemDestination.LivePad(3), board.sent.single().second)
    }

    @Test
    fun theRouterPutsItOnTheAimedPadEvenTakenAndOnTheFirstFreeWhenNoneIsAimed() {
        val start = WorkshopTestKit.project()
        val host = WorkshopTestKit.RouterHost(start.copy(live = start.live.with(0, LiveClip("k.wav", "Kick"))))
        val r = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        assertEquals(16, r.livePads().size)
        assertEquals("Kick", r.livePads()[0])
        assertNull(r.livePads()[1])
        val sel = StemSelection("zz", 3, 96_000, 120_000)
        // Aimed at pad 1, taken: « Remplacer » puts it there.
        r.send(sel, StemDestination.LivePad(0))
        assertEquals(0, host.livePuts.single().first)
        assertEquals("« Voix 1 » est sur le pad A1.", r.state.value.message)
        assertEquals(Landing(sel, Landing.Kind.PAD, pad = 0), r.state.value.landed)
        assertEquals("Voix 1", r.livePads()[0])
        // Nothing aimed: the first free pad (pad 2).
        val other = StemSelection("zz", 3, 200_000, 220_000)
        r.send(other, StemDestination.Pad())
        assertEquals(1, host.livePuts.last().first)
        assertEquals(Landing(other, Landing.Kind.PAD, pad = 1), r.state.value.landed)
    }
}
