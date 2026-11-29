package com.pocketstudio.app.perf

import androidx.activity.ComponentActivity
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.rhythm.LiveUi
import com.pocketstudio.ui.MOVING_PERIOD_NS
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Report 3, BenStudio Test 0.22.1: Sons held 59 % of its frames, Mix 75 % (slow frames over 16 ms). Measured here:
 * while the song plays on Sons, each pad's and cell's light stepped about 30 times a second, but each one counted
 * from the frame it started on, so lights started a frame apart moved on alternate frames: 107 of 125 frames
 * (60 Hz test clock, 2 s) carried a change, so the window was drawn again at nearly every frame (and on a 120 Hz
 * phone, at every one). All that moves now steps on one shared grid ([MOVING_PERIOD_NS]): at most one frame per step.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w393dp-h873dp")
class SonsFramePaceTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    @After fun end() = h.finish()

    @Suppress("UNCHECKED_CAST")
    private fun <T> flow(name: String): MutableStateFlow<T> {
        val f = h.vm.javaClass.getDeclaredField(name)
        f.isAccessible = true
        return f.get(h.vm) as MutableStateFlow<T>
    }

    /** Frames (of the 60 Hz test clock) that carried a change, over [ms], the song playing on [tab]. */
    private fun framesWithChange(tab: String, ms: Long): Pair<Int, Int> {
        h.start(simple = false)
        h.vm.playingForTest = true
        compose.runOnUiThread { h.vm.togglePlay() }
        compose.onNodeWithTag("tab_$tab", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        assertTrue("the song plays", h.vm.transport.value.playing)
        compose.mainClock.autoAdvance = false
        val live = flow<LiveUi>("_live")
        val frame = 16L
        var step = 0
        var lastBucket = -1L
        var inFrame = false
        // The engine's readings, as the real poll gives them: on the grid, a sixteenth every 4 steps (~133 ms, 112 BPM),
        // two pads lit in turn, so lights rise and fall all the time on cells and pads.
        fun run(ms: Long) {
            var t = 0L
            while (t < ms) {
                val next = (compose.mainClock.currentTime + frame) * 1_000_000L / MOVING_PERIOD_NS
                if (next != lastBucket) {
                    lastBucket = next
                    if (next % 4 == 0L) compose.runOnUiThread {
                        step++
                        live.value = LiveUi(step % 16, setOf(step % 4, (step + 1) % 4), step, step)
                    }
                }
                inFrame = true
                try { compose.mainClock.advanceTimeBy(frame) } finally { inFrame = false }
                t += frame
            }
        }
        run(1500)
        val frames = HashSet<Long>()
        // A write between two frames (the engine's reading) is drawn by the next frame: it counts for that frame.
        val obs = Snapshot.registerApplyObserver { changed, _ -> if (changed.isNotEmpty()) frames += compose.mainClock.currentTime / frame + if (inFrame) 0 else 1 }
        try { run(ms) } finally { obs.dispose() }
        return frames.size to (ms / frame).toInt()
    }

    @Test fun sonsDrawsAtMostOneFramePerStepOfWhatMoves() {
        val (changed, total) = framesWithChange("Sons", 2000)
        // 2 s of 33 ms steps: 60 steps; a few more for the step that starts a fade off the grid (a touch, a reading).
        assertTrue("frames with a change on Sons: $changed of $total (at most one per step of what moves)", changed <= 64)
        // The lights do move: the cells and pads still fade in and out.
        assertTrue("the lights still move: $changed", changed >= 20)
    }
}
