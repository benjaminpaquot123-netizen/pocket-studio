package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-42: the finger on the curves: the page scrolls, a still finger and a pinch leave the stretch as it was. Page as in Pro, Guide open, on a 640 dp phone ([BoardTestKit.PRO_GUIDE_HEIGHT_DP]). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h640dp-xxhdpi")
class C18t42DoigtTest {
    @get:Rule
    val compose = createComposeRule()

    private val beat = 24_000L

    private fun show(height: Int): StemBoardView {
        val view = StemBoardView(BoardTestKit.FRAMES)
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.size(411.dp, height.dp)) {
                    StemBoard(BoardTestKit.ui(), BoardTestKit.Actions(), onClose = {}, view = view, onCut = {})
                }
            }
        }
        compose.waitForIdle()
        return view
    }

    private fun choose(view: StemBoardView, from: Int, to: Int) {
        compose.runOnIdle { view.select(3, from * beat, to * beat) }
        compose.waitForIdle()
    }

    private fun chosen(v: StemBoardView) = Triple(v.selStem, v.selStart / beat, v.selEnd / beat)

    /** How far the page holding the curves has scrolled, in px. */
    private fun pageScroll(): Float {
        var n: SemanticsNode? = compose.onNodeWithTag("board_track_1", useUnmergedTree = true).fetchSemanticsNode()
        while (n != null) {
            n.config.getOrElseNullable(SemanticsProperties.VerticalScrollAxisRange) { null }?.let { return it.value() }
            n = n.parent
        }
        error("the page of the board does not scroll")
    }

    /** One finger on the second curve, moved straight ([dx], [dy] dp in all, four steps), then lifted. */
    private fun drag(dx: Float, dy: Float) {
        compose.onNodeWithTag("board_track_1").performTouchInput {
            down(center)
            repeat(4) { moveBy(Offset(dx.dp.toPx() / 4, dy.dp.toPx() / 4)) }
            up()
        }
        compose.waitForIdle()
    }

    @Test
    fun slidingThePageUpWithAFingerOnACurveKeepsTheStretchChosen() {
        val view = show(BoardTestKit.PRO_GUIDE_HEIGHT_DP)
        choose(view, 4, 40)
        assertEquals(0f, pageScroll(), 0f)
        drag(0f, -120f)
        assertEquals("the stretch chosen (stem, first beat, end beat)", Triple(3, 4L, 40L), chosen(view))
    }

    @Test
    fun slidingThePageUpWithAFingerOnACurveMovesThePage() {
        val view = show(BoardTestKit.PRO_GUIDE_HEIGHT_DP)
        choose(view, 4, 40)
        drag(0f, -120f)
        val dp = pageScroll() / compose.density.density
        assertTrue("the page moved $dp dp for a finger that moved 120 dp", dp >= 60f)
    }

    @Test
    fun slidingAlongACurveOnTheSamePageStillChooses() {
        val view = show(BoardTestKit.PRO_GUIDE_HEIGHT_DP)
        choose(view, 4, 40)
        drag(120f, 0f)
        assertEquals(1, view.selStem)
        assertEquals(0f, pageScroll(), 0f)
    }

    /** A first finger lands ([near] px from the end handle), slides a little, then a second one comes and they part. */
    private fun pinchFrom(view: StemBoardView, x: Float) {
        compose.onNodeWithTag("board_track_3").performTouchInput {
            down(0, Offset(x, centerY))
            repeat(3) { moveBy(0, Offset(14.dp.toPx(), 0f)) }
            down(1, Offset(x - 120.dp.toPx(), centerY))
            repeat(3) { moveBy(1, Offset(-10.dp.toPx(), 0f)) }
            up(1)
            up(0)
        }
        compose.waitForIdle()
        assertTrue("the board zoomed", view.framesPerPx < view.frames / view.width.toDouble() - 1)
    }

    @Test
    fun aPinchBegunNearAHandleLeavesTheStretchAsItWas() {
        val view = show(640)
        choose(view, 20, 70)
        pinchFrom(view, view.x(70 * beat) + 4f)
        assertEquals("the stretch chosen (stem, first beat, end beat)", Triple(3, 20L, 70L), chosen(view))
    }

    @Test
    fun aPinchBegunAwayFromTheHandlesLeavesTheStretchAsItWas() {
        val view = show(640)
        choose(view, 20, 110)
        pinchFrom(view, view.x(70 * beat) + 4f)
        assertEquals(Triple(3, 20L, 110L), chosen(view))
    }

    /** The finger lands 20 dp past the end handle, stays [ms] without moving, lifts. */
    private fun holdBesideTheEnd(view: StemBoardView, ms: Long) {
        val x = view.x(70 * beat)
        compose.onNodeWithTag("board_track_3").performTouchInput {
            down(Offset(x + 20.dp.toPx(), centerY))
            advanceEventTime(ms)
            up()
        }
        compose.waitForIdle()
    }

    @Test
    fun aFingerHeldStillBesideAHandleLeavesTheStretchAsItWas() {
        val view = show(640)
        choose(view, 20, 70)
        holdBesideTheEnd(view, 1_000)
        assertEquals("the stretch chosen (stem, first beat, end beat)", Triple(3, 20L, 70L), chosen(view))
    }

    @Test
    fun aShortTouchBesideAHandleLeavesTheStretchAsItWas() {
        val view = show(640)
        choose(view, 20, 70)
        holdBesideTheEnd(view, 60)
        assertEquals(Triple(3, 20L, 70L), chosen(view))
    }

    /**
     * Two fingers on two different curves: the first on the second curve, already sliding or not ([slides]), the second
     * on the last one, then they part.
     */
    private fun pinchAcross(view: StemBoardView, slides: Boolean) {
        val first = compose.onNodeWithTag("board_track_1").fetchSemanticsNode().boundsInRoot
        val second = compose.onNodeWithTag("board_track_3").fetchSemanticsNode().boundsInRoot
        compose.onNodeWithTag("board").performTouchInput {
            val at = compose.onNodeWithTag("board").fetchSemanticsNode().boundsInRoot.topLeft
            down(0, first.center - at)
            if (slides) repeat(3) { moveBy(0, Offset(14.dp.toPx(), 0f)) }
            down(1, second.center - at - Offset(60.dp.toPx(), 0f))
            repeat(4) {
                updatePointerBy(0, Offset(10.dp.toPx(), 0f))
                updatePointerBy(1, Offset(-10.dp.toPx(), 0f))
                move()
            }
            up(1)
            up(0)
        }
        compose.waitForIdle()
        assertTrue("the board zoomed", view.framesPerPx < view.frames / view.width.toDouble() - 1)
    }

    @Test
    fun aPinchAcrossTwoCurvesLeavesTheStretchAsItWas() {
        val view = show(640)
        choose(view, 20, 70)
        pinchAcross(view, slides = false)
        assertEquals("the stretch chosen (stem, first beat, end beat)", Triple(3, 20L, 70L), chosen(view))
    }

    @Test
    fun aPinchAcrossTwoCurvesAfterASlideLeavesTheStretchAsItWas() {
        val view = show(640)
        choose(view, 20, 70)
        pinchAcross(view, slides = true)
        assertEquals("the stretch chosen (stem, first beat, end beat)", Triple(3, 20L, 70L), chosen(view))
    }

    @Test
    fun afterAPinchAcrossTwoCurvesOneFingerChoosesAgain() {
        val view = show(640)
        choose(view, 20, 70)
        pinchAcross(view, slides = true)
        drag(120f, 0f)
        assertEquals(1, view.selStem)
    }
}
