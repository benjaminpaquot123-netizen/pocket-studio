package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.SongCuts
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Remix code 1215, fresh review R1: « Un bout » sent where nothing takes it (the 16 live pads taken, too long, the
 * pad list closed) stays the piece it was: sent again, the workshop holds it once, never a twin.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class BoutStaysUntilPlacedTest {
    @get:Rule
    val compose = createComposeRule()

    @get:Rule
    val tmp = TemporaryFolder()

    /**
     * A real shelf; every send is refused, as the router says « Les 16 pads live sont pris », unless [lands]: then the
     * piece arrives, as the router says with [StemBoardState.arrived].
     */
    private class Board(val store: CutShelfStore, val lands: Boolean = false) : StemBoardActions by NoStemBoardActions {
        val sent = mutableListOf<StemSelection>()
        override val state = MutableStateFlow(StemBoardState())
        override fun cutShelf() = store
        override fun savedCuts(setId: String, frames: Long) = SongCuts(setId)
        override fun saveCuts(cuts: SongCuts) {}
        override fun sendPieces(sels: List<StemSelection>, dest: StemDestination) {
            sent += sels
            state.value = if (lands) state.value.copy(message = "Sur le pad live 1.", arrived = Arrival(sels.single()))
            else state.value.copy(message = "Les 16 pads live sont pris : vides-en un dans Live › Pads.")
        }
    }

    @Test
    fun refusedTwiceStaysOnePiece() {
        val store = CutShelfStore(tmp.newFolder("atelier"))
        val board = Board(store)
        val model = CutModel("song", BoardTestKit.FRAMES, 120.0, 0.0, SongCuts("song"), mode = AutoCut.Selection, shelf = store, title = "Ma chanson")
        model.ensureSpan()
        compose.setContent {
            PocketStudioTheme { Box(Modifier.size(411.dp, 900.dp)) { CutScreen(BoardTestKit.ui(), board, onClose = {}, model = model) } }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("cut_to_live").performClick()
        compose.waitForIdle()
        val first = store.pieces("song").single()
        assertFalse("nothing landed: the piece is not let go", first.free)
        compose.onNodeWithTag("cut_to_live").performClick()
        compose.waitForIdle()
        assertEquals("sent twice, refused twice: one piece in the workshop", listOf(first.id), store.pieces("song").map { it.id })
        assertEquals(2, board.sent.size)
        assertEquals("the same piece both times", board.sent[0], board.sent[1])
    }

    /** The other side (A2 kept): « Un bout » that arrived is let go, and the bars moved make another piece. */
    @Test
    fun arrivedLetsGoAndTheNextIsAnother() {
        val store = CutShelfStore(tmp.newFolder("atelier"))
        val board = Board(store, lands = true)
        val model = CutModel("song", BoardTestKit.FRAMES, 120.0, 0.0, SongCuts("song"), mode = AutoCut.Selection, shelf = store, title = "Ma chanson")
        model.ensureSpan()
        compose.setContent {
            PocketStudioTheme { Box(Modifier.size(411.dp, 900.dp)) { CutScreen(BoardTestKit.ui(), board, onClose = {}, model = model) } }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("cut_to_live").performClick()
        compose.waitForIdle()
        val first = store.pieces("song").single()
        assertTrue("it arrived: the piece is let go", first.free)
        compose.runOnIdle {
            model.cursor = 960_000
            assertTrue(model.setStart())
        }
        assertEquals("the bars moved: another piece, the first kept as it was", 2, store.pieces("song").size)
        assertEquals(first, store.shelf.value.piece("song", first.id))
    }
}
