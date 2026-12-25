package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.instruments.MultiBank
import com.pocketstudio.app.library.PackStore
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
import java.time.Duration
import java.util.Collections

/** Lot C18T-82: what the search found, played again on the repaired screen model. */
@RunWith(RobolectricTestRunner::class)
class C18t82InstrumentsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        private var next = 1L
        /** The tracks whose instrument's zones were let go, in order. */
        val emptied: MutableList<Int> = Collections.synchronizedList(mutableListOf())
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (type == TRACK_ZONE && b == -1 && (a and 0xFFFF) == CLEAR_ZONES) emptied += a shr 16
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult = ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private val sink = Sink()

    private fun idle(ms: Long) = repeat((ms / 50).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        Thread.sleep(10)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle(50)
        }
    }

    private val read: MutableList<String> = Collections.synchronizedList(mutableListOf())

    private fun manifest(pack: String) = PackManifest(pack, pack, instrument = MultiInstrument(memoryBytes = 120_000_000L, zones = listOf(MultiZone("z.wav"))))

    /** Track 2 plays « A » (120 MB of the 200); track 1 has asked for « B », refused. */
    private fun refused(): RhythmViewModel {
        val base = Project().addTrack()!!
        val p = base.withTrack(base.track(1).copy(engine = InstrumentTrack.ENGINE_MULTI, multi = MultiPatch("pack-a", "A")))
        val id = "c18i-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id && vm.multiLoading.value.isEmpty() }
        vm.multiManifest = { _, pack -> manifest(pack) }
        vm.multiLoader = { _, pack ->
            read += pack
            MultiBank(pack, 1, manifest(pack).instrument!!, listOf(NativeSample.createCompact(FloatArray(96), 1, 48_000)!!))
        }
        vm.instrumentsChanged()
        waitUntil("A was never read") { "pack-a" in read && vm.multiLoading.value.isEmpty() }
        idle(200)
        vm.useMultiInstrument("pack-b", "B", "Piano", id = 0)
        idle(800)
        assertEquals("only A is read", listOf("pack-a"), read.toList())
        assertTrue("refused: ${vm.notice.value}", "Retire un instrument d'une autre piste" in vm.notice.value.orEmpty())
        vm.dismissNotice()
        return vm
    }

    private fun bIsHeard(vm: RhythmViewModel) {
        idle(1_000)
        assertFalse("said again: ${vm.notice.value}", "Trop d'instruments" in vm.notice.value.orEmpty())
        assertTrue("B still plays its synth sound; read: $read", "pack-b" in read)
    }

    @Test
    fun theOtherTrackDeletedTheRefusedInstrumentPlays() {
        val vm = refused()
        sink.emptied.clear()
        vm.removeTrack(1)
        bIsHeard(vm)
        assertTrue("the engine keeps A's sounds in memory: ${sink.emptied}", 1 in sink.emptied)
    }

    /** A General MIDI instrument in A's place makes room too. */
    @Test
    fun theOtherTrackOnABankInstrumentTheRefusedInstrumentPlays() {
        val vm = refused()
        vm.selectTrack(1)
        sink.emptied.clear()
        vm.selectInstrument(InstrumentChoice(0, 0, "Piano", "generaluser"))
        bIsHeard(vm)
        assertTrue("the engine keeps A's sounds in memory: ${sink.emptied}", 1 in sink.emptied)
    }

    /** A sound put on the keys in A's place: the engine lets go of A before B comes. */
    @Test
    fun theOtherTrackOnASoundTheRefusedInstrumentPlays() {
        val vm = refused()
        vm.selectTrack(1)
        sink.emptied.clear()
        assertTrue(vm.useAsTrackSound(Pcm(FloatArray(4_800) { kotlin.math.sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000), "Son"))
        waitUntil("the sound never came") { vm.project.value.track(1).sampled.file != null }
        bIsHeard(vm)
        assertTrue("the engine keeps A's sounds in memory: ${sink.emptied}", 1 in sink.emptied)
    }

    /** A pack on the phone whose description cannot be read: said too, not taken for one never downloaded. */
    @Test
    fun aPackWhoseDescriptionIsDamagedIsSaid() {
        val folder = File(PackStore.dir(app), "pack-d").apply { mkdirs() }
        try {
            File(folder, "pack.json").writeText("{ damaged")
            NativeEngine.sink = sink
            val vm = RhythmViewModel(app)
            idle(300)
            vm.useMultiInstrument("pack-d", "Dulcimer", "Piano", id = 0)
            vm.dismissNotice()
            waitUntil("nothing said") { "« Dulcimer »" in vm.notice.value.orEmpty() }
        } finally {
            folder.deleteRecursively()
        }
    }

    @Test
    fun control_aPackNeverDownloadedIsNotSaidDamaged() {
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        idle(300)
        vm.useMultiInstrument("pack-e", "E", "Piano", id = 0)
        idle(800)
        assertFalse("${vm.notice.value}", "n'a pas pu être lu" in vm.notice.value.orEmpty())
    }

    @Test
    fun theOtherTrackBackOnTheSynthTheRefusedInstrumentPlays() {
        val vm = refused()
        vm.selectTrack(1)
        vm.selectSynthEngine(0)
        bIsHeard(vm)
    }

    @Test
    fun control_roomMadeThenTheInstrumentChosenAgainPlays() {
        val vm = refused()
        vm.selectTrack(1)
        vm.selectSynthEngine(0)
        vm.useMultiInstrument("pack-b", "B", "Piano", id = 0)
        bIsHeard(vm)
    }

    /** An instrument whose files cannot be read: it is said, the track does not just play the synth. */
    @Test
    fun anInstrumentThatCannotBeReadIsSaid() {
        NativeEngine.sink = Sink()
        val vm = RhythmViewModel(app)
        idle(300)
        vm.multiManifest = { _, pack -> manifest(pack) }
        vm.multiLoader = { _, pack -> read += pack; throw java.io.IOException("damaged") }
        vm.useMultiInstrument("pack-c", "C", "Piano", id = 0)
        vm.dismissNotice()
        waitUntil("never read") { "pack-c" in read && vm.multiLoading.value.isEmpty() }
        idle(500)
        assertTrue("nothing said: ${vm.notice.value}", "« pack-c »" in vm.notice.value.orEmpty())
        // Said once: neither writing nor « Annuler » repeats it; chosen again, it is said again.
        vm.dismissNotice()
        vm.addNote(Note(0, 96, 60))
        vm.undo()
        idle(500)
        assertEquals(null, vm.notice.value)
        vm.useMultiInstrument("pack-c", "C", "Piano", id = 0)
        waitUntil("not said again") { "« pack-c »" in vm.notice.value.orEmpty() }
    }

    private companion object {
        const val TRACK_ZONE = 130
        const val CLEAR_ZONES = 6
    }
}
