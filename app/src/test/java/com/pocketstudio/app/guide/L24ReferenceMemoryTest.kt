package com.pocketstudio.app.guide

import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.engine.OfflineExport
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.management.ManagementFactory

/**
 * L24, REV-181: « une référence de 120 s ne tient pas 46 Mo en mémoire » : the loudest passage is found in the decoded
 * sound as it is; only the excerpt is brought to stereo at the engine's rate, never the whole reference.
 */
class L24ReferenceMemoryTest {
    private val rate = OfflineExport.SAMPLE_RATE

    private fun allocated(): Long =
        (ManagementFactory.getThreadMXBean() as com.sun.management.ThreadMXBean).getThreadAllocatedBytes(Thread.currentThread().id)

    /** 120 s at [r] in stereo, quiet but for [loudFrom] s to [loudFrom] + 30 s. */
    private fun reference(r: Int, loudFrom: Int): Pcm {
        val frames = 120 * r
        val data = FloatArray(frames * 2)
        for (f in 0 until frames) {
            val a = if (f >= loudFrom * r && f < (loudFrom + 30) * r) 0.5f else 0.01f
            val v = a * kotlin.math.sin(f * 0.05).toFloat()
            data[2 * f] = v
            data[2 * f + 1] = -v
        }
        return Pcm(data, 2, r)
    }

    private fun excerptCosts(pcm: Pcm): Long {
        GuideChecks.loudestExcerpt(pcm, 30.0) // warm up (classes, JIT)
        val before = allocated()
        GuideChecks.loudestExcerpt(pcm, 30.0)
        return allocated() - before
    }

    @Test
    fun aLongReferenceIsNotCopiedWhole() {
        // The excerpt itself: 30 s of stereo floats at 48 kHz, ≈ 11.5 MB; the whole reference brought over is 46 MB more.
        val excerptBytes = 30L * rate * 2 * 4
        for (r in listOf(rate, 44_100)) {
            val cost = excerptCosts(reference(r, 60))
            assertTrue("at $r Hz: ${cost / 1_000_000} MB for a 30 s excerpt", cost < excerptBytes + 4_000_000)
        }
    }

    @Test
    fun theExcerptIsTheLoudPassageAsBefore() {
        for (r in listOf(rate, 44_100)) {
            val pcm = reference(r, 60)
            val whole = GuideChecks.toStereo48(pcm)
            val want = 30 * rate
            val at = 60 * rate
            assertArrayEquals("at $r Hz", whole.copyOfRange(2 * at, 2 * (at + want)), GuideChecks.loudestExcerpt(pcm, 30.0), 0f)
        }
    }
}
