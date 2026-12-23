package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.SongCuts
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

/**
 * V1-099: « Un message s'affiche en bas : la rangée des coupes et ↶ restent exactement à la même place. »
 * V1-031: « Je change d'onglet puis reviens à la découpe : ↶ défait encore mon dernier geste. »
 * V1-204: « Je range des bouts : le message et le titre annoncent le même nombre. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class C18t39MessagesTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val long = "« Voix 1 » est sur le pad live 1 : joue-le dans Live › Pads, ou reviens au tableau pour l'écouter avec le reste."

    private fun rows(): List<DpRect> = listOf("cut_auto", "cut_undo", "cut_wave").map { compose.onNodeWithTag(it).getUnclippedBoundsInRoot() }

    /** The row of the cuts and ↶ before, with and after a message, on a screen [heightDp] high. */
    private fun messageMovesNothing(heightDp: Int, mode: AutoCut, scale: Float = 1f) {
        val cuts = CutTestKit.cuts(6)
        val board = CutTestKit.Board(cuts)
        val model = CutModel("song", BoardTestKit.FRAMES, 120.0, 0.0, cuts, mode = mode).also { it.stem = VOCALS_STEM }
        compose.setContent { CutTestKit.Screen(board, model, heightDp = heightDp, scale = scale) }
        compose.waitForIdle()
        val before = rows()
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { board.state.value = StemBoardState(message = long) }
        compose.mainClock.advanceTimeBy(800)
        compose.onNodeWithTag("cut_message").assertExists()
        assertEquals("a message came, $heightDp dp, $mode", before, rows())
        compose.runOnUiThread { board.state.value = StemBoardState() }
        compose.mainClock.advanceTimeBy(800)
        assertEquals("the message left, $heightDp dp, $mode", before, rows())
    }

    @Test
    fun aMessageMovesNothingOnATallScreen() = messageMovesNothing(860, AutoCut.Phrases)

    @Test
    fun aMessageMovesNothingOnAShortScreen() = messageMovesNothing(700, AutoCut.Phrases)

    @Test
    fun aMessageMovesNothingAroundOnePiece() = messageMovesNothing(700, AutoCut.Selection)

    @Test
    fun aMessageMovesNothingInLargeText() = messageMovesNothing(860, AutoCut.Selection, scale = 1.5f)

    /** Large text: the message is taller, the tools are still all under the finger. */
    private fun messageCoversNoTool(heightDp: Int, mode: AutoCut, scale: Float) {
        val cuts = CutTestKit.cuts(6)
        val board = CutTestKit.Board(cuts)
        val model = CutModel("song", BoardTestKit.FRAMES, 120.0, 0.0, cuts, mode = mode).also { it.stem = VOCALS_STEM }
        compose.setContent { CutTestKit.Screen(board, model, heightDp = heightDp, scale = scale) }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { board.state.value = StemBoardState(busy = long) }
        compose.mainClock.advanceTimeBy(800)
        val said = compose.onNodeWithTag("cut_message").getUnclippedBoundsInRoot()
        val shown = compose.onNodeWithTag("cut_said").getUnclippedBoundsInRoot()
        assertTrue("nothing is said: $said", said.bottom > said.top)
        for (tag in listOf("cut_here", "cut_start", "cut_end", "cut_remove", "cut_auto", "cut_undo")) {
            for (i in compose.onAllNodesWithTag(tag).fetchSemanticsNodes().indices) {
                val b = compose.onAllNodesWithTag(tag)[i].getUnclippedBoundsInRoot()
                assertTrue("$tag ($b) is under the message ($shown), $heightDp dp, ×$scale", b.top >= shown.bottom || b.bottom <= shown.top)
            }
        }
    }

    @Test
    fun aMessageCoversNoToolOverThePiecesInTheLargestText() = messageCoversNoTool(860, AutoCut.Phrases, 2f)

    @Test
    fun aMessageCoversNoToolOverThePiecesInLargeText() = messageCoversNoTool(700, AutoCut.Phrases, 1.3f)

    @Test
    fun aMessageCoversNoToolAroundOnePieceInTheLargestText() = messageCoversNoTool(700, AutoCut.Selection, 2f)

    /** Too long for its place, it is read by sliding it: the finger lifted does not take it away; a plain touch does. */
    @Test
    fun aLongMessageSlidIsStillThere() {
        val cuts = CutTestKit.cuts(6)
        val board = CutTestKit.Board(cuts)
        val model = CutModel("song", BoardTestKit.FRAMES, 120.0, 0.0, cuts, mode = AutoCut.Phrases).also { it.stem = VOCALS_STEM }
        val actions = object : StemBoardActions by board {
            override fun dismissMessage() { board.state.value = board.state.value.copy(message = null) }
        }
        val peaks = StemPeakSource { _ -> StemPeaks.of(BoardTestKit.FRAMES, 1) { _, count -> FloatArray(count) { 0.3f } } }
        val ui = StemBoardUi("song", "Ma chanson", BoardTestKit.FRAMES, 120.0, 0.0, peaks, peaksContext = kotlin.coroutines.EmptyCoroutineContext)
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                PocketStudioTheme { Box(Modifier.size(411.dp, 860.dp)) { CutScreen(ui, actions, onClose = {}, model = model) } }
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { board.state.value = StemBoardState(message = "$long $long") }
        compose.mainClock.advanceTimeBy(800)
        compose.onNodeWithTag("cut_message").performTouchInput { swipeUp() }
        // The text comes to rest (a touch before that only stops it).
        compose.mainClock.advanceTimeBy(3000)
        val slid = compose.onNodeWithTag("cut_message").fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange].value()
        assertTrue("the message did not slide", slid > 0f)
        assertEquals("$long $long", board.state.value.message)
        compose.onNodeWithTag("cut_message").performTouchInput { click() }
        compose.mainClock.advanceTimeBy(400)
        assertEquals(null, board.state.value.message)
    }

    @Test
    fun undoStillTakesBackTheLastCutAfterAnotherTab() {
        val board = CutTestKit.Board(CutTestKit.cuts(4))
        val first = openCutModel(BoardTestKit.ui(), board).apply { mode = AutoCut.Phrases; stem = VOCALS_STEM }
        val before = first.pieces
        assertTrue(first.cutHere(48_000L))
        assertEquals(5, first.pieces.size)
        // Another tab, then the cut screen again: opened from what the project kept.
        val again = openCutModel(BoardTestKit.ui(), board).apply { stem = VOCALS_STEM }
        assertEquals(5, again.pieces.size)
        assertTrue("↶ is lit", again.canUndo)
        again.undo()
        assertEquals(before, again.pieces)
    }

    /** The control: another song's cuts are never taken back by this one's ↶. */
    @Test
    fun controlTheUndoIsNotAnotherSongs() {
        val board = CutTestKit.Board(CutTestKit.cuts(4))
        openCutModel(BoardTestKit.ui(), board).apply { mode = AutoCut.Phrases; stem = VOCALS_STEM; cutHere(48_000L) }
        // The project was changed elsewhere since (its own undo, another song's cuts): nothing of before to take back.
        board.kept = SongCuts("song", CutTestKit.cuts(2).stems)
        assertTrue(!openCutModel(BoardTestKit.ui(), board).canUndo)
    }

    @Test
    fun theBannerAndTheTitleSayTheSameNumber() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        // Three pieces of the voice and four of the drums wait in the workshop.
        val both = SongCuts("song", CutTestKit.cuts(3).stems + CutTestKit.cuts(4, stem = 0).stems)
        board.store.sync(both, "Ma chanson", BoardTestKit.FRAMES)
        val model = CutModel("song", BoardTestKit.FRAMES, 120.0, 0.0, board.store.cutsOf("song")!!, mode = AutoCut.Phrases, shelf = board.store, title = "Ma chanson")
            .also { it.stem = VOCALS_STEM }
        compose.setContent { PocketStudioTheme { CutScreen(BoardTestKit.ui(), board, onClose = {}, model = model, onWorkshop = {}) } }
        compose.waitForIdle()
        compose.runOnIdle { model.cutHere(WorkshopTestKit.BAR) }
        compose.waitForIdle()
        assertEquals(4, model.pieces.size)
        compose.onNodeWithTag("cut_count").assertTextContains("4", substring = true)
        compose.onNodeWithTag("cut_shelved").assertTextContains("4 bouts rangés dans l'atelier", substring = true)
    }
}
