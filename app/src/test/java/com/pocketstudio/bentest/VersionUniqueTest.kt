package com.pocketstudio.bentest

import com.pocketstudio.app.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Robot R1 (D1, D26): the report's « Version » line and the logbooks read the build's versionName (BuildConfig).
 * Lot MENU-TEST-1215 (M4) replaces « the home's title reads versionName, no NUMERO constant »: the title says
 * « BenStudio Test v35 » from BenTestVersion.NUMERO, the one number typed by hand.
 * Lot C18T-44 (V1-268) replaces « typed in BenTestVersion alone » and « NOM == BuildConfig.VERSION_NAME »: « Le numéro de
 * version est le même partout. » The number is typed in the app's AppInfo alone; the title, NOM and the settings read it.
 */
class VersionUniqueTest {
    private val app = File(".").canonicalFile.let { if (File(it, "src/benTest").isDirectory) it else File(it, "app") }
    private val dir = File(app, "src/benTest/java/com/pocketstudio/bentest")

    /** Every string literal of the benTest code, by file (comments left out: they tell the history, they show nothing). */
    private fun literals(): List<Pair<String, String>> = dir.walk().filter { it.isFile && it.extension == "kt" }.flatMap { f ->
        val code = f.readLines().filterNot { it.trimStart().startsWith("//") || it.trimStart().startsWith("*") || it.trimStart().startsWith("/**") }
        code.filterNot { "H4sI" in it }.flatMap { line -> Regex("\"((?:[^\"\\\\]++|\\\\.)*+)\"").findAll(line.substringBefore(" // ")).map { f.name to it.groupValues[1] }.toList() }
    }.toList()

    /** A scenario's id prefix (« v15| ») or a sound's id (« SON-v15 ») names a list, kept in old logbooks: not a version. */
    private fun identifiant(s: String) = Regex("v\\d+\\|").matches(s) || Regex("SON-v\\d+").matches(s)

    @Test
    fun noVersionNumberTypedByHand() {
        val code = dir.walk().filter { it.isFile && it.extension == "kt" }.joinToString("\n") { it.readText() }
        assertEquals("one NUMERO constant, in BenTestVersion", 1, Regex("const val NUMERO\\b").findAll(code).count())
        assertTrue("it is BenTestVersion's", File(dir, "Recette.kt").readText().contains(Regex("object BenTestVersion \\{[^}]*const val NUMERO = AppInfo\\.NUMBER")))
        assertEquals("typed once, in AppInfo", 1, Regex("const val NUMBER = \\d+").findAll(File(app, "src/main/java/com/pocketstudio/app/AppInfo.kt").readText()).count())
        val bad = literals().filter { (_, s) ->
            s.length < 300 && !identifiant(s) &&
                (Regex("\\b[vV]\\d+\\b").containsMatchIn(s) || Regex("\\b\\d+\\.\\d+\\.\\d+\\b").containsMatchIn(s))
        }
        assertEquals("version numbers typed by hand in bentest: $bad", emptyList<Pair<String, String>>(), bad)
    }

    @Test
    fun titleAndReportReadTheBuildVersion() {
        assertEquals("BenStudio Test v${BenTestVersion.NUMERO}.${BenTestVersion.CORRECTIF}", BenTestVersion.TITRE) // v37.1: NUMERO.CORRECTIF
        assertEquals("${BenTestVersion.NUMERO}.${BenTestVersion.CORRECTIF}.${BuildConfig.VERSION_CODE}", BenTestVersion.NOM)
        val recette = File(dir, "Recette.kt").readText()
        assertTrue("BenTestVersion reads AppInfo.versionName", recette.contains("val NOM: String get() = AppInfo.versionName"))
        val robot = File(dir, "Robot.kt").readText()
        assertTrue("the report's Version line reads the same source", robot.contains("\"Version\" to \"\${AppInfo.versionName}"))
        assertTrue("the home's title reads the same", File(dir, "BenTestActivity.kt").readText().contains("Text(BenTestVersion.TITRE"))
    }
}
