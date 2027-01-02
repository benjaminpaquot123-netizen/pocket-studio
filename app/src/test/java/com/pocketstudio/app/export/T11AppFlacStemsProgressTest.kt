package com.pocketstudio.app.export

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * Tour 11, seat B a: separate tracks in FLAC. The bar stood still at 93 % from « Conversion FLAC (2/10) »
 * to (10/10); it moves on with each file packed and reaches the end before the files are listed.
 */
@RunWith(RobolectricTestRunner::class)
class T11AppFlacStemsProgressTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    /** Each private engine writes a short 24-bit WAV, its render stopping short of its last progress poll. */
    private class Sink : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult {
            StemNullTest.writeWav(File(path), 4800) { i -> 0.1 * ((i * 7) % 97) / 97.0 }
            return ExportResult.Ok
        }
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    @Test
    fun theBarMovesOnWhileEachTrackIsPacked() {
        val id = "flac-stems-${System.nanoTime()}"
        val acid = com.pocketstudio.model.AcidPattern().let { a -> a.copy(steps = a.steps.mapIndexed { i, s -> if (i == 0) s.copy(gate = true) else s }) }
        store.save(id, Project(name = id, drums = DrumPattern().toggle(0, 0), acid = acid, song = listOf(SongPart(0))))
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = Sink()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        vm.setExportWhat(ExportWhat.Stems)
        vm.setExportFormat(ExportFormat.Flac)
        // Every packing stage seen, with the bar shown then (the furthest).
        val packing = LinkedHashMap<String, Float>()
        val watch = CoroutineScope(Dispatchers.Unconfined)
        watch.launch {
            vm.export.collect { e ->
                val s = e.stage ?: return@collect
                if (e.running && s.startsWith("Conversion FLAC (")) packing[s] = maxOf(packing[s] ?: 0f, e.progress)
            }
        }
        vm.exportWav()
        waitUntil("the export never ended") { !vm.export.value.running && (vm.export.value.files.isNotEmpty() || vm.export.value.error != null) }
        watch.cancel()
        assertEquals(vm.export.value.error, null, vm.export.value.error)
        val files = vm.export.value.files
        assertTrue(files.toString(), files.size >= 2 && files.all { it.name.endsWith(".flac") })
        assertEquals(packing.keys.toString(), files.size, packing.size)
        val bars = packing.values.toList()
        // Each file packed moves the bar on, and the last one ends it.
        for (k in 1 until bars.size) assertTrue("stuck while packing: $packing", bars[k] > bars[k - 1])
        assertTrue("the bar never reached the end: $packing", bars.last() >= 0.99f)
        files.forEach { it.delete() }
    }
}
