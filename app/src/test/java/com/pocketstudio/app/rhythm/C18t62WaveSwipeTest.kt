package com.pocketstudio.app.rhythm

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import androidx.compose.ui.test.swipe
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

/** Lot C18T-62, C18-rythme-171: a finger that slides up or down from a wave scrolls the page; two fingers zoom, sideways moves. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18t62WaveSwipeTest {
    @get:Rule
    val compose = createComposeRule()

    private val page = ScrollState(0)

    private fun wave() {
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.height(400.dp).verticalScroll(page)) {
                    Waveform(FloatArray(4096) { if (it % 2 == 0) -0.5f else 0.5f }, Color.Cyan)
                    Spacer(Modifier.fillMaxWidth().height(200.dp).testTag("beside"))
                    Spacer(Modifier.height(1500.dp))
                }
            }
        }
        compose.waitForIdle()
    }

    private fun SemanticsNodeInteraction.swipeUp() {
        performTouchInput { swipe(Offset(centerX, bottom - 5f), Offset(centerX, bottom - 85f), durationMillis = 300) }
        compose.waitForIdle()
    }

    /** A finger that slides up from the wave moves the page. */
    @Test
    fun aSwipeStartingOnTheWaveScrollsThePage() {
        wave()
        compose.onNodeWithTag("waveform").swipeUp()
        assertTrue("the page moved by ${page.value}", page.value > 0)
    }

    /** The same slide beside the wave. */
    @Test
    fun control_aSwipeBesideTheWaveScrollsThePage() {
        wave()
        compose.onNodeWithTag("beside").swipeUp()
        assertTrue("the page moved by ${page.value}", page.value > 0)
    }

    /** The wave with a tap that says where in the sound it fell. */
    private var tapped = -1f

    private fun tappable() {
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.height(400.dp).verticalScroll(page)) {
                    Waveform(FloatArray(4096) { if (it % 2 == 0) -0.5f else 0.5f }, Color.Cyan, onTap = { tapped = it })
                    Spacer(Modifier.height(1500.dp))
                }
            }
        }
        compose.waitForIdle()
    }

    /** Where in the sound the middle of the view and its left edge are. */
    private fun at(x: Float): Float {
        tapped = -1f
        compose.onNodeWithTag("waveform").performTouchInput { click(Offset(width * x, centerY)) }
        compose.waitForIdle()
        return tapped
    }

    private fun pinchOpen() {
        compose.onNodeWithTag("waveform").performTouchInput {
            pinch(Offset(centerX - 40f, centerY), Offset(centerX - 120f, centerY), Offset(centerX + 40f, centerY), Offset(centerX + 120f, centerY))
        }
        compose.waitForIdle()
    }

    /** Two fingers zoom around their middle, and the page stays. */
    @Test
    fun aPinchZoomsAndThePageStays() {
        tappable()
        assertEquals("not zoomed", 0.1f, at(0.1f), 0.02f)
        pinchOpen()
        assertTrue("zoomed: ${at(0.1f)}", at(0.1f) > 0.25f)
        assertEquals("around the fingers", 0.5f, at(0.5f), 0.05f)
        assertEquals(0, page.value)
    }

    /** One finger sideways moves the zoomed wave, and the page stays. */
    @Test
    fun aSidewaysDragMovesTheZoomedWave() {
        tappable()
        pinchOpen()
        val before = at(0.5f)
        compose.onNodeWithTag("waveform").performTouchInput { swipe(Offset(centerX, centerY), Offset(centerX - 100f, centerY + 8f), durationMillis = 300) }
        compose.waitForIdle()
        assertTrue("moved from $before to ${at(0.5f)}", at(0.5f) > before + 0.03f)
        assertEquals(0, page.value)
    }

    /** Zoomed or not, a slide up from a wave one can tap moves the page, taps nothing and leaves the zoom. */
    @Test
    fun aSwipeUpFromAZoomedWaveScrollsThePageAndTapsNothing() {
        tappable()
        pinchOpen()
        val before = at(0.3f)
        tapped = -1f
        compose.onNodeWithTag("waveform").swipeUp()
        assertTrue("the page moved by ${page.value}", page.value > 0)
        assertEquals("nothing tapped", -1f, tapped, 0f)
        compose.runOnIdle { runBlocking { page.scrollTo(0) } }
        assertEquals("the zoom", before, at(0.3f), 0.001f)
    }
}
