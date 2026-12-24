package com.pocketstudio.app.projects

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.library.QuickUi
import com.pocketstudio.app.settings.ProjectModes
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Lot T18-02, V2-015: « Je pars de zéro : avant que le morceau soit créé, son style est écrit à l'écran et je peux le changer. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class T1802EmptyStyleTest {
    @get:Rule
    val compose = createComposeRule()
    private val starters = listOf(ProjectStarter("Projet vide", "Tout est vierge.", "empty", StarterGroup.Empty))

    @Test
    fun theStyleIsReadBeforeTheTouchThatMakesTheSong() {
        var made: String? = "none"
        I18n.lang = Lang.FR
        // A mode chosen already: the touch makes the song at once, nothing is asked after it.
        ProjectModes.choose(RuntimeEnvironment.getApplication(), true)
        compose.setContent { PocketStudioTheme { NewProjectPage(starters, QuickUi(), ProjectsActions(createEmpty = { made = it }), close = {}) } }
        compose.onNodeWithTag("start_empty").performScrollTo()
        compose.waitForIdle()
        val style = compose.onNodeWithTag("start_empty_style").assertIsDisplayed()
        assertTrue("the style is under the button that makes the song",
            style.fetchSemanticsNode().boundsInRoot.bottom <= compose.onNodeWithTag("start_empty").fetchSemanticsNode().boundsInRoot.top)
        style.performClick()
        compose.onNodeWithTag("start_empty_style_techno").performScrollTo().performClick()
        compose.waitForIdle()
        assertTrue(style.fetchSemanticsNode().config[SemanticsProperties.Text].any { "Techno" in it.text })
        assertEquals("nothing made yet", "none", made)
        compose.onNodeWithTag("start_empty").performClick()
        compose.waitForIdle()
        assertEquals("techno", made)
    }
}
