package com.pocketstudio.app.restes

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * RESTES-D 6 (L34 reste 6): the French texts the tutorial's panel shows say « morceau », not « projet », as everywhere
 * else; the English one says « song ».
 */
class RestesDTutoSongWordTest {
    private fun read(path: String) = listOf(File(path), File("app/$path")).first { it.exists() }.readText()

    @Test
    fun tutoPanelShowsNoProjetWord() {
        val src = read("src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt")
        val shown = Regex("""\btr(?:Count)?\("((?:[^"\\]|\\.)*)"""").findAll(src).map { it.groupValues[1] }
            .filter { Regex("""\b[Pp]rojets?\b""").containsMatchIn(it) }.toList()
        assertTrue("TutoPanel still says « projet »:\n" + shown.joinToString("\n"), shown.isEmpty())
    }

    @Test
    fun restartTheTutorialSaysSongInEnglish() {
        val json = listOf(File("../project-model/src/main/resources/i18n/en/tuto.json"), File("project-model/src/main/resources/i18n/en/tuto.json"))
            .first { it.exists() }.readText()
        assertTrue("« Recommencer le tuto (nouveau morceau vide) » → « … (new empty song) »",
            json.contains("\"Recommencer le tuto (nouveau morceau vide)\": \"Restart the tutorial (new empty song)\""))
    }
}
