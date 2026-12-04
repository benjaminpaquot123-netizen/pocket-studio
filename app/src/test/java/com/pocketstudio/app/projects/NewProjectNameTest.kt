package com.pocketstudio.app.projects

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import com.pocketstudio.app.library.QuickUi
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot TUTO-ECRANS, P-g12 (a new song was always « Mon projet 3 », to rename afterwards in « Mes projets »): the
 * page asks for the new song's name, the next free one written in already (editable), and the song is made with the
 * name typed; left as it is, the catalog's own free name.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp-port-hdpi")
class NewProjectNameTest {
    @get:Rule
    val compose = createComposeRule()

    private val starters = listOf(ProjectStarter("Projet vide", "Tout est vierge.", "empty", StarterGroup.Empty))

    @Before
    fun clean() {
        NewProjectName.take()
        NewProjectName.suggested = "Mon projet 4"
    }

    private fun page(made: (String?) -> Unit) {
        I18n.lang = Lang.FR
        compose.setContent { PocketStudioTheme { NewProjectPage(starters, QuickUi(), ProjectsActions(createEmpty = made), close = {}) } }
    }

    private fun touchEmptyAndMode() {
        compose.onNodeWithTag("start_empty").performScrollTo().performClick()
        compose.waitForIdle()
        if (compose.onAllNodesWithTag("mode_card_simple").fetchSemanticsNodes().isNotEmpty()) compose.onNodeWithTag("mode_card_simple").performClick()
        compose.waitForIdle()
    }

    @Test
    fun theNewSongAsksForItsNameAndCarriesIt() {
        var made = false
        page { made = true }
        compose.onNodeWithTag("new_project_name").performScrollTo().assertTextContains("Mon projet 4", substring = true)
        // The dialog's focused field blinks its cursor for ever: the clock is moved by hand while it is open.
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("new_project_name").performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
        repeat(5) { compose.mainClock.advanceTimeBy(200); org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle() }
        compose.onNodeWithTag("new_project_name_field").performTextReplacement("Nuit blanche")
        compose.onNodeWithTag("new_project_name_ok").performClick()
        compose.mainClock.advanceTimeBy(1_000)
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.onNodeWithTag("new_project_name").assertTextContains("Nuit blanche", substring = true)
        touchEmptyAndMode()
        assertEquals(true, made)
        assertEquals("Nuit blanche", NewProjectName.take())
    }

    @Test
    fun theDefaultNameLeftAsItIsKeepsTheNextFreeOne() {
        var made = false
        page { made = true }
        touchEmptyAndMode()
        assertEquals(true, made)
        assertNull("the free name is the catalog's own (no seesaw)", NewProjectName.take())
    }

    @Test
    fun aNameIsTakenOnceAndABlankOneIsNone() {
        NewProjectName.ask("  Vieux nom  ")
        assertEquals("Vieux nom", NewProjectName.take())
        assertNull("taken once", NewProjectName.take())
        NewProjectName.ask("   ")
        assertNull("blank: the catalog's name", NewProjectName.take())
    }
}
