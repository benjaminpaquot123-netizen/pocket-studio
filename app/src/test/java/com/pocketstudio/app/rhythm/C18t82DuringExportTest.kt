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

/** Lot C18T-82 (left by C18T-81): an instrument still being read as an export starts, and one asked for during it. */
@RunWith(RobolectricTestRunner::class)
class C18t82DuringExportTest {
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
        val id = "c18t82-export-${System.nanoTime()}"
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

    private fun manifest(pack: String) = PackManifest(pack, pack, instrument = MultiInstrument(memoryBytes = 120_000_000L, zones = listOf(MultiZone("z.wav"))))
    private fun bank(pack: String) = MultiBank(pack, 1, manifest(pack).instrument!!, listOf(NativeSample.createCompact(FloatArray(96), 1, 48_000)!!))

    /** « A » is being read as the export starts, another sound is chosen meanwhile: the file has « A ». */
    @Test
    fun anInstrumentStillBeingReadThenChangedIsInTheFile() {
        val vm = open { it.copy(engine = InstrumentTrack.ENGINE_MULTI, multi = MultiPatch("pack-a", "A")) }
        val reading = CountDownLatch(1)
        val gate = CountDownLatch(1)
        vm.multiManifest = { _, pack -> manifest(pack) }
        vm.multiLoader = { _, pack -> reading.countDown(); gate.await(30, TimeUnit.SECONDS); bank(pack) }
        vm.instrumentsChanged()
        waitUntil("never read") { reading.count == 0L }
        vm.setExportWhat(ExportWhat.Stems)
        vm.exportWav()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(200))
        assertTrue("rendered before the instrument was in: ${engine.files}", engine.files.isEmpty() && vm.export.value.running)
        vm.selectTrack(1)
        vm.selectSynthEngine(0)
        gate.countDown()
        waitUntil("the export never ends") { !vm.export.value.running }
        assertTrue("it says: ${vm.export.value.error}", vm.export.value.error == null)
        assertTrue("the drums, then the track: ${engine.files}", engine.files.size == 2)
        assertTrue("no file has the instrument: ${engine.zones}", engine.files.values.any { (engine.zones[it to 1] ?: 0L) != 0L })
    }

    /** « B » does not fit beside « A », which the export still plays: it is read once the export is over. */
    @Test
    fun aBigInstrumentChosenDuringTheExportIsReadAfterIt() {
        val vm = open { it.copy(engine = InstrumentTrack.ENGINE_MULTI, multi = MultiPatch("pack-a", "A")) }
        val read = java.util.Collections.synchronizedList(mutableListOf<String>())
        vm.multiManifest = { _, pack -> manifest(pack) }
        vm.multiLoader = { _, pack -> read += pack; bank(pack) }
        vm.instrumentsChanged()
        waitUntil("A is never read") { "pack-a" in read && vm.multiLoading.value.isEmpty() }
        val gate = CountDownLatch(1)
        engine.gate = gate
        vm.exportWav()
        waitUntil("no file is made: ${vm.export.value.error}") { engine.rendering }
        vm.useMultiInstrument("pack-b", "B", "Piano", id = 1)
        waitUntil("B never looked at") { vm.multiLoading.value.isEmpty() }
        assertTrue("no room yet: $read", "pack-b" !in read)
        engine.gate = null
        gate.countDown()
        waitUntil("the export never ends") { !vm.export.value.running }
        repeat(20) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(10) }
        assertTrue("B still plays its synth sound: $read", "pack-b" in read)
    }
}
