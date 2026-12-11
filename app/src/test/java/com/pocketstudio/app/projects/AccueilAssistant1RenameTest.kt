package com.pocketstudio.app.projects

import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.ProjectInfo
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot ACCUEIL-ASSISTANT-1, DIALOG-43 (« Quand j'ouvre « Renommer » depuis Mes projets, je peux taper le nom tout de
 * suite. »): the name field takes the focus (and the keyboard) as the dialog opens, no extra touch on it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port")
class AccueilAssistant1RenameTest {
    @get:Rule
    val compose = createComposeRule()

    @Before
    fun fr() { I18n.lang = Lang.FR }

    @Test
    fun renameFromMyProjectsTypesAtOnce() {
        val p = ProjectInfo("p-1", "Nuit trap", 1_800_000_000_000L, 140.0, 16, 2, false)
        compose.setContent { PocketStudioTheme { ProjectsScreen(ProjectsUi(projects = listOf(p), loading = false), "p-0", emptyList(), ProjectsActions()) } }
        compose.waitForIdle()
        compose.onNodeWithTag("project_menu_p-1").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Renommer").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("project_name_field").assertIsFocused()
    }
}
