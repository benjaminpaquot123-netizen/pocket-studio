package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.TrackKind
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.switchScene
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** S-85-1: an empty track added (or taken away) while the song plays is no edit of the part: it does not loop. */
@RunWith(RobolectricTestRunner::class)
class P35EmptyTrackTest {
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    @After fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    @Test fun anEmptyTrackAddedDoesNotLoopThePart() {
        val vm = playing()
        val before = vm.project.value.instrumentTracks.size
        vm.addTrack()
        idle(300)
        assertTrue("a track came", vm.project.value.instrumentTracks.size > before)
        assertFalse("the part goes on", vm.loopPart.value)
        vm.toggleHit(1, 4)
        idle(300)
        assertTrue("a note of the part still loops it", vm.loopPart.value)
    }

    @Test fun anEmptyBassTrackAddedDoesNotLoopThePart() {
        val vm = playing()
        vm.addTrackOf(TrackKind.Bass)
        idle(300)
        assertFalse("the part goes on", vm.loopPart.value)
    }

    /** The other way: a melody take makes its own empty track, and the sound must still come to the part shown for it. */
    @Test fun aTakeOnANewTrackStillBringsTheSoundToThePartShown() {
        val vm = playing()
        vm.showSceneToEdit(1)
        idle(100)
        vm.recordMelodyTake()
        idle(300)
        assertTrue("the part shown comes", vm.loopPart.value)
        vm.recordMelodyTake()
        idle(100)
    }

    private fun playing(): RhythmViewModel {
        val two = Project().let { it.copy(drums = it.drums.toggle(0, 0)) }
            .switchScene(1).let { it.copy(drums = it.drums.toggle(0, 4)) }
            .switchScene(0).copy(song = listOf(SongPart(0), SongPart(1)))
        val id = "p35-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, two.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = PhoneEngine()
        val vm = RhythmViewModel(app)
        waitUntil { vm.project.value.name == id }
        vm.playSongPart(0)
        waitUntil { vm.transport.value.playing }
        idle(100)
        assertFalse(vm.loopPart.value)
        return vm
    }

    private fun idle(ms: Long) = repeat((ms / 20).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
        Thread.sleep(2)
    }

    private fun waitUntil(condition: () -> Boolean) {
        val end = System.currentTimeMillis() + 40_000
        while (!condition()) {
            check(System.currentTimeMillis() < end) { "never happened" }
            idle(20)
        }
    }

    private class PhoneEngine : CommandSink {
        private var next = 1L
        val posts = ArrayList<List<Number>>()
        private var since = -1L
        private var countIn = 0
        private var tempo = 120.0
        private var beats = 4
        private var songFrom = -1
        private var sceneStart = 0
        private var swapAt = -1  // armed: the scene's step it may swap from (0: the next bar line)
        private var armedAt = 0
        private var endsSong = false
        private var swaps = 0
        /** Launches the « engine » made, (slot, scene, step) each, read once by the view model. */
        val launches = java.util.ArrayDeque<IntArray>()

        /** Sixteenths since ▶ (negative during the count-in), NaN stopped. */
        private fun transport(): Double =
            if (since < 0) Double.NaN else (SystemClock.uptimeMillis() - since) * tempo / 15_000.0 - countIn * beats * 4.0

        /** The swap due by now, as Engine::onStep makes it: on a bar line of the scene playing, after the step it was armed at. */
        private fun follow() {
            val t = transport()
            if (t.isNaN() || t < 0 || swapAt < 0) return
            val bar = (beats * 4).coerceAtLeast(1)
            val local = armedAt - sceneStart
            val at = maxOf(if (swapAt == 0) 1 else swapAt, local + 1).let { (it + bar - 1) / bar * bar }
            if (sceneStart + at > t.toInt()) return
            sceneStart += at
            swapAt = -1
            swaps++
            if (endsSong) since = -1L
        }

        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target != 0L) return
            follow()
            posts += listOf(type, value, a, b)
            when (type) {
                CMD_SET_TRANSPORT -> {
                    since = if (value > 0f) SystemClock.uptimeMillis() else -1L
                    countIn = if (value > 0f) a else 0
                    songFrom = if (value > 0f) b else -1
                    sceneStart = 0
                    swapAt = -1
                }
                CMD_SET_TEMPO -> if (value > 0f) tempo = value.toDouble()
                CMD_BEATS_PER_BAR -> if (a > 0) beats = a
                CMD_ARM_SCENE_SWAP -> {  // after a steps of the scene (-1: cancel); b 2: the song ends there
                    swapAt = if (a < 0) -1 else a
                    endsSong = b == 2
                    armedAt = transport().let { if (it.isNaN() || it < 0) 0 else it.toInt() }
                }
            }
        }
        /** The place in the scene playing (Engine.cpp's playPosition_): it starts again from each swap. */
        @Synchronized override fun playPosition(): Double {
            follow()
            val t = transport()
            return if (t.isNaN()) -1.0 else if (t < 0) t else t - sceneStart
        }
        @Synchronized override fun transportPosition(): Double { follow(); return transport().let { if (it.isNaN() || it < 0) -1.0 else it } }
        override fun currentStep(): Int = playPosition().let { if (it < 0) -1 else it.toInt() % 16 }
        override fun transportStep(): Int = transportPosition().let { if (it < 0) -1 else it.toInt() }
        @Synchronized override fun sceneSwaps(): Int { follow(); return swaps }
        @Synchronized override fun drainLaunchEvents(out: IntArray): Int {
            var n = 0
            while (launches.isNotEmpty() && (n + 1) * 3 <= out.size) {
                val e = launches.poll()!!
                out[n * 3] = e[0]; out[n * 3 + 1] = e[1]; out[n * 3 + 2] = e[2]
                n++
            }
            return n
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        @Synchronized fun of(type: Int): List<List<Number>> = posts.filter { it[0] == type }
    }

    private companion object {
        const val CMD_SET_TRANSPORT = 5
        const val CMD_SET_TEMPO = 6
        const val CMD_ARM_SCENE_SWAP = 40
        const val CMD_BEATS_PER_BAR = 57
    }
}
