package com.pocketstudio.app.projects

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.StarterWizard
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * L05, LOT-UI-RESTES-1: « Partir de zéro » with a style chosen opens a project that has that style and its tempo. The
 * whole app (AppRoot's own createEmpty), not the page with a lambda given by the test (EmptyStartStyleTest).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class EmptyStartMadeProjectTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun tap(tag: String) {
        val node = compose.onNodeWithTag(tag)
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
        compose.waitForIdle()
    }

    @Test
    fun theEmptyProjectHasTheChosenStyleAndItsTempo() {
        h.start(simple = false)
        val first = CurrentProject.get(h.app)
        tap("top_projects"); tap("project_new")
        tap("start_empty_style"); tap("start_empty_style_retro_techno")
        tap("start_empty")
        if (compose.onAllNodesWithTag("mode_card_simple").fetchSemanticsNodes().isNotEmpty()) tap("mode_card_simple")
        val style = checkNotNull(StarterWizard.style("retro_techno"))
        // Opening it rebuilds the activity (the harness does not follow, see LOT-AUDIT-2-4): the project the app now
        // opens is read where the app reads it, its id and its file.
        val end = System.currentTimeMillis() + 10_000
        while (CurrentProject.get(h.app) == first && System.currentTimeMillis() < end) {
            Thread.sleep(50)
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
        }
        val id = CurrentProject.get(h.app)
        assertNotEquals("« Partir de zéro » opened a new project", first, id)
        val made = checkNotNull(ProjectStore(java.io.File(h.app.filesDir, "projects")).load(id)) { "no project $id on disk" }
        assertEquals("the style chosen before « Partir de zéro »", style.id, made.style)
        assertEquals("the style's own tempo", style.bpm, made.tempoBpm, 0.0)
    }
}
