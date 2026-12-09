package com.pocketstudio.bentest

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

/**
 * « Moteur seul »'s sounds: made here, never shipped (no audio in git). The same numbers as
 * scripts/bench/moteur-seul.py's `synth` (a decaying triangle with a little noise), bit for bit:
 * engine/bench/data/moteur-seul/reference.tsv keeps each sound's sha256, MoteurSeulTest checks it.
 */
internal object MoteurSeulSons {
    /** Sound [sid], [frames] long, the same value on each of [channels], interleaved. */
    fun synth(sid: Int, frames: Int, channels: Int): FloatArray {
        val period = 60 + (sid * 53) % 400
        var x = (sid.toLong() * 7919 + 1) and 0x7FFFFFFF
        val out = FloatArray(frames * channels)
        for (i in 0 until frames) {
            val tri = 4.0 * Math.abs((i % period).toDouble() / period - 0.5) - 1.0
            val e = 1.0 - i.toDouble() / frames
            x = (x * 1103515245 + 12345) and 0x7FFFFFFF
            val nz = x / 2147483648.0 * 2.0 - 1.0
            val v = (0.35 * (e * e) * (0.7 * tri + 0.3 * nz)).toFloat()
            for (c in 0 until channels) out[i * channels + c] = v
        }
        return out
    }

    /** sha256 of [data] as float32 little-endian (the .f32 files ps_live reads). */
    fun sha256(data: FloatArray): String {
        val b = ByteBuffer.allocate(data.size * 4).order(ByteOrder.LITTLE_ENDIAN)
        data.forEach { b.putFloat(it) }
        return MessageDigest.getInstance("SHA-256").digest(b.array()).joinToString("") { "%02x".format(it) }
    }
}
