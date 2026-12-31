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

/** Lot P-10, V1-158: « Je touche la courbe : seule la ligne orange bouge, aucun bout n'est coché. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp-xxhdpi")
class P10CutTouchTest {
    @get:Rule
    val compose = createComposeRule()

    private val song = 180L * BOARD_RATE
    private val bar = 4 * 24_000L  // 120 BPM

    private fun setUp(): Pair<CutModel, StemBoardView> {
        val bars = (0 until song / bar).map { CutPiece(it * bar, (it + 1) * bar) }
        val m = CutModel("song", song, 120.0, 0.0, SongCuts("song", listOf(StemCuts(VOCALS_STEM, bars))), onChange = {}, mode = com.pocketstudio.model.AutoCut.Phrases)
        val v = StemBoardView(song)
        compose.setContent {
            PocketStudioTheme {
                CutZoom(m, v, BoardPeaks(), mutableStateOf(StemBoardState()), onTouched = {}, modifier = Modifier.fillMaxWidth().height(210.dp))
            }
        }
        compose.waitForIdle()
        return m to v
    }

    @Test
    fun aTouchOnTheCurveOnlyMovesTheLine() {
        val (m, v) = setUp()
        compose.onNodeWithTag("cut_wave").performTouchInput { click(Offset(v.x(3 * bar + bar / 2), centerY)) }
        compose.waitForIdle()
        assertTrue("the line at ${m.cursor}", m.cursor in 3 * bar..4 * bar)
        assertEquals(emptyList<Int>(), m.chosen.toList())
    }

    /** Control: a touch on a piece's number still ticks it. */
    @Test
    fun control_aTouchOnANumberTicksThePiece() {
        val (m, v) = setUp()
        compose.onNodeWithTag("cut_wave").performTouchInput { click(Offset(v.x(3 * bar + bar / 2), 12.dp.toPx())) }
        compose.waitForIdle()
        assertEquals(listOf(3), m.chosen.toList())
    }
}
