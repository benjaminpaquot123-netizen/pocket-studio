package com.pocketstudio.app.latency

import com.pocketstudio.engine.LatencyFailure
import com.pocketstudio.engine.LatencyResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** RET-206b: the measured round-trip latency is no longer red (958 ms, the search window's end). */
class LatencyPlausibleTest {
    private fun run(ms: Double) = LatencyResult(valid = true, latencyMs = ms, confidence = 9.0, inputPeak = 0.2f, inputFrames = 60000)

    @Test
    fun aRoundTripAtTheWindowsEndIsNotTakenAsAMeasurement() {
        for (ms in listOf(958.3, 908.0, 600.0)) {
            val r = LatencyViewModel.plausible(run(ms))
            assertFalse("$ms ms taken as a round trip", r.valid)
            assertEquals(LatencyFailure.LowConfidence, r.failure)
        }
    }

    @Test
    fun aRealRoundTripIsKept() {
        for (ms in listOf(12.0, 45.5, 180.0, LatencyViewModel.MAX_PLAUSIBLE_MS)) {
            val r = LatencyViewModel.plausible(run(ms))
            assertTrue("$ms ms refused", r.valid)
            assertEquals(ms, r.latencyMs, 0.0)
        }
        val failed = LatencyResult(valid = false, latencyMs = 0.0, confidence = 0.0, failure = LatencyFailure.NoInput)
        assertEquals(failed, LatencyViewModel.plausible(failed))
    }
}
