package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.app.rhythm.RecordTarget
import com.pocketstudio.model.SongPart
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.withAudioTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.PI
import kotlin.math.sin

/** CHERCHE-18, zone « rythme »: what the engine plays right after a take or a tempo change. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmePremierePriseTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private data class Sent(val type: Int, val value: Float, val a: Int, val b: Int)

    /** A phone's engine as far as a microphone take reads it. */
    private class MicEngine : CommandSink {
        val sent = java.util.concurrent.CopyOnWriteArrayList<Sent>()
        private var next = 1L
        @Volatile private var since = -1L
        @Volatile private var ended = -1L
        @Volatile private var preroll = 0

        private fun frames(): Long = if (ended >= 0) ended else if (since < 0) 0L else (SystemClock.uptimeMillis() - since) * 48L

        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target == 0L) sent += Sent(type, value, a, b)
            if (target != 0L || type != CMD_SET_TRANSPORT) return
            if (value > 0f) since = SystemClock.uptimeMillis()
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
    fun end() {
        playing?.let { if (it.transport.value.playing) it.togglePlay() }
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private var playing: RhythmViewModel? = null

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            check(System.currentTimeMillis() < end) { what }
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun open(engine: MicEngine, p: Project, vararg files: String): RhythmViewModel {
        NativeEngine.sink = engine
        val id = "c18-prise-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save(id, p.copy(name = MARK))
        files.forEach { f ->
            val folder = File(store.folder(id), "samples").apply { mkdirs() }
            FloatWav.write(File(folder, f), Pcm(FloatArray(48_000) { sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000))
        }
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        until("the project never opened") { vm.project.value.name == MARK }
        files.forEach { f -> until("the sound never loaded") { vm.padSamples.native(f) != null } }
        playing = vm
        return vm
    }

    /** The project's first take, kept; the engine that recorded it, and the strip it landed on. */
    private fun firstTake(song: Boolean = false): Triple<RhythmViewModel, MicEngine, Int> {
        val engine = MicEngine()
        val vm = open(engine, if (song) Project(song = listOf(SongPart(0))) else Project())
        if (song) vm.setRecordTarget(RecordTarget(song = true, fromPart = 0))
        val track = vm.micTakeTrack()!!
        fun clip() = vm.project.value.audioTracks.firstOrNull { it.id == track }?.clip
        vm.recordAudio(track)
        until("the take never recorded") { vm.audioRecording.value?.waiting == false }
        pass(2_500)
        vm.stopAudioRecording()
        until("the take was never written (notice: ${vm.notice.value})") { clip() != null && !vm.takeSaving.value }
        val ch = AudioTrack.mixerChannel(track)
        assertTrue("the screen shows « Voix claire »", inserts(vm, ch).any { it != 0 })
        return Triple(vm, engine, ch)
    }

    private fun inserts(vm: RhythmViewModel, ch: Int): List<Int> =
        vm.project.value.mixer.channels[ch].inserts.map { it.type }.dropLastWhile { it == 0 }

    /** The effect types the engine holds on strip [ch], from every command it got. */
    private fun MicEngine.inserts(ch: Int): List<Int> {
        val held = IntArray(NativeEngine.INSERTS)
        sent.forEach { c ->
            if (c.type == INSERT_TYPE && c.a / NativeEngine.INSERTS == ch) held[c.a % NativeEngine.INSERTS] = c.b
            if (c.type == CLEAR_INSERTS && c.a == ch) held.fill(0)
        }
        return held.toList().dropLastWhile { it == 0 }
    }

    /** Control: in a song, ▶ sends the whole project again. */
    @Test
    fun control_inASongTheFirstTakeHasItsVoiceSound() {
        val (vm, engine, ch) = firstTake(song = true)
        vm.togglePlay()
        pass(300)
        assertTrue(vm.transport.value.playing)
        assertEquals("the effects heard are the ones shown", inserts(vm, ch), engine.inserts(ch))
    }

    @Test
    fun theFirstTakeOfAPartIsHeardWithTheVoiceSoundTheMixerShows() {
        val (vm, engine, ch) = firstTake()
        vm.togglePlay()
        pass(300)
        assertTrue(vm.transport.value.playing)
        assertEquals("the effects heard are the ones shown", inserts(vm, ch), engine.inserts(ch))
    }

    @Test
    fun control_stoppedAndPlayedAgainTheVoiceSoundIsThere() {
        val (vm, engine, ch) = firstTake()
        repeat(3) { vm.togglePlay(); pass(300) }
        assertTrue(vm.transport.value.playing)
        assertEquals(inserts(vm, ch), engine.inserts(ch))
    }

    /** A voice of [seconds] in a part of one bar played alone, at [from] beats a minute. */
    private fun voice(seconds: Double, from: Double): Pair<RhythmViewModel, MicEngine> {
        val engine = MicEngine()
        val p = Project(tempoBpm = from).addAudioTrack("Voix")!!
        val t = p.audioTracks.last()
        val vm = open(engine, p.withAudioTrack(t.copy(clip = AudioClip("a.wav", "Voix", seconds, loopSteps = 16, once = true, bpm = from))), "a.wav")
        vm.togglePlay()
        pass(300)
        assertEquals("before", expected(vm), engine.loop(vm))
        return vm to engine
    }

    private fun expected(vm: RhythmViewModel): Int =
        vm.project.value.audioTracks.last().clip!!.engineLoopSteps(16, vm.project.value.tempoBpm)

    private fun MicEngine.loop(vm: RhythmViewModel): Int? {
        val index = vm.project.value.audioTracks.last().id
        return sent.lastOrNull { it.type == CLIP_PARAM && it.a == index && it.b == 1 }?.value?.toInt()
    }

    @Test
    fun aVoicePlayedAloneIsNotCutWhenTheTempoGoesUp() {
        val (vm, engine) = voice(4.0, 120.0)
        vm.setTempo(140.0)
        pass(500)
        assertEquals(48, expected(vm))
        assertEquals("the bars before the voice comes back", expected(vm), engine.loop(vm))
    }

    @Test
    fun aVoicePlayedAloneComesBackAtOnceWhenTheTempoGoesDown() {
        val (vm, engine) = voice(4.0, 140.0)
        vm.setTempo(118.0)
        pass(500)
        assertEquals(32, expected(vm))
        assertEquals("the bars before the voice comes back", expected(vm), engine.loop(vm))
    }

    @Test
    fun control_stoppedAndPlayedAgainTheVoiceHasItsLength() {
        val (vm, engine) = voice(4.0, 120.0)
        vm.setTempo(140.0)
        vm.togglePlay()
        pass(300)
        vm.togglePlay()
        pass(300)
        assertEquals(expected(vm), engine.loop(vm))
    }

    private companion object {
        const val MARK = "c18-premiere-prise"
        const val INSERT_TYPE = 33
        const val CLIP_PARAM = 53
        const val CLEAR_INSERTS = 68
    }
}
