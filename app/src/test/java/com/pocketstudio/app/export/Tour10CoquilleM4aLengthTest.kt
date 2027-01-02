package com.pocketstudio.app.export

import android.media.MediaCodec
import android.media.MediaFormat
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Tour 10, T10-M4A (nightly real use): « Mon export M4A dure la même durée que le WAV, à 0,02 s
 * près (0,06 s de trop aujourd'hui) ». A phone's AAC-LC encoder puts [PRIMING] frames of its own
 * before the music and pads its last frame to 1024; a decoder gives them all back. This encoder
 * stand-in does the same and the test counts the decoded frames against the WAV's.
 */
@RunWith(RobolectricTestRunner::class)
class Tour10CoquilleM4aLengthTest {
    private companion object {
        const val PRIMING = 2048L
        const val RATE = 48_000
    }

    /** Takes every input at once; at the end of stream, one output per 1024 frames (priming included). */
    private class AacLikeEncoder : CodecPort {
        var fedFrames = 0L
        private var ended = false
        private var formatShown = false
        private var outputs = 0L
        private var given = 0L
        override fun dequeueInputBuffer(timeoutUs: Long) = if (ended) MediaCodec.INFO_TRY_AGAIN_LATER else 0
        override fun queueInputBuffer(index: Int, offset: Int, size: Int, timeUs: Long, flags: Int) {
            fedFrames += size / 4
            if (flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) {
                ended = true
                outputs = (fedFrames + PRIMING + 1023) / 1024
            }
        }
        override fun dequeueOutputBuffer(info: MediaCodec.BufferInfo, timeoutUs: Long): Int {
            if (!formatShown) {
                formatShown = true
                return MediaCodec.INFO_OUTPUT_FORMAT_CHANGED
            }
            if (!ended || given >= outputs) return MediaCodec.INFO_TRY_AGAIN_LATER
            given++
            info.set(0, 300, 0L, if (given == outputs) MediaCodec.BUFFER_FLAG_END_OF_STREAM else 0)
            return 0
        }
        override fun getOutputBuffer(index: Int): ByteBuffer = ByteBuffer.allocate(300)
        override fun releaseOutputBuffer(index: Int) = Unit
        override val outputFormat: MediaFormat get() = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, RATE, 2)
        /** What a decoder gives back: 1024 frames for each AAC frame. */
        val decodedFrames: Long get() = given * 1024
    }

    private class Sink : AacEncoder.MuxSink {
        override fun addTrack(format: MediaFormat) = 0
        override fun start() = Unit
        override fun write(data: ByteBuffer, info: MediaCodec.BufferInfo) = Unit
    }

    /** A 16-bit stereo WAV of [frames] frames (a quiet sine). */
    private fun wav(frames: Long): File {
        val f = File.createTempFile("t10m4a", ".wav")
        RandomAccessFile(f, "rw").use { out ->
            val bytes = frames * 4
            val head = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
            head.put("RIFF".toByteArray()).putInt((36 + bytes).toInt()).put("WAVE".toByteArray())
            head.put("fmt ".toByteArray()).putInt(16).putShort(1).putShort(2).putInt(RATE).putInt(RATE * 4).putShort(4).putShort(16)
            head.put("data".toByteArray()).putInt(bytes.toInt())
            out.write(head.array())
            val block = ByteBuffer.allocate((frames * 4).toInt()).order(ByteOrder.LITTLE_ENDIAN)
            for (i in 0 until frames) {
                val v = (3000 * Math.sin(2 * Math.PI * 220 * i / RATE)).toInt().toShort()
                block.putShort(v).putShort(v)
            }
            out.write(block.array())
        }
        return f
    }

    @Test(timeout = 60_000)
    fun theDecodedM4aLastsAsLongAsTheWav() {
        // A loop of 8 bars at 120 BPM, a song of 30 s with its tail, an odd length.
        for (frames in listOf(16L * RATE, 30L * RATE + 4_321, 7L * RATE + 1_000)) {
            val file = wav(frames)
            try {
                val codec = AacLikeEncoder()
                WavPcm.open(file).use { pcm ->
                    AacEncoder.pump(codec, pcm, 1f, { false }, {}, { ByteBuffer.allocate(16 * 1024) }, Sink(), frames = AacEncoder.framesToFeed(pcm.framesLeft))
                }
                val diff = (codec.decodedFrames - frames).toDouble() / RATE
                println("T10-M4A: WAV ${"%.3f".format(frames.toDouble() / RATE)} s, decoded M4A ${"%.3f".format(codec.decodedFrames.toDouble() / RATE)} s (${"%+.3f".format(diff)} s)")
                assertTrue("the M4A lasts ${"%+.3f".format(diff)} s against its WAV (at most 0.02 s)", kotlin.math.abs(diff) <= 0.02)
            } finally {
                file.delete()
            }
        }
    }
}
