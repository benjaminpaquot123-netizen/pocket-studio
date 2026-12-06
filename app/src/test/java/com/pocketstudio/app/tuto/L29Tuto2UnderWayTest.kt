package com.pocketstudio.app.tuto

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import com.pocketstudio.model.i18n.tr
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.ProjectsActions
import com.pocketstudio.app.projects.ProjectsScreen
import com.pocketstudio.app.projects.ProjectsUi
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
 * TUTOA-61: « Quand je lance un tuto alors qu'un autre est en cours, l'appli me prévient et me dit quel
 * projet a un tuto. » (seat: « techno 132 bpm » held a House course, lost from sight).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class L29Tuto2UnderWayTest {
    @get:Rule
    val compose = createComposeRule()

    private fun info(id: String, name: String) = ProjectInfo(id, name, 1_000L, 132.0, 4, 1, false)

    @Test
    fun theCoursesUnderWayAreFoundWithTheirProject() {
        val house = TutoProgress("house", TutoLevel.Facile)
        val done = TutoProgress("techno", TutoLevel.Facile, done = com.pocketstudio.model.tuto.TutoCourse.of("techno")!!
            .chaptersFor(TutoLevel.Facile).flatMap { it.steps }.map { it.id }.toSet())
        val found = TutoResume.underWay(listOf(info("a", "techno 132 bpm"), info("b", "fini"), info("c", "sans tuto")), mapOf("a" to house, "b" to done)::get)
        assertEquals(listOf("a"), found.map { it.projectId })
        val line = TutoResume.line(found.single())
        assertTrue(line, "techno 132 bpm" in line && "House" in line && "Facile" in line)
    }

    @Test
    fun theChooserSaysWhichProjectHoldsACourse() {
        val u = TutoResume.UnderWay("a", "techno 132 bpm", TutoProgress("house", TutoLevel.Facile))
        compose.setContent { PocketStudioTheme { TutoChooser(start = { _, _ -> }, close = {}, others = listOf(u)) } }
        compose.onNodeWithTag("tuto_under_way").assertIsDisplayed()
        compose.onNodeWithText(TutoResume.line(u), substring = true).assertIsDisplayed()
    }

    @Test
    fun myProjectsMarkTheProjectWithACourse() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        PrefsTutoStore(app).save("a", TutoProgress("house", TutoLevel.Facile))
        compose.setContent {
            PocketStudioTheme { ProjectsScreen(ProjectsUi(projects = listOf(info("a", "techno 132 bpm"), info("c", "sans tuto")), loading = false), "c", emptyList(), ProjectsActions()) }
        }
        compose.onNodeWithTag("project_tuto_a", useUnmergedTree = true).assertIsDisplayed().assertTextEquals(tr(TutoResume.UNDER_WAY_TAG))
        assertEquals(0, compose.onAllNodes(androidx.compose.ui.test.hasTestTag("project_tuto_c")).fetchSemanticsNodes().size)
    }
}
