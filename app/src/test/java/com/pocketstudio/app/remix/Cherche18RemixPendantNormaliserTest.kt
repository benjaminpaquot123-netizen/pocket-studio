package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration
import kotlin.math.PI
import kotlin.math.sin

/** CHERCHE-18, zone remix (recording): what is touched on the Voix page while « Normaliser » still works. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixPendantNormaliserTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))
    private val screens = com.pocketstudio.app.TestScreens()

    /** A phone's engine as far as a microphone take reads it. */
    private class MicEngine : CommandSink {
        private var next = 1L
        @Volatile private var since = -1L
        @Volatile private var ended = -1L
        @Volatile private var preroll = 0

        private fun frames(): Long = if (ended >= 0) ended else if (since < 0) 0L else (SystemClock.uptimeMillis() - since) * 48L

        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target != 0L || type != CMD_SET_TRANSPORT) return
            if (value > 0f) { since = SystemClock.uptimeMillis(); ended = -1L }
            else {
                if (ended < 0 && since >= 0) ended = frames()
                since = -1L
            }
        }
        override fun micStart(onStart: Boolean, seconds: Int, prerollFrames: Int): Long {
            preroll = prerollFrames
            return 7L
        }
        override fun micStatus(handle: Long): FloatArray = when {
            ended >= 0 -> floatArrayOf(2f, ended.toFloat(), 0.01f)
            since < 0 -> floatArrayOf(0f, 0f, 0f)
            else -> floatArrayOf(1f, frames().toFloat(), 0.2f)
        }
        override fun micFinish(handle: Long): FloatArray =
            FloatArray(preroll + frames().toInt()) { i -> if (i < preroll) 0f else (0.25 * sin(2 * PI * 220.0 * i / 48_000)).toFloat() }
        override fun sceneSwaps(): Int = 0
        override fun playPosition(): Double = if (since < 0) -1.0 else (SystemClock.uptimeMillis() - since) * 8.0 / 1000
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit

        private companion object {
            const val CMD_SET_TRANSPORT = 5
        }
    }

    @After
    fun closeScreens() {
        screens.closeAll()
        NativeEngine.sink = null
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            check(System.currentTimeMillis() < end) { what }
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun RhythmViewModel.audio(id: Int): AudioTrack = project.value.audioTracks.first { it.id == id }

    /** A project of two parts, its part A sung over once: the track's first take, more than two bars long. */
    private fun sung(): Pair<RhythmViewModel, Int> {
        NativeEngine.sink = MicEngine()
        val p = Project(
            name = "Voix",
            scenes = listOf(Scene("A", DrumPattern().toggle(0, 0)), Scene("B", DrumPattern().toggle(0, 4))),
            scene = 0, drums = DrumPattern().toggle(0, 0),
        ).sanitized()
        val id = "mic-" + System.nanoTime()
        store.save(id, p)
        CurrentProject.set(app, id)
        val vm = screens.open { RhythmViewModel(app) }
        until("the project never opened") { vm.project.value.scenes.size == 2 }
        vm.addAudioTrack()
        val track = vm.project.value.audioTracks.last().id
        take(vm, track)
        until("the first take never came: ${vm.notice.value}") { vm.audio(track).clip != null && !vm.takeSaving.value }
        return vm to track
    }

    private fun take(vm: RhythmViewModel, track: Int, during: () -> Unit = {}) {
        vm.recordAudio(track)
        until("the take never recorded") { (vm.audioRecording.value?.seconds ?: 0f) > 1f }
        during()
        until("the take is too short") { (vm.audioRecording.value?.seconds ?: 0f) > 5f }
        vm.stopAudioRecording()
        until("the take was never written") { !vm.takeSaving.value }
        pass(500)
    }

    private fun AudioTrack.files() = takesInOrder().size

    /** Two takes: the second plays, the first is in the takes. */
    private fun two(): Pair<RhythmViewModel, Int> {
        val (vm, id) = sung()
        take(vm, id)
        assertEquals(2, vm.audio(id).files())
        return vm to id
    }

    private fun RhythmViewModel.has(id: Int, take: Int) = audio(id).takesInOrder().any { it.first.take == take }

    /** « Normaliser », then [during] before its sound is ready. */
    private fun normalize(vm: RhythmViewModel, id: Int, during: () -> Unit = {}) {
        val edits = vm.audio(id).takesInOrder().map { it.first.file }.toSet()
        vm.normalizeAudio(id)
        during()
        until("the normalised sound never came") { vm.audio(id).clip?.file.let { it != null && it !in edits } }
        pass(300)
    }

    /** C18-remix-129 */
    @Test
    fun theTakeChosenWhileNormaliserWorksIsNotLost() {
        val (vm, id) = two()
        val playing = vm.audio(id).clip!!.take
        val other = vm.audio(id).previous!!.take
        assertNotEquals(playing, other)
        // The second take plays; « Normaliser », and the first one is chosen meanwhile.
        normalize(vm, id) { vm.chooseTake(id, 0); assertEquals("the first take chosen", other, vm.audio(id).clip!!.take) }
        assertTrue("take $other still in the takes: ${vm.audio(id).takesInOrder().map { it.first.take }}", vm.has(id, other))
    }

    /** C18-remix-129 */
    @Test
    fun theVolumeSetWhileNormaliserWorksStays() {
        val (vm, id) = two()
        normalize(vm, id) { vm.setAudioGain(id, 0.5f); assertEquals(0.5f, vm.audio(id).clip!!.gain) }
        assertEquals("the volume I set", 0.5f, vm.audio(id).clip!!.gain)
    }

    /** C18-remix-129 */
    @Test
    fun aTrackEmptiedWhileNormaliserWorksStaysEmpty() {
        val (vm, id) = two()
        vm.normalizeAudio(id)
        vm.clearAudioClip(id)
        assertNull(vm.audio(id).clip)
        val end = System.currentTimeMillis() + 5_000
        while (vm.audio(id).clip == null && System.currentTimeMillis() < end) { pass(20); Thread.sleep(5) }
        assertNull("the track I emptied", vm.audio(id).clip)
    }

    @Test
    fun control_theSameTouchesOnceNormaliserIsDone() {
        val (vm, id) = two()
        val other = vm.audio(id).previous!!.take
        normalize(vm, id)
        vm.chooseTake(id, 0); pass(300)
        assertTrue(vm.has(id, other))
        vm.setAudioGain(id, 0.5f)
        assertEquals(0.5f, vm.audio(id).clip!!.gain)
        vm.clearAudioClip(id); pass(1_000)
        assertNull(vm.audio(id).clip)
    }
}
