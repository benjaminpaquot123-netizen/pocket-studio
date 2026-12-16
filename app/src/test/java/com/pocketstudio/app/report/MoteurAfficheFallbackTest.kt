package com.pocketstudio.app.report

import com.pocketstudio.engine.OutputFallback
import com.pocketstudio.engine.StreamInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** MOTEUR-AFFICHE-1216: the MMAP fallback reason (native stream info index 18) is read and shown. */
class MoteurAfficheFallbackTest {
    private fun array(size: Int, reason: Double? = null) = DoubleArray(size).also {
        it[0] = 48_000.0; it[1] = 192.0; it[2] = 384.0; it[3] = 3072.0; it[5] = 1.0
        if (reason != null) it[18] = reason
    }

    // MA1
    @Test fun index18IsReadAsTheFallbackReason() {
        assertEquals(OutputFallback.MMapDenied, StreamInfo.fromArray(array(19, 7.0)).fallback)
        assertEquals(OutputFallback.NoMMapOnPhone, StreamInfo.fromArray(array(19, 8.0)).fallback)
        assertEquals(OutputFallback.None, StreamInfo.fromArray(array(19, 0.0)).fallback)
    }

    @Test fun shorterOrStrangeArrayGivesUnknown() {
        assertEquals(OutputFallback.Unknown, StreamInfo.fromArray(array(18)).fallback)
        assertEquals(OutputFallback.Unknown, StreamInfo.fromArray(array(14)).fallback)
        assertEquals(OutputFallback.Unknown, StreamInfo.fromArray(array(19, 42.0)).fallback)
        assertEquals(OutputFallback.Unknown, StreamInfo.fromArray(array(19, Double.NaN)).fallback)
    }

    // MA2
    private val shared = StreamInfo(sampleRate = 48000, framesPerBurst = 192, bufferSize = 384, bufferCapacity = 3072, aaudio = true)

    @Test fun sharedStreamShowsItsReason() {
        val text = HealthMonitor.streamText(shared.copy(fallback = OutputFallback.MMapDenied))!!
        assertTrue(text, text.contains("raison : le téléphone refuse le mode MMAP à l'appli"))
        val none = HealthMonitor.streamText(shared.copy(fallback = OutputFallback.NoMMapOnPhone))!!
        assertTrue(none, none.contains("raison : ce téléphone n'a pas de mode MMAP"))
    }

    @Test fun everySharedReasonHasAPhrase() {
        OutputFallback.entries.filter { it != OutputFallback.None && it != OutputFallback.Unknown }.forEach {
            assertTrue(it.name, HealthMonitor.streamText(shared.copy(fallback = it))!!.contains("raison : "))
        }
    }

    @Test fun exclusiveStreamShowsNoReason() {
        val text = HealthMonitor.streamText(shared.copy(exclusive = true, mmap = true, fallback = OutputFallback.LowLatencyRefused))!!
        assertFalse(text, text.contains("raison"))
        assertFalse(HealthMonitor.streamText(shared.copy(fallback = OutputFallback.Unknown))!!.contains("raison"))
    }
}
