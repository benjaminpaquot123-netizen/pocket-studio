package com.pocketstudio.app

import android.media.AudioFormat
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.audio.AudioEdits
import com.pocketstudio.app.audio.Pcm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs

/** C18T-40: a sound cut keeps the edge left alone (C18-moteur-33), a surround file keeps its middle (C18-moteur-34). */
class C18t40SoundTest {
    private fun flat(frames: Int, rate: Int, v: Float = 0.5f) = Pcm(FloatArray(frames) { v }, 1, rate)

    @Test
    fun keepingTheStartOfASoundKeepsItsAttack() {
        val out = AudioEdits.trim(flat(48_000, 48_000), 0f, 0.5f)
        assertEquals("the start was not cut: its first frame stays", 0.5f, out.data[0], 0f)
    }

    @Test
    fun keepingTheEndOfASoundKeepsItsLastFrame() {
        val out = AudioEdits.trim(flat(48_000, 48_000), 0.5f, 1f)
        assertEquals("the end was not cut", 0.5f, out.data.last(), 0f)
        assertEquals("the start was: no click", 0f, out.data[0], 0f)
    }

    @Test
    fun witnessBothCutsStillFade() {
        val out = AudioEdits.trim(flat(48_000, 48_000), 0.25f, 0.75f)
        assertEquals(0f, out.data.first(), 0f)
        assertEquals(0f, out.data.last(), 0f)
        assertEquals("the middle is whole", 0.5f, out.data[out.data.size / 2], 0f)
    }

    @Test
    fun theVoiceOfAFiveOneFileStaysInTheMiddle() {
        val got = ArrayList<Float>()
        val sink = object : AudioDecoder.FoldingSink() {
            override fun add(v: Float) { got += v }
        }
        // Left, right, centre, low, two behind: only the centre speaks.
        val buf = ByteBuffer.allocate(4 * 6).order(ByteOrder.LITTLE_ENDIAN)
        floatArrayOf(0f, 0f, 0.5f, 0f, 0f, 0f).forEach(buf::putFloat)
        buf.flip()
        sink.appendFolded(buf, AudioFormat.ENCODING_PCM_FLOAT, 6)
        assertEquals("as loud on the left as on the right", got[0], got[1], 1e-6f)
    }

    /** One frame of [values], folded: left and right. */
    private fun folded(vararg values: Float): List<Float> {
        val got = ArrayList<Float>()
        val sink = object : AudioDecoder.FoldingSink() {
            override fun add(v: Float) { got += v }
        }
        val buf = ByteBuffer.allocate(4 * values.size).order(ByteOrder.LITTLE_ENDIAN)
        values.forEach(buf::putFloat)
        buf.flip()
        sink.appendFolded(buf, AudioFormat.ENCODING_PCM_FLOAT, values.size)
        return got
    }

    /** Every surround shape: the centre and the low channel in the middle, each side on its side, never above full scale. */
    @Test
    fun everySurroundShapeKeepsItsSides() {
        fun only(n: Int, c: Int) = folded(*FloatArray(n) { if (it == c) 0.5f else 0f })
        val left = mapOf(3 to listOf(0), 4 to listOf(0, 2), 5 to listOf(0, 3), 6 to listOf(0, 4), 7 to listOf(0, 4), 8 to listOf(0, 4, 6))
        val middle = mapOf(3 to listOf(2), 4 to emptyList(), 5 to listOf(2), 6 to listOf(2, 3), 7 to listOf(2, 3, 6), 8 to listOf(2, 3))
        for (n in 3..8) {
            for (c in 0 until n) {
                val (l, r) = only(n, c)
                when (c) {
                    in middle.getValue(n) -> { assertEquals("$n channels, $c in the middle", l, r, 1e-6f); assertTrue(l > 0.05f) }
                    in left.getValue(n) -> { assertTrue("$n channels, $c on the left", l > 0.05f); assertEquals(0f, r, 0f) }
                    else -> { assertEquals("$n channels, $c on the right", 0f, l, 0f); assertTrue(r > 0.05f) }
                }
            }
            assertTrue("$n channels at full scale", folded(*FloatArray(n) { 1f }).all { abs(it) <= 1.00001f })
        }
    }
}
