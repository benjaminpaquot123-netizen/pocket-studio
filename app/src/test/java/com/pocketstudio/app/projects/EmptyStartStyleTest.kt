package com.pocketstudio.app.projects

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.library.QuickUi
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot UI-RESTES, CS-G2 (second half, tour 13 compo simple: « Partir de zéro » made a project without a style, its
 * level target and tempo left to chance): the empty start offers a style, chosen before the touch, and the project
 * made has it. Without a choice it stays as before (no style, one touch).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp-port-hdpi")
class EmptyStartStyleTest {
    @get:Rule
    val compose = createComposeRule()

    private val starters = listOf(ProjectStarter("Projet vide", "Tout est vierge.", "empty", StarterGroup.Empty))

    private fun start(made: (String?) -> Unit) {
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
    fun theEmptyStartOffersAStyle() {
        var made: String? = "none"
        start { made = it }
        compose.onNodeWithTag("start_empty_style").performScrollTo().performClick()
        compose.onNodeWithTag("start_empty_style_retro_techno").performClick()
        touchEmptyAndMode()
        assertEquals("retro_techno", made)
    }

    @Test
    fun withoutAChoiceTheProjectHasNoStyle() {
        var made: String? = "none"
        start { made = it }
        touchEmptyAndMode()
        assertEquals(null, made)
    }
}
