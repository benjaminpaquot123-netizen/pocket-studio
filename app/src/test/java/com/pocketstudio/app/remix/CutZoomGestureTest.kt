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
        // V1-158, in place of tour 6's A7 (the touch also ticked the piece): « Je touche la courbe du son : la lecture se place là, et aucun bout ne se coche. »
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
     * V1-158: « Je touche la courbe du son : la lecture se place là, et aucun bout ne se coche. » In place of tour 6's A7 (placing the head
     * chose the piece): only a piece's number or its tile tick it, and a tick made there stays.
     */
    @Test
    fun placingThePlayHeadNeitherTicksNorUnticksAPiece() {
        val (m, v, _) = setUp()
        compose.runOnIdle { m.toggleChosen(7) }
        listOf(3, 7, 7).forEach { piece ->
            val x = v.x(piece * bar + bar / 2)
            compose.onNodeWithTag("cut_wave").performTouchInput { click(Offset(x, centerY)) }
            compose.waitForIdle()
            assertEquals(piece, com.pocketstudio.model.Cuts.pieceAt(m.pieces, m.cursor))
        }
        assertEquals(listOf(7), m.chosen)
    }

    /**
     * C18-remix-107: « « Enlever » retire les bouts que je vois cochés, et aucun autre. » Touching 3, 7, then 5 ticks
     * nothing (V1-158): « Enlever » takes piece 5, under the head, only.
     */
    @Test
    fun removeAfterTouchesTakesOnlyThePieceUnderTheHead() {
        val (m, v, _) = setUp()
        val count = m.pieces.size
        val five = m.pieces[5]
        listOf(3, 7, 5).forEach { piece ->
            val x = v.x(piece * bar + bar / 2)
            compose.onNodeWithTag("cut_wave").performTouchInput { click(Offset(x, centerY)) }
            compose.waitForIdle()
        }
        compose.runOnIdle { m.remove() }
        assertEquals(count - 1, m.pieces.size)
        assertFalse(five in m.pieces)
    }

    /** Review of remix2 (grave, second pass): the same after « Couper ici », « Boucle » or « Couper ici » then « Annuler ». */
    private fun removeAfterTouchesAnd(between: String) {
        val (m, v, _) = setUp()
        listOf(3, 7, 5).forEach { piece ->
            val x = v.x(piece * bar + bar / 2)
            compose.onNodeWithTag("cut_wave").performTouchInput { click(Offset(x, centerY)) }
            compose.waitForIdle()
        }
        compose.runOnIdle {
            when (between) {
                "cut" -> m.cutHere(m.cursor)
                "loop" -> m.loop()
                else -> { m.cutHere(m.cursor); m.undo() }
            }
        }
        val count = m.pieces.size
        compose.runOnIdle { m.remove() }
        assertEquals("after $between", count - 1, m.pieces.size)
    }

    @Test
    fun removeAfterTouchesAndACutTakesOnlyThePieceUnderTheHead() = removeAfterTouchesAnd("cut")

    @Test
    fun removeAfterTouchesAndALoopTakesOnlyThePieceUnderTheHead() = removeAfterTouchesAnd("loop")

    @Test
    fun removeAfterTouchesACutAndUndoTakesOnlyThePieceUnderTheHead() = removeAfterTouchesAnd("cut+undo")

    /**
     * Review of remix2 (grave, third pass): touch 3 and 7, leave the cut screen and come back (a new model on what was
     * saved), touch 5: « Enlever » takes piece 5 only. Placing the head ticks nothing (V1-158).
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
