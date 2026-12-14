package com.pocketstudio.app.perf

import androidx.compose.runtime.BroadcastFrameClock
import com.pocketstudio.app.padlive.riserLoop
import com.pocketstudio.app.padlive.tempoLevel
import com.pocketstudio.ui.movingBreath
import com.pocketstudio.ui.movingMillisLoop
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 10, ANIM-1 to ANIM-6: the lights that beat without end (record light, Pad Live and « Fête » pads, the challenge's
 * tempo light, Acid's focus, the guide's halo) and the Montée's bar, their loops driven by a frame clock of their own at
 * 120 Hz (the phone's vsync, BlinkPaceTest's model): about 30 new values a second, never one per frame.
 */
class Tour10L2PaceTest {
    private fun at120Hz(seconds: Int = 1, start: kotlinx.coroutines.CoroutineScope.(BroadcastFrameClock) -> kotlinx.coroutines.Job) = runBlocking {
        val clock = BroadcastFrameClock()
        val job = start(clock)
        var t = 5_000_000_000L
        repeat(120 * seconds) {
            yield()
            clock.sendFrame(t)
            yield()
            t += 1_000_000_000L / 120
        }
        job.cancel()
    }

    @Test fun theBeatingLightsStepOnTheGridAt120Hz() {
        val seen = ArrayList<Long>()
        runBlocking {
            val clock = BroadcastFrameClock()
            val job = launch(clock) { movingMillisLoop { seen += it } }
            var t = 5_000_000_000L
            repeat(120) { yield(); clock.sendFrame(t); yield(); t += 1_000_000_000L / 120 }
            job.cancel()
        }
        assertTrue("a new value at most on each step of what moves (about 30 a second): ${seen.size} in 1 s", seen.size in 20..32)
        assertTrue("the time goes on, from 0: $seen", seen.first() == 0L && seen.zipWithNext().all { (a, b) -> b > a })
    }

    @Test fun theBreathGoesFromItsLowUpAndBack() {
        assertEquals(0.35f, movingBreath(0, 500, 0.35f, 1f), 1e-4f)
        assertEquals(1f, movingBreath(500, 500, 0.35f, 1f), 1e-4f)
        assertEquals(0.35f, movingBreath(1000, 500, 0.35f, 1f), 1e-4f)
        assertEquals(movingBreath(250, 500, 0.35f, 1f), movingBreath(750, 500, 0.35f, 1f), 1e-4f)
    }

    @Test fun theTempoLightIsFullOnEachBeatAndFadesTillTheNext() {
        assertEquals(1f, tempoLevel(0, 500), 1e-4f)
        assertEquals(0.575f, tempoLevel(250, 500), 1e-4f)
        assertEquals(1f, tempoLevel(500, 500), 1e-4f)
        assertTrue(tempoLevel(499, 500) < 0.16f)
    }

    @Test fun theRisersBarEmptiesOnTheGridAt120Hz() {
        val left = ArrayList<Float>()
        at120Hz(2) { clock -> launch(clock) { riserLoop(1000) { left += it } } }
        assertTrue("it empties to 0 within its second: ${left.lastOrNull()}", left.isNotEmpty() && left.last() == 0f)
        val inFirstSecond = left.count { it > 0f }
        assertTrue("a new value at most on each step of what moves (about 30 a second): $inFirstSecond", inFirstSecond in 20..32)
    }
}
