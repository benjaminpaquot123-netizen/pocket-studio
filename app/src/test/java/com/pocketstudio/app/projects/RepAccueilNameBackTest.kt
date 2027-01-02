package com.pocketstudio.app.projects

import androidx.activity.ComponentDialog
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import com.pocketstudio.app.library.QuickUi
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog

/** Lot REP-ACCUEIL: the window « Nom du morceau » (without native graphics, as NewProjectNameTest: its cursor blinks for ever). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp-port-hdpi")
class RepAccueilNameBackTest {
    @get:Rule
    val compose = createComposeRule()

    private val starters = listOf(ProjectStarter("Projet vide", "Tout est vierge.", "empty", StarterGroup.Empty))

    @Before
    fun clean() {
        NewProjectName.take()
        DemoShortcut.take()
        NewProjectName.suggested = "Mon projet 4"
    }

    private fun page() {
        compose.setContent { PocketStudioTheme { NewProjectPage(starters, QuickUi(), ProjectsActions(createEmpty = {}), close = {}) } }
        compose.waitForIdle()
    }

    /** The dialog's focused field blinks for ever: the clock is moved by hand while it is open. */
    private fun settle() = repeat(5) { compose.mainClock.advanceTimeBy(200); org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle() }

    private fun openName() {
        compose.onNodeWithTag("new_project_name").performSemanticsAction(SemanticsActions.OnClick)
        settle()
    }

    private fun typed(): String =
        compose.onNodeWithTag("new_project_name_field").fetchSemanticsNode().config[SemanticsProperties.EditableText].text

    /** T17-47: « Retour » while a name is typed closes the window, and the name is there when it opens again. */
    @Test
    fun theTypedNameIsStillThereAfterBack() {
        page()
        compose.mainClock.autoAdvance = false
        openName()
        compose.onNodeWithTag("new_project_name_field").performTextReplacement("Nuit blanche")
        settle()
        compose.runOnUiThread { (ShadowDialog.getLatestDialog() as ComponentDialog).onBackPressedDispatcher.onBackPressed() }
        settle()
        assertEquals("the window is still open", 0, compose.onAllNodesWithTag("new_project_name_field").fetchSemanticsNodes().size)
        openName()
        assertEquals("Nuit blanche", typed())
        // « Annuler » is a no: the next time, the name the song has.
        compose.onNodeWithText("Annuler").performSemanticsAction(SemanticsActions.OnClick)
        settle()
        openName()
        assertEquals("Mon projet 4", typed())
    }
}
