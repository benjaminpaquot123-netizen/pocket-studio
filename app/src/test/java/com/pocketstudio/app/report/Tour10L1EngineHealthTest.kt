package com.pocketstudio.app.report

import com.pocketstudio.engine.StreamInfo
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Tour 10, T10-OPENSL: an OpenSL output cannot count its underruns, so the health never claims « none ». */
class Tour10L1EngineHealthTest {
    @Before
    fun fresh() {
        Journal.clear()
        HealthMonitor.reset()
    }

    @After
    fun back() {
        Journal.clear()
        HealthMonitor.reset()
    }

    private val openSl = StreamInfo(sampleRate = 48000, framesPerBurst = 192, bufferSize = 384, bufferCapacity = 1920, aaudio = false)
    private val aaudio = openSl.copy(aaudio = true, exclusive = true, mmap = true)

    @Test
    fun theOpenSlStreamLineSaysUnderrunsAreNotMeasured() {
        assertTrue(HealthMonitor.streamText(openSl)!!.contains("décrochages non mesurés"))
        assertFalse(HealthMonitor.streamText(aaudio)!!.contains("non mesurés"))
    }

    @Test
    fun aSampleFromAnOpenSlStreamKnowsItsUnderrunsAreUnknown() {
        val s = HealthMonitor.feed(openSl, elapsedMs = 0, wallMs = 0) { }
        assertEquals(null, s)
        val t = HealthMonitor.feed(openSl, elapsedMs = 300, wallMs = 300) { }!!
        assertFalse(t.xrunsKnown)
        val u = HealthMonitor.feed(aaudio, elapsedMs = 600, wallMs = 600) { }!!
        assertTrue(u.xrunsKnown)
    }

    @Test
    fun theMarkersShowAQuestionMarkWhereUnderrunsWereNotMeasured() {
        val known = HealthSample(atMs = 500, peak = 0.3f, playing = true)
        val unknown = HealthSample(atMs = 1500, peak = 0.3f, playing = true, xrunsKnown = false)
        val seconds = HealthSummary.perSecond(listOf(known, unknown), nowMs = 2000, seconds = 2)
        assertEquals(">?", HealthSummary.markers(seconds))
    }
}
