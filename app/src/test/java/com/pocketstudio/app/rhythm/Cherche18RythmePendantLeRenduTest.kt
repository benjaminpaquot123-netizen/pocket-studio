package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.instruments.MultiBank
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.NativeSample
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * CHERCHE-18, zone « rythme »: a track changed while it is being rendered (« Piste par piste », « Geler la piste »).
 * Red on the frozen code; the `control_` tests are green.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmePendantLeRenduTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Renders short silent files, noting the instrument zones each render was given for each track. */
    private class Engine : CommandSink {
        @Volatile var gate: CountDownLatch? = null
        @Volatile var rendering = false
        /** Render, track: the first zone of its instrument (0: none). */
        val zones = java.util.concurrent.ConcurrentHashMap<Pair<Long, Int>, Long>()
        /** File name: its render. */
        val files = java.util.concurrent.ConcurrentHashMap<String, Long>()
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (kind == CommandSink.Install.TrackSample && index shr 8 == 1) zones.merge(target to (index and 255), sample) { had, now -> if (now != 0L) now else had }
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
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray =
            FloatArray(9_600) { 0.1f * kotlin.math.sin(it * 0.05f) }
        override fun exportDestroy(target: Long) = Unit
    }

    private val engine = Engine()

    @After
    fun tearDown() {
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

    /** A kick and a second track with a note, in a song of one part. */
    private fun open(change: (InstrumentTrack) -> InstrumentTrack = { it }): RhythmViewModel {
        val id = "c18-rendu-${System.nanoTime()}"
        val lanes = List(DrumPattern().lanes.size) { if (it == 0) DrumLane(mapOf(0 to Hit())) else DrumLane() }
        val base = Project(name = id, drums = DrumPattern(lanes = lanes), song = listOf(SongPart(0))).addTrack()!!
        val t = base.track(1)
        val p = base.withTrack(change(t.copy(notes = NoteClip(notes = listOf(Note(0, 96, 60))))))
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        CurrentProject.set(app, id)
        NativeEngine.sink = engine
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id && vm.multiLoading.value.isEmpty() }
        return vm
    }

    /** The first zone track 2's own file was rendered with; [changed]: another sound chosen while the first file is made. */
    private fun zoneOfTheTracksFile(changed: Boolean): Long {
        val instrument = MultiInstrument(memoryBytes = 1_000_000L, zones = listOf(MultiZone("z.wav")))
        val vm = open { it.copy(engine = InstrumentTrack.ENGINE_MULTI, multi = MultiPatch("pack-a", "A")) }
        vm.multiManifest = { _, pack -> PackManifest(pack, pack, instrument = instrument) }
        vm.multiLoader = { _, pack -> MultiBank(pack, 1, instrument, listOf(NativeSample.createCompact(FloatArray(96), 1, 48_000)!!)) }
        vm.instrumentsChanged()
        waitUntil("the instrument is never heard") { vm.multiLoading.value.isEmpty() && (engine.zones[0L to 1] ?: 0L) != 0L }
        vm.setExportWhat(ExportWhat.Stems)
        val gate = CountDownLatch(1)
        engine.gate = gate
        vm.exportWav()
        waitUntil("no file is made: ${vm.export.value.error}") { engine.rendering }
        assertEquals("one file only so far: ${engine.files.keys}", 1, engine.files.size)
        val first = engine.files.values.single()
        if (changed) {
            vm.selectTrack(1)
            vm.selectSynthEngine(0)
        }
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        engine.gate = null
        gate.countDown()
        waitUntil("the export never ends") { !vm.export.value.running }
        assertEquals("the export says it worked", null, vm.export.value.error)
        println("files: ${engine.files} zones: ${engine.zones}")
        val own = engine.files.filterValues { it != first }
        assertEquals("the drums, then the track: ${engine.files}", 1, own.size)
        return engine.zones[own.values.single() to 1] ?: 0L
    }

    @Test
    fun control_theTracksFileHasItsInstrument() = assertTrue(zoneOfTheTracksFile(changed = false) != 0L)

    @Test
    fun theTracksFileHasItsInstrumentWhenAnotherIsChosenMeanwhile() =
        assertTrue("the file plays the stand-in synth", zoneOfTheTracksFile(changed = true) != 0L)

    /** Track 2 being frozen; [replaced]: deleted meanwhile, and a new one added. */
    private fun frozen(replaced: Boolean): RhythmViewModel {
        val vm = open()
        // The freeze waits for an instrument being read.
        vm.holdMultiLoading("piano-test")
        vm.freezeTrack(1)
        assertEquals("the freeze goes on", 1, vm.freezing.value)
        if (replaced) {
            vm.removeTrack(1)
            vm.addTrack()
            assertTrue("a new track is there", vm.project.value.track(1).notes.notes.isEmpty())
        }
        vm.holdMultiLoading(null)
        waitUntil("the freeze never ends") { vm.freezing.value == null }
        return vm
    }

    @Test
    fun control_theTrackIsFrozen() = assertTrue(Freeze.isFrozen(frozen(replaced = false).project.value, 1))

    @Test
    fun aNewTrackIsNotFrozenInPlaceOfTheDeletedOne() {
        val p = frozen(replaced = true).project.value
        assertFalse("the new, empty track is frozen: ${p.audioTracks.map { it.name }}", Freeze.isFrozen(p, 1))
    }
}
