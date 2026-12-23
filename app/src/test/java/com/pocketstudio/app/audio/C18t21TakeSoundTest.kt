package com.pocketstudio.app.audio

import android.media.AudioFormat
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePadTake
import org.junit.Assert.assertEquals
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs

/** Defect search 18, zone « moteur »: takes, their edits and the sounds' own rate. Red on the frozen code. */
class C18t21TakeSoundTest {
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

}
