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
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.partSteps
import org.junit.After
import org.junit.Assert.assertEquals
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

/** CHERCHE-18, zone remix (recording): the song's parts added or removed while a voice is being sung. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixMorceauBougeTest {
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

    /** The song A (twice), B (twice), shown on its part B, with an empty audio track. */
    private fun opened(): Pair<RhythmViewModel, Int> {
        NativeEngine.sink = MicEngine()
        val p = Project(
            name = "Voix",
            scenes = listOf(Scene("A", DrumPattern().toggle(0, 0)), Scene("B", DrumPattern().toggle(0, 4))),
            scene = 0, drums = DrumPattern().toggle(0, 0), song = listOf(SongPart(0, repeats = 2), SongPart(1, repeats = 2)),
        ).sanitized()
        val id = "mic-" + System.nanoTime()
        store.save(id, p)
        CurrentProject.set(app, id)
        val vm = screens.open { RhythmViewModel(app) }
        until("the project never opened") { vm.project.value.scenes.size == 2 }
        vm.addAudioTrack()
        vm.showSceneToEdit(1)
        pass(300)
        return vm to vm.project.value.audioTracks.last().id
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

    /** The step of the song where its part B starts. */
    private fun partB(vm: RhythmViewModel): Int = vm.project.value.let { p -> p.song.take(p.song.indexOfFirst { it.scene == 1 }).sumOf { p.partSteps(it) } }

    /** Part B sung, the song touched [during] the take or [after] it: the voice is where part B is. */
    private fun voiceStaysOnPartB(during: (RhythmViewModel) -> Unit = {}, after: (RhythmViewModel) -> Unit = {}) {
        val (vm, id) = opened()
        val song = vm.project.value.song
        take(vm, id) { during(vm); assertTrue("the take goes on", vm.audioRecording.value != null) }
        until("the take never came: ${vm.notice.value}") { vm.audio(id).clip != null }
        after(vm)
        val clip = vm.audio(id).clip!!
        assertTrue(
            "sung on part B, which starts at step ${partB(vm)}; the voice is at step ${clip.start} (song ${song.map { it.scene }} → ${vm.project.value.song.map { it.scene }}, said: ${vm.notice.value})",
            clip.start == partB(vm),
        )
    }

    @Test
    fun aPartInsertedBeforeWhileSingingKeepsTheVoiceOnItsPart() = voiceStaysOnPartB(during = { it.insertSongPart(0, 0) })

    @Test
    fun aPartRemovedBeforeWhileSingingKeepsTheVoiceOnItsPart() = voiceStaysOnPartB(during = { it.removeSongPart(0) })

    @Test
    fun aPartLengthenedBeforeWhileSingingKeepsTheVoiceOnItsPart() = voiceStaysOnPartB(during = { it.setSongRepeats(0, 4) })

    @Test
    fun control_theSongUntouchedTheVoiceIsOnItsPart() = voiceStaysOnPartB()

    @Test
    fun control_aPartInsertedOnceTheTakeIsPlacedMovesTheVoiceWithItsPart() = voiceStaysOnPartB(after = { it.insertSongPart(0, 0) })
}
