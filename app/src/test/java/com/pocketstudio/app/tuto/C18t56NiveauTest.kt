package com.pocketstudio.app.tuto

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** C18T-56, V1-116: the mode changed by hand, the tutorial shows the level that goes with it. */
@RunWith(RobolectricTestRunner::class)
class C18t56NiveauTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun end() {
        TutoTestHooks.kitOffer = true
        h.finish()
    }

    private fun level() = PrefsTutoStore(h.app).load(h.vm.projectId)?.level

    private fun open(simple: Boolean, level: TutoLevel) {
        TutoTestHooks.kitOffer = false
        val first = TutoCourse.of("trap")!!.chaptersFor(level).first().steps.first().id
        h.start(simple = simple, build = {
            session.edit { TutoTarget.of("trap")!!.blank() }
            PrefsTutoStore(h.app).save(projectId, TutoProgress("trap", level, current = first))
        })
        assertTrue("the tutorial is there", shell.reached(5_000) { shell.has("tuto_panel") || shell.has("tuto_do") || shell.has("tuto_folded_text") })
    }

    @Test
    fun passerEnSimpleMetLeTutoEnFacile() {
        open(simple = false, level = TutoLevel.Pro)
        shell.tap("top_mode")
        shell.tap("mode_card_simple")
        assertTrue(shell.reached(3_000) { SettingsStore.state.value.simpleMode })
        shell.reached(3_000) { level() == TutoLevel.Facile }
        assertEquals(TutoLevel.Facile, level())
    }

    @Test
    fun passerEnProMetLeTutoEnPro() {
        open(simple = true, level = TutoLevel.Facile)
        shell.tap("top_mode")
        shell.tap("mode_card_pro")
        assertTrue(shell.reached(3_000) { !SettingsStore.state.value.simpleMode })
        shell.reached(3_000) { level() == TutoLevel.Pro }
        assertEquals(TutoLevel.Pro, level())
    }

    /** A project opened with a level of its own keeps it: only the mode chosen by hand moves it. */
    @Test
    fun ouvrirUnProjetNeChangePasLeNiveau() {
        open(simple = false, level = TutoLevel.Facile)
        shell.idle(1_000)
        assertEquals(TutoLevel.Facile, level())
    }

    /** « Autres fichiers » passes by the full Mix to export: a way round, not a mode chosen: the course stays « Facile ». */
    @Test
    fun autresFichiersLaisseLeTutoEnFacile() {
        open(simple = true, level = TutoLevel.Facile)
        shell.tap(if (shell.has("tab_simple_Envoyer")) "tab_simple_Envoyer" else "tab_Envoyer")
        assertTrue("the share page", shell.reached(5_000) { shell.has("share_other") })
        if (shell.has("tuto_fold")) shell.tap("tuto_fold")
        // The action itself: the tutorial's panel lies over the bottom of the page.
        compose.onNodeWithTag("share_other").performSemanticsAction(SemanticsActions.OnClick)
        assertTrue("the full Mix", shell.reached(3_000) { !SettingsStore.state.value.simpleMode })
        shell.idle(1_500)
        assertEquals(TutoLevel.Facile, level())
    }
}
