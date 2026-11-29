package com.pocketstudio.app.mixer

import android.os.Looper
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.ScaledAlertDialog
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * Tutorial series 0.22.1, lot « banc-tuto », T10 and T11, judged with no bench (a plain Compose finger), then with the
 * bench's own finger (scripts/human-act.py « glisse »: DOWN, 12 moves 30 ms apart, UP, injected as HumanTester does).
 * T10 (seat d #190 #191, seat e #241): « Envoi réverbe » at 0 % in a pad's effects (AppRoot: a full-width
 * ScaledAlertDialog whose text scrolls), a swipe from its thumb to the right left it at 0 %.
 * T11 (seat d #205 #208): on the pro console a 16 to 19 px slide of a fader left its volume; 25 px and more moved it.
 * Seat d's phone: phone411 (616 x 1371 px), font 100 %.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-port-hdpi")
class Tuto0221SliderGesturesTest {
    @get:Rule
    val compose = createComposeRule()

    private val changes = mutableListOf<Float>()

    /** The pad's effects as AppRoot shows them: the send at 0 % low in a dialog whose text scrolls. */
    private fun sendInADialog() {
        compose.setContent {
            PocketStudioTheme {
                ScaledAlertDialog(
                    onDismissRequest = {},
                    properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 10.dp),
                    title = { Text("Effets · pad 5 (Clap)") },
                    text = {
                        Column(Modifier.verticalScroll(rememberScrollState())) {
                            var v by remember { mutableFloatStateOf(0f) }
                            Box(Modifier.fillMaxWidth().padding(vertical = 200.dp))
                            LabeledSlider("Envoi réverbe", "${(v * 100).toInt()} %", v, "send") { v = it; changes += it }
                        }
                    },
                    confirmButton = { TextButton(onClick = {}) { Text("Fermer") } },
                )
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun t10_aComposeSwipeFromTheThumbMovesTheSendInTheDialog() {
        sendInADialog()
        changes.clear()
        compose.onNodeWithTag("send").performTouchInput {
            val thumb = Offset(14.dp.toPx(), centerY)
            swipe(thumb, Offset(width * 0.45f, centerY), durationMillis = 400)
        }
        compose.waitForIdle()
        assertTrue("the send in the dialog did not follow a Compose finger: $changes", changes.isNotEmpty() && changes.last() > 0.3f)
    }

    /** The bench's « glisse » on the screen's pixels (where the screenshot draws the dialog), as HumanTester plays it. */
    private fun benchSwipe(x1: Float, y1: Float, x2: Float, y2: Float) {
        val m = InstrumentationRegistry.getInstrumentation().targetContext.resources.displayMetrics
        val d = SystemClock.uptimeMillis()
        val (dx, dy) = com.pocketstudio.app.human.BenchWindows.shiftAt(x1, y1, m)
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

    @Test
    fun t10_theBenchsSwipeFromTheThumbMovesTheSendInTheDialog() {
        sendInADialog()
        changes.clear()
        val m = InstrumentationRegistry.getInstrumentation().targetContext.resources.displayMetrics
        val node = compose.onNodeWithTag("send").fetchSemanticsNode()
        val b = com.pocketstudio.app.human.BenchWindows.drawnBounds(node, m)
        val thumbX = b.left + 14 * m.density
        val y = b.center.y
        benchSwipe(thumbX, y, b.left + b.width * 0.45f, y)
        assertTrue("the send in the dialog did not follow the bench's finger from $thumbX,$y: $changes", changes.isNotEmpty() && changes.last() > 0.3f)
    }

    /**
     * Seat d #190/#191: the bench's line put the send's « poignée » at the slider's node edge (51 px at 0 %), where
     * the 28 dp thumb is not drawn and a finger is not taken. The cap is drawn half a thumb inside the edge.
     */
    @Test
    fun t10_theBenchsSwipeFromThePoigneeTheReadingGivesMovesTheSend() {
        sendInADialog()
        changes.clear()
        val m = InstrumentationRegistry.getInstrumentation().targetContext.resources.displayMetrics
        val b = com.pocketstudio.app.human.BenchWindows.drawnBounds(compose.onNodeWithTag("send").fetchSemanticsNode(), m)
        val lines = com.pocketstudio.app.human.ScreenText(compose, m, reads = true, rtl = false).read().lines
        val line = lines.firstOrNull { "poignée @" in it && "Envoi" in it } ?: lines.firstOrNull { "poignée @" in it }
        assertTrue("no line gives the send's poignée: $lines", line != null)
        val g = Regex("poignée @ (\\d+),(\\d+)").find(line!!)!!.groupValues
        val x = g[1].toFloat()
        val y = g[2].toFloat()
        assertTrue("the poignée of a 0 % send ($x) is not on its drawn thumb (${b.left + 14 * m.density}): $line",
            kotlin.math.abs(x - (b.left + 14 * m.density)) <= 2f)
        benchSwipe(x, y, b.left + b.width * 0.45f, y)
        assertTrue("the send did not follow the bench's finger from its poignée $x,$y: $changes", changes.isNotEmpty() && changes.last() > 0.3f)
    }

    private val volumes = mutableListOf<Pair<Int, Float>>()

    private fun showPro() {
        val channels = Project().mixer.channels
        com.pocketstudio.app.human.BenchPhoneTouch.apply(InstrumentationRegistry.getInstrumentation().targetContext)
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize()) {
                    MixerScreen(channels, { FloatArray(NativeEngine.METERS) }, MixerActions(setVolume = { ch, v -> volumes += ch to v }), strips = BASIC_STRIPS)
                }
            }
        }
        compose.waitForIdle()
    }

    /**
     * T11: a 16 px slide down from the cap of the pro console's fader (seat d #205: 444,409 → 444,425). The bench's verdict:
     * Robolectric waits 16 dp before a drag starts, a phone 8 dp; with the phone's slop ([BenchPhoneTouch]) the fader moves.
     */
    @Test
    fun t11_aSixteenPixelSlideMovesTheProConsolesFader() {
        showPro()
        volumes.clear()
        compose.onNodeWithTag("volume_1").performScrollTo().performTouchInput {
            val cap = Offset(centerX, (1f - 0.8f) * height)
            swipe(cap, cap + Offset(0f, 16f), durationMillis = 400)
        }
        compose.waitForIdle()
        assertTrue("a 16 px slide left the fader where it was: $volumes", volumes.any { it.first == 1 })
    }
}
