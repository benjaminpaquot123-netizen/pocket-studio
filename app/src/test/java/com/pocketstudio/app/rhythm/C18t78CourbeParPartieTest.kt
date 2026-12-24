package com.pocketstudio.app.rhythm

import com.pocketstudio.model.allScenes
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.switchScene
import android.app.Application
import android.os.Looper
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18-rythme-389: a curve « Par partie » drawn while playing stays in the part it was begun in. */
@RunWith(RobolectricTestRunner::class)
class C18t78CourbeParPartieTest {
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

    private fun open(p: Project = Project()): RhythmViewModel {
        val id = "c18t78-${System.nanoTime()}"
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

    /** A then B, one bar each, both « ⟳ Partie » off and « Suivre » on; a filter curve « Par partie ». */
    private fun songWithACurvePerPart(mode: Int = AutomationLane.PER_SCENE): RhythmViewModel {
        val two = Project().let { it.copy(drums = it.drums.toggle(0, 0)) }.switchScene(1)
            .let { it.copy(drums = it.drums.toggle(0, 4)) }.switchScene(0)
            .copy(song = listOf(SongPart(0), SongPart(1)), automation = listOf(AutomationLane(AutoTarget(AutoTarget.VOLUME, 0), mode = mode)))
        val vm = open(two)
        vm.playSongPart(0)
        val until = System.currentTimeMillis() + 10_000
        while (!vm.transport.value.playing && System.currentTimeMillis() < until) { idle(); Thread.sleep(5) }
        idle(100)
        assertTrue("the song plays", vm.transport.value.playing)
        assertEquals("its first part is shown", 0, vm.project.value.scene)
        return vm
    }

    @After
    fun tearDown() { NativeEngine.sink = null }

    /** One stroke of the finger, begun in A, going on past the bar line. */
    @Test
    fun aCurveBegunInAPartStaysInThatPart() {
        NativeEngine.sink = PhoneEngine()
        val vm = songWithACurvePerPart()
        vm.setAutomationPoint(0, 4, 0.7f)
        repeat(60) { idle(50) }  // 3 s: past the bar line of A
        vm.setAutomationPoint(0, 5, 0.7f)
        val lane = vm.project.value.automation[0]
        val at = listOf(0, 1).map { s -> lane.valuesFor(s).withIndex().filter { it.value != null }.map { it.index } }
        assertEquals("the points of the stroke, in A then in B (shown: ${vm.project.value.scene})", listOf(listOf(4, 5), emptyList<Int>()), at)
    }

    /** A knob's gesture recorded is a take: the song goes on, the gesture with it. */
    @Test
    fun aGestureRecordedLeavesTheSongGoingOn() {
        NativeEngine.sink = PhoneEngine()
        val vm = songWithACurvePerPart()
        vm.toggleAutomationRecord()
        vm.setChannelVolume(0, 0.4f)
        idle(100)
        assertTrue("the gesture is written in A", vm.project.value.automation[0].valuesFor(0).any { it != null })
        assertTrue("« ⟳ Partie » stays off", !vm.loopPart.value && !vm.loopArmedBySelf.value)
        repeat(50) { idle(50) }
        assertEquals("the song went on to B", 1, vm.project.value.scene)
    }

    /** Control: a hit set keeps the part under the finger. */
    @Test
    fun control_aHitBegunInAPartStaysInThatPart() {
        NativeEngine.sink = PhoneEngine()
        val vm = songWithACurvePerPart()
        vm.toggleHit(1, 4)
        repeat(60) { idle(50) }
        assertEquals("still the first part", 0, vm.project.value.scene)
        assertTrue(vm.loopArmedBySelf.value)
    }

    private companion object {
        const val CMD_SET_TRANSPORT = 5
        const val CMD_SET_TEMPO = 6
        const val CMD_ARM_SCENE_SWAP = 40
        const val CMD_BEATS_PER_BAR = 57
        const val CMD_ARM_LAUNCH = 71
    }
}
