package com.pocketstudio.app.report

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** P-40: no part of a song's or a folder's name leaves the phone, and the cause of the crash stays. Every name here is made up. */
@RunWith(RobolectricTestRunner::class)
class P40NamesTest {
    /** S-40-1: a name in a path, whatever it holds: nothing of it in the public issue. */
    @Test
    fun noPartOfASongsNameReachesThePublicIssue() {
        val names = listOf(
            "Nuit: Zoulou", "Nuit : Zoulou", "Nuit (12 s) Zoulou", "Nuit, 12 s, Zoulou", "Nuit.mp3 : Zoulou remix", "Nuit.wav: Zoulou",
            "Nuit (HTTP 404) Zoulou", "Nuit ENOENT Zoulou", "Terror Error Zoulou", "Nuit; Zoulou [live]", "Nuit ? Zoulou", "Nuit \"live\" Zoulou",
        )
        val leaks = names.flatMap { n ->
            listOf(
                "Lu /sdcard/Music/$n", "Lu /sdcard/Music/$n.wav", "Lu /sdcard/Music/$n: open failed: ENOENT (No such file or directory)",
                "Import raté : content://com.exemple.docs/document/$n", "Import raté : content://com.exemple.docs/document/$n : ENOENT",
            )
        }.flatMap { listOf(it, LogTail.redact(it)) }.map { LogTail.forPublicIssue(it) }.filter { "Zoulou" in it || "remix" in it || "live" in it }
        assertEquals(emptyList<String>(), leaks)
    }

    /** S-40-1: what went wrong is still there, after any of those names. */
    @Test
    fun theCauseIsStillThereAfterTheName() {
        for (n in listOf("Nuit: Zoulou", "Nuit (12 s) Zoulou", "Nuit.mp3 : Zoulou remix", "Nuit (HTTP 404) Zoulou")) {
            for (cause in listOf(
                ": open failed: ENOENT (No such file or directory)", ": java.io.IOException: bad chunk fmt", " : fichier vide", " : not a WAV",
                " : fichier trop court, 12 octets", ", IllegalStateException: Failed to allocate 123 bytes", " (No such file or directory)",
            )) {
                for (start in listOf("/sdcard/Music/", "/data/user/0/com.exemple/files/")) {
                    val line = "java.io.IOException: $start$n$cause"
                    assertEquals("java.io.IOException: <chemin>$cause", LogTail.forPublicIssue(line))
                    assertEquals("java.io.IOException: <chemin>$cause", LogTail.forPublicIssue(LogTail.redact(line)))
                }
            }
        }
    }

    /** S-40-1: a damaged file, a database, a native library: their causes stay too, and still nothing of the name. */
    @Test
    fun theCauseOfADamagedFileOrLibraryStays() {
        for (n in listOf("Nuit.json", "Nuit: Zoulou", "Nuit (code 3) Zoulou", "Nuit : code 12 Zoulou", "Nuit, unexpected end of stream Zoulou")) {
            for (cause in listOf(
                ": unexpected end of stream", ": Unexpected end of ZLIB input stream", " : code -12", " (code 14)", " (code 14 SQLITE_CANTOPEN)",
                ": dlopen failed: cannot locate symbol", ": dlopen failed: library \"libexemple.so\" not found", ": error in opening zip file", ": zip END header not found", ": unexpected EOF",
                ": unknown error (code 14 SQLITE_CANTOPEN[14]): Could not open database", ": Not in GZIP format",
            )) {
                val line = "java.io.IOException: /sdcard/Music/$n$cause"
                assertEquals("java.io.IOException: <chemin>$cause", LogTail.forPublicIssue(line))
                assertEquals("java.io.IOException: <chemin>$cause", LogTail.redact(line))
            }
        }
    }

    /** S-40-1: a sound's name with « : » in it, in a line of the journal that writes it with no quote marks. */
    @Test
    fun aColonInASoundsNameLetsNothingThrough() {
        for (label in listOf("Son illisible", "Aperçu illisible", "Son de pack illisible", "Téléchargement de")) {
            assertEquals("$label … : bad chunk fmt", LogTail.forPublicIssue("$label Nuit : Zoulou.wav : bad chunk fmt"))
        }
        // A name that holds what looks like a cause: only what ends the line is one.
        val names = listOf("Nuit : code 12 Zoulou.wav", "Nuit : échec Zoulou.wav", "Nuit : Not in GZIP format Zoulou", "Nuit : ENOENT Zoulou", "Nuit : IOException Zoulou", "Nuit : dlopen failed Zoulou")
        val sent = names.flatMap { n -> listOf(": bad chunk fmt", ": code -12", ": /sdcard/a.wav: open failed: ENOENT (No such file or directory)").map { LogTail.forPublicIssue("Son illisible $n $it") } }
        assertEquals(emptyList<String>(), sent.filter { "Zoulou" in it })
        assertTrue(sent.toString(), sent.all { it.endsWith(": bad chunk fmt") || it.endsWith(": code -12") || it.endsWith(": ENOENT (No such file or directory)") || it.endsWith("open failed: ENOENT (No such file or directory)") })
        assertEquals("Lu <chemin>", LogTail.redact("Lu /sdcard/Nuit: dlopen failed: Zoulou.wav"))
        assertEquals("Son illisible … : ENOENT", LogTail.forPublicIssue("Son illisible Nuit : Zoulou.wav : ENOENT"))
        assertEquals("java.io.IOException: son absent : …", LogTail.forPublicIssue("java.io.IOException: son absent : Nuit Zoulou.wav"))
    }

    /** S-40-1: quote marks inside a name, in the languages that write them otherwise. */
    @Test
    fun quoteMarksInsideQuoteMarksLetNothingThrough() {
        for (line in listOf(
            "Das Pack „Nuit „live“ Zoulou“ fehlt: HTTP 404", "Das Pack „Nuit “live” Zoulou“ fehlt: HTTP 404",
            "The pack “Nuit “live” Zoulou” is missing: HTTP 404", "「Nuit「live」Zoulou」: HTTP 404",
        )) {
            val sent = LogTail.forPublicIssue(line)
            assertFalse(sent, "Zoulou" in sent || "live" in sent)
            assertTrue(sent, sent.endsWith(": HTTP 404"))
        }
    }

    /** S-restesb-1: the journal, the crash screen and the .zip show no folder's name, whatever its marks. */
    @Test
    fun noFolderNameIsLeftInTheCrashReport() {
        val folders = listOf("Projets (Zoulou)", "Projets, Zoulou", "Projets « Zoulou »", "Projets \"Zoulou\"", "Projets [Zoulou] ; Zoulou", "Projets: Zoulou", "Projets (12 s) Zoulou")
        for (folder in folders) for (rest in listOf("", "/x.wav", "/Autre (b), Zoulou/x")) {
            for (cause in listOf("", ": open failed: ENOENT (No such file or directory)", ": java.io.EOFException")) {
                val shown = LogTail.redact("java.io.IOException: /storage/emulated/0/$folder$rest$cause\n\tat a.b.C(D.kt:3)")
                assertFalse(shown, "Zoulou" in shown || "Projets" in shown || "Autre" in shown)
                assertTrue(shown, shown.startsWith("java.io.IOException: <chemin>") && shown.endsWith("$cause\n\tat a.b.C(D.kt:3)"))
            }
        }
        assertEquals("Lu « <chemin>»", LogTail.redact("Lu « /sdcard/Nuit (Zoulou) »").replace("<chemin> »", "<chemin>»"))
    }
}
