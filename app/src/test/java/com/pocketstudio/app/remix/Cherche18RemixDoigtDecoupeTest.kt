package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * CHERCHE-18, zone remix, pass 45: the finger on the curves of « Découper la chanson ». Up to 800 dp of room its page
 * scrolls (the reference phone leaves it 700 dp), and two fingers zoom.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h800dp-xxhdpi")
class Cherche18RemixDoigtDecoupeTest {
    @get:Rule
    val compose = createComposeRule()

    private val bar = 4 * 24_000L

    private fun show(height: Int): CutModel {
        val cuts = CutTestKit.cuts(5)
        val m = CutTestKit.model(cuts)
        compose.setContent { CutTestKit.Screen(CutTestKit.Board(cuts), m, height) }
        compose.waitForIdle()
        return m
    }

    /** How far the page holding the curve has scrolled, in dp. */
    private fun page(): Float {
        var n: SemanticsNode? = compose.onNodeWithTag("cut_wave", useUnmergedTree = true).fetchSemanticsNode()
        while (n != null) {
            n.config.getOrElseNullable(SemanticsProperties.VerticalScrollAxisRange) { null }?.let { return it.value() / compose.density.density }
            n = n.parent
        }
        error("the page of the cut screen does not scroll")
    }

    /** One finger on [tag], moved straight up 120 dp in twelve steps, then lifted. */
    private fun slideUp(tag: String) {
        compose.onNodeWithTag(tag, useUnmergedTree = true).performTouchInput {
            down(Offset(width * 0.8f, centerY))
            repeat(12) { moveBy(Offset(0f, -10.dp.toPx())) }
            up()
        }
        compose.waitForIdle()
    }

    private fun assertMoved() = page().let { assertTrue("the page moved $it dp for a finger that moved 120 dp", it >= 60f) }

    @Test
    fun slidingUpFromTheBigCurveMovesThePage() {
        show(520)
        slideUp("cut_wave")
        assertMoved()
    }

    @Test
    fun slidingUpFromTheBigCurveMovesThePageOnTheReferencePhone() {
        show(700)
        slideUp("cut_wave")
        val dp = page()
        assertTrue("the page moved $dp dp for a finger that moved 120 dp", dp > 20f)
    }

    @Test
    fun slidingUpFromTheWholeSongMovesThePage() {
        show(520)
        slideUp("cut_overview")
        assertMoved()
    }

    @Test
    fun slidingUpFromTheLineAboveTheCurveMovesThePage() {
        show(520)
        slideUp("cut_part")
        assertMoved()
    }

    @Test
    fun slidingUpFromTheLineAboveTheCurveMovesThePageOnTheReferencePhone() {
        show(700)
        slideUp("cut_part")
        val dp = page()
        assertTrue("the page moved $dp dp for a finger that moved 120 dp", dp > 20f)
    }

    // --- Two fingers -----------------------------------------------------------------------------

    private class Wave(val model: CutModel, val view: StemBoardView, val saved: MutableList<SongCuts>)

    /** Three minutes cut every bar, zoomed in until the line of bar 30 stands alone. */
    private fun wave(zoom: Float = 60f): Wave {
        val song = 180L * BOARD_RATE
        val bars = (0 until song / bar).map { CutPiece(it * bar, (it + 1) * bar) }
        val saved = mutableListOf<SongCuts>()
        val m = CutModel("song", song, 120.0, 0.0, SongCuts("song", listOf(StemCuts(VOCALS_STEM, bars))), onChange = { saved += it }, mode = AutoCut.Phrases)
        val v = StemBoardView(song)
        compose.setContent {
            PocketStudioTheme {
                CutZoom(m, v, BoardPeaks(), mutableStateOf(StemBoardState()), onTouched = {}, modifier = Modifier.fillMaxWidth().height(210.dp))
            }
        }
        compose.waitForIdle()
        compose.runOnIdle { v.zoomBy(zoom, v.x(30 * bar)) }
        compose.waitForIdle()
        return Wave(m, v, saved)
    }

    /** The first finger lands on the line of bar 30, slides [slideDp], then a second one comes and they part. */
    private fun pinch(w: Wave, slideDp: Int) {
        val line = w.view.x(30 * bar)
        val before = w.view.framesPerPx
        compose.onNodeWithTag("cut_wave").performTouchInput {
            down(0, Offset(line, centerY))
            repeat(slideDp / 10) { moveBy(0, Offset(-10.dp.toPx(), 0f)) }
            down(1, Offset(line + 40.dp.toPx(), centerY))
            repeat(6) { moveBy(1, Offset(10.dp.toPx(), 0f)) }
            up(1)
            up(0)
        }
        compose.waitForIdle()
        assertTrue("pinched: ${w.view.framesPerPx} vs $before", w.view.framesPerPx < before * 0.9)
    }

    @Test
    fun aPinchAfterASmallSlideOnALineLeavesTheCutsAsTheyWere() {
        val w = wave()
        pinch(w, 40)
        assertEquals("the end of the piece, in beats", 120.0, w.model.pieces[29].end / 24_000.0, 0.01)
        assertFalse(w.model.canUndo)
        assertTrue(w.saved.isEmpty())
    }

    @Test
    fun aPinchWithoutASlideLeavesTheCutsAsTheyWere() {
        val w = wave()
        pinch(w, 0)
        assertEquals(120.0, w.model.pieces[29].end / 24_000.0, 0.01)
        assertFalse(w.model.canUndo)
    }

    @Test
    fun oneFingerAloneStillMovesTheLine() {
        val w = wave()
        val line = w.view.x(30 * bar)
        compose.onNodeWithTag("cut_wave").performTouchInput {
            down(Offset(line, centerY))
            repeat(4) { moveBy(Offset(-10.dp.toPx(), 0f)) }
            up()
        }
        compose.waitForIdle()
        assertTrue(w.model.pieces[29].end < 30 * bar)
        assertTrue(w.model.canUndo)
    }

    /** The finger lands [offDp] beside the line of bar 30, thirty-odd dp a bar, and goes straight up. */
    private fun upBesideTheLine(offDp: Int): Wave {
        val w = wave(15f)
        val at = w.view.x(30 * bar) + offDp * compose.density.density
        compose.onNodeWithTag("cut_wave").performTouchInput {
            down(Offset(at, height * 0.8f))
            repeat(12) { moveBy(Offset(0f, -10.dp.toPx())) }
            up()
        }
        compose.waitForIdle()
        return w
    }

    @Test
    fun slidingUpBesideALineLeavesTheCutsAsTheyWere() {
        val w = upBesideTheLine(10)
        assertEquals("the end of the piece, in beats", 120.0, w.model.pieces[29].end / 24_000.0, 0.01)
        assertTrue("a cut was saved", w.saved.isEmpty())
    }

    @Test
    fun slidingUpFarFromAnyLineLeavesTheCutsAsTheyWere() {
        val w = upBesideTheLine(17)
        assertEquals(120.0, w.model.pieces[29].end / 24_000.0, 0.01)
        assertTrue(w.saved.isEmpty())
    }
}
