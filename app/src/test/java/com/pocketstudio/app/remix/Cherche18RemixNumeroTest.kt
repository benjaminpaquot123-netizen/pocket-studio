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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * CHERCHE-18, zone « remix »: « Découper la chanson », zoomed in until the pieces are about 30 dp wide: a touch on a
 * piece's number, a little off its middle. Red on the frozen code; the control (its very middle) is green.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp-xxhdpi")
class Cherche18RemixNumeroTest {
    @get:Rule
    val compose = createComposeRule()

    private val song = 180L * BOARD_RATE
    private val bar = 4 * 24_000L  // 120 BPM

    private fun setUp(): Triple<CutModel, StemBoardView, MutableList<SongCuts>> {
        val bars = (0 until song / bar).map { CutPiece(it * bar, (it + 1) * bar) }
        val saved = mutableListOf<SongCuts>()
        val m = CutModel("song", song, 120.0, 0.0, SongCuts("song", listOf(StemCuts(VOCALS_STEM, bars))), onChange = { saved += it }, mode = com.pocketstudio.model.AutoCut.Phrases)
        val v = StemBoardView(song)
        compose.setContent {
            PocketStudioTheme {
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr,
                ) {
                    CutZoom(m, v, BoardPeaks(), mutableStateOf(StemBoardState()), onTouched = {}, modifier = Modifier.fillMaxWidth().height(210.dp))
                }
            }
        }
        compose.waitForIdle()
        return Triple(m, v, saved)
    }

    /** Touches the number of a piece in the middle of the curve, [offDp] off its middle: (chosen, head moved?). */
    private fun touchNumber(offDp: Float): Triple<Int, List<Int>, Boolean> {
        val (m, v, _) = setUp()
        compose.runOnIdle { v.zoomBy(7.5f, v.width / 2) }
        compose.waitForIdle()
        val wide = (v.x(bar) - v.x(0L)) / compose.density.density
        assertTrue("a piece is $wide dp wide", wide in 28f..32f)
        val piece = (v.frameAt(v.width / 2) / bar).toInt()
        val x = v.x(piece * bar + bar / 2) + offDp * compose.density.density
        val head = m.cursor
        compose.onNodeWithTag("cut_wave").performTouchInput { click(Offset(x, 12.dp.toPx())) }
        compose.waitForIdle()
        return Triple(piece, m.chosen, m.cursor != head)
    }

    @Test
    fun aTouchOnTheNumbersEdgeStillTicksThePiece() {
        val (piece, chosen, moved) = touchNumber(6f)
        assertEquals("the piece is ticked, the orange line stays", listOf(piece) to false, chosen to moved)
    }

    @Test
    fun controlATouchOnTheNumbersMiddleTicksThePiece() {
        val (piece, chosen, moved) = touchNumber(0f)
        assertEquals("the piece is ticked, the orange line stays", listOf(piece) to false, chosen to moved)
    }
}
