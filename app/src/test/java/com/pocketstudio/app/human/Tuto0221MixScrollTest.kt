package com.pocketstudio.app.human

import android.os.Looper
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.geometry.Offset
import androidx.test.platform.app.InstrumentationRegistry
import com.pocketstudio.app.mixer.MixerActions
import com.pocketstudio.app.mixer.MixerScreen
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * Tutorial series 0.22.1, T11 (seat e, phone360 at 130 %, #254/#255): the seat slid the Mix sideways over the strips'
 * names and over their dB to reach « Melodie », and nothing moved. Played here as the bench plays a « glisse ».
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class Tuto0221MixScrollTest {
    /** Seat e's song at chapter 14: Drums, Acid 303, Bass, Akkorde, Melodie, then two more. */
    private val STRIPS = listOf("Drums", "Acid 303", "Bass", "Akkorde", "Melodie", "Pad", "Vocals").mapIndexed { i, n ->
        com.pocketstudio.app.mixer.StripInfo(if (i < 4) i else i + 1, n)
    }

    @get:Rule
    val compose = createComposeRule()

    @get:Rule
    val knownDefects: org.junit.rules.TestRule = KnownDefectRule()

    private fun showMix() {
        RuntimeEnvironment.setFontScale(1.3f)
        BenchPhoneTouch.apply(RuntimeEnvironment.getApplication())
        val channels = Project().mixer.channels
        assertTrue("the project has ${channels.size} channels", channels.size > 6)
        compose.setContent { PocketStudioTheme { Box(Modifier.fillMaxSize()) { MixerScreen(channels, { FloatArray(17) }, MixerActions(), strips = STRIPS) } } }
        compose.waitForIdle()
    }

    private fun benchSwipe(x1: Float, y1: Float, x2: Float, y2: Float) {
        val m = InstrumentationRegistry.getInstrumentation().targetContext.resources.displayMetrics
        val d = SystemClock.uptimeMillis()
        val (dx, dy) = BenchWindows.shiftAt(x1, y1, m)
        fun send(action: Int, x: Float, y: Float) {
            val e = MotionEvent.obtain(d, SystemClock.uptimeMillis(), action, x - dx, y - dy, 0)
            e.source = InputDevice.SOURCE_TOUCHSCREEN
            InstrumentationRegistry.getInstrumentation().uiAutomation.injectInputEvent(e, true)
            e.recycle()
            shadowOf(Looper.getMainLooper()).idle()
        }
        send(MotionEvent.ACTION_DOWN, x1, y1)
        for (i in 1..12) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(30))
            compose.mainClock.advanceTimeBy(30)
            send(MotionEvent.ACTION_MOVE, x1 + (x2 - x1) * i / 12, y1 + (y2 - y1) * i / 12)
        }
        send(MotionEvent.ACTION_UP, x2, y2)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(900))
        compose.waitForIdle()
    }

    private fun x(tag: String): Float {
        val m = InstrumentationRegistry.getInstrumentation().targetContext.resources.displayMetrics
        return BenchWindows.drawnBounds(compose.onNodeWithTag(tag).fetchSemanticsNode(), m).center.x
    }

    private fun slides(yOf: (android.graphics.RectF) -> Float, what: String) {
        showMix()
        val m = InstrumentationRegistry.getInstrumentation().targetContext.resources.displayMetrics
        val b = BenchWindows.drawnBounds(compose.onNodeWithTag("volume_1").fetchSemanticsNode(), m)
        val before = x("volume_1")
        val y = yOf(android.graphics.RectF(b.left, b.top, b.right, b.bottom))
        benchSwipe(m.widthPixels * 0.7f, y, m.widthPixels * 0.1f, y)
        val after = x("volume_1")
        assertTrue("a sideways slide over $what (y=$y) did not scroll the Mix: strip 1 at $before then $after", after < before - 50f)
    }

    /**
     * App side (T11, « Melodie hors d'atteinte », seat e #254 #255 at x 480 and 500 of 540): the « › » tab stands
     * beside the strips, outside their horizontalScroll (Console.kt, MoreTracksTab): a sideways slide that starts on it
     * scrolls nothing, while the same finger started on a strip does (the tests below). Kept as a known defect until
     * the app lets a slide from the tab scroll the strips too (then remove @KnownDefect).
     */
    @Test
    @KnownDefect("T11-MIX-TAB", "a slide started on the « › » tab did not scroll the Mix")
    fun aSidewaysSlideStartedOnTheMoreTracksTabScrollsTheMix() {
        showMix()
        val m = InstrumentationRegistry.getInstrumentation().targetContext.resources.displayMetrics
        val tab = BenchWindows.drawnBounds(compose.onNodeWithTag("console_more_right").fetchSemanticsNode(), m)
        val before = x("volume_1")
        val x0 = tab.center.x
        val y0 = tab.center.y
        assertTrue("the start $x0,$y0 is not on the tab $tab", tab.contains(Offset(x0, y0)) && x0 > m.widthPixels * 0.85f)
        benchSwipe(x0, y0, m.widthPixels * 0.1f, y0)
        val after = x("volume_1")
        assertTrue("a slide started on the « › » tab did not scroll the Mix: strip 1 at $before then $after (tab $tab)", after < before - 50f)
    }

    /** The bench's « glisse » started on the strips scrolls the Mix: the bench plays sideways slides. */
    @Test fun aSidewaysSlideOverTheStripsNamesScrollsTheMix() = slides({ it.top - 96f }, "the strips' names")
    @Test fun aSidewaysSlideOverTheDbScrollsTheMix() = slides({ it.bottom + 6f }, "the dB under the faders")
}
