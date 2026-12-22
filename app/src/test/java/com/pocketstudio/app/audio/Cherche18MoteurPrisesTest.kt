package com.pocketstudio.app.audio

import android.media.AudioDeviceInfo
import android.media.AudioFormat
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePadTake
import org.junit.Assert.assertEquals
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs

/** Defect search 18, zone « moteur »: takes, their edits and the sounds' own rate. Red on the frozen code. */
class Cherche18MoteurPrisesTest {
    private fun flat(frames: Int, rate: Int, v: Float = 0.5f) = Pcm(FloatArray(frames) { v }, 1, rate)

    /** Where [pcm] is loud, in seconds: first and last frame above [over]. */
    private fun heard(pcm: Pcm, over: Float = 0.1f): Pair<Double, Double> {
        val at = pcm.data.indices.filter { abs(pcm.data[it]) > over }
        return at.first() / pcm.channels / pcm.sampleRate.toDouble() to (at.last() / pcm.channels + 1) / pcm.sampleRate.toDouble()
    }

    @Test
    fun aPadsSoundAt44100LastsAsLongInTheTakeAsInTheEars() {
        val clips = listOf<LiveClip?>(LiveClip("a.wav", "Impact", beats = 1, oneShot = true))
        val spans = listOf(LivePadTake.Span(0, 0.0, Double.POSITIVE_INFINITY, oneShot = true))
        val out = PadBounce.render(spans, clips, mapOf(0 to flat(44_100, 44_100)), start = 0, end = 32, bpm = 120.0)!!
        assertEquals("a sound of one second lasts one second", 1.0, heard(out).second, 0.005)
    }

    @Test
    fun aLoopThatFollowsTheTempoFollowsItInTheTake() {
        // Made at 100 BPM: 4 beats are 2.4 s, its fourth beat (loud) starts at 1.8 s; at 120 BPM the engine plays it over 2 s.
        val clips = listOf<LiveClip?>(LiveClip("a.wav", "Batterie", beats = 4, bpm = 100.0))
        val frames = (2.4 * 48_000).toInt()
        val loop = Pcm(FloatArray(frames) { if (it >= frames * 3 / 4) 0.5f else 0f }, 1, 48_000)
        val out = PadBounce.render(listOf(LivePadTake.Span(0, 0.0, 16.0)), clips, mapOf(0 to loop), start = 0, end = 16, bpm = 120.0)!!
        assertEquals("its fourth beat falls on the project's fourth beat", 1.5, heard(out).first, 0.02)
    }

    @Test
    fun redoneBarsOfA44100SoundFallInTheirBars() {
        // Bar 2 at 120 BPM (from 2 s to 4 s) sung again over an import at 44.1 kHz, on the song's clock (48 kHz) as placePunch does.
        val old = flat(44_100 * 8, 44_100, 0f)
        val new = flat(48_000 * 6, 48_000)
        val out = AudioEdits.punch(old, new, oldAt = 0, newAt = 0, from = 96_000, until = 192_000)
        val (from, until) = heard(out)
        assertEquals("the new bar starts where it was sung", 2.0, from, 0.02)
        assertEquals("and ends there", 4.0, until, 0.02)
    }

    @Test
    fun redoneBarOfATakeThatStartsInsideItKeepsItsWholeStart() {
        // The old take starts half a second into the bar; the new one was sung from the bar line.
        val out = AudioEdits.punch(flat(1000, 1000, 0f), flat(1000, 1000), oldAt = 500, newAt = 0, from = 0, until = 1000)
        val (from, until) = heard(out)
        assertEquals("the whole second sung is kept", 1.0, until - from, 0.05)
    }

    @Test
    fun keepingTheStartOfASoundKeepsItsAttack() {
        val out = AudioEdits.trim(flat(48_000, 48_000), 0f, 0.5f)
        assertEquals("the start was not cut: its first frame stays", 0.5f, out.data[0], 0f)
    }

    @Test
    fun anExternalOutputIsNotThePhonesSpeaker() {
        for (type in listOf(AudioDeviceInfo.TYPE_HDMI, AudioDeviceInfo.TYPE_HDMI_ARC, AudioDeviceInfo.TYPE_DOCK, AudioDeviceInfo.TYPE_AUX_LINE)) {
            assertEquals("output $type", Listening.Wired, Headphones.classify(listOf(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, type)))
        }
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
}
