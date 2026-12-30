package com.pocketstudio.app.restes

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * L34 reste 6 (RESTES-A): the French texts AppRoot shows say « morceau », not « projet ». The screen's own name
 * (« Mes projets ») and the default name saved on disk (« Nouveau projet ») stay on purpose.
 */
class RestesAAppRootSongWordTest {
    @Test
    fun appRootShowsNoProjetWord() {
        // AppRoot.kt and the files cut out of it (lot decoupe-approot).
        val files = listOf(File("src/main/java/com/pocketstudio/app/ui"), File("app/src/main/java/com/pocketstudio/app/ui"))
            .first { it.exists() }.listFiles { f -> f.name.startsWith("AppRoot") && f.extension == "kt" }!!.sortedBy { it.name }
        assertTrue("AppRoot.kt and its files: ${files.size}", files.size > 50)
        val src = files.joinToString("\n") { it.readText() }
        val shown = Regex("""\btr(?:Count)?\("((?:[^"\\]|\\.)*)"""").findAll(src).map { it.groupValues[1] }
            .filter { Regex("""\b[Pp]rojets?\b""").containsMatchIn(it.replace("Mes projets", "").replace("Nouveau projet", "")) }
            .toList()
        assertTrue("AppRoot still says « projet »:\n" + shown.joinToString("\n"), shown.isEmpty())
    }
}
