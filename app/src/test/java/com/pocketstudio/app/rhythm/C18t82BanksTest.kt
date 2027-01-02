package com.pocketstudio.app.rhythm

import android.app.ActivityManager
import android.app.Application
import android.os.Looper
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
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.io.RandomAccessFile
import java.time.Duration

/** Lot C18T-82: what the search found, played again on the repaired screen model. */
@RunWith(RobolectricTestRunner::class)
class C18t82BanksTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A phone's engine that makes no sound. */
    private class Sink : CommandSink {
        private var next = 100L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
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
        repeat(10) { pass(50); Thread.sleep(5) }
        NativeEngine.sink = null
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
        val id = "c18a-${System.nanoTime()}"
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

    private fun installed(bank: String): File {
        val b = InstrumentLibrary.bank(bank)
        val f = InstrumentLibrary.file(app, b)
        f.parentFile!!.mkdirs()
        RandomAccessFile(f, "rw").use { it.setLength(b.sizeBytes) }
        assertTrue(InstrumentLibrary.isInstalled(app, b))
        return f
    }

    private fun memory(free: Long) = shadowOf(app.getSystemService(ActivityManager::class.java))
        .setMemoryInfo(ActivityManager.MemoryInfo().apply { totalMem = 4_000_000_000L; availMem = free })

    /** « Pas assez de mémoire », « Réessayer »: the bank on the phone is opened, not downloaded again. */
    @Test
    fun tryingAgainAfterALackOfMemoryDoesNotDownloadAgain() {
        val file = installed("generaluser")
        try {
            val vm = open(Project())
            memory(10_000_000L)
            vm.selectBank("generaluser")
            assertTrue("${vm.library.value}", vm.library.value is LibraryState.Failed)
            vm.downloadLibrary()
            assertFalse("${vm.library.value}", vm.library.value is LibraryState.Downloading)
            vm.cancelLibraryDownload()
        } finally {
            file.delete()
        }
    }

    /** Another bank chosen while one opens: what is shown is the chosen bank's state. */
    @Test
    fun aBankChosenWhileAnotherOpensShowsItsOwnState() {
        val file = installed("generaluser")
        try {
            val vm = open(Project())
            vm.selectBank("generaluser")
            assertEquals(LibraryState.Loading, vm.library.value)
            vm.selectBank("fluidr3")
            waitUntil("never done") { vm.library.value != LibraryState.Loading }
            assertEquals("fluidr3", vm.bankId.value)
            assertEquals("not on the phone", LibraryState.Missing, vm.library.value)
        } finally {
            file.delete()
        }
    }

    /** The bank shown for a track is the one its instrument comes from. */
    @Test
    fun theBankShownIsTheOneTheTrackPlays() {
        val p = Project().addTrack("Deux", 0)!!
        val second = p.tracks.last()
        val vm = open(p.withTrack(second.copy(instrument = InstrumentChoice(0, 0, "Piano", "musescore"))))
        vm.selectTrack(second.id)
        vm.openLibrary()
        assertEquals("musescore", vm.bankId.value)
    }

    private companion object {
        const val MARK = "C18 audio"
    }
}
