package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.ByteArrayOutputStream
import java.io.File
import java.time.Duration
import java.util.zip.ZipEntry
import java.util.zip.ZipException
import java.util.zip.ZipOutputStream

/** Lot C18T-62, C18-rythme-437: a file that is no .zip is said not to be one, not to be an empty pack. */
@RunWith(RobolectricTestRunner::class)
class C18t62NotAZipTest {
    private val app: Application = ApplicationProvider.getApplicationContext()


    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: () -> String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what(), System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun open(p: Project, sink: CommandSink = BenchEngine()): RhythmViewModel {
        val id = "c18r-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil({ "the project never opened" }) { vm.project.value.name == id }
        return vm
    }

    private fun said(vm: RhythmViewModel) =
        listOfNotNull(vm.notice.value, vm.done.value, (vm.sampleTask.value as? SampleTask.Failed)?.message).joinToString(" / ")

    private fun zipSaid(write: (File) -> Unit): String {
        val vm = open(Project())
        val f = File(app.cacheDir, "c18-x.zip").also(write)
        vm.importZip(Uri.fromFile(f))
        waitUntil({ "the import never ended" }) { vm.sampleTask.value is SampleTask.Failed }
        return said(vm)
    }

    /** A file that is no .zip at all is said not to be one, not to be an empty pack. */
    @Test
    fun aFileThatIsNoZipIsSaidSo() {
        val said = zipSaid { it.writeText("This is not an archive. ".repeat(50)) }
        assertTrue("said: « $said »", said.contains("n'est pas un .zip"))
    }

    /** A true .zip without any sound. */
    @Test
    fun control_aZipWithoutSoundsIsSaidEmpty() {
        val said = zipSaid { f -> ZipOutputStream(f.outputStream()).use { z -> z.putNextEntry(ZipEntry("readme.txt")); z.write(1); z.closeEntry() } }
        assertTrue("said: « $said »", said.contains("Aucun son"))
    }

    private fun extract(bytes: ByteArray, max: Int = 8) =
        ZipPack.extractAudio(bytes.inputStream(), File(app.cacheDir, "c18t62"), max, setOf("wav")).map { it.second }

    private fun zip(vararg names: String) = ByteArrayOutputStream().also { o ->
        ZipOutputStream(o).use { z -> names.forEach { z.putNextEntry(ZipEntry(it)); z.write(ByteArray(64) { 1 }); z.closeEntry() } }
    }.toByteArray()

    /** Text, and nothing at all: no archive. */
    @Test
    fun whatHoldsNoEntryIsNoArchive() {
        assertThrows(ZipException::class.java) { extract("Not an archive".toByteArray()) }
        assertThrows(ZipException::class.java) { extract(ByteArray(0)) }
    }

    /** A true archive, even empty or with its end cut off, is read as before. */
    @Test
    fun control_trueArchivesAreReadAsBefore() {
        assertEquals(emptyList<String>(), extract(zip()))
        assertEquals(emptyList<String>(), extract(zip("readme.txt")))
        val whole = zip("a.wav", "b.wav")
        assertEquals(listOf("a.wav", "b.wav"), extract(whole))
        assertEquals(listOf("a.wav", "b.wav"), extract(whole.copyOf(whole.size - 30)))
        val cut = zip("readme.txt")
        assertEquals(emptyList<String>(), extract(cut.copyOf(cut.size - 30)))
    }
}
