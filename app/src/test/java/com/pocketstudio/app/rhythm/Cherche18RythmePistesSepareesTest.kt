package com.pocketstudio.app.rhythm

import android.app.Application
import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.pm.ProviderInfo
import android.net.Uri
import android.os.Looper
import android.provider.MediaStore
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.export.MyExports
import com.pocketstudio.app.human.Tour5AppProofTest
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.withAudioTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** CHERCHE-18, zone « rythme »: « Piste par piste », a file per track. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmePistesSepareesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Android's media store, whose first published file waits for [gate]. */
    class SlowStore : ContentProvider() {
        private val store = Tour5AppProofTest.FakeMediaStore()
        override fun attachInfo(context: Context?, info: ProviderInfo?) { store.attachInfo(context, info); super.attachInfo(context, info) }
        override fun onCreate() = true
        override fun getType(uri: Uri): String? = store.getType(uri)
        override fun insert(uri: Uri, values: ContentValues?) = store.insert(uri, values)
        override fun update(uri: Uri, values: ContentValues?, s: String?, a: Array<out String>?): Int =
            store.update(uri, values, s, a).also { gate?.let { g -> published = true; g.await(30, TimeUnit.SECONDS) } }
        override fun delete(uri: Uri, s: String?, a: Array<out String>?) = store.delete(uri, s, a)
        override fun openFile(uri: Uri, mode: String) = store.openFile(uri, mode)
        override fun query(uri: Uri, p: Array<out String>?, s: String?, a: Array<out String>?, o: String?) = store.query(uri, p, s, a, o)
        companion object {
            @Volatile var gate: CountDownLatch? = null
            @Volatile var published = false
        }
    }

    /** Renders short silent files, noting the sound each render was given for each audio track. */
    private class Engine : CommandSink {
        @Volatile var gate: CountDownLatch? = null
        @Volatile var rendering = false
        /** Render, audio track: the sound it plays (0: none). */
        val clips = java.util.concurrent.ConcurrentHashMap<Pair<Long, Int>, Long>()
        /** File name: its render. */
        val files = java.util.concurrent.ConcurrentHashMap<String, Long>()
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (kind == CommandSink.Install.AudioClip) clips[target to index] = sample
        }
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(
            target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean,
            sampleRate: Int, bits: Int,
        ): ExportResult {
            files[File(path).name] = target
            gate?.let { rendering = true; it.await(30, TimeUnit.SECONDS) }
            val data = 4_800 * 4
            val h = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
            h.put("RIFF".toByteArray()).putInt(36 + data).put("WAVE".toByteArray()).put("fmt ".toByteArray()).putInt(16)
                .putShort(1).putShort(2).putInt(48_000).putInt(48_000 * 4).putShort(4).putShort(16).put("data".toByteArray()).putInt(data)
            RandomAccessFile(File(path), "rw").use { it.setLength(0); it.write(h.array()); it.write(ByteArray(data)) }
            return ExportResult.Ok
        }
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(9_600)
        override fun exportDestroy(target: Long) = Unit
    }

    private val engine = Engine()

    @After
    fun tearDown() {
        SlowStore.gate = null
        SlowStore.published = false
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 30_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    /** A kick, and a voice whose take 2 plays, take 1 kept; « Piste par piste » chosen. */
    private fun open(): Pair<RhythmViewModel, Int> {
        val id = "c18-pistes-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        val lanes = List(DrumPattern().lanes.size) { if (it == 0) DrumLane(mapOf(0 to Hit())) else DrumLane() }
        val base = Project(name = id, tempoBpm = 120.0, drums = DrumPattern(lanes = lanes)).addAudioTrack("Voix")!!
        val t = base.audioTracks.last()
        fun take(n: Int) = AudioClip("t$n.wav", "Voix", 2.0, loopSteps = 16, bpm = 120.0, take = n)
        store.save(id, base.withAudioTrack(t.copy(clip = take(2), previous = take(1))))
        val folder = File(store.folder(id), "samples").apply { mkdirs() }
        (1..2).forEach { FloatWav.write(File(folder, "t$it.wav"), Pcm(FloatArray(96_000) { i -> if (i % 40 < 20) 0.4f else -0.4f }, 1, 48_000)) }
        CurrentProject.set(app, id)
        NativeEngine.sink = engine
        val vm = RhythmViewModel(app)
        waitUntil("the voice is never loaded") { vm.project.value.name == id && (engine.clips[0L to t.id] ?: 0L) != 0L }
        vm.setExportWhat(ExportWhat.Stems)
        return vm to t.id
    }

    /** The sound the voice's own file was rendered with; [change]: the other take chosen while the first file is made. */
    private fun soundOfTheVoicesFile(change: Boolean): Long? {
        val (vm, track) = open()
        val gate = CountDownLatch(1)
        engine.gate = gate
        vm.exportWav()
        waitUntil("no file is made: ${vm.export.value.error}") { engine.rendering }
        if (change) vm.chooseTake(track, 0)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        engine.gate = null
        gate.countDown()
        waitUntil("the export never ends") { !vm.export.value.running }
        assertEquals("the export says it worked", null, vm.export.value.error)
        val name = vm.export.value.files.map { it.name }.single { "voix" in it }
        return engine.clips[engine.files[name]!! to track]
    }

    @Test
    fun control_theVoicesFileHasItsSound() = assertTrue((soundOfTheVoicesFile(change = false) ?: 0L) != 0L)

    @Test
    fun theVoicesFileHasItsSoundWhenAnotherTakeIsChosenMeanwhile() {
        val sound = soundOfTheVoicesFile(change = true)
        assertTrue("the voice's file was made without any sound ($sound)", (sound ?: 0L) != 0L)
    }

    private fun kept(cancel: Boolean): List<String> {
        Robolectric.setupContentProvider(SlowStore::class.java, MediaStore.AUTHORITY)
        val (vm, _) = open()
        val gate = CountDownLatch(1)
        SlowStore.gate = gate
        vm.exportWav()
        waitUntil("nothing is copied: ${vm.export.value.error}") { SlowStore.published }
        if (cancel) vm.cancelExport()
        SlowStore.gate = null
        gate.countDown()
        waitUntil("the export never ends") { !vm.export.value.running }
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(200))
        assertEquals("files shown", if (cancel) 0 else 2, vm.export.value.files.count { it.extension == "wav" })
        return MyExports.list(app).map { it.name }
    }

    @Test
    fun control_theFilesAreInMyFiles() = assertEquals(2, kept(cancel = false).size)

    @Test
    fun aCancelledExportLeavesNothingInMyFiles() = assertEquals(emptyList<String>(), kept(cancel = true))

    @Test
    fun control_theFileSaysTheTracksName() = assertEquals("mélodie-2", trackFileWord("Mélodie 2"))

    @Test
    fun theFileSaysTheTracksNameInHindi() = assertEquals("हिंदी", trackFileWord("हिंदी"))
}
