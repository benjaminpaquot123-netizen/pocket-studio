package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.midi.MidiViewModel
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * CHERCHE-18, zone « rythme »: one key on two MIDI channels with the scale lock on. Red on the frozen code.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeDeuxCanauxTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Live(private val bench: BenchEngine = BenchEngine()) : CommandSink by bench {
        val said = ArrayList<Triple<Int, Float, Int>>()
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target == 0L) said += Triple(type, value, a)
            bench.post(target, type, value, a, b)
        }
    }

    private val sink = Live()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    /** C sharp down on two MIDI channels, let go on both: the notes still sounding. */
    private fun leftSounding(lock: Boolean): Set<Int> {
        NativeEngine.sink = sink
        val midi = MidiViewModel(app)
        midi.harmony = Harmony(0, Scale.Major, lock = lock)
        midi.receiveForTest(byteArrayOf(0x90.toByte(), 61, 100))
        midi.receiveForTest(byteArrayOf(0x91.toByte(), 61, 100))
        midi.receiveForTest(byteArrayOf(0x80.toByte(), 61, 0))
        midi.receiveForTest(byteArrayOf(0x81.toByte(), 61, 0))
        pass(50)
        val sounding = HashSet<Int>()
        sink.said.forEach { (type, _, a) ->
            if (type == noteOn) sounding += a and 0xFFFF
            if (type == noteOff) sounding -= a and 0xFFFF
        }
        assertEquals("no note was heard", true, sink.said.any { it.first == noteOn })
        return sounding
    }

    @Test
    fun aKeyOnTwoChannelsIsLetGoUnderTheScaleLock() = assertEquals(emptySet<Int>(), leftSounding(lock = true))

    @Test
    fun control_aKeyOnTwoChannelsIsLetGo() = assertEquals(emptySet<Int>(), leftSounding(lock = false))

    private companion object {
        // engine/NativeEngine.kt, private there.
        const val noteOn = 16
        const val noteOff = 17
    }
}
