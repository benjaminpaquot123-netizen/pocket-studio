package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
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
import kotlin.coroutines.EmptyCoroutineContext

/**
 * LOT-AUDIT-2-3: the phone turned in the middle of a cut, on the screen (StemBoardModelTest only checks the model). The
 * board, zoomed in with a stretch chosen, grows from upright to sideways: the same stretch stays chosen and the same part
 * of the song stays on screen, from the same frame at the left edge.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w890dp-h400dp-xxhdpi")
class StemBoardTurnTest {
    @get:Rule
    val compose = createComposeRule()

    private val frames = 60L * BOARD_RATE

    private class Quiet : StemBoardActions {
        override val state = kotlinx.coroutines.flow.MutableStateFlow(StemBoardState())
        override fun dismissMessage() { state.value = state.value.copy(message = null) }
        override fun play(sel: StemSelection) {}
        override fun stop() {}
        override fun send(sel: StemSelection, dest: StemDestination) {}
        override fun chop(setId: String, stem: Int, max: Int) {}
    }

    private val peaks = StemPeakSource { _ -> StemPeaks.of(frames, 1) { _, count -> FloatArray(count) { 0.3f } } }

    @Test
    fun turningThePhoneMidCutKeepsTheStretchAndThePartOfTheSong() {
        val state = StemBoardView(frames)
        val wide = mutableStateOf(400)
        val ui = StemBoardUi("song", "Ma chanson", frames, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)
        compose.setContent {
            PocketStudioTheme { Box(Modifier.width(wide.value.dp).fillMaxHeight()) { StemBoard(ui, Quiet(), {}, view = state) } }
        }
        compose.waitForIdle()
        val upright = state.width
        // Zoomed in on the middle of the song, then a stretch chosen by a slide along a voice.
        compose.runOnIdle {
            state.zoomBy(4f, upright / 2f)
            state.scrollBy(-upright / 3f)
        }
        compose.onNodeWithTag("board_track_2").performTouchInput {
            down(Offset(width * 0.3f, centerY))
            moveTo(Offset(width * 0.45f, centerY))
            moveTo(Offset(width * 0.6f, centerY))
            up()
        }
        compose.waitForIdle()
        assertTrue("setup: zoomed in", state.zoomedIn)
        assertTrue("setup: a stretch chosen", state.selEnd > state.selStart)
        val chosen = Triple(state.selStem, state.selStart, state.selEnd)
        val left = state.frameAt(0f)
        val right = state.frameAt(upright)
        // The phone turns: the board is wider.
        wide.value = 890
        compose.waitForIdle()
        assertTrue("the board took the new width: $upright -> ${state.width}", state.width > upright + 100f)
        assertEquals("the stretch is still the one chosen", chosen, Triple(state.selStem, state.selStart, state.selEnd))
        assertEquals("the same frame at the left edge", left, state.frameAt(0f))
        assertEquals("the same part of the song across the board", right.toDouble(), state.frameAt(state.width).toDouble(), 2.0 * state.framesPerPx)
    }
}
