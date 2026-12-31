package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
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

/** Lot P-10, S-46-3: « Je tire un trait en biais vers le haut là où la page ne défile pas : il est pris. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp-xxhdpi")
class P10SlantTest {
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

    /** The line between bars 29 and 30, pulled by [dx], [dy] dp a step, eight steps. */
    private fun pull(dx: Int, dy: Int): Pair<CutModel, Long> {
        val (m, v) = setUp()
        compose.runOnIdle { v.zoomBy(60f, v.x(30 * bar)) }
        compose.waitForIdle()
        compose.onNodeWithTag("cut_wave").performTouchInput {
            down(Offset(v.x(30 * bar), centerY))
            repeat(8) { moveBy(Offset(dx.dp.toPx(), dy.dp.toPx())) }
            up()
        }
        compose.waitForIdle()
        return m to m.pieces[29].end
    }

    @Test
    fun aLinePulledAslantUpIsTaken() {
        val (m, end) = pull(-10, -14)
        assertTrue("the line at $end, was at ${30 * bar}", end < 30 * bar)
        assertTrue("one step to undo", m.canUndo)
    }

    @Test
    fun control_aLinePulledSidewaysIsTaken() = assertTrue(pull(-10, -2).second < 30 * bar)

    @Test
    fun control_aStraightStrokeUpMovesNothing() = assertEquals(30 * bar, pull(0, -10).second)
}
