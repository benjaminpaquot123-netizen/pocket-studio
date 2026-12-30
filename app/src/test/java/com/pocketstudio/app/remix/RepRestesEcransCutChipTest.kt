package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.remix.BoardTestKit.wholeBox
import com.pocketstudio.model.AutoCut
import com.pocketstudio.ui.PocketStudioTheme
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
 * Lot REP-RESTES-ECRANS, 1 (the cut screen): « Même pendant ce message, je vois « ↓ N autres » et je peux appuyer dessus. »
 * The message « N bouts rangés dans l'atelier » lay over the chip and took its touch.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class RepRestesEcransCutChipTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val tools = listOf("cut_auto", "cut_undo", "cut_here", "cut_wave")

    private fun there(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun box(tag: String): Rect = compose.onNodeWithTag(tag, useUnmergedTree = true).wholeBox()

    private fun open(board: StemBoardActions, model: CutModel, widthDp: Int, heightDp: Int, scale: Float) {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, scale)) {
                PocketStudioTheme {
                    Box(Modifier.size(widthDp.dp, heightDp.dp).testTag("frame")) {
                        CutScreen(BoardTestKit.ui(), board, onClose = {}, model = model, onWorkshop = {})
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
    }

    /** The chip is free of the message, both are whole in the frame, nothing else moved; the chip's touch brings the pieces up. */
    private fun chipIsFreeAndTaken(message: List<String>, before: Map<String, Rect>, chipBefore: Rect) {
        compose.mainClock.advanceTimeBy(800)
        message.forEach { assertTrue("$it is not there", there(it)) }
        assertTrue("« ↓ N autres » left as the message came", there("scroll_hint"))
        val said = box("cut_said")
        val chip = box("scroll_hint")
        assertFalse("the message $said covers « ↓ N autres » $chip", said.overlaps(chip))
        // Its number may change with the cut (« ↓ 16 autres »), and its left edge with it: its place at the right does not.
        assertEquals("« ↓ N autres » moved", listOf(chipBefore.top, chipBefore.right, chipBefore.bottom), listOf(chip.top, chip.right, chip.bottom))
        val frame = box("frame")
        assertTrue("the message $said is out of the screen $frame", said.left >= frame.left && said.right <= frame.right && said.top >= frame.top && said.bottom <= frame.bottom)
        assertEquals("something moved as the message came", before, tools.filter(::there).associateWith(::box))
        tools.filter { it != "cut_wave" && there(it) }.forEach { assertFalse("the message covers $it", said.overlaps(box(it))) }
        message.drop(1).forEach { b -> val r = box(b); assertTrue("$b $r is cut by $said", r.left >= said.left && r.right <= said.right + 1f && r.top >= said.top - 1f && r.bottom <= said.bottom + 1f) }
        val list = box("cut_loop").top
        compose.onNodeWithTag("scroll_hint", useUnmergedTree = true).performClick()
        compose.mainClock.advanceTimeBy(2_000)
        val up = (list - box("cut_loop").top) / compose.density.density
        assertTrue("the pieces went up by $up dp only after « ↓ N autres »", up > 48f)
    }

    /** « N bouts rangés dans l'atelier », as a cut puts them there. */
    private fun whileShelved(widthDp: Int, heightDp: Int, scale: Float = 1f) {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        board.store.sync(CutTestKit.cuts(14), "Ma chanson", BoardTestKit.FRAMES)
        val model = CutModel("song", BoardTestKit.FRAMES, 120.0, 0.0, board.store.cutsOf("song")!!, mode = AutoCut.Phrases, shelf = board.store, title = "Ma chanson")
            .also { it.stem = VOCALS_STEM }
        open(board, model, widthDp, heightDp, scale)
        assertTrue("no « ↓ N autres » before the message", there("scroll_hint"))
        val chip = box("scroll_hint")
        val before = tools.filter(::there).associateWith(::box)
        compose.runOnUiThread { model.cutHere(WorkshopTestKit.BAR) }
        // The piece just cut lights « Annuler » and may count one more: the places are what is compared.
        chipIsFreeAndTaken(listOf("cut_shelved", "cut_shelved_see", "cut_shelved_ok"), before, chip)
    }

    /** The board's own words (« … est sur le pad live 1 »), at the same place. */
    private fun whileSaid(widthDp: Int, heightDp: Int, scale: Float = 1f) {
        val cuts = CutTestKit.cuts(17)
        val board = CutTestKit.Board(cuts)
        open(board, CutTestKit.model(cuts), widthDp, heightDp, scale)
        assertTrue("no « ↓ N autres » before the message", there("scroll_hint"))
        val chip = box("scroll_hint")
        val before = tools.filter(::there).associateWith(::box)
        compose.runOnUiThread { board.state.value = StemBoardState(message = "« Voix 1 » est sur le pad live 1.") }
        chipIsFreeAndTaken(listOf("cut_message", "cut_message_ok"), before, chip)
    }

    @Test fun shelvedOnTheSmallScreen() = whileShelved(360, 640)

    @Test fun shelvedOnThePhone() = whileShelved(360, 740)

    @Test fun shelvedOnTheWidePhone() = whileShelved(411, 760)

    @Test fun shelvedAt130() = whileShelved(360, 740, 1.3f)

    @Test fun shelvedAt150() = whileShelved(360, 740, 1.5f)

    // At 200 % the Cut screen shows no « ↓ N autres » (measured from 360 × 640 to 600 × 1000 dp): nothing to cover there.

    @Test fun saidOnTheSmallScreen() = whileSaid(360, 640)

    @Test fun saidOnTheWidePhone() = whileSaid(411, 760)

    @Test fun saidAt150() = whileSaid(360, 740, 1.5f)

    /** The message is read whole, not cut with « … » nor hidden under its own bottom. */
    @Test
    fun theShelvedMessageIsReadWhole() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        board.store.sync(CutTestKit.cuts(14), "Ma chanson", BoardTestKit.FRAMES)
        val model = CutModel("song", BoardTestKit.FRAMES, 120.0, 0.0, board.store.cutsOf("song")!!, mode = AutoCut.Phrases, shelf = board.store, title = "Ma chanson")
            .also { it.stem = VOCALS_STEM }
        open(board, model, 360, 640, 1f)
        compose.runOnUiThread { model.cutHere(WorkshopTestKit.BAR) }
        compose.mainClock.advanceTimeBy(800)
        compose.onNodeWithTag("cut_shelved").assertTextContains("bouts rangés dans l'atelier", substring = true)
        val out = mutableListOf<TextLayoutResult>()
        compose.onNodeWithTag("cut_shelved").fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(out)
        assertFalse("the message is cut", out.single().hasVisualOverflow)
    }
}
