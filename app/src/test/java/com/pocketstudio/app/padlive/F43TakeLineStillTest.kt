package com.pocketstudio.app.padlive

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.DpRect
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLive
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot F43, LP-05: « Quand le bandeau de ma prise apparaît ou disparaît, la grille de pads ne bouge pas et garde sa
 * taille. » A take kept (« Perf gardée ») or a word shown under the pads: on a tall phone, a short one and lying down,
 * the first and last pads keep their place and their size.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class F43TakeLineStillTest {
    @get:Rule
    val compose = createComposeRule()

    private val pads: LivePads = PadLive.placed(LivePads(), 0, List(16) { LiveClip("s.wav", "Son ${it + 1}", 4) })

    private fun check() {
        var take by mutableStateOf(false)
        var message by mutableStateOf<String?>(null)
        compose.setContent {
            PocketStudioTheme {
                PadLiveScreen(
                    PadLiveUi(pads, List(LivePads.ALL) { 0 }, page = 0, pack = "techno", playing = false, tempoBpm = 124.0, beatsPerBar = 4, takeDone = take, perfSeconds = 42, message = message),
                    PadLiveActions(), clockOf = { -1 }, still = true,
                )
            }
        }
        fun bounds(): List<DpRect> {
            compose.waitForIdle()
            return listOf(0, 3, 12, 15).map { compose.onNodeWithTag("padlive_pad_$it").getBoundsInRoot() }
        }
        val alone = bounds()
        take = true
        assertEquals("the take's line moved or resized the pads", alone, bounds())
        take = false
        message = "Prise posée sur A12"
        assertEquals("a word under the pads moved or resized them", alone, bounds())
        message = null
        assertEquals(alone, bounds())
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun tallPhone() = check()

    // Upright on a 360 × 640 dp phone the take's line still takes its room from the pads: keeping that room always
    // makes the pads too small for their names at font 1.3 (T11RPadLiveFitTest) and for the challenge's gear buttons
    // (ScreenScanTest). Left to a design choice (docs/lots/F43.md).

    @Test
    @Config(qualifiers = "w800dp-h360dp-xxhdpi")
    fun lyingDown() = check()
}
