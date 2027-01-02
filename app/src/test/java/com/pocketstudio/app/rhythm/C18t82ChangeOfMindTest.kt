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
import java.time.Duration
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Lot C18T-82: what the search found, played again on the repaired screen model. */
@RunWith(RobolectricTestRunner::class)
class C18t82ChangeOfMindTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult = ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray =
            FloatArray(2 * 4800) { 0.1f * kotlin.math.sin(it * 0.05f) }
        override fun exportDestroy(target: Long) = Unit
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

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

    private fun open(p: Project): RhythmViewModel {
        val id = "c18d-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = Sink()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id && vm.multiLoading.value.isEmpty() }
        return vm
    }

    private fun manifest(pack: String) = PackManifest(pack, pack, instrument = MultiInstrument(memoryBytes = 120_000_000L, zones = listOf(MultiZone("z.wav"))))

    /** « A » (120 MB of the 200) chosen on a track, then « B » (as big) on the same one; [duringTheRead]: while A is still read. */
    private fun changeOfMind(duringTheRead: Boolean): RhythmViewModel {
        val hold = CountDownLatch(if (duringTheRead) 1 else 0)
        val entered = CountDownLatch(1)
        val vm = open(Project())
        vm.multiManifest = { _, pack -> manifest(pack) }
        vm.multiLoader = { _, pack ->
            if (pack == "pack-a") { entered.countDown(); hold.await(30, TimeUnit.SECONDS) }
            read += pack
            MultiBank(pack, 1, manifest(pack).instrument!!, listOf(NativeSample.createCompact(FloatArray(96), 1, 48_000)!!))
        }
        vm.useMultiInstrument("pack-a", "A", "Piano", id = 0)
        waitUntil("A is never read") { entered.count == 0L }
        if (!duringTheRead) waitUntil("A never ready") { "pack-a" in read && vm.multiLoading.value.isEmpty() }
        idle(200)
        vm.useMultiInstrument("pack-b", "B", "Piano", id = 0)
        idle(500)
        hold.countDown()
        idle(2_000)
        return vm
    }

    @Test
    fun theInstrumentChosenWhileAnotherIsReadPlays() {
        val vm = changeOfMind(duringTheRead = true)
        assertTrue("B still plays its synth sound; read: $read; said: ${vm.notice.value}", "pack-b" in read)
    }

    /** Track 2 is still reading « A » when track 1 asks for « B », refused; then [then], and A's read ends ([aReads]: well). */
    private fun refusedDuringTheRead(aReads: Boolean, then: (RhythmViewModel) -> Unit): RhythmViewModel {
        val hold = CountDownLatch(1)
        val entered = CountDownLatch(1)
        val vm = open(Project().addTrack()!!)
        vm.multiManifest = { _, pack -> manifest(pack) }
        vm.multiLoader = { _, pack ->
            if (pack == "pack-a") {
                entered.countDown()
                hold.await(30, TimeUnit.SECONDS)
                if (!aReads) throw java.io.IOException("damaged")
            }
            read += pack
            MultiBank(pack, 1, manifest(pack).instrument!!, listOf(NativeSample.createCompact(FloatArray(96), 1, 48_000)!!))
        }
        vm.useMultiInstrument("pack-a", "A", "Piano", id = 1)
        waitUntil("A is never read") { entered.count == 0L }
        vm.useMultiInstrument("pack-b", "B", "Piano", id = 0)
        waitUntil("B is not refused") { "Trop d'instruments" in vm.notice.value.orEmpty() }
        vm.dismissNotice()
        then(vm)
        idle(300)
        hold.countDown()
        idle(2_000)
        return vm
    }

    /** B refused while A is read, then A's track put on another sound: A's room goes to B once its read ends. */
    @Test
    fun theInstrumentRefusedWhileTheOtherIsReadPlaysOnceItsTrackLeavesIt() {
        val vm = refusedDuringTheRead(aReads = true) {
            it.selectTrack(1)
            it.selectSynthEngine(0)
        }
        assertTrue("B still plays its synth sound; read: $read; said: ${vm.notice.value}", "pack-b" in read)
        assertTrue("said again: ${vm.notice.value}", "Trop d'instruments" !in vm.notice.value.orEmpty())
    }

    /** B refused while A is read, and A cannot be read: its room goes to B. */
    @Test
    fun theInstrumentRefusedWhileTheOtherIsReadPlaysWhenThatOneCannotBeRead() {
        val vm = refusedDuringTheRead(aReads = false) {}
        assertTrue("B still plays its synth sound; read: $read; said: ${vm.notice.value}", "pack-b" in read)
    }

    /** B still has no room after another change of the tracks: it is not said again. */
    @Test
    fun aRefusalIsSaidOnce() {
        val vm = refusedDuringTheRead(aReads = true) {}
        vm.instrumentsChanged()
        idle(800)
        assertTrue("B has no room; read: $read", "pack-b" !in read)
        assertTrue("said again: ${vm.notice.value}", "Trop d'instruments" !in vm.notice.value.orEmpty())
    }

    @Test
    fun control_theInstrumentChosenOnceTheOtherIsReadyPlays() {
        val vm = changeOfMind(duringTheRead = false)
        assertTrue("read: $read; said: ${vm.notice.value}", "pack-b" in read)
    }
}
