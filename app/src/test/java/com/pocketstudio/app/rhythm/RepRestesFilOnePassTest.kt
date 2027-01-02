package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.sceneSteps
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18-rythme-319: « une partie rallongée se joue en entier », in the single pass of a part without a song. */
@RunWith(RobolectricTestRunner::class)
class RepRestesFilOnePassTest {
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
        override fun absoluteStep(): Int = transportStep()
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

    /** The bars played (at most 6) by one pass of the part open, one bar long unless [before] changes it, [gesture] made in its first bar. */
    private fun barsPlayed(before: (RhythmViewModel) -> Unit = {}, gesture: (RhythmViewModel) -> Unit): Int {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = engine
        val vm = RhythmViewModel(app)
        opened = vm
        idle(100)
        vm.toggleHit(0, 0)
        vm.setSongLoops(false)
        before(vm)
        vm.toggleWholeSong()
        assertTrue("it plays", vm.transport.value.playing)
        idle(1_000)
        gesture(vm)
        var bars = 1
        idle(2_000)
        while (vm.transport.value.playing && bars < 6) { bars++; idle(2_000) }
        return bars
    }

    @Test
    fun onePassOfAPartMadeLongerPlaysItWhole() = assertEquals(2, barsPlayed { it.setDrumBars(2) })

    @Test
    fun control_onePassOfAPartLeftAsItIs() = assertEquals(1, barsPlayed { })

    @Test
    fun onePassOfAPartMadeFourBarsPlaysThemAll() = assertEquals(4, barsPlayed { it.setDrumBars(4) })

    /** Made longer by its notes, not by its drums: the pass follows the part whatever its length comes from. */
    @Test
    fun onePassOfAPartMadeLongerByItsNotesPlaysItWhole() = assertEquals(2, barsPlayed {
        it.addNote(com.pocketstudio.model.Note(0, 24, 60))
        it.setNoteClipSteps(32)
        assertEquals("the part is two bars long", 32, it.project.value.sceneSteps(it.project.value.scene))
    })

    /** A part of one bar and one of four, the part [last] picked last: « Annuler » shows the other one again. */
    private fun twoParts(vm: RhythmViewModel, last: Int) {
        vm.duplicateScene()
        vm.setDrumBars(4)
        vm.selectScene(1 - last)
        vm.selectScene(last)
        assertEquals("no song", 0, vm.project.value.song.size)
        assertEquals(listOf(16, 64), listOf(0, 1).map { vm.project.value.sceneSteps(it) })
        assertEquals(last, vm.project.value.scene)
    }

    /** « Annuler » the choice of the part, while it plays: the part heard still plays whole, and only once. */
    @Test
    fun undoingThePickOfALongPartPlaysItWhole() = assertEquals(4, barsPlayed({ twoParts(it, last = 1) }) { it.undo() })

    @Test
    fun undoingThePickOfAShortPartStopsAtItsEnd() = assertEquals(1, barsPlayed({ twoParts(it, last = 0) }) { it.undo() })

    /** The same, then the length of the part heard changes: the end still follows that part. */
    @Test
    fun aLengthChangedAfterTheUndoIsFollowed() = assertEquals(2, barsPlayed({ twoParts(it, last = 1) }) {
        it.undo()
        it.setDrumBars(2)
    })

    private companion object {
        const val CMD_SET_TRANSPORT = 5
        const val CMD_ARM_SCENE_SWAP = 40
    }
}
