package com.pocketstudio.app.onboarding

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.StarterWizard
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot P-26, V2-015: « Avant de créer un morceau vide depuis l'accueil, je vois son style et je peux le changer. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp")
class P26EmptyStyleTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun tap(tag: String) {
        val node = compose.onNodeWithTag(tag)
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
        compose.waitForIdle()
    }

    private fun has(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    /** The project the app opens next (opening rebuilds the activity, which the harness does not follow). */
    private fun opened(first: String): com.pocketstudio.model.Project? {
        val end = System.currentTimeMillis() + 10_000
        while (CurrentProject.get(h.app) == first && System.currentTimeMillis() < end) {
            Thread.sleep(50)
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            compose.waitForIdle()
        }
        val id = CurrentProject.get(h.app)
        return if (id == first) null else ProjectStore(java.io.File(h.app.filesDir, "projects")).load(id)
    }

    private fun atTheWelcome(way: String) {
        h.start(simple = true, firstLaunch = true)
        h.awaitTag(way)
        tap(way)
    }

    @Test
    fun theWelcomesEmptySongTakesTheStyleChosen() {
        atTheWelcome("welcome_empty")
        val first = CurrentProject.get(h.app)
        compose.onNodeWithTag("start_empty_style").assertIsDisplayed()
        tap("start_empty_style")
        tap("start_empty_style_retro_techno")
        tap("mode_card_simple")
        val made = opened(first)
        assertTrue("a new song", made != null)
        val style = StarterWizard.style("retro_techno")!!
        assertEquals(style.id, made!!.style)
        assertEquals(style.bpm, made.tempoBpm, 0.0)
    }
}
