package com.pocketstudio.app.rhythm

import android.app.ActivityManager
import android.app.Application
import android.os.Looper
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.download.VerifiedDownload
import com.pocketstudio.app.download.VerifiedFile
import com.pocketstudio.app.instruments.InstrumentLibrary
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.SoundFont
import com.pocketstudio.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import java.io.File
import java.io.RandomAccessFile
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/** Lot P-41: a bank left gives its memory back, whatever was going on (S-81-5); a bank refused is said once (S-82-4). */
@RunWith(RobolectricTestRunner::class)
// A sandbox of its own: NativeEngine is an object, it keeps the shadow of the first class that used it (T1804PageNamedTest).
@Config(instrumentedPackages = ["com.pocketstudio.p41"])
class P41BanquesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        private var next = 100L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) = ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(2 * 48_000)
        override fun exportDestroy(target: Long) = Unit
    }

    /** Banks without a file: how many are open, how many given back. */
    @Implements(NativeEngine::class)
    class Fonts {
        @Implementation fun soundFontLoad(path: String): Long { loading.countDown(); gate?.await(20, TimeUnit.SECONDS); return opened.incrementAndGet().toLong() }
        @Implementation fun soundFontPresets(handle: Long): Array<String> = arrayOf("0|0|Piano")
        @Implementation fun soundFontClose(handle: Long) { closed.incrementAndGet() }

        companion object {
            val opened = AtomicInteger()
            val closed = AtomicInteger()
            @Volatile var gate: CountDownLatch? = null
            @Volatile var loading = CountDownLatch(1)
        }
    }

    /** Every file on the phone is whole. */
    @Implements(VerifiedDownload::class)
    class Whole {
        @Implementation fun verify(spec: VerifiedFile, file: File): Boolean = true
    }

    private val sink = Sink()
    private val files = ArrayList<File>()

    @Before
    fun setUp() { Fonts.opened.set(0); Fonts.closed.set(0); Fonts.gate = null; Fonts.loading = CountDownLatch(1) }

    @After
    fun tearDown() {
        Fonts.gate?.countDown()
        repeat(10) { pass(50); Thread.sleep(5) }
        NativeEngine.sink = null
        files.forEach { it.delete() }
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!check()) { assertTrue(what, System.currentTimeMillis() < until); pass(20); Thread.sleep(5) }
    }

    private fun open(p: Project = Project()): RhythmViewModel {
        val id = "p41-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = MARK))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == MARK }
        return vm
    }

    private fun installed(bank: String) {
        val b = InstrumentLibrary.bank(bank)
        val f = InstrumentLibrary.file(app, b)
        f.parentFile!!.mkdirs()
        RandomAccessFile(f, "rw").use { it.setLength(b.sizeBytes) }
        files += f
    }

    private fun memory(free: Long) = shadowOf(app.getSystemService(ActivityManager::class.java))
        .setMemoryInfo(ActivityManager.MemoryInfo().apply { totalMem = 4_000_000_000L; availMem = free })

    private fun song(bank: String): Project {
        val p = Project().addTrack("Deux", 0)!!
        return p.withTrack(p.tracks.last().copy(instrument = InstrumentChoice(0, 0, "Piano", bank)))
    }

    @Suppress("UNCHECKED_CAST")
    private fun fonts(vm: RhythmViewModel) =
        RhythmViewModel::class.java.getDeclaredField("fonts").apply { isAccessible = true }.get(vm) as MutableMap<String, SoundFont>

    private fun font(): SoundFont {
        NativeEngine.sink = null  // banks are not loaded with a sink
        return SoundFont.load(File("any.sf2"))!!.also { NativeEngine.sink = sink }
    }

    @Test
    @Config(shadows = [Fonts::class])
    fun aBankLeftDuringAnExportGivesItsMemoryBackAfterIt() {
        val vm = open()
        fonts(vm)["musescore"] = font()
        val export = Job()
        vm.exportJob = export
        vm.releaseUnusedFonts()
        vm.releaseUnusedFonts()
        repeat(10) { pass(50); Thread.sleep(5) }
        assertEquals("control: never closed under the export", 0, Fonts.closed.get())
        export.complete()
        waitUntil("the bank nobody plays stays in memory after the export") { Fonts.closed.get() == 1 }
        assertTrue(fonts(vm).isEmpty())
    }

    @Test
    @Config(shadows = [Fonts::class])
    fun control_aBankLeftGivesItsMemoryBackAtOnce() {
        val vm = open()
        fonts(vm)["musescore"] = font()
        vm.releaseUnusedFonts()
        assertEquals(1, Fonts.closed.get())
    }

    @Test
    @Config(shadows = [Fonts::class, Whole::class])
    fun aBankStillOpeningAsTheSongClosesGivesItsMemoryBack() {
        val vm = open()
        Fonts.gate = CountDownLatch(1)
        NativeEngine.sink = null
        vm.readBank(InstrumentLibrary.bank("generaluser"))
        waitUntil("the bank never began to open") { Fonts.loading.count == 0L }
        vm.viewModelScope.cancel()
        Fonts.gate!!.countDown()
        waitUntil("the bank opened is never given back") { Fonts.opened.get() == 1 && Fonts.closed.get() == 1 }
    }

    @Test
    fun aBankTooBigForTheMemoryIsSaidOnce() {
        installed("generaluser")
        memory(10_000_000L)
        val vm = open(song("generaluser"))
        waitUntil("control: the bank refused is said") { vm.notice.value.orEmpty().contains("mémoire") }
        vm.dismissNotice()
        vm.loadTrackFonts()
        pass(100)
        assertNull("said again", vm.notice.value)
    }

    /** The memory is back: the bank opens at the next look, nothing to touch. */
    @Test
    @Config(shadows = [Fonts::class, Whole::class])
    fun control_theBankOpensOnceTheMemoryIsBack() {
        installed("generaluser")
        memory(10_000_000L)
        val vm = open(song("generaluser"))
        waitUntil("control: the bank refused is said") { vm.notice.value.orEmpty().contains("mémoire") }
        memory(3_000_000_000L)
        NativeEngine.sink = null
        vm.loadTrackFonts()
        waitUntil("the bank stays shut") { "generaluser" in fonts(vm) }
        NativeEngine.sink = sink
    }

    /** The memory goes short as the bank opens (its file is sound): « Réessayer » and the panel opened again do not say it again. */
    @Test
    @Config(shadows = [Whole::class])
    fun aBankThatWouldNotOpenIsSaidOnce() {
        installed("generaluser")
        memory(3_000_000_000L)
        val vm = open(song("generaluser"))  // with a sink, no bank opens
        waitUntil("control: the bank refused is said") { vm.notice.value.orEmpty().contains("mémoire") }
        vm.dismissNotice()
        vm.readBank(InstrumentLibrary.bank("generaluser"))
        waitUntil("never tried again") { vm.library.value is LibraryState.Failed }
        repeat(10) { pass(50); Thread.sleep(5) }
        assertNull("said again", vm.notice.value)
    }

    private companion object { const val MARK = "p41" }
}
