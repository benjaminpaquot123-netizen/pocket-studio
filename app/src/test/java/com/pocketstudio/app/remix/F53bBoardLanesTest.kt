package com.pocketstudio.app.remix

import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.coroutines.EmptyCoroutineContext

/**
 * F53-B, SONS-06: « Quand je choisis un étirement sur le tableau des pistes séparées, je vois toujours
 * les 4 courbes à une hauteur lisible. » On a small phone, with a stretch of the voice chosen (all the
 * actions, the voice chop and a message under the board), each of the 4 curves keeps at least 48 dp
 * and stays on screen: the actions scroll under the board instead of squeezing it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class F53bBoardLanesTest {
    @get:Rule
    val compose = createComposeRule()

    private val frames = 60L * BOARD_RATE

    private class FakeActions(start: StemBoardState) : StemBoardActions {
        override val state = kotlinx.coroutines.flow.MutableStateFlow(start)
        override fun dismissMessage() {}
        override fun play(sel: StemSelection) {}
        override fun stop() {}
        override fun send(sel: StemSelection, dest: StemDestination) {}
        override fun chop(setId: String, stem: Int, max: Int) {}
    }

    private val peaks = StemPeakSource { _ -> StemPeaks.of(frames, 1) { _, count -> FloatArray(count) { 0.3f } } }

    @Test
    fun theFourCurvesStayReadableWhileAStretchIsChosen() {
        val view = StemBoardView(frames)
        val ui = StemBoardUi("song", "Ma chanson", frames, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)
        val actions = FakeActions(
            StemBoardState(busy = "Je prépare le morceau…", message = "Le morceau est sur le pad 3 (Batterie). À jouer dans Sons › Batterie."),
        )
        compose.setContent { PocketStudioTheme { StemBoard(ui, actions, {}, view = view) } }
        compose.waitForIdle()
        compose.runOnIdle { view.select(VOCALS_STEM, 4 * 24_000L, 8 * 24_000L) }
        compose.waitForIdle()
        val screen = compose.onRoot().getBoundsInRoot()
        for (i in 0 until 4) {
            val b = compose.onNodeWithTag("board_track_$i").getBoundsInRoot()
            assertTrue("curve $i is ${b.bottom - b.top} high, at least 48 dp", b.bottom - b.top >= 48.dp)
            assertTrue("curve $i on screen (bottom ${b.bottom} ≤ ${screen.bottom})", b.bottom <= screen.bottom)
        }
    }
}
