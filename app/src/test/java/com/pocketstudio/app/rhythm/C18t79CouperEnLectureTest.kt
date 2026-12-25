package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.session.PartIntent
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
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
 * CHERCHE-18, zone « rythme »: the song part playing is cut in two behind the playhead. Red on the
 * frozen code.
 */
@RunWith(RobolectricTestRunner::class)
class C18t79CouperEnLectureTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The bar lines and the song's place as Engine.cpp keeps them (onStep, swapScene), 120 BPM in 4/4. */
    private class Engine : CommandSink {
        private var next = 1L
        private var since = -1L
        private var sceneStart = 0
        private var songStart = 0
        private var swapAt = -1
        private var armedAt = 0
        private var swapSong = -1  // the song step the swap armed goes to, -1: not a song swap
        private var ends = false
        private var swaps = 0

        private fun step(): Int = if (since < 0) -1 else ((SystemClock.uptimeMillis() - since) / 125).toInt()

        private fun follow() {
            val t = step()
            if (t < 0 || swapAt < 0) return
            val at = maxOf(if (swapAt == 0) 1 else swapAt, armedAt - sceneStart + 1).let { (it + 15) / 16 * 16 }
            if (sceneStart + at > t) return
            sceneStart += at
            if (swapSong >= 0) songStart = sceneStart - swapSong
            swapAt = -1
            swaps++
            if (ends) since = -1L
        }

        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target != 0L) return
            follow()
            when (type) {
                CMD_SET_TRANSPORT -> {
                    since = if (value > 0f) SystemClock.uptimeMillis() else -1L
                    sceneStart = 0
                    songStart = 0
                    swapAt = -1
                }
                CMD_ARM_SCENE_SWAP -> {
                    swapAt = if (a < 0) -1 else a
                    ends = b == 2
                    swapSong = if (b == 1) value.toInt() else -1
                    armedAt = step().coerceAtLeast(0)
                }
            }
        }
        @Synchronized override fun songStep(): Int { follow(); return step().let { if (it < 0) -1 else it - songStart } }
        @Synchronized override fun playPosition(): Double { follow(); return step().let { if (it < 0) -1.0 else (it - sceneStart).toDouble() } }
        @Synchronized override fun transportStep(): Int { follow(); return step() }
        @Synchronized override fun absoluteStep(): Int { follow(); return step().let { if (it < 0) it else it - sceneStart } }
        override fun transportPosition(): Double = transportStep().toDouble()
        @Synchronized override fun sceneSwaps(): Int { follow(); return swaps }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private val engine = Engine()
    private var opened: RhythmViewModel? = null

    @After
    fun noEngine() {
        opened?.let { if (it.transport.value.playing) it.togglePlay() }
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    private fun idle(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    /**
     * Part A four bars, then part B: the song's bars heard, one by one, over six bars of ▶, when
     * [gesture] is made in the middle of the bar [during] (from 0).
     */
    private fun heard(during: Int, gesture: (RhythmViewModel) -> Unit): List<Int> = heard({ it == during }, gesture)

    private fun heard(during: (Int) -> Boolean, gesture: (RhythmViewModel) -> Unit): List<Int> {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = engine
        val vm = RhythmViewModel(app)
        opened = vm
        idle(100)
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.addSongPart(0)
        vm.addSongPart(1)
        vm.setSongRepeats(0, 4)
        vm.setSongRepeats(1, 4)
        assertEquals("A x4, B x4", listOf(0 to 4, 1 to 4), vm.project.value.song.map { it.scene to it.repeats })
        vm.toggleSong()
        assertTrue("the song plays", vm.transport.value.playing)
        return List(6) { bar ->
            idle(1_000)
            val at = engine.songStep() / 16
            if (during(bar)) gesture(vm)
            idle(1_000)
            at
        }
    }

    @Test
    fun cuttingThePartBehindThePlayheadDoesNotSendTheSongBack() {
        assertEquals(listOf(0, 1, 2, 3, 4, 5), heard(during = 2) { it.splitSongPart(0, 1) })
    }

    @Test
    fun aFillAskedDuringThePartsLastBarDoesNotSendTheSongBack() {
        assertEquals(listOf(0, 1, 2, 3, 4, 5), heard(during = 3) { it.partIntent(0, PartIntent.Fill) })
    }

    /** Cut at its first bar, then ↶ while the second half plays: the whole part again, one bar in. */
    @Test
    fun undoingTheCutDuringTheSecondHalfKeepsTheSongsPlace() {
        var bar = 0
        assertEquals(listOf(0, 1, 2, 3, 4, 5), heard({ true }) { if (bar == 0) it.splitSongPart(0, 1) else if (bar == 1) it.undo(); bar++ })
    }

    /** Cut at its first bar, its second half removed while it plays, then ↶: the song is where it was. */
    @Test
    fun removingTheHalfThatPlaysThenUndoingKeepsTheSongsPlace() {
        assertEquals(listOf(0, 1, 2, 3, 4, 5), heard(during = 2) { it.splitSongPart(0, 1); it.removeSongPart(1); it.undo() })
    }

    /** Cut behind the playhead, then a hit heard just before the next part: written in the last sixteenth of A's two bars. */
    @Test
    fun aHitJustBeforeTheNextPartIsWrittenWhereItWasHeard() {
        var bar = 0
        heard({ true }) { vm: RhythmViewModel ->
            when (bar++) {
                0 -> vm.session.edit { p -> p.copy(drums = p.drums.copy(steps = 32), song = listOf(SongPart(0, bars = 4), p.song[1])) }  // a loop of two bars
                2 -> vm.splitSongPart(0, 1)
                4 -> {
                    vm.recordTake(com.pocketstudio.app.record.TakeSource.PADS)
                    vm.recordPositionForTest = -1.0
                    vm.hitPad(1)
                    vm.recordTake(com.pocketstudio.app.record.TakeSource.PADS)
                    assertEquals(setOf(31), vm.project.value.allScenes[0].drums.lanes[1].hits.keys)
                }
            }
        }
        assertEquals(6, bar)
    }

    @Test
    fun control_cuttingThePartAheadOfThePlayheadKeepsTheSongsPlace() {
        assertEquals(listOf(0, 1, 2, 3, 4, 5), heard(during = 1) { it.splitSongPart(0, 3) })
    }

    @Test
    fun control_aFillAskedEarlierKeepsTheSongsPlace() {
        assertEquals(listOf(0, 1, 2, 3, 4, 5), heard(during = 1) { it.partIntent(0, PartIntent.Fill) })
    }

    @Test
    fun control_untouchedTheSongGoesOn() {
        assertEquals(listOf(0, 1, 2, 3, 4, 5), heard(during = 1) { })
    }

    private companion object {
        const val CMD_SET_TRANSPORT = 5
        const val CMD_ARM_SCENE_SWAP = 40
    }
}
