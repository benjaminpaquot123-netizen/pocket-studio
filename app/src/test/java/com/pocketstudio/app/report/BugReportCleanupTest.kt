package com.pocketstudio.app.report

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.InputStream
import java.util.zip.ZipFile

/**
 * « Signaler un bug » cleans up after itself (REV-155): captured screens recycled, no half-copied
 * picture left in the cache, old report zips removed when the sheet starts, a picker that offers
 * only the places left, and journal.json saying which language it was written in.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BugReportCleanupTest {
    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private lateinit var vm: BugReportViewModel

    @Before
    fun fresh() {
        Journal.clear()
        HealthMonitor.reset()
        androidx.core.content.FileProvider::class.java.declaredFields
            .filter { java.lang.reflect.Modifier.isStatic(it.modifiers) && Map::class.java.isAssignableFrom(it.type) }
            .forEach { f -> f.isAccessible = true; (f.get(null) as MutableMap<*, *>).clear() }
    }

    @After
    fun back() {
        SettingsStore.update(app) { it.copy(language = Lang.FR, englishNotes = false) }
        Journal.clear()
        HealthMonitor.reset()
    }

    private fun waitFor(what: String, ok: () -> Boolean) {
        val until = System.currentTimeMillis() + 10_000
        while (!ok()) {
            check(System.currentTimeMillis() < until) { "timed out waiting for $what: ${vm.state.value}" }
            Thread.sleep(10)
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    private fun screen(): Bitmap = Bitmap.createBitmap(120, 260, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.CYAN) }

    @Test
    fun aCapturedScreenIsFreedOnceSaved() {
        vm = BugReportViewModel(app)
        val auto = screen()
        vm.opened(auto)
        waitFor("the automatic capture") { vm.state.value.autoShot != null }
        val taken = screen()
        vm.captured(taken)
        waitFor("the taken capture") { vm.state.value.shots.size == 1 }
        assertTrue("the screen behind the sheet is recycled once saved", auto.isRecycled)
        assertTrue("the 📸 capture is recycled once saved", taken.isRecycled)
    }

    @Test
    fun aPictureTooBigLeavesNoHalfFileInTheCache() {
        vm = BugReportViewModel(app)
        val uri = Uri.parse("content://media/picker/0/huge")
        val huge = object : InputStream() {
            var left = BugReportViewModel.MAX_PICKED_BYTES + 1024
            override fun read(): Int = if (left-- > 0) 0 else -1
            override fun read(b: ByteArray, off: Int, len: Int): Int {
                if (left <= 0) return -1
                val n = minOf(len.toLong(), left).toInt()
                left -= n
                return n
            }
        }
        shadowOf(app.contentResolver).registerInputStream(uri, huge)
        vm.picked(listOf(uri))
        waitFor("the failure") { vm.state.value.message != null }
        val left = File(app.cacheDir, "bugreport").listFiles { f -> f.name.startsWith("picked-") }.orEmpty()
        assertEquals("no half-copied picture stays in the cache", emptyList<File>(), left.toList())
    }

    @Test
    fun anOldReportZipIsRemovedWhenTheSheetStarts() {
        val exports = File(app.cacheDir, "exports").apply { mkdirs() }
        val old = File(exports, "rapport-pocket-studio-20260101-000000.zip").apply { writeText("old"); setLastModified(System.currentTimeMillis() - 60_000) }
        val song = File(exports, "song.wav").apply { writeText("keep"); setLastModified(System.currentTimeMillis() - 60_000) }
        vm = BugReportViewModel(app)
        waitFor("the old zip gone") { !old.exists() }
        assertTrue("other exports stay", song.exists())
    }

    @Test
    fun thePickerOffersOnlyThePlacesLeft() {
        assertEquals(5, pickerSlots(5))
        assertEquals(2, pickerSlots(2))
        assertEquals(1, pickerSlots(1))
        assertEquals(0, pickerSlots(0))
        assertEquals(0, pickerSlots(-1))
    }

    @Test
    fun journalJsonSaysWhichLanguageItIsIn() {
        SettingsStore.update(app) { it.copy(language = Lang.NL) }
        vm = BugReportViewModel(app)
        val exports = File(app.cacheDir, "exports")
        exports.deleteRecursively()
        vm.share()
        waitFor("the zip") { exports.listFiles { f -> f.name.endsWith(".zip") }?.isNotEmpty() == true && !vm.state.value.busy }
        val zip = exports.listFiles { f -> f.name.endsWith(".zip") }!!.single()
        val journal = ZipFile(zip).use { z -> z.getInputStream(z.getEntry("journal.json")).reader().readText() }
        assertTrue("journal.json names its language: ${journal.take(300)}", journal.contains("\"language\":\"nl\"") || journal.contains("\"language\": \"nl\""))
    }
}
