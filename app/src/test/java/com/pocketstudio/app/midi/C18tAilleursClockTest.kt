package com.pocketstudio.app.midi

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.engine.NativeEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** C18T-AILLEURS L17: « Suivre l'horloge » put on again. The app's nanoTime is Robolectric's, so the clock is steady. */
@RunWith(RobolectricTestRunner::class)
@Config(instrumentedPackages = ["com.pocketstudio.app.midi"])
class C18tAilleursClockTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    /** The tempos the song is given by a steady 125 BPM clock (a tick every 20 ms), before and after « Suivre l'horloge » off then on. */
    private fun temposAsked(offAndOn: Boolean): List<Double> {
        NativeEngine.sink = BenchEngine()
        val midi = MidiViewModel(app)
        val asked = java.util.concurrent.CopyOnWriteArrayList<Double>()
        val scope = CoroutineScope(Dispatchers.Unconfined)
        scope.launch { midi.commands.collect { if (it is MidiCommand.Tempo) asked += it.bpm } }
        fun clock() = repeat(60) { midi.receiveForTest(byteArrayOf(0xF8.toByte())); pass(20) }
        midi.setFollowClock(true)
        clock()
        assertEquals("the clock was not followed", listOf(125.0), asked.toList())
        if (offAndOn) {
            midi.setFollowClock(false)
            asked.clear()  // the user now sets 90 by hand
            midi.setFollowClock(true)
            clock()
        }
        scope.cancel()
        return asked.toList()
    }

    @Test
    fun controlTheClockGivesTheSongItsTempo() = assertEquals(listOf(125.0), temposAsked(offAndOn = false))

    @Test
    fun theClockFollowedAgainGivesTheSongItsTempoAgain() = assertEquals(listOf(125.0), temposAsked(offAndOn = true))
}
