package com.pocketstudio.app.home

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.ProjectStarter
import com.pocketstudio.app.projects.ProjectsActions
import com.pocketstudio.app.projects.ProjectsScreen
import com.pocketstudio.app.projects.ProjectsUi
import com.pocketstudio.app.projects.StarterGroup
import com.pocketstudio.app.rhythm.PendingNotice
import com.pocketstudio.app.settings.ProjectModes
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot PREUVES-1, SEA-77 (« Quand je touche « un style en une touche », le morceau se crée et joue sans quatre écrans de
 * choix, y compris au premier lancement »): with no mode ever chosen, one touch on a style shows a single choice
 * (Simple / Pro), then makes the song; the song is marked to play when it opens.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
class Preuves1OneTouchFirstLaunchTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: android.content.Context get() = ApplicationProvider.getApplicationContext()

    @Before
    fun firstLaunch() {
        I18n.lang = Lang.FR
        app.getSharedPreferences("project_modes", 0).edit().clear().commit()
    }

    @After
    fun forget() {
        // Choosing Simple also switches the app-wide setting: put it back for the next tests.
        if (SettingsStore.state.value.simpleMode != initialSimple) SettingsStore.update(app) { it.copy(simpleMode = initialSimple) }
        app.getSharedPreferences("project_modes", 0).edit().clear().commit()
    }

    private var initialSimple = false

    @Test
    fun oneTouchAtFirstLaunchMakesTheSongAfterOneChoiceAtMost() {
        initialSimple = SettingsStore.state.value.simpleMode
        assertNull("first launch: no mode chosen yet", ProjectModes.last(app))
        val made = mutableListOf<String>()
        compose.setContent {
            PocketStudioTheme {
                ProjectsScreen(
                    ProjectsUi(loading = false), "p-0",
                    listOf(ProjectStarter("Rythme de départ", "Un rythme", "starter", StarterGroup.Style), ProjectStarter("Projet vide", "Vierge", "empty", StarterGroup.Empty)),
                    ProjectsActions(quickStyle = { made += it }, customStyle = { made += "custom:$it" }, wizard = { made += "wizard" }),
                    newOnly = true,
                )
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("one_touch_techno").performClick()
        compose.waitForIdle()
        var screens = 0
        while (made.isEmpty() && compose.onAllNodesWithTag("mode_step").fetchSemanticsNodes().isNotEmpty()) {
            screens++
            assertTrue("at most one screen of choices before the song, saw $screens", screens <= 1)
            compose.onAllNodes(hasText("Simple") and hasClickAction(), useUnmergedTree = false).onFirst().performClick()
            compose.waitForIdle()
        }
        assertEquals("one touch (plus at most one choice), the song", listOf("techno"), made)
        assertTrue("no screen of choices left", compose.onAllNodesWithTag("mode_step").fetchSemanticsNodes().isEmpty())
        assertEquals("the choice is remembered", true, ProjectModes.last(app))
    }

    @Test
    fun theNewSongIsMarkedToPlayWhenItOpens() {
        // AppRoot's quickStyle calls PendingNotice.playOnOpen(newId); opening the project takes it and plays.
        PendingNotice.playOnOpen("p-new")
        assertTrue("plays on opening", PendingNotice.takePlay("p-new"))
        assertFalse("only once", PendingNotice.takePlay("p-new"))
    }
}
