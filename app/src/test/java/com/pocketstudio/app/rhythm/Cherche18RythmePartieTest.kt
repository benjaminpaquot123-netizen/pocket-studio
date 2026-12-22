package com.pocketstudio.app.rhythm

import com.pocketstudio.model.allScenes
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.sceneView
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.track
import android.app.Application
import android.os.Looper
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.record.TakePhase
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SimpleMelody
import com.pocketstudio.model.viewOfTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import com.pocketstudio.app.record.TakeSource

/** CHERCHE-18, zone « rythme »: a pads take while the song plays another part than the one shown. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmePartieTest {
    private val app: Application get() = ApplicationProvider.getApplicationContext()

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

    private fun open(p: Project = Project()): RhythmViewModel {
        val id = "tour4-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 10_000
        // The project read from disk (its song too: a default project has the same tracks and no song).
        while (vm.project.value.instrumentTracks.size != p.instrumentTracks.size || vm.project.value.song.size != p.song.size) {
            assertTrue("the project never opened: song ${vm.project.value.song.size}/${p.song.size}, scenes ${vm.project.value.allScenes.size}/${p.allScenes.size}, " +
                "tracks ${vm.project.value.instrumentTracks.size}/${p.instrumentTracks.size}", System.currentTimeMillis() < until)
            idle(); Thread.sleep(5)
        }
        return vm
    }

    private fun idle(ms: Long = 20) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun secondPartHeardFirstPartShown(): RhythmViewModel {
        val two = Project().let { it.copy(drums = it.drums.toggle(0, 0)) }.switchScene(1)
            .let { it.copy(drums = it.drums.toggle(0, 4)) }.switchScene(0)
            .copy(song = listOf(com.pocketstudio.model.SongPart(0), com.pocketstudio.model.SongPart(1)))
        val vm = open(two)
        vm.playSongPart(1)
        val until = System.currentTimeMillis() + 10_000
        while (!vm.transport.value.playing && System.currentTimeMillis() < until) { idle(); Thread.sleep(5) }
        idle(100)
        assertTrue("the song plays from its second part", vm.transport.value.playing)
        vm.showSceneToEdit(0)
        idle(100)
        assertEquals("the first part is shown while the song plays the second", 0, vm.project.value.scene)
        assertEquals("the song still plays its second part", 1, vm.sessionUi.value.songIndex)
        return vm
    }

    @After
    fun tearDown() { NativeEngine.sink = null }

    /** The pads recorded go to the part heard: once the take ends, that part is shown. */
    @Test
    fun aPadsTakeWrittenInThePartHeardShowsIt() {
        NativeEngine.sink = PhoneEngine()
        val vm = secondPartHeardFirstPartShown()
        vm.recordTake(TakeSource.PADS)
        idle(100)
        vm.hitPad(9)
        vm.recordTake(TakeSource.PADS)
        repeat(60) { idle(50) }  // more than a bar: the screen turns on the bar line
        val p = vm.project.value
        val hits = p.allScenes.indices.map { p.sceneView(it).drums.lanes[9].hits.size }
        assertEquals("the hits said: ${vm.noteTake.value}", 1, vm.noteTake.value?.hits)
        assertEquals("the hit is in the part shown (part ${p.scene}, hits per part $hits)", 1, hits[p.scene])
    }

    /** Control: with the keys it is. */
    @Test
    fun control_aKeysTakeWrittenInThePartHeardShowsIt() {
        NativeEngine.sink = PhoneEngine()
        val vm = secondPartHeardFirstPartShown()
        vm.recordTake(TakeSource.KEYS)
        idle(100)
        vm.synthNoteOn(72, 0.8f)
        idle(200)
        vm.synthNoteOff(72)
        vm.recordTake(TakeSource.KEYS)
        repeat(60) { idle(50) }  // more than a bar: the screen turns on the bar line
        val p = vm.project.value
        val notes = p.allScenes.indices.map { p.sceneView(it).synthNotes.notes.count { n -> n.pitch == 72 } }
        assertEquals("the notes said: ${vm.noteTake.value}", 1, vm.noteTake.value?.notes)
        assertEquals("the note is in the part shown (part ${p.scene}, notes per part $notes)", 1, notes[p.scene])
    }

    private companion object {
        const val CMD_SET_TRANSPORT = 5
        const val CMD_SET_TEMPO = 6
        const val CMD_ARM_SCENE_SWAP = 40
        const val CMD_BEATS_PER_BAR = 57
        const val CMD_ARM_LAUNCH = 71
    }
}
