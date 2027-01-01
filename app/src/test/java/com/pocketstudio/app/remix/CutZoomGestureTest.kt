package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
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

/**
 * Fix 2, n° 1: « Découper la chanson » on a whole 3-minute song cut every bar (a line every 2 s):
 * a touch places the play head instead of grabbing a cut, a pinch zooms even when the first finger
 * lands on a line, and none of it leaves an undo step or a save behind.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp-xxhdpi")
class CutZoomGestureTest {
    @get:Rule
    val compose = createComposeRule()

    private val song = 180L * BOARD_RATE
    private val bar = 4 * 24_000L  // 120 BPM

    private fun setUp(rtl: Boolean = false): Triple<CutModel, StemBoardView, MutableList<SongCuts>> {
        val bars = (0 until song / bar).map { CutPiece(it * bar, (it + 1) * bar) }
        val saved = mutableListOf<SongCuts>()
        val m = CutModel("song", song, 120.0, 0.0, SongCuts("song", listOf(StemCuts(VOCALS_STEM, bars))), onChange = { saved += it }, mode = com.pocketstudio.model.AutoCut.Phrases)
        val v = StemBoardView(song)
        compose.setContent {
            PocketStudioTheme {
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.ui.platform.LocalLayoutDirection provides if (rtl) androidx.compose.ui.unit.LayoutDirection.Rtl else androidx.compose.ui.unit.LayoutDirection.Ltr,
                ) {
                    CutZoom(m, v, BoardPeaks(), mutableStateOf(StemBoardState()), onTouched = {}, modifier = Modifier.fillMaxWidth().height(210.dp))
                }
            }
        }
        compose.waitForIdle()
        return Triple(m, v, saved)
    }

    @Test
    fun aTouchNearALinePlacesThePlayHeadAndLeavesTheCutsAlone() {
        val (m, v, saved) = setUp()
        val before = m.pieces
        // A few px off the line of bar 30 (6 dp): the old 28 dp zone grabbed it.
        val x = v.x(30 * bar) + 18f
        compose.onNodeWithTag("cut_wave").performTouchInput { click(Offset(x, centerY)) }
        compose.waitForIdle()
        assertEquals(v.frameAt(x).toDouble(), m.cursor.toDouble(), v.framesPerPx * 2)
        assertEquals(before, m.pieces)
        assertFalse(m.canUndo)
        // Lot P-10, V1-158: « Je touche la courbe : seule la ligne orange bouge, aucun bout n'est coché. »
        assertEquals(emptyList<Int>(), m.chosen)
        assertTrue(saved.all { it.stems.single().pieces == before })
    }

    /**
     * Audit ultra round 3, zone 1, n° 9 (seat B c, Arabic, « Phrases »): touching piece 4 chose nothing, the send buttons
     * stayed grey. Round 3 review: the touch that ticks is on the piece's number (the band on top of the curve), again
     * unticks it, and leaves the play head where it was; right to left as left to right.
     */
    @Test
    fun aTouchOnAPiecesNumberChoosesItLeftToRight() {
        val (m, v, _) = setUp()
        val x = v.x(3 * bar + bar / 2)
        val head = m.cursor
        compose.onNodeWithTag("cut_wave").performTouchInput { click(Offset(x, 12.dp.toPx())) }
        compose.waitForIdle()
        assertEquals(listOf(3), m.chosen)
        assertEquals(1, m.chosenSelections().size)
        assertEquals("the play head stays", head, m.cursor)
        compose.onNodeWithTag("cut_wave").performTouchInput { click(Offset(x, 12.dp.toPx())) }
        compose.waitForIdle()
        assertEquals(emptyList<Int>(), m.chosen)
    }

    @Test
    fun aTouchOnAPiecesNumberChoosesItRightToLeft() {
        val (m, v, _) = setUp(rtl = true)
        val x = v.x(3 * bar + bar / 2)
        compose.onNodeWithTag("cut_wave").performTouchInput { click(Offset(x, 12.dp.toPx())) }
        compose.waitForIdle()
        assertEquals(listOf(3), m.chosen)
    }

    /**
     * Lot P-10, V1-158: « Je touche la courbe : seule la ligne orange bouge, aucun bout n'est coché. » In place of tour 6,
     * control Ba-2 (placing the play head on a piece chose it); a piece ticked by its number stays ticked.
     */
    @Test
    fun placingThePlayHeadTicksNothingAndUnticksNothing() {
        val (m, v, _) = setUp()
        compose.onNodeWithTag("cut_wave").performTouchInput { click(Offset(v.x(5 * bar + bar / 2), 12.dp.toPx())) }
        listOf(3, 7, 5).forEach { piece ->
            val x = v.x(piece * bar + bar / 2)
            compose.onNodeWithTag("cut_wave").performTouchInput { click(Offset(x, centerY)) }
            compose.waitForIdle()
            assertEquals(piece, com.pocketstudio.model.Cuts.pieceAt(m.pieces, m.cursor))
        }
        assertEquals(listOf(5), m.chosen)
    }

    /**
     * C18-remix-107: « « Enlever » retire les bouts que je vois cochés, et aucun autre. » In place of the review of remix2 (after touches on
     * 3, 7, then 5, all three shown ticked, only piece 5 went): the three go, and no other.
     */
    @Test
    fun removeAfterTouchesTakesThePiecesShownTicked() = removeAfterTouchesAnd("nothing")

    /** The same after « Couper ici », « Boucle » or « Couper ici » then « Annuler »: what is shown ticked goes, no more. */
    private fun removeAfterTouchesAnd(between: String) {
        val (m, v, _) = setUp()
        listOf(3, 7, 5).forEach { piece ->
            val x = v.x(piece * bar + bar / 2)
            // By its number: the curve ticks nothing (lot P-10, V1-158).
            compose.onNodeWithTag("cut_wave").performTouchInput { click(Offset(x, 12.dp.toPx())) }
            compose.waitForIdle()
        }
        compose.runOnIdle {
            when (between) {
                "cut" -> m.cutHere(m.cursor)
                "loop" -> m.loop()
                "cut+undo" -> { m.cutHere(m.cursor); m.undo() }
            }
        }
        assertTrue("after $between, pieces 3, 5 and 7 are shown ticked: ${m.chosen}", m.chosen.size >= 3)
        val left = m.pieces.filterIndexed { i, _ -> i !in m.chosen }.map { it.start to it.end }
        compose.runOnIdle { m.remove() }
        assertEquals("after $between", left, m.pieces.map { it.start to it.end })
    }

    @Test
    fun removeAfterTouchesAndACutTakesThePiecesShownTicked() = removeAfterTouchesAnd("cut")

    @Test
    fun removeAfterTouchesAndALoopTakesThePiecesShownTicked() = removeAfterTouchesAnd("loop")

    @Test
    fun removeAfterTouchesACutAndUndoTakesThePiecesShownTicked() = removeAfterTouchesAnd("cut+undo")

    /**
     * Review of remix2 (grave, third pass): touch 3 and 7, leave the cut screen and come back (a new model on what was
     * saved), touch 5: « Enlever » takes piece 5 only. A choice made by placing the head is not saved as a tick.
     */
    @Test
    fun removeAfterReopeningTakesOnlyThePieceUnderTheHead() {
        val (m, v, saved) = setUp()
        listOf(3, 7).forEach { piece ->
            val x = v.x(piece * bar + bar / 2)
            compose.onNodeWithTag("cut_wave").performTouchInput { click(Offset(x, centerY)) }
            compose.waitForIdle()
        }
        val reopened = compose.runOnIdle {
            CutModel("song", song, 120.0, 0.0, saved.lastOrNull() ?: m.cuts, mode = com.pocketstudio.model.AutoCut.Phrases)
        }
        val five = reopened.pieces[5]
        val count = reopened.pieces.size
        reopened.cursor = 5 * bar + bar / 2
        reopened.choosePieceAt(reopened.cursor)
        reopened.remove()
        assertEquals(count - 1, reopened.pieces.size)
        assertFalse(five in reopened.pieces)
    }

    /** A piece ticked on purpose (its number) still goes with « Enlever », with the head elsewhere. */
    @Test
    fun removeTakesThePiecesTickedOnPurpose() {
        val (m, v, _) = setUp()
        listOf(3, 7).forEach { piece ->
            val x = v.x(piece * bar + bar / 2)
            compose.onNodeWithTag("cut_wave").performTouchInput { click(Offset(x, 12.dp.toPx())) }
            compose.waitForIdle()
        }
        val count = m.pieces.size
        compose.runOnIdle { m.remove() }
        assertEquals(count - 2, m.pieces.size)
    }

    @Test
    fun aSecondFingerZoomsEvenWhenTheFirstLandedOnALine() {
        val (m, v, saved) = setUp()
        // Zoomed in until bar 30's line stands alone and is grabbed.
        v.zoomBy(60f, v.x(30 * bar))
        compose.waitForIdle()
        val line = v.x(30 * bar)
        assertTrue(m.beginMove(v.frameAt(line), (12 * 3 * v.framesPerPx).toLong()).also { m.endMove() })
        val zoomBefore = v.framesPerPx
        compose.onNodeWithTag("cut_wave").performTouchInput {
            down(0, Offset(line, centerY))
            down(1, Offset(line + 200f, centerY))
            moveTo(0, Offset(line - 150f, centerY))
            moveTo(1, Offset(line + 350f, centerY))
            moveTo(0, Offset(line - 300f, centerY))
            moveTo(1, Offset(line + 500f, centerY))
            up(0)
            up(1)
        }
        compose.waitForIdle()
        assertTrue("pinched: ${v.framesPerPx} vs $zoomBefore", v.framesPerPx < zoomBefore * 0.9)
        assertEquals(30 * bar, m.pieces[29].end)
        assertFalse(m.canUndo)
        assertTrue(saved.isEmpty())
    }
}
