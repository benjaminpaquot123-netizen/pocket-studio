package com.pocketstudio.app.remix

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.remix.BoardTestKit.wholeBox
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18T-46, V1-044, V1-232 and V1-233: the « ↓ » chip of the cut screen says how many pieces are hidden and covers none of them. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class C18t46ChipTest {
    @get:Rule
    val compose = createComposeRule()

    private fun box(tag: String): Rect = compose.onNodeWithTag(tag, useUnmergedTree = true).wholeBox()
    private fun there(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /** What is seen of [tag], in the page and in the list that hold it. */
    private fun seen(tag: String): Rect = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private fun show(pieces: Int, height: Int, scale: Float, width: Int = 411): CutModel {
        val model = CutTestKit.model(CutTestKit.cuts(pieces))
        compose.setContent { CutTestKit.Screen(CutTestKit.Board(CutTestKit.cuts(pieces)), model, height, scale, width) }
        compose.waitForIdle()
        return model
    }

    /** V1-044: « Je touche une case à cocher en bas de la liste : elle se coche, aucune bulle ne la couvre. » V1-233. */
    private fun coversNothing(height: Int, scale: Float, width: Int = 411) {
        val model = show(8, height, scale, width)
        assertTrue("no chip at $height dp × $scale", there("scroll_hint"))
        val chip = box("scroll_hint")
        for (tag in listOf("cut_wave", "cut_all", "cut_loop", "cut_here", "cut_remove") + (0 until 8).map { "cut_piece_$it" } + (0 until 8).map { "cut_piece_play_$it" }) {
            if (there(tag)) assertTrue("$height dp × $scale: the chip $chip covers $tag ${seen(tag)}", seen(tag).isEmpty || !chip.overlaps(seen(tag)))
        }
        val last = (0 until 8).lastOrNull { seen("cut_piece_$it").height > 24 * compose.density.density } ?: return
        val was = last in model.chosen
        val at = seen("cut_piece_$last").center
        compose.onNodeWithTag("frame").performTouchInput { click(at) }
        compose.waitForIdle()
        assertEquals("the touch on the box of piece $last did not reach it", !was, last in model.chosen)
    }

    @Test fun theChipCoversNothingOnAShortScreen() = coversNothing(600, 1f)

    @Test fun theChipCoversNothingOnTheReferencePhone() = coversNothing(700, 1f)

    @Test fun theChipCoversNothingInLargeText() = coversNothing(700, 1.3f)

    @Test fun theChipCoversNothingOnANarrowPhone() = coversNothing(640, 1f, 360)

    /** V1-044: where the curve itself is under the fold, the chip stays in the column: off the menus, and off the parts. */
    private fun coversNoMenu(scale: Float) {
        show(8, 640, scale, 360)
        if (!there("scroll_hint")) return
        val chip = box("scroll_hint")
        for (tag in listOf("cut_auto", "cut_magnet", "cut_undo") + (0..3).map { "cut_stem_$it" }) {
            if (there(tag)) assertTrue("360 × 640 dp × $scale: the chip $chip covers $tag ${seen(tag)}", seen(tag).isEmpty || !chip.overlaps(seen(tag)))
        }
    }

    @Test fun theChipCoversNoMenuInVeryLargeText() = coversNoMenu(1.5f)

    @Test fun theChipCoversNoMenuInTheLargestText() = coversNoMenu(2f)

    /** V1-232: « La puce « ↓ » annonce exactement le nombre de bouts encore cachés sous l'écran. » */
    private fun counts(pieces: Int, height: Int, scale: Float) {
        show(pieces, height, scale)
        val hidden = (0 until pieces).count { i ->
            val tile = "cut_piece_play_$i"
            !there(tile) || seen(tile).height < box(tile).height / 2
        }
        if (hidden == 0) {
            compose.onAllNodesWithTag("scroll_hint", useUnmergedTree = true).assertCountEquals(0)
            return
        }
        val said = compose.onNodeWithTag("scroll_hint_words", useUnmergedTree = true).fetchSemanticsNode().config[SemanticsProperties.Text].joinToString("") { it.text }
        val number = Regex("\\d+").find(said)?.value?.toInt()
        assertEquals("$pieces pieces, $height dp × $scale: $said", hidden, number)
    }

    @Test fun theChipCountsWhatIsHidden600() = counts(8, 600, 1f)

    @Test fun theChipCountsWhatIsHidden660() = counts(8, 660, 1f)

    @Test fun theChipCountsWhatIsHidden720() = counts(8, 720, 1f)

    @Test fun theChipCountsWhatIsHiddenInLargeText() = counts(8, 700, 1.3f)

    @Test fun theChipCountsWhatIsHiddenInALongList() = counts(14, 760, 1f)
}
