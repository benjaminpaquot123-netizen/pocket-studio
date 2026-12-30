package com.pocketstudio.app.rhythm

import android.app.Application
import android.media.AudioFormat
import android.media.MediaFormat
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.library.MySoundLibrary
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.PadLayer
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.withAudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowMediaCodec
import org.robolectric.shadows.ShadowMediaExtractor
import org.robolectric.shadows.util.DataSource
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.math.abs

/** Lot P-09: small defects of the pads, the kits and the sounds brought in. */
@RunWith(RobolectricTestRunner::class)
class P09KitsTest {
    private data class Cmd(val target: Long, val type: Int, val value: Float, val a: Int, val b: Int)

    /** Stands in for the engine: keeps what it is told and what each private engine knew when it rendered. */
    private class Sink : CommandSink {
        private var next = 1L
        private val said = ArrayList<Cmd>()
        private val rendered = ArrayList<List<Cmd>>()

        /** Set: a sound being put in the engine waits there. */
        @Volatile var gate: CountDownLatch? = null

        /** A sound waits at [gate]. */
        @Volatile var held = false

        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) { said += Cmd(target, type, value, a, b) }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long {
            gate?.let { held = true; it.await(30, TimeUnit.SECONDS) }
            return synchronized(this) { next++ }
        }
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult {
            keep(target)
            return ExportResult.Ok
        }
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray {
            keep(target)
            return FloatArray(2 * 4800) { 0.1f * kotlin.math.sin(it * 0.05f) }
        }
        override fun exportDestroy(target: Long) = Unit
        @Synchronized private fun keep(target: Long) { rendered += said.filter { it.target == target } }
        @Synchronized fun renders() = rendered.toList()
        @Synchronized fun live(type: Int) = said.filter { it.target == 0L && it.type == type }
    }

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val sink = Sink()

    @After
    fun tearDown() {
        sink.gate?.countDown()
        repeat(10) { pass(50) }
        NativeEngine.sink = null
        ShadowMediaCodec.clearCodecs()
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = repeat((ms / 50).toInt().coerceAtLeast(1)) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        Thread.sleep(5)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            pass(50)
        }
    }

    private fun open(p: Project, vararg files: String): RhythmViewModel {
        val id = "p09-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save(id, p.copy(name = MARK))
        files.forEach { f ->
            val folder = File(store.folder(id), "samples").apply { mkdirs() }
            FloatWav.write(File(folder, f), Pcm(FloatArray(48_000) { 0.5f }, 1, 48_000))
        }
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == MARK }
        files.forEach { f -> waitUntil("the sound never loaded") { vm.padSamples.native(f) != null } }
        return vm
    }

    private fun tone(seconds: Double = 0.5) = Pcm(FloatArray((seconds * 48_000).toInt()) { kotlin.math.sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000)

    private fun withClip(clip: AudioClip, base: Project = Project()): Project {
        val p = base.addAudioTrack("Voix")!!
        return p.withAudioTrack(p.audioTracks.last().copy(clip = clip))
    }

    private val clip = AudioClip("a.wav", "Voix", 1.0, loopSteps = 16, bpm = 120.0)

    /** A file named [name] with [seconds] of sound, that the decoder can read. */
    private fun soundFile(seconds: Double, name: String = "p09.m4a", rate: Int = 8_000): Uri {
        val copy = ShadowMediaCodec.CodecConfig.Codec { input, output ->
            val n = minOf(input.remaining(), output.remaining())
            output.put(input.duplicate().also { it.limit(it.position() + n) })
            input.position(input.position() + n)
        }
        ShadowMediaCodec.addDecoder(MediaFormat.MIMETYPE_AUDIO_AAC, ShadowMediaCodec.CodecConfig(16 * 1024, 16 * 1024, copy))
        val file = File(app.cacheDir, name).apply { writeBytes(ByteArray(16)) }
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, rate, 1).apply {
            setLong(MediaFormat.KEY_DURATION, (seconds * 1_000_000).toLong())
            setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
        }
        val data = ByteArray((seconds * rate).toInt() * 2) { if (it % 2 == 1 && (it / 50) % 2 == 0) 0x40 else 0 }
        ShadowMediaExtractor.addTrack(DataSource.toDataSource(app, Uri.fromFile(file), null), format, data)
        return Uri.fromFile(file)
    }

    @Suppress("UNCHECKED_CAST")
    private fun task(vm: RhythmViewModel, now: SampleTask) {
        val f = RhythmViewModel::class.java.getDeclaredField("_sampleTask").apply { isAccessible = true }
        (f.get(vm) as MutableStateFlow<SampleTask>).value = now
    }

    /** V2-182: « Je touche « Effacer » : un message dit combien de coups sont partis, avec Annuler. » */
    @Test
    fun clearingAPadSaysHowManyHitsWentWithUndo() {
        val vm = open(Project().let { it.copy(drums = it.drums.toggle(0, 0).toggle(0, 4).toggle(0, 8)) })
        vm.selectPad(0)
        vm.clearPad()
        assertEquals("Coups effacés : 3", vm.done.value)
        vm.undoDone()
        assertEquals("hits back", 3, vm.project.value.drums.lanes[0].hits.size)
        vm.selectPad(5)
        vm.clearPad()
        assertEquals("a pad already empty says nothing", null, vm.done.value)
    }

    /** C18-rythme-231: « L'erreur d'un pad ne s'affiche plus quand je passe sur un autre pad. » */
    @Test
    fun anotherPadLeavesTheErrorBehind() {
        val vm = open(Project())
        vm.selectPad(0)
        task(vm, SampleTask.Failed("illisible"))
        vm.selectPad(1)
        assertEquals("chosen", SampleTask.Idle, vm.sampleTask.value)
        task(vm, SampleTask.Failed("illisible"))
        vm.hitPad(2)
        assertEquals("hit", SampleTask.Idle, vm.sampleTask.value)
        val busy = SampleTask.Busy("Lecture…")
        task(vm, busy)
        vm.selectPad(3)
        vm.hitPad(4)
        assertEquals("a work going on stays shown", busy, vm.sampleTask.value)
        task(vm, SampleTask.Idle)
    }

    /** C18-rythme-67: « J'ajoute une couche au-dessus d'une couche à 127 : l'appli dit qu'il n'y a plus de place. » */
    @Test
    fun aLayerAboveOneAt127IsSaidToHaveNoRoom() {
        val pad = PadSample("a.wav", "Caisse", layers = listOf(PadLayer("b.wav", "Fort", PadLayer.FROM_RANGE.last)))
        val vm = open(Project().let { it.copy(drums = it.drums.withSample(0, pad)) }, "a.wav", "b.wav")
        assertTrue("the screen would say that a sound is being placed", vm.addPadLayer(0, tone(), "Neuf"))
        pass(2_000)
        assertEquals(listOf("Fort"), vm.project.value.drums.lanes[0].sample!!.layers.map { it.name })
        assertTrue("said: ${vm.notice.value}", vm.notice.value.orEmpty().startsWith("Plus de place"))
    }

    private companion object {
        const val MARK = "P-09"

        // engine/NativeEngine.kt, private there.
        const val CMD_SET_TEMPO = 6
    }
}
