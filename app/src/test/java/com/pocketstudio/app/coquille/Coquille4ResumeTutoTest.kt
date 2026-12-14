package com.pocketstudio.app.coquille

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot COQUILLE-4, SEA-76: « Quand j'ai un tuto en cours, la carte de l'accueil « Reprendre le tuto · Chapitre N/M » me
 * ramène directement à ce chapitre, dans mon projet. » The card took the user to « J'apprends » (its choices) instead.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class Coquille4ResumeTutoTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun back() = h.finish()

    @Test
    fun theHomesResumeCardOpensTheCourseInItsProject() {
        val id = "coquille4-tuto-" + System.nanoTime()
        val tuto = h.app.getSharedPreferences("tuto", 0)
        tuto.edit().clear().commit()
        // A course under way, folded away (« Quitter le tuto »): the home offers it.
        tuto.edit().putString(id, TutoProgress("techno", TutoLevel.Facile, active = false).encode()).commit()
        h.start(launchChoice = true, projectId = id)
        h.awaitTag("launch_tuto_resume")
        shell.tap("launch_tuto_resume")
        assertTrue("the course shows again, in its project", shell.reached(10_000) { shell.has("tuto_panel") })
        assertFalse("no « Simple ou Pro ? » on the way", shell.has("mode_step") || shell.has("mode_card_simple"))
        assertFalse("the home screen gone", shell.has("launch_page"))
        assertTrue("still the course's project", h.vm.projectId == id)
    }
}
