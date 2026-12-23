package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import android.media.MediaFormat
import android.net.Uri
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
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowMediaCodec
import org.robolectric.shadows.ShadowMediaExtractor
import org.robolectric.shadows.util.DataSource
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.time.Duration
import kotlin.math.PI
import kotlin.math.sin

/** CHERCHE-18, zone remix (recording): a sound of the phone put on an audio track that holds takes. Red on the frozen code; the controls (« Nouvelle prise ») are green. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t02SonSurPisteTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))
    private val screens = com.pocketstudio.app.TestScreens()

    /** A phone's engine as far as a microphone take reads it. */
    private class MicEngine : CommandSink {
        /** How many notes the first instrument was last given to play. */
        @Volatile var firstNotes = -1
        private var next = 1L
        @Volatile private var since = -1L
        @Volatile private var ended = -1L
        @Volatile private var preroll = 0

        private fun frames(): Long = if (ended >= 0) ended else if (since < 0) 0L else (SystemClock.uptimeMillis() - since) * 48L

        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target == 0L && type == CMD_SYNTH_NOTE_COUNT && a shr 16 == 0) firstNotes = a and 0xFFFF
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
            const val CMD_SYNTH_NOTE_COUNT = 27
        }
    }

    @After
    fun closeScreens() {
        screens.closeAll()
        ShadowMediaCodec.clearCodecs()
        ShadowMediaExtractor.reset()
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

    /** A sound file of the phone, [seconds] long, as the phone's own decoder would read it. */
    private fun phoneFile(seconds: Int): Uri {
        val file = File(app.cacheDir, "vent.flac").apply { writeBytes(byteArrayOf(1)) }
        val copy = ShadowMediaCodec.CodecConfig.Codec { input, output -> output.put(input) }
        ShadowMediaCodec.addDecoder(MediaFormat.MIMETYPE_AUDIO_FLAC, ShadowMediaCodec.CodecConfig(64 * 1024, 64 * 1024, copy))
        val pcm = ByteBuffer.allocate(48_000 * seconds * 2).order(ByteOrder.LITTLE_ENDIAN)
        repeat(48_000 * seconds) { i -> pcm.putShort((8_000 * sin(2 * PI * 330.0 * i / 48_000)).toInt().toShort()) }
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_FLAC, 48_000, 1)
        ShadowMediaExtractor.addTrack(DataSource.toDataSource(app, Uri.fromFile(file), null), format, pcm.array())
        return Uri.fromFile(file)
    }

    /** « Fichier son » on a track whose second take plays: that take stays in « Prises ». */
    @Test
    fun theTakePlayingStaysInTheTakesUnderASoundFile() {
        val (vm, id) = two()
        val playing = vm.audio(id).clip!!
        val said = vm.notice.value
        vm.importAudio(id, phoneFile(2))
        until("the file never came: ${vm.sampleTask.value}") { vm.audio(id).clip!!.file != playing.file }
        pass(300)
        val takes = vm.audio(id).takesInOrder().map { it.first.file }
        assertTrue("take ${playing.take} still in the takes (${takes.size} left), or said: ${vm.notice.value}", playing.file in takes || vm.notice.value != said)
    }

    @Test
    fun controlTheTakePlayingStaysUnderANewTake() {
        val (vm, id) = two()
        val playing = vm.audio(id).clip!!
        take(vm, id)
        assertTrue(playing.file in vm.audio(id).takesInOrder().map { it.first.file })
        assertEquals(3, vm.audio(id).files())
    }
}
