package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.settings.ProjectModes
import com.pocketstudio.app.settings.SettingsStore
import org.junit.Assert.assertEquals
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot L17 COQUILLE: the app's shell (AppRoot, its spaces, its sheets), seen through the whole app. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class L17CoquilleTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun has(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    /** A touch on the first part's flag (the ruler's top band) of the app's own timeline opens that part's sheet. */
    private fun openFirstPartSheet() {
        assertTrue("the app opens on its timeline", has("timeline_ruler"))
        compose.onNodeWithTag("timeline_ruler").performTouchInput { click(androidx.compose.ui.geometry.Offset(12f, 6f)) }
        compose.waitForIdle()
        assertTrue("a touch on the first flag opens the part's sheet", has("part_sheet"))
    }

    /** LOT-SESSION-SYNTH-1: « Renommer une partie depuis la ligne du temps marche dans l'appli (pas seulement en test). » */
    @Test
    fun theAppsTimelineRenamesAPart() {
        h.start(simple = false)
        openFirstPartSheet()
        assertTrue("« Renommer » in the app's timeline part sheet (AppRoot passes renameScene)", has("part_rename_0"))
        // (The naming dialog holds a text field: under Robolectric it never goes idle; SessionSynthTimelineRenameTest draws it.)
    }

    /** RV-BACK: on a sheet that rises from the bottom, one Retour closes the sheet, nothing else. */
    @Test
    fun oneRetourClosesTheSheetOnly() {
        h.start(simple = false)
        openFirstPartSheet()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
        assertTrue("one Retour left the part sheet on screen", !has("part_sheet"))
        assertTrue("one Retour closed the sheet and also left the timeline", has("timeline_ruler"))
    }

    /**
     * REV-199: « Pas de course entre choix du mode et follow. » A mode shown that the open project's user did not choose
     * there (a start's choice landing before its new project opens) is never written into the open project.
     */
    @Test
    fun aModeNotChosenHereIsNotKeptByTheOpenProject() {
        h.start(simple = false, projectId = "l17-mode")
        compose.waitForIdle()
        assertEquals("the open project takes the mode it opens in", false, ProjectModes.of(h.app, "l17-mode"))
        compose.runOnUiThread { SettingsStore.update(h.app) { it.copy(simpleMode = true) } }
        compose.waitForIdle()
        assertEquals("a mode shown without a choice here rewrote the open project's mode", false, ProjectModes.of(h.app, "l17-mode"))
    }

    /** REV-199: the mode chosen with the top bar's chip is the open project's own, kept with it. */
    @Test
    fun theChipsChoiceIsKeptByTheOpenProject() {
        h.start(simple = false, projectId = "l17-chip")
        compose.waitForIdle()
        compose.onNodeWithTag("top_mode").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("mode_card_simple").performClick()
        compose.waitForIdle()
        assertEquals("the chip's choice is kept with the open project", true, ProjectModes.of(h.app, "l17-chip"))
    }

    /** REV-225: « En Pro sur un téléphone de 411 dp, ↶ ● ▶ restent sur une ligne en Sons comme en Structure et Mix. » */
    @Test
    fun theTopBarKeepsOneLineOnSons() {
        h.start(simple = false)
        for (tab in listOf("tab_Sons", "tab_Mix")) {
            compose.onNodeWithTag(tab).performClick()
            compose.waitForIdle()
            assertTrue("$tab: the project's name took a line of its own above ↶ ● ▶", !has("top_project_line"))
        }
    }
}
