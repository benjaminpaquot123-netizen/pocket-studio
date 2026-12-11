package com.pocketstudio.app.projects

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.settings.ProjectModes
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
import org.robolectric.annotation.GraphicsMode

/**
 * Lot ACCUEIL-1, SEA-77 (« Quand je touche « un style en une touche », le morceau se crée et joue sans quatre écrans de
 * choix »): « Nouveau morceau » opens on the styles, in view at a large font; one touch makes the song (it then plays
 * on opening, AppRoot's quickStyle), with no screen of choices in between once the mode is known.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
class Accueil1OneTouchTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: android.content.Context get() = ApplicationProvider.getApplicationContext()

    @Before
    fun fresh() {
        I18n.lang = Lang.FR
        app.getSharedPreferences("project_modes", 0).edit().clear().commit()
    }

    @Test
    fun oneTouchOnAStyleMakesTheSong() {
        ProjectModes.choose(app, true)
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
        val chip = compose.onAllNodesWithTag("one_touch_techno", useUnmergedTree = true).fetchSemanticsNodes().first()
        val frame = compose.onAllNodesWithTag("new_project_list", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
        assertTrue("« Techno » in view as the page opens", chip.boundsInRoot.top >= frame.top - 1f && chip.boundsInRoot.bottom <= frame.bottom + 1f)
        compose.onNodeWithTag("one_touch_techno").performClick()
        compose.waitForIdle()
        assertEquals("one touch, the song", listOf("techno"), made)
        assertTrue("no screen of choices", compose.onAllNodesWithTag("mode_step").fetchSemanticsNodes().isEmpty())
    }
}
