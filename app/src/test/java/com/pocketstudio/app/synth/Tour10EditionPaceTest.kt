package com.pocketstudio.app.synth

import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.runtime.mutableFloatStateOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 10, ANIM-8 (« Dans le piano roll, la tête de lecture avance sans à-coups et sans faire ramer. »): the tutorial's
 * lit note beat on an infinite transition, a new value at every vsync (120 a second on the phone), the whole grid of
 * notes redrawn each time. Compose tests freeze infinite animations, so the beat's loop is driven here by a frame clock
 * of its own, at 120 Hz.
 */
class Tour10EditionPaceTest {
    @Test fun theLitNoteBeatStepsOnTheGridOfWhatMovesAt120Hz() = runBlocking {
        val clock = BroadcastFrameClock()
        val v = mutableFloatStateOf(0f)
        val values = ArrayList<Float>()
        val job = launch(clock) { rollPulseLoop(v) }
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
        assertTrue("a new beat value at most on each step of what moves (about 30 a second): $changes in 1 s", changes in 20..32)
        assertTrue("it still beats, up to its top: ${values.max()}", values.max() > 0.8f)
    }

    @Test fun theBeatIsATriangleFromZeroToOne() {
        assertEquals(0f, rollPulseValue(0f), 1e-4f)
        assertEquals(1f, rollPulseValue(450f), 1e-4f)
        assertEquals(0f, rollPulseValue(900f), 1e-4f)
        assertEquals(0.5f, rollPulseValue(225f), 1e-4f)
    }
}
