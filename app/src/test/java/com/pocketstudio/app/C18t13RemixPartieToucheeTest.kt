package com.pocketstudio.app

import com.pocketstudio.app.remix.*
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

/** C18T-13: another part touched while a voice is sung (C18-remix-190). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t13RemixPartieToucheeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))
    private val engine = MicEngine()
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
        @Volatile var swaps = 0
        override fun sceneSwaps(): Int = swaps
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

    /** Parts A, B and C, A shown, with an empty audio track; [song]: they make a song, in that order, each played [times] times. */
    private fun opened(song: Boolean, times: Int = 2): Pair<RhythmViewModel, Int> {
        NativeEngine.sink = engine
        val p = Project(
            name = "Voix",
            scenes = listOf(Scene("A", DrumPattern().toggle(0, 0)), Scene("B", DrumPattern().toggle(0, 4)), Scene("C", DrumPattern().toggle(0, 8))),
            scene = 0, drums = DrumPattern().toggle(0, 0),
            song = if (song) listOf(SongPart(0, repeats = times), SongPart(1, repeats = times), SongPart(2, repeats = times)) else emptyList(),
        ).sanitized()
        val id = "mic-" + System.nanoTime()
        store.save(id, p)
        CurrentProject.set(app, id)
        val vm = screens.open { RhythmViewModel(app) }
        until("the project never opened") { vm.project.value.scenes.size == 3 }
        vm.addAudioTrack()
        pass(300)
        return vm to vm.project.value.audioTracks.last().id
    }

    /** What the engine does at the next bar line when a part waits: it takes over. */
    private fun nextPartTakesOver() {
        engine.swaps++
        pass(300)
    }

    private fun sing(vm: RhythmViewModel, track: Int, during: () -> Unit) {
        vm.recordAudio(track)
        until("the take never recorded") { (vm.audioRecording.value?.seconds ?: 0f) > 1f }
        during()
        assertTrue("the take goes on", vm.audioRecording.value != null)
        until("the take is too short") { (vm.audioRecording.value?.seconds ?: 0f) > 5f }
    }

    private fun stop(vm: RhythmViewModel, track: Int) {
        vm.stopAudioRecording()
        until("the take was never written") { !vm.takeSaving.value }
        until("the take never came: ${vm.notice.value}") { vm.audio(track).clip != null }
    }

    /** No song, sung on part A: the part heard while singing is the one the voice is laid on. */
    private fun theVoiceIsOnThePartHeard(touch: (RhythmViewModel) -> Unit) {
        val (vm, id) = opened(song = false)
        var heard = -1
        sing(vm, id) { touch(vm); if (vm.sessionUi.value.pending != null) nextPartTakesOver(); heard = vm.project.value.scene }
        stop(vm, id)
        assertEquals("the part heard while singing and the part of the voice (said: ${vm.notice.value})", heard, vm.audio(id).clip!!.scene)
    }

    /** The whole song sung from its start: once its first part is over, its second one is heard. */
    private fun theSongGoesOnInOrder(times: Int = 2, touch: (RhythmViewModel) -> Unit) {
        val (vm, id) = opened(song = true, times)
        var heard = -1
        sing(vm, id) { touch(vm); nextPartTakesOver(); heard = vm.sessionUi.value.songIndex }
        stop(vm, id)
        val clip = vm.audio(id).clip!!
        assertTrue("sung on the song, laid in one go from its start", clip.song && clip.start == 0)
        assertEquals("the voice goes on over the second part; heard after the first one (-1: outside the song; said: ${vm.notice.value})", 1, heard)
    }

    @Test
    fun anotherPartTouchedWhileSingingTheVoiceIsWhereTheMusicWas() = theVoiceIsOnThePartHeard { it.selectScene(1) }

    @Test
    fun playFromAnotherPartWhileSingingTheSongKeepsTheSongInOrder() = theSongGoesOnInOrder { it.playSongPart(2) }

    @Test
    fun anotherPartTouchedWhileSingingTheSongKeepsTheSongInOrder() = theSongGoesOnInOrder { it.selectScene(2) }

    @Test
    fun loopThePartWhileSingingTheSongKeepsTheSongInOrder() = theSongGoesOnInOrder(times = 1) { it.setLoopPart(true) }

    /** « Écouter » and « Depuis le début » of the Guide during a voice: said, and the take and the music go on. */
    @Test
    fun listeningToTheSongWhileSingingIsRefusedAndTheMusicGoesOn() {
        val (vm, track) = opened(song = true)
        sing(vm, track) {
            for (listen in listOf(vm::listenFromDrop, vm::listenFromStart)) {
                vm.dismissNotice()
                listen()
                assertTrue("the music stopped under the voice", vm.transport.value.playing)
                pass(300)
                assertTrue("not said: ${vm.notice.value}", vm.notice.value.orEmpty().startsWith("Arrête d'abord"))
            }
        }
        stop(vm, track)
    }

    @Test
    fun control_nothingTouchedTheVoiceIsOnItsPart() = theVoiceIsOnThePartHeard { }

    @Test
    fun control_nothingTouchedTheSongGoesOnInOrder() = theSongGoesOnInOrder(times = 1) { }
}
