package com.pocketstudio.app.remix

import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.coroutines.EmptyCoroutineContext

/** CHERCHE-18, zone remix (red test, nothing repaired): the tracks board while a passage plays. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixTableauArretTest {
    @get:Rule
    val compose = createComposeRule()

    private val frames = 60L * BOARD_RATE
    private val beat = 24_000L

    private class Actions(start: StemBoardState) : StemBoardActions {
        override val state = MutableStateFlow(start)
        var stops = 0
        override fun dismissMessage() = Unit
        override fun play(sel: StemSelection) { state.value = state.value.copy(playing = sel) }
        override fun stop() { stops++; state.value = state.value.copy(playing = null) }
        override fun send(sel: StemSelection, dest: StemDestination) = Unit
        override fun chop(setId: String, stem: Int, max: Int) = Unit
    }

    @Test
    fun touchingTheWaveNeverLeavesAPassagePlayingWithoutAStop() {
        val passage = StemSelection("song", 2, 4 * beat, 12 * beat)
        val actions = Actions(StemBoardState(playing = passage, playFrame = 6 * beat))
        val view = StemBoardView(frames).also { it.select(2, 4 * beat, 12 * beat) }
        val peaks = StemPeakSource { StemPeaks.of(frames, 1) { _, count -> FloatArray(count) { 0.3f } } }
        val ui = StemBoardUi("song", "Ma chanson", frames, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)
        compose.setContent { PocketStudioTheme { StemBoard(ui, actions, {}, view = view) } }
        compose.waitForIdle()
        fun stopShown() = compose.onAllNodesWithText(tr("Arrêter"), substring = true).fetchSemanticsNodes().isNotEmpty()
        assertTrue("the passage plays, its stop is shown", stopShown())
        compose.onNodeWithTag("board_track_2").performTouchInput { click() }
        compose.waitForIdle()
        assertTrue("the passage still plays and nothing on the board stops it", actions.state.value.playing == null || stopShown())
    }
}
