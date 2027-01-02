package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.partSteps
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
 * Lot P-42 (S-70-3, S-79-2): a part cut in two, then again, behind the playhead while the song plays: a melody of another
 * length than the part goes on from the bar it was at.
 */
@RunWith(RobolectricTestRunner::class)
class P42CouperEnLectureTest {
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

    /** A one bar scene with a melody of three bars; the song is [parts]. ▶, then [gesture] in the middle of bar [during]: the melody's bar heard in each of seven bars. */
    private fun melodyHeard(parts: List<SongPart>, during: Int, gesture: (RhythmViewModel) -> Unit): List<Int> {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = engine
        val vm = RhythmViewModel(app)
        opened = vm
        idle(100)
        vm.toggleHit(0, 0)
        vm.session.edit { p -> p.copy(drums = p.drums.copy(steps = 16), synthNotes = NoteClip(steps = 48, notes = List(3) { Note(it * 16 * NoteClip.TICKS_PER_STEP, 24, 60 + it) })) }
        vm.duplicateScene()
        // The melody is three bars long, its part one: played by another scene, as the live grid writes it.
        vm.session.edit { p ->
            val short = NoteClip(steps = 16)
            p.copy(synthNotes = short, scenes = listOf(p.scenes[0], p.scenes[1].copy(synthNotes = short)), song = parts)
        }
        assertEquals("eight passes of one bar", 8 * 16, vm.project.value.let { it.partSteps(it.song[0]) })
        vm.toggleSong()
        assertTrue("the song plays", vm.transport.value.playing)
        return List(7) { bar ->
            idle(1_000)
            val part = vm.playingPart()!!
            val heard = (part.fromBars(MELODY) + engine.absoluteStep() / 16) % 3
            if (bar == during) gesture(vm)
            idle(1_000)
            heard
        }
    }

    private fun part(from: Int) = SongPart(1, repeats = 8, play = mapOf(MELODY to 0), from = if (from == 0) emptyMap() else mapOf(MELODY to from))

    @Test
    fun control_untouchedTheMelodyGoesOn() {
        assertEquals(listOf(2, 0, 1, 2, 0, 1, 2), melodyHeard(listOf(part(2)), during = 1) { })
    }

    @Test
    fun control_aFirstCutKeepsTheMelodyWhereItIs() {
        for (cut in 1..3) {
            noEngine()
            assertEquals("cut at $cut", listOf(0, 1, 2, 0, 1, 2, 0), melodyHeard(listOf(part(0)), during = 4) { it.splitSongPart(0, cut) })
        }
    }

    /** The second half of a part cut before, cut again where its melody is back at the bar the half began on. */
    @Test
    fun aPartCutAgainBehindThePlayheadKeepsTheMelodyWhereItIs() {
        for (cut in 1..3) {
            noEngine()
            assertEquals("cut at $cut", listOf(2, 0, 1, 2, 0, 1, 2), melodyHeard(listOf(part(2)), during = 4) { it.splitSongPart(0, cut) })
        }
    }

    @Test
    fun undoingTheSecondCutPutsTheSongBack() {
        val was = listOf(part(2))
        assertEquals(listOf(2, 0, 1, 2, 0, 1, 2), melodyHeard(was, during = 4) { it.splitSongPart(0, 3); it.undo(); assertEquals(was, it.project.value.song) })
    }

    private companion object {
        const val CMD_SET_TRANSPORT = 5
        const val CMD_ARM_SCENE_SWAP = 40
        val MELODY = SongPart.inst(0)
    }
}
