package com.pocketstudio.app.rhythm

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** N-1-62-2: the page scrolled from the wave keeps the gesture when a second finger lands; the wave does not zoom. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class P35WaveformTest {
    @get:Rule val compose = createComposeRule()
    private val page = ScrollState(0)
    private var tapped = -1f

    @Test fun aSecondFingerDuringAPageScrollDoesNotZoomTheWave() {
        show()
        compose.onNodeWithTag("waveform").performTouchInput {
            down(0, Offset(width * 0.3f, height * 0.9f))
            // A short slide: the wave is still under the second finger.
            repeat(3) { moveBy(0, Offset(0f, -10f)) }
            down(1, Offset(width * 0.6f, height * 0.3f))
            repeat(6) { moveBy(0, Offset(-10f, -2f)); moveBy(1, Offset(20f, 0f)) }
            up(0); up(1)
        }
        compose.waitForIdle()
        assertTrue("the page scrolled", page.value > 0)
        runBlocking { page.scrollTo(0) }
        compose.waitForIdle()
        assertEquals("a tap still falls at its place: no zoom", 0.1f, at(0.1f), 0.02f)
        assertEquals(0.9f, at(0.9f), 0.02f)
    }

    @Test fun twoFingersAtOnceStillZoom() {
        show()
        compose.onNodeWithTag("waveform").performTouchInput {
            down(0, Offset(width * 0.4f, centerY))
            down(1, Offset(width * 0.6f, centerY))
            repeat(6) { moveBy(0, Offset(-15f, 0f)); moveBy(1, Offset(15f, 0f)) }
            up(0); up(1)
        }
        compose.waitForIdle()
        assertTrue("zoomed: ${at(0.1f)}", at(0.1f) > 0.15f)
    }

    private fun show() = compose.setContent {
        PocketStudioTheme {
            Column(Modifier.height(400.dp).verticalScroll(page)) {
                Waveform(FloatArray(4096) { if (it % 2 == 0) -0.5f else 0.5f }, Color.Cyan, onTap = { tapped = it })
                Spacer(Modifier.height(1500.dp))
            }
        }
    }

    private fun at(x: Float): Float {
        tapped = -1f
        compose.onNodeWithTag("waveform").performTouchInput { click(Offset(width * x, centerY)) }
        compose.waitForIdle()
        return tapped
    }
}
