package com.pocketstudio.app.projects

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.library.QuickUi
import com.pocketstudio.app.settings.ProjectModes
import com.pocketstudio.model.ProjectInfo
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F25 (ACCUEIL 3): « Nouveau morceau » and « Mes projets », seen from the user.
 * DIALOG-31: a demo being listened to stops once the list is left for another way to start.
 * DIALOG-32: a second song does not ask « Simple ou Pro ? » again.
 * DIALOG-33: touching a demo opens it, not only its preview.
 * DIALOG-42: deleting a project from the list leaves « Mes projets » on screen, never the home.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp-port-hdpi")
class F25NewSongTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: android.content.Context get() = ApplicationProvider.getApplicationContext()
    private val made = mutableListOf<String>()
    private var stops = 0

    // Indices: 0 the starting beat, 1 the demo, 2 the empty project.
    private val starters = listOf(
        ProjectStarter("Rythme de départ", "Un rythme", "starter", StarterGroup.Style),
        ProjectStarter("Démo Techno", "Une démo", "demo_0", StarterGroup.Demo),
        ProjectStarter("Projet vide", "Vierge", "empty", StarterGroup.Empty),
    )

    private val actions = ProjectsActions(
        back = { made += "back" },
        create = { made += "create:$it" },
        wizard = { made += "wizard" },
        previewDemo = { made += "preview:$it" },
        stopDemo = { stops++ },
        delete = { made += "delete:${it.id}" },
    )

    @Before
    fun fresh() {
        I18n.lang = Lang.FR
        app.getSharedPreferences("project_modes", 0).edit().clear().commit()
    }

    private fun page(playing: Int? = null) {
        compose.setContent {
            PocketStudioTheme {
                ProjectsScreen(ProjectsUi(loading = false), "p-0", starters, actions, quick = QuickUi(demoPlaying = playing), newOnly = true)
            }
        }
        compose.waitForIdle()
    }

    private fun node(tag: String): SemanticsNode? =
        compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false).firstOrNull()

    private fun openOthers() {
        compose.onNodeWithTag("start_others").performScrollTo().performClick()
        compose.waitForIdle()
    }

    /** DIALOG-31 (« Quand j'écoute une démo puis quitte la liste, la démo s'arrête. »). */
    @Test
    fun aDemoStopsOnceTheListIsLeftForAnotherStart() {
        page(playing = 0)
        openOthers()
        compose.onNodeWithTag("starter_starter").performScrollTo().performClick()
        compose.waitForIdle()
        assertTrue("« Simple ou Pro ? » shown over the list", node("mode_step") != null)
        assertTrue("the demo still played over « Simple ou Pro ? »", stops > 0)
    }

    /** DIALOG-32 (« Quand je crée un deuxième morceau, l'appli ne me redemande pas « Simple ou Pro ? ». »). */
    @Test
    fun aSecondSongDoesNotAskTheModeAgain() {
        ProjectModes.choose(app, false)
        page()
        compose.onNodeWithTag("starter_wizard").performScrollTo().performClick()
        compose.waitForIdle()
        assertTrue("« Simple ou Pro ? » asked again", node("mode_step") == null)
        assertEquals(listOf("wizard"), made)
    }

    /** DIALOG-33 (« Quand je touche une démo dans « Nouveau morceau », elle s'ouvre (pas seulement l'écoute). »). */
    @Test
    fun touchingADemoOpensIt() {
        ProjectModes.choose(app, true)
        page()
        openOthers()
        compose.onNodeWithText("Démo Techno").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("the demo touched opens as a project", listOf("create:1"), made)
    }

    /** DIALOG-33: its ▶ still only plays it. */
    @Test
    fun theDemosPlayButtonOnlyPlaysIt() {
        ProjectModes.choose(app, true)
        page()
        openOthers()
        compose.onNodeWithTag("demo_play_0").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(listOf("preview:0"), made)
    }

    /** DIALOG-42 (« Quand je supprime un projet depuis mon projet, je reviens à un écran logique (Mes projets), pas à l'accueil. »). */
    @Test
    fun deletingAProjectStaysOnMyProjects() {
        val open = ProjectInfo("p-0", "Mon morceau", 1_800_000_000_000L, 120.0, 16, 1, false)
        val other = ProjectInfo("p-1", "Autre", 1_800_000_000_000L, 120.0, 16, 1, false)
        compose.setContent {
            PocketStudioTheme { ProjectsScreen(ProjectsUi(projects = listOf(open, other), loading = false), "p-0", starters, actions) }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("project_menu_p-0").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("project_delete_p-0").performClick()
        compose.waitForIdle()
        assertEquals("deleting went back to the home", listOf("delete:p-0"), made)
        assertTrue("« Mes projets » left", node("projects") != null)
    }
}
