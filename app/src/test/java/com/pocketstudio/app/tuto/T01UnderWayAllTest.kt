package com.pocketstudio.app.tuto

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import com.pocketstudio.model.ProjectInfo
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * TUTOA-61 (rest): « Quand je lance un tuto alors que d'autres sont en cours, le message nomme le bon projet (tous
 * ceux en cours, pas seulement le premier). » The toast says `line(underWay(..).first())`: it names every song.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class T01UnderWayAllTest {
    @get:Rule
    val compose = createComposeRule()

    private fun info(id: String, name: String) = ProjectInfo(id, name, 1_000L, 132.0, 4, 1, false)

    private val projects = listOf(info("a", "techno 132 bpm"), info("b", "mon disco"), info("c", "sans tuto"))
    private val courses = mapOf("a" to TutoProgress("house", TutoLevel.Facile), "b" to TutoProgress("disco", TutoLevel.Pro))

    @Test
    fun theToastNamesEveryProjectWithACourse() {
        val found = TutoResume.underWay(projects, courses::get)
        assertEquals(listOf("a", "b"), found.map { it.projectId })
        val toast = TutoResume.line(found.first())
        assertTrue(toast, "techno 132 bpm" in toast && "House" in toast)
        assertTrue(toast, "mon disco" in toast && "Disco" in toast)
        assertTrue(toast, "sans tuto" !in toast)
        // A toast shows two lines at most: several courses go in one sentence, never one line each.
        assertTrue(toast, '\n' !in toast && toast.length < 120)
    }

    @Test
    fun theChooserSaysEachProjectOnce() {
        val found = TutoResume.underWay(projects, courses::get)
        compose.setContent { PocketStudioTheme { TutoChooser(start = { _, _ -> }, close = {}, others = found) } }
        assertEquals(1, compose.onAllNodesWithText("techno 132 bpm", substring = true).fetchSemanticsNodes().size)
        assertEquals(1, compose.onAllNodesWithText("mon disco", substring = true).fetchSemanticsNodes().size)
    }
}
