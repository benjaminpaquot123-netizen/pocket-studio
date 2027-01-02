package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.PieceUse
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
 * Remix audit 1215, W8: « Après chaque pose, un bandeau de 6 s me dit où le bout est allé, avec « Annuler » et
 * « Aller aux pads » (ou « Aller au morceau », « Aller au Live »). »
 * The workshop said nothing of where a piece went, nor offered to take it back.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class DropBannerTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    private val sel = StemSelection("a", VOCALS_STEM, 0, 2 * WorkshopTestKit.BAR)

    private fun open(board: WorkshopTestKit.ShelfBoard, went: MutableList<Landing.Kind>) {
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, listOf(set), onClose = {}, onGo = { went += it }) } }
    }

    @Test
    fun theBannerSaysWhereOffersUndoAndTakesTheUserThere() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 2)
        val went = mutableListOf<Landing.Kind>()
        board.state.value = StemBoardState(message = "« Voix 1 » est sur le pad live 5.", landed = Landing(sel, Landing.Kind.PAD, pad = 4))
        open(board, went)
        compose.onNodeWithTag("workshop_banner").assertTextContains("« Voix 1 » est sur le pad live 5.", substring = true)
        compose.onNodeWithTag("workshop_banner_undo", useUnmergedTree = true).assertTextEquals("Annuler")
        compose.onNodeWithTag("workshop_banner_go", useUnmergedTree = true).assertTextEquals("Aller aux pads").performClick()
        assertEquals(listOf(Landing.Kind.PAD), went)
        board.state.value = StemBoardState(message = "Sur une piste.", landed = Landing(sel, Landing.Kind.TRACK, part = "Refrain"))
        compose.onNodeWithTag("workshop_banner_go", useUnmergedTree = true).assertTextEquals("Aller au morceau")
        compose.onNodeWithTag("workshop_banner_undo").performClick()
        assertEquals(1, board.undone)
        board.state.value = StemBoardState(message = "Dans le Live.", landed = Landing(sel, Landing.Kind.LIVE))
        compose.onNodeWithTag("workshop_banner_go", useUnmergedTree = true).assertTextEquals("Aller au Live").performClick()
        assertEquals(listOf(Landing.Kind.PAD, Landing.Kind.LIVE), went)
        // A message that put nothing anywhere: said, nothing to undo, nowhere to go.
        board.state.value = StemBoardState(message = "Trop long pour un pad.")
        compose.onNodeWithTag("workshop_banner").assertExists()
        compose.onNodeWithTag("workshop_banner_undo").assertDoesNotExist()
        compose.onNodeWithTag("workshop_banner_go").assertDoesNotExist()
    }

    @Test
    fun theBannerGoesAwayAfterSixSeconds() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 1)
        board.state.value = StemBoardState(message = "« Voix 1 » est sur le pad live 5.", landed = Landing(sel, Landing.Kind.PAD, pad = 4))
        compose.mainClock.autoAdvance = false
        open(board, mutableListOf())
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeBy(5_800)
        compose.onNodeWithTag("workshop_banner").assertExists()
        assertEquals(0, board.dismissed)
        compose.mainClock.advanceTimeBy(400)
        assertEquals(1, board.dismissed)
        compose.onNodeWithTag("workshop_banner").assertDoesNotExist()
    }

    @Test
    fun undoTakesThePieceBackAndForgetsWhereItWent() {
        val store = CutShelfStore(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(store, "a", "Chanson A", 2)
        val piece = store.pieces("a").first()
        val host = WorkshopTestKit.RouterHost(WorkshopTestKit.project(), store)
        val r = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        val sel = StemSelection("a", piece.stem, piece.start, piece.end)
        r.send(sel, StemDestination.LivePad(4))
        assertEquals(listOf(PieceUse(PieceUse.PAD, pad = 4)), store.pieces("a").first().uses)
        r.undoLast()
        assertEquals(1, host.undos)
        assertEquals(emptyList<PieceUse>(), store.pieces("a").first().uses)
        assertNull(r.state.value.landed)
        assertEquals("Annulé : le bout est retiré.", r.state.value.message)
    }
}
