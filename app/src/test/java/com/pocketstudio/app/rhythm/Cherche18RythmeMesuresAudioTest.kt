package com.pocketstudio.app.rhythm

import android.app.ActivityManager
import android.app.Application
import android.media.AudioFormat
import android.media.MediaFormat
import android.net.Uri
import android.os.Looper
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.instruments.InstrumentLibrary
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowMediaCodec
import org.robolectric.shadows.ShadowMediaExtractor
import org.robolectric.shadows.util.DataSource
import java.io.File
import java.io.RandomAccessFile
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** CHERCHE-18, zone « rythme »: the number of bars said when a long file loops. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeMesuresAudioTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A phone's engine as far as a microphone take reads it; the first opening can be held by [gate]. */
    private class Sink : CommandSink {
        private var next = 100L
        @Volatile private var since = -1L
        @Volatile var gate: CountDownLatch? = null
        val opened = java.util.concurrent.CopyOnWriteArrayList<Long>()
        val finished = java.util.concurrent.CopyOnWriteArrayList<Long>()

        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target == 0L && type == 5) since = if (value > 0f) SystemClock.uptimeMillis() else -1L
        }
        override fun micStart(onStart: Boolean, seconds: Int, prerollFrames: Int): Long {
            val handle = synchronized(this) { 7L + opened.size.also { opened += 7L + it } }
            if (handle == 7L) gate?.await(20, TimeUnit.SECONDS)
            return handle
        }
        override fun micStatus(handle: Long): FloatArray = floatArrayOf(0f, 0f, 0f)
        override fun micFinish(handle: Long): FloatArray { finished += handle; return FloatArray(0) }
        override fun sceneSwaps(): Int = 0
        override fun playPosition(): Double = if (since < 0) -1.0 else (SystemClock.uptimeMillis() - since) * 8.0 / 1000
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(2 * 48_000)
        override fun exportDestroy(target: Long) = Unit
    }

    private val sink = Sink()

    @After
    fun tearDown() {
        sink.gate?.countDown()
        // A microphone a defect left open must not hold the tests after it.
        sink.opened.forEach { TakeVault.app.discard(it) }
        repeat(10) { pass(50); Thread.sleep(5) }
        NativeEngine.sink = null
        ShadowMediaCodec.clearCodecs()
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun open(p: Project, vararg files: String): RhythmViewModel {
        val id = "c18l-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save(id, p.copy(name = MARK))
        files.forEach { f ->
            val folder = File(store.folder(id), "samples").apply { mkdirs() }
            FloatWav.write(File(folder, f), Pcm(FloatArray(48_000) { kotlin.math.sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000))
        }
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == MARK }
        files.forEach { f -> waitUntil("the sound never loaded") { vm.padSamples.native(f) != null } }
        return vm
    }

    /** [seconds] of sound (8 kHz mono, to stay light) in a file the decoder can read. */
    private fun soundFile(seconds: Int): Uri {
        val pass = ShadowMediaCodec.CodecConfig.Codec { input, output ->
            val n = minOf(input.remaining(), output.remaining())
            output.put(input.duplicate().also { it.limit(it.position() + n) })
            input.position(input.position() + n)
        }
        ShadowMediaCodec.addDecoder(MediaFormat.MIMETYPE_AUDIO_AAC, ShadowMediaCodec.CodecConfig(16 * 1024, 16 * 1024, pass))
        val file = File(app.cacheDir, "c18-long-$seconds.m4a").apply { writeBytes(ByteArray(16)) }
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, 8_000, 1).apply {
            setLong(MediaFormat.KEY_DURATION, seconds * 1_000_000L)
            setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
        }
        val total = seconds * 8_000 * 2
        val data = ByteArray(total) { if (it % 2 == 1 && (it / 50) % 2 == 0) 0x40 else 0 }
        ShadowMediaExtractor.addTrack(DataSource.toDataSource(app, Uri.fromFile(file), null), format, data)
        return Uri.fromFile(file)
    }

    /** Everything the app says while and after [act]. */
    private fun said(vm: RhythmViewModel, done: () -> Boolean, act: () -> Unit): String {
        val words = linkedSetOf<String>()
        fun look() {
            vm.notice.value?.let { words += it }
            vm.trackSoundBusy.value?.let { words += it }
            (vm.sampleTask.value as? SampleTask.Failed)?.let { words += it.message }
        }
        act()
        waitUntil("the sound never came; said: $words") { look(); done() }
        repeat(40) { pass(50); Thread.sleep(5); look() }
        return words.joinToString(" | ")
    }

    /** A file longer than an audio track's loop at 300 BPM (1024 steps), in [beats]/4: the bars said, against the real loop. */
    private fun barsSaid(beats: Int) {
        val p = Project(tempoBpm = 300.0).withBeatsPerBar(beats).copy(audioTracks = listOf(AudioTrack(id = 0, name = "Audio 1")))
        val vm = open(p)
        val said = said(vm, { vm.project.value.audioTracks[0].clip != null }) { vm.importAudio(0, soundFile(56)) }
        val loop = vm.project.value.audioTracks[0].clip!!.loopSteps
        val number = Regex("au bout de (\\d+) mesures").find(said)?.groupValues?.get(1)?.toInt()
        assertTrue("nothing said about the loop: « $said »", said.contains("Tout le morceau"))
        if (number != null) assertEquals("« $said », the track loops every $loop steps", loop / vm.project.value.stepsPerBar, number)
    }

    @Test
    fun theBarsSaidInFiveFourAreTheRealOnes() = barsSaid(5)

    @Test
    fun control_theBarsSaidInFourFourAreTheRealOnes() = barsSaid(4)

    private companion object { const val MARK = "c18-bars" }
}
