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
import com.pocketstudio.model.withAudioTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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

/** CHERCHE-18, zone remix (recording): a track already holding its eight takes, sung again whole or by a passage. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixHuitPrisesTest {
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

    /** [kept] takes in the picker behind the one playing. Returns the oldest one's file. */
    private fun fill(vm: RhythmViewModel, id: Int, kept: Int): String {
        val clip = vm.audio(id).clip!!
        val dir = store.folder(CurrentProject.get(app))
        val source = dir.walkTopDown().first { it.name == File(clip.file).name }
        val others = (1..kept).map { k ->
            val name = "old$k-" + File(clip.file).name
            source.copyTo(File(source.parentFile, name))
            clip.copy(file = clip.file.replace(File(clip.file).name, name), name = "Prise vieille $k", take = 0)
        }
        vm.session.edit { p -> p.withAudioTrack(p.audioTracks.first { it.id == id }.copy(previous = others.first(), older = others.drop(1))) }
        pass(50)
        assertEquals(kept + 1, vm.audio(id).files())
        return others.last().file
    }

    private fun RhythmViewModel.has(id: Int, file: String) = audio(id).takesInOrder().any { it.first.file == file }

    private fun passage(vm: RhythmViewModel, id: Int) {
        val first = vm.audio(id).clip!!
        vm.recordPunch(id, 1, 1)
        assertNotNull("the passage records (said: ${vm.notice.value})", vm.audioRecording.value)
        until("the passage never placed (${vm.notice.value})") { !vm.takeSaving.value && vm.audio(id).clip?.file != first.file }
        pass(500)
    }

    private fun said(vm: RhythmViewModel) = listOf(vm.done.value, vm.notice.value).joinToString(" / ")

    /** C18-remix-128 */
    @Test
    fun aPassageSungAgainOnAFullTrackSaysWhichTakeGoes() {
        val (vm, id) = sung()
        val oldest = fill(vm, id, 7)
        passage(vm, id)
        assertFalse("the oldest take left the picker", vm.has(id, oldest))
        assertTrue("told the oldest take goes: ${said(vm)}", "Prise vieille 7" in said(vm))
    }

    @Test
    fun control_aWholeTakeOnAFullTrackSaysWhichTakeGoes() {
        val (vm, id) = sung()
        val oldest = fill(vm, id, 7)
        take(vm, id)
        assertFalse("the oldest take left the picker", vm.has(id, oldest))
        assertTrue("told the oldest take goes: ${said(vm)}", "Prise vieille 7" in said(vm))
    }

    @Test
    fun control_aPassageSungAgainWithRoomLeftLosesNothing() {
        val (vm, id) = sung()
        val oldest = fill(vm, id, 6)
        passage(vm, id)
        assertTrue("every take kept", vm.has(id, oldest))
    }
}
