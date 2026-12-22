package com.pocketstudio.app.report

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.util.zip.ZipFile

/** CHERCHE-18, zone « fichiers »: reports, privacy first. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18FichiersRapportTest {
    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private lateinit var vm: BugReportViewModel

    @Before
    fun fresh() {
        Journal.clear()
        HealthMonitor.reset()
        vm = BugReportViewModel(app)
        androidx.core.content.FileProvider::class.java.declaredFields
            .filter { java.lang.reflect.Modifier.isStatic(it.modifiers) && Map::class.java.isAssignableFrom(it.type) }
            .forEach { f -> f.isAccessible = true; (f.get(null) as MutableMap<*, *>).clear() }
    }

    @After
    fun back() {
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

    /** A song's file name with a bracket or a comma: the public issue shows none of it. */
    @Test
    fun aFileNameWithABracketOrACommaIsNeverPublic() {
        listOf(
            "open failed: /storage/emulated/0/Music/Nuit (demo Zoulou).wav: ENOENT",
            "open failed: /storage/emulated/0/Music/Nuit, version Zoulou.wav: ENOENT",
            "open failed: /storage/emulated/0/Music/Nuit [Zoulou].mp3",
        ).forEach { assertFalse(LogTail.forPublicIssue(it), LogTail.forPublicIssue(it).contains("Zoulou")) }
    }

    /** A crash report closed without sending it: the bug told later about something else does not carry the old crash. */
    @Test
    fun anOrdinaryReportDoesNotCarryTheCrashOfAReportClosed() {
        vm.request("plantage", crash = "java.lang.IllegalStateException: hier", crashJournal = "{}")
        vm.opened(null)
        vm.close()
        vm.request("menu")
        vm.opened(null)
        assertNull(vm.state.value.crash)
        assertFalse(vm.reportText().contains("IllegalStateException"))
    }

    /** « Joindre le projet » ticked, its file could not be made: the report does not announce a file that is not there. */
    @Test
    fun aProjectFileThatCouldNotBeMadeIsNotAnnounced() {
        val summary = ProjectSummary("Nuit d'été", "acid-techno", 128.0, "Drop", false, 6, 60, 5, -1.5f, "AUTO", masterLane = false)
        vm.project = { ReportProject(summary) { error("illisible") } }
        vm.opened(null)
        vm.setAttachProject(true)
        val exports = File(app.cacheDir, "exports")
        exports.deleteRecursively()
        vm.share()
        waitFor("the zip") { exports.listFiles { f -> f.name.endsWith(".zip") }?.isNotEmpty() == true && !vm.state.value.busy }
        ZipFile(exports.listFiles { f -> f.name.endsWith(".zip") }!!.single()).use { z ->
            val names = z.entries().toList().map { it.name }
            val md = z.getInputStream(z.getEntry("report.md")).bufferedReader().readText()
            assertEquals("announced: ${md.contains("project.json")}, in the .zip: $names", names.contains("project.json"), md.contains("project.json"))
        }
    }

    /** What is typed while the .zip is being made is kept: the box is still open under the finger. */
    @Test
    fun wordsTypedWhileTheReportIsPreparedAreNotLost() {
        vm.opened(null)
        vm.setText("Ça coupe")
        vm.share()
        val stillOpen = vm.state.value
        assertTrue("$stillOpen", stillOpen.busy)
        vm.setText("Ça coupe au drop")
        waitFor("shared") { !vm.state.value.busy }
        assertEquals("Ça coupe au drop", vm.state.value.text.ifEmpty { "(perdu)" })
    }

    /** A shared document whose name holds a bracket: Android writes « ( ) , ' » as they are in its address. */
    @Test
    fun aDocumentAddressWithABracketIsNeverPublic() {
        val uri = android.net.Uri.parse("content://com.android.externalstorage.documents/document/").buildUpon()
            .appendPath("primary:Music/Nuit (demo) d'un soir Zoulou.wav").build()
        val line = LogTail.forPublicIssue("Import raté : $uri : ENOENT")
        assertFalse(line, line.contains("Zoulou"))
    }
}
