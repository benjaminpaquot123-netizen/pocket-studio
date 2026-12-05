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
        val src = listOf(File("src/main/java/com/pocketstudio/app/ui/AppRoot.kt"), File("app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt"))
            .first { it.exists() }.readText()
        val shown = Regex("""\btr(?:Count)?\("((?:[^"\\]|\\.)*)"""").findAll(src).map { it.groupValues[1] }
            .filter { Regex("""\b[Pp]rojets?\b""").containsMatchIn(it.replace("Mes projets", "").replace("Nouveau projet", "")) }
            .toList()
        assertTrue("AppRoot still says « projet »:\n" + shown.joinToString("\n"), shown.isEmpty())
    }
}
