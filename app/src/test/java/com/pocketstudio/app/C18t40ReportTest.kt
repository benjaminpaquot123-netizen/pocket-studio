package com.pocketstudio.app

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.report.BugReportViewModel
import com.pocketstudio.app.report.HealthMonitor
import com.pocketstudio.app.report.Journal
import com.pocketstudio.app.report.LogTail
import com.pocketstudio.app.report.ProjectSummary
import com.pocketstudio.app.report.ReportProject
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

/** C18T-40: a report says only what it is about, holds what it announces, and its public part names nothing (C18-fichiers-10 to 13, 29). */
@RunWith(RobolectricTestRunner::class)
class C18t40ReportTest {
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

    /**
     * P-40, S-40-4 (« Je rouvre la fiche d'un plantage par « Signaler un bug », ou je la ferme : le plantage n'est pas
     * oublié. »), in place of C18-fichiers-11: a crash report closed without sending it still holds its crash, shown with its
     * cross; taken out there, the report about something else does not carry it.
     */
    @Test
    fun aReportOpenedAgainKeepsTheCrashUntilItIsTakenOut() {
        vm.request("plantage", crash = "java.lang.IllegalStateException: hier", crashJournal = "{}")
        vm.opened(null)
        vm.close()
        vm.request("menu")
        vm.opened(null)
        assertTrue(vm.reportText().contains("IllegalStateException"))
        vm.removeCrash()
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

    /** A project name with « » of its own, in the line the app logs: none of it goes in the public issue. */
    @Test
    fun aNameWithQuotesOfItsOwnIsNeverPublic() {
        val sent = LogTail.forPublicIssue("Projet restauré : « Chanson « Zoé » de Marie »")
        assertFalse(sent, "Marie" in sent || "Chanson" in sent)
    }

    /** Quote marks of every shape in the name: nothing of it, and the rest of the line stays. */
    @Test
    fun quoteMarksInANameLetNothingThroughAndKeepTheCause() {
        listOf(
            "Chanson « Zoulou » de Zoulou", "Zoulou « Zoulou", "Zoulou » Zoulou", "« Zoulou »", "Zoulou « Zoulou « Zoulou » Zoulou » Zoulou",
            "Chanson « Zoulou » de Zoulou?", "Chanson « Zoulou? » de Zoulou", "Zoulou « a » et « b » Zoulou",
        ).forEach { name ->
            for (line in listOf("Projet « $name » : échec (HTTP 404)", LogTail.redact("Projet « $name » : échec (HTTP 404)"), LogTail.redact("Projet «$name» : échec (HTTP 404)"))) {
                val sent = LogTail.forPublicIssue(line)
                assertFalse("$line → $sent", "Zoulou" in sent)
                assertTrue("$line → $sent", "HTTP 404" in sent)
                assertEquals("applied twice", sent, LogTail.forPublicIssue(sent))
            }
        }
        assertEquals("Copie de «…» vers «…» : HTTP 404", LogTail.forPublicIssue("Copie de « Nuit » vers « Jour » : HTTP 404"))
    }

    /** A document's address, however it ends, with the cause after it still readable. */
    @Test
    fun aDocumentAddressKeepsTheCauseAfterIt() {
        val u = "content://media/doc/Nuit%20(demo)%20d'un%20soir,Zoulou;(v2).wav"
        assertEquals("Import raté : <document> : ENOENT", LogTail.redact("Import raté : $u : ENOENT"))
        assertEquals("Import raté : <document>: ENOENT", LogTail.redact("Import raté : $u: ENOENT"))
        assertEquals("échec (<document>) HTTP 404", LogTail.redact("échec ($u) HTTP 404"))
        assertEquals("<document>, puis «<document>»", LogTail.redact("$u, puis «$u»"))
    }

    /** A file's name with quote marks, or an ending written twice. */
    @Test
    fun aFileNameWithQuoteMarksIsNeverPublic() {
        listOf("Nuit « live » Zoulou.wav", "Nuit \"live\" Zoulou.wav", "Nuit (a.mp3) Zoulou.wav").forEach {
            val sent = LogTail.forPublicIssue("open failed: /storage/emulated/0/Music/$it: ENOENT")
            assertFalse(sent, "Zoulou" in sent)
            assertTrue(sent, "ENOENT" in sent)
        }
    }

    /** [LogTail.redact] takes the space after a path with it. */
    private fun tight(s: String) = s.replace("<chemin> ", "<chemin>")

    /** Whatever the name: no ending, an unknown one, a colon, a folder with a bracket; straight from the error or already through [LogTail.redact]. */
    @Test
    fun noFileNameOfAnyShapeIsPublic() {
        val names = listOf(
            "Nuit (demo) Zoulou", "Nuit, Zoulou", "Nuit : Zoulou.wav", "Nuit: Zoulou", "Projets (perso)/Zoulou/x", "Nuit (demo) Zoulou.kt",
            "Nuit (demo) Zoulou.inconnue", "Nuit.wav (demo) Zoulou", "Nuit [a] ; Zoulou « b » Zoulou", "Nuit (a.wav) Zoulou.flac", "Zoulou",
        )
        val causes = listOf(": open failed: ENOENT (No such file or directory)", " : ENOENT", " (No such file or directory)", ") HTTP 404", ": java.io.EOFException", ", 12.5 s")
        for (name in names) for (cause in causes) {
            val raw = "Import raté : /storage/emulated/0/Music/$name$cause"
            for (line in listOf(raw, LogTail.redact(raw))) assertEquals(line, tight("Import raté : <chemin>$cause"), tight(LogTail.forPublicIssue(line)))
        }
        // A cause it does not know: what follows the last « : » stays, never the name.
        for (name in names) for (line in listOf("Lu /sdcard/$name : fichier vide", LogTail.redact("Lu /sdcard/$name : fichier vide"))) {
            assertEquals(line, tight("Lu <chemin> : fichier vide"), tight(LogTail.forPublicIssue(line)))
        }
        // Known limit: « Nuit: Zoulou » with nothing after it reads exactly like « <a file>: <a cause we do not know> », and the cause must stay readable.
        for (name in names.filter { ": " !in it }) assertFalse(name, "Zoulou" in LogTail.forPublicIssue(LogTail.redact("Lu /sdcard/$name")))
        // The next line is another subject.
        assertEquals("Lu <chemin>\nKit : 8 sons", LogTail.forPublicIssue("Lu /sdcard/Nuit (demo) Zoulou\nKit : 8 sons"))
    }

    /** The cause stays readable after a file, straight from the error or already through [LogTail.redact]; the app's own library keeps its name. */
    @Test
    fun theCauseAfterAFileStaysReadable() {
        val dir = "/data/user/0/com.pocketstudio.app"
        listOf(
            "#01 pc 0004 /data/app/x/lib/libpocketstudio.so (ps::Engine::process+124)" to "#01 pc 0004 /data/app/x/lib/libpocketstudio.so (ps::Engine::process+124)",
            "Lu $dir/files/Nuit (demo) Zoulou.wav, IllegalStateException: Failed to allocate 123 bytes" to "Lu <chemin>, IllegalStateException: Failed to allocate 123 bytes",
            "Lu $dir/files/Nuit (demo) Zoulou.wav : fichier trop court, 12 octets" to "Lu <chemin> : fichier trop court, 12 octets",
            "Copie $dir/a.wav : vers $dir/Nuit (b) Zoulou.wav, ENOENT" to "Copie <chemin>, ENOENT",
        ).forEach { (line, sent) ->
            assertEquals(line, sent, LogTail.forPublicIssue(line))
            assertEquals("$line, redacted", tight(sent), tight(LogTail.forPublicIssue(LogTail.redact(line))))
        }
    }

    /** A line of odd marks does not hold the report up. */
    @Test(timeout = 20_000)
    fun aLongLineOfMarksIsReadAtOnce() {
        LogTail.forPublicIssue("/sdcard/a(")
        for (piece in listOf(" ", ".wav(", ".wav ", ")»\"", "a.", "1.")) {
            val t0 = System.nanoTime()
            LogTail.forPublicIssue("/sdcard/a(" + piece.repeat(4000 / piece.length))
            val ms = (System.nanoTime() - t0) / 1_000_000
            assertTrue("« $piece » repeated: $ms ms", ms < 1500)
        }
    }

    /** A document's address written with plain spaces. */
    @Test
    fun aDocumentAddressWithSpacesIsNeverPublic() {
        val sent = LogTail.forPublicIssue("Import raté : content://media/doc/Nuit (demo) Zoulou.wav : ENOENT")
        assertEquals("Import raté : <document> : ENOENT", sent)
        assertEquals("Import raté : <document> : ENOENT", LogTail.forPublicIssue(LogTail.redact("Import raté : content://media/doc/Nuit (demo) Zoulou.wav : ENOENT")))
    }

    /** « Prendre une capture » in the middle of a crash report: still about the crash (witness). */
    @Test
    fun witnessACrashReportKeepsItsCrashThroughACapture() {
        vm.request("plantage", crash = "java.lang.IllegalStateException: hier", crashJournal = "{}")
        vm.opened(null)
        vm.startCapture()
        vm.captured(null)
        assertEquals("java.lang.IllegalStateException: hier", vm.state.value.crash)
    }

    /** « Retirer » on the crash: it leaves the report, the words stay. */
    @Test
    fun theCrashCanBeTakenOutOfTheReport() {
        vm.request("plantage", crash = "java.lang.IllegalStateException: hier", crashJournal = "{}")
        vm.opened(null)
        vm.setText("Autre chose")
        vm.removeCrash()
        assertNull(vm.state.value.crash)
        assertNull(vm.state.value.crashJournal)
        assertEquals("Autre chose", vm.state.value.text)
        assertFalse(vm.reportText().contains("journal-plantage"))
    }

    /** The project that could not be made: the report says so. */
    @Test
    fun theReportSaysTheProjectIsMissing() {
        val summary = ProjectSummary("Nuit d'été", "acid-techno", 128.0, "Drop", false, 6, 60, 5, -1.5f, "AUTO", masterLane = false)
        vm.project = { ReportProject(summary) { error("illisible") } }
        vm.opened(null)
        vm.setAttachProject(true)
        val exports = File(app.cacheDir, "exports")
        exports.deleteRecursively()
        vm.share()
        waitFor("the zip") { exports.listFiles { f -> f.name.endsWith(".zip") }?.isNotEmpty() == true && !vm.state.value.busy }
        ZipFile(exports.listFiles { f -> f.name.endsWith(".zip") }!!.single()).use { z ->
            val md = z.getInputStream(z.getEntry("report.md")).bufferedReader().readText()
            assertTrue(md, md.contains("n'a pas pu être joint"))
        }
    }

    /** Nothing typed meanwhile: the report sent leaves an empty box (witness). */
    @Test
    fun witnessAReportSentStartsAfresh() {
        vm.opened(null)
        vm.setText("Ça coupe")
        vm.share()
        waitFor("shared") { !vm.state.value.busy }
        assertEquals("", vm.state.value.text)
        assertFalse(vm.state.value.open)
    }
}
