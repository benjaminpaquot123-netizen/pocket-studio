package com.pocketstudio.app.projects

import android.os.Looper
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import com.pocketstudio.app.library.QuickUi
import com.pocketstudio.app.settings.ProjectModes
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Lot T18-02, V1-083: « le nom proposé est nouveau, pas celui du précédent » when the page opens before the songs are
 * read: « Mon projet 1 », the name of the song before, stayed written in.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class T1802LateListTest {
    @get:Rule
    val compose = createComposeRule()
    private val starters = listOf(ProjectStarter("Projet vide", "Tout est vierge.", "empty", StarterGroup.Empty))
    private var made = false

    @Before
    fun page() {
        I18n.lang = Lang.FR
        NewProjectName.take()
        NewProjectName.suggested = "Mon projet 1"
        ProjectModes.choose(RuntimeEnvironment.getApplication(), true)
        compose.setContent { PocketStudioTheme { NewProjectPage(starters, QuickUi(), ProjectsActions(createEmpty = { made = true }), close = {}) } }
        compose.waitForIdle()
    }

    @After
    fun plain() { NewProjectName.take(); NewProjectName.suggested = "Mon projet 1" }

    private fun listRead() {
        NewProjectName.suggested = "Mon projet 3"
        repeat(10) { compose.mainClock.advanceTimeBy(200); compose.waitForIdle() }
    }

    private fun line(name: String) = compose.onNodeWithTag("new_project_name").assertTextContains("« $name »", substring = true)

    @Test
    fun theNameFollowsTheListReadAfterThePage() {
        line("Mon projet 1")
        listRead()
        line("Mon projet 3")
        // Left as written in: the song still takes the first free name, or its style's.
        compose.onNodeWithTag("start_empty").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(true, made)
        assertEquals(null, NewProjectName.take())
    }

    /** The control: a name typed stays. */
    @Test
    fun aNameTypedStays() {
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("new_project_name").performScrollTo().performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
        repeat(5) { compose.mainClock.advanceTimeBy(200); shadowOf(Looper.getMainLooper()).idle() }
        compose.onNodeWithTag("new_project_name_field").performTextReplacement("Nuit blanche")
        compose.onNodeWithTag("new_project_name_ok").performClick()
        compose.mainClock.advanceTimeBy(1_000)
        compose.mainClock.autoAdvance = true
        listRead()
        compose.onNodeWithTag("new_project_name").assertTextContains("Nuit blanche", substring = true)
    }
}
