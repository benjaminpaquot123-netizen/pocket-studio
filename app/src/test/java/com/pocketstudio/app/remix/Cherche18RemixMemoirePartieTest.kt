package com.pocketstudio.app.remix

import android.os.Looper
import android.os.SystemClock
import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.Metrics
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.StreamInfo
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * CHERCHE-18, zone remix (red test, nothing repaired): while the song plays, « Garder ce que je
 * viens de jouer » puts each note back in the bar of the part where it was heard, as ● does.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixMemoirePartieTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The live engine's transport on Robolectric's clock, its scene swaps on the bar line (as in TakeOnTheEngineClockTest). */
    private class ClockSink : CommandSink {
        var bpm = 120.0
        private var startMs = -1L
        private var countInSteps = 0
        private var songFrom = -1
        private var sceneStart = 0
        private var swapAt = -1  // armed: the scene's step it may swap from (0: the next bar)
        private var armedAt = 0
        private var endsSong = false
        private var swaps = 0
        val plays = ArrayList<String>()

        private fun transport(): Double = if (startMs < 0) Double.NaN else (SystemClock.uptimeMillis() - startMs) / 1000.0 * bpm / 15.0 - countInSteps

        /** Swaps due by now, as Engine::onStep makes them (on a bar line of the scene playing). */
        private fun follow() {
            val t = transport()
            if (t.isNaN() || t < 0 || swapAt < 0) return
            val local = armedAt - sceneStart
            val at = maxOf(if (swapAt == 0) 1 else swapAt, (local / 16) * 16 + 1).let { (it + 15) / 16 * 16 }
            if (sceneStart + at > t.toInt()) return
            sceneStart += at
            swapAt = -1
            swaps++
            if (endsSong) {
                startMs = -1L
                plays += "song end"
            }
        }

        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target != 0L) return
            follow()
            when (type) {
                5 -> if (value > 0f) {  // CMD_SET_TRANSPORT: play (a: count-in bars, b: song step) or stop
                    startMs = SystemClock.uptimeMillis()
                    countInSteps = a * 16
                    songFrom = b
                    sceneStart = 0
                    swapAt = -1
                    plays += "play countIn=$a song=$b"
                } else {
                    startMs = -1L
                    swapAt = -1
                    plays += "stop"
                }
                6 -> bpm = value.toDouble()  // CMD_SET_TEMPO
                40 -> {  // CMD_ARM_SCENE_SWAP: after a steps (-1: cancel), b 2: the song ends there
                    swapAt = if (a < 0) -1 else a
                    endsSong = b == 2
                    armedAt = maxOf(0, transport().let { if (it.isNaN()) 0 else it.toInt() })
                }
            }
        }
        @Synchronized private fun local(): Double = transport().let { if (it.isNaN()) it else { follow(); if (it < 0) it else it - sceneStart } }
        override fun playPosition(): Double = local().let { if (it.isNaN()) -1.0 else it }
        override fun transportPosition(): Double = transport().let { if (it.isNaN() || it < 0) -1.0 else it }
        override fun transportStep(): Int = transportPosition().let { if (it < 0) -1 else it.toInt() }
        override fun absoluteStep(): Int = local().let { if (it.isNaN() || it < 0) -1 else it.toInt() }
        override fun currentStep(): Int = absoluteStep().let { if (it < 0) -1 else it % 16 }
        override fun songStep(): Int = transportStep().let { if (it < 0 || songFrom < 0) -1 else it + songFrom }
        @Synchronized override fun sceneSwaps(): Int {
            follow()
            return swaps
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = 1L
        override fun sampleFrames(handle: Long): Long = 0L
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = 2L
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private val sink = ClockSink()
    private lateinit var vm: RhythmViewModel

    /** Its ViewModels, closed as screens at its end before the engine stand-in goes (TestScreens). */
    private val screens = com.pocketstudio.app.TestScreens()

    @After
    fun end() {
        try {
            screens.closeAll()
        } finally {
            NativeEngine.sink = null
            Metrics.updateStream(StreamInfo())
        }
    }

    /** [ms] of the engine's clock (and of the app's coroutines) go by. */
    private fun pass(ms: Long) {
        var left = ms
        while (left > 0) {
            val d = minOf(20L, left)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(d))
            left -= d
        }
    }

    /** 120 BPM: an intro of [introBars] bars, then a verse whose melody loops over four bars. */
    private fun play(introBars: Int) {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = sink
        Metrics.updateStream(StreamInfo())
        vm = screens.open { RhythmViewModel(app) }
        pass(500)
        vm.session.edit {
            val p = Project(tempoBpm = 120.0)
            p.copy(
                scenes = listOf(p.allScenes[0], p.allScenes[0].copy(synthNotes = p.synthNotes.withSteps(64))),
                song = listOf(SongPart(0, bars = introBars), SongPart(1, bars = 4)),
            )
        }
        sink.bpm = 120.0
        pass(200)
        vm.toggleSong()
        // Two seconds a bar: into the first bar of the verse, on its second beat.
        pass(2_000L * introBars + 500)
        assertEquals("the verse is heard", 1, NativeEngine.sceneSwaps())
        assertEquals("in its first bar", 0, NativeEngine.playPosition().toInt() / 16)
        assertEquals("the verse is shown", 1, vm.project.value.scene)
        assertEquals("its melody loops over four bars", 64, vm.project.value.synthNotes.steps)
    }

    private fun touch() {
        vm.synthNoteOn(60, 0.8f)
        pass(200)
        vm.synthNoteOff(60)
        pass(100)
    }

    private fun bars() = vm.project.value.synthNotes.notes.map { it.start / (24 * 16) + 1 }

    private fun keptBars(introBars: Int): List<Int> {
        play(introBars)
        touch()
        vm.keepPlayed(TakeSource.KEYS)
        return bars()
    }

    /** The control: after an intro as long as the loop, the note is in the bar it was heard in. */
    @Test
    fun afterAnIntroOfFourBarsTheNoteKeptIsInTheFirstBar() = assertEquals(listOf(1), keptBars(4))

    /** The control: ● over the same song writes the same key in the first bar. */
    @Test
    fun afterAnIntroOfTwoBarsARecordedNoteIsInTheFirstBar() {
        play(2)
        vm.recordTake(TakeSource.KEYS)
        touch()
        vm.recordTake(TakeSource.KEYS)
        assertEquals(listOf(1), bars())
    }

    @Test
    fun afterAnIntroOfTwoBarsTheNoteKeptIsInTheFirstBar() =
        assertEquals("played in the verse's first bar, kept in another one", listOf(1), keptBars(2))
}
