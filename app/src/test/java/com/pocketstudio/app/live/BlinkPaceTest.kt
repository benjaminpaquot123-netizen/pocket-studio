package com.pocketstudio.app.live

import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.runtime.mutableFloatStateOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot 4 ÉCRANS (« images lentes », report 0.22.1-7: Live 100 % slow frames): a cell armed for the next beat (and the
 * armed take) blinked on an infinite transition, a new value at every vsync (120 a second on the phone), the whole
 * grid redrawn each time. Compose tests freeze infinite animations, so the blink's loop is driven here by a frame
 * clock of its own, at 120 Hz.
 */
class BlinkPaceTest {
    @Test fun theBlinkStepsOnTheGridOfWhatMovesAt120Hz() = runBlocking {
        val clock = BroadcastFrameClock()
        val v = mutableFloatStateOf(1f)
        val values = ArrayList<Float>()
        val job = launch(clock) { blinkLoop(v, 0.35f, 450) }
        val frameNs = 1_000_000_000L / 120
        var t = 5_000_000_000L
        repeat(120) {
            yield()
            clock.sendFrame(t)
            yield()
            values += v.floatValue
            t += frameNs
        }
        job.cancel()
        val changes = values.zipWithNext().count { (a, b) -> a != b }
        assertTrue("a new blink value at most on each step of what moves (about 30 a second): $changes in 1 s", changes in 20..32)
        assertTrue("it still blinks, down to its low: ${values.min()}", values.min() < 0.5f)
    }

    @Test fun theBlinkIsATriangleFromOneToItsLow() {
        assertEquals(1f, blinkValue(0f, 0.35f, 450), 1e-4f)
        assertEquals(0.35f, blinkValue(450f, 0.35f, 450), 1e-4f)
        assertEquals(1f, blinkValue(900f, 0.35f, 450), 1e-4f)
        assertEquals(0.675f, blinkValue(225f, 0.35f, 450), 1e-4f)
    }

    /** The Live's full-screen pads: their one clock ticked at every vsync while the song played. */
    @Test fun theFullScreenPadsClockStepsOnTheGridOfWhatMovesAt120Hz() = runBlocking {
        val clock = BroadcastFrameClock()
        var ticks = 0
        val job = launch(clock) { com.pocketstudio.app.session.padClockLoop { ticks++ } }
        var t = 5_000_000_000L
        repeat(120) {
            yield()
            clock.sendFrame(t)
            yield()
            t += 1_000_000_000L / 120
        }
        job.cancel()
        assertTrue("a tick at most on each step of what moves (about 30 a second): $ticks in 1 s", ticks in 20..32)
    }
}
