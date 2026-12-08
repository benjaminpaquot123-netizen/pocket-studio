package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.ui.partName
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.switchScene
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast

/**
 * Lot C07 (coquille AppRoot), on a phone.
 * CMA-80: « Quand je fais Retour depuis Réglages, je reviens sur l'écran d'où je venais. »
 * DIALOG-46 (garde): « … la musique ne s'arrête pas sans le dire » (the system's Retour of « Mes projets »).
 * CMA-58 (garde): « Quand je touche « Aller au Build-up », l'en-tête montre le Build-up. »
 * LP-33: « Quand je reviens vers Pad Live, je retrouve Pad Live, pas le studio. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class C07CoquilleBackTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @Before
    fun quiet() = ShadowToast.reset()

    @After
    fun end() = h.finish()

    private fun back() {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        shell.idle(300)
    }

    private fun home() = shell.has("launch_page") || shell.has("launch")

    /** CMA-80: Mix › Plus › Réglages, then Retour twice: the Plus list, then the Mix, never the home screen. */
    @Test
    fun cma80_backFromSettingsLeadsWhereItCameFrom() {
        h.start(simple = false)
        shell.tap("tab_Mix")
        shell.tap("tab_Plus")
        shell.tap("tool_Reglages")
        assertTrue("Réglages open", shell.reached(5_000) { shell.has("settings") })
        back()
        assertFalse("Retour from Réglages left them on screen", shell.has("settings"))
        assertFalse("Retour from Réglages went to the home screen", home())
        assertTrue("Retour from Réglages: the Plus list it came from", shell.has("tool_Reglages"))
        back()
        assertFalse("Retour from Plus went to the home screen, not the Mix it came from", home())
        compose.onNodeWithTag("tab_Mix").assertIsSelected()
    }

    /** DIALOG-46 (garde): the music playing, « Mes projets » from the song's top bar, the system's Retour: never silent. */
    @Test
    fun dialog46_retourFromMyProjectsNeverStopsTheMusicSilently() {
        h.start(simple = false)
        compose.runOnUiThread { h.vm.togglePlay() }
        shell.idle(100)
        assertTrue("the song plays", h.vm.transport.value.playing)
        shell.tap("top_projects")
        h.awaitTag("projects_back")
        back()
        shell.reached(3_000) { !h.vm.transport.value.playing || !shell.has("projects") }
        shell.idle(300)
        if (!h.vm.transport.value.playing) {
            shell.reached(3_000) { ShadowToast.getTextOfLatestToast() != null }
            val said = ShadowToast.getTextOfLatestToast()
            assertTrue("the music stopped and nothing said so (« $said »)", said != null && said.contains(tr("Arrêté")))
        }
    }

    private fun said(): String = listOf("top_position", "top_position_bar").joinToString(" ") { tag ->
        compose.onAllNodesWithTag(tag, useUnmergedTree = tag != "top_position").fetchSemanticsNodes()
            .flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }.joinToString(" ") { it.text }
    }

    /** CMA-58 (garde): on the Mix, the song playing on the Drop; the tuto's « Aller dans la partie » pauses, then shows the part. */
    @Test
    fun cma58_theTutosGoToPartIsNamedUpTop() {
        h.start(simple = false)
        shell.tap("tab_Mix")
        compose.runOnUiThread { h.vm.tutoEdit { switchScene(2) } }
        shell.idle(200)
        compose.runOnUiThread { h.vm.togglePlay() }
        shell.idle(300)
        assertTrue("the song plays", h.vm.transport.value.playing)
        // TutoController.fulfilNeed: the music paused, then the part shown.
        compose.runOnUiThread { if (h.vm.transport.value.playing) h.vm.togglePlay(); h.vm.tutoEdit { switchScene(1) } }
        shell.idle(400)
        val p = h.vm.project.value
        val name = partName(p, 1)
        val text = said()
        assertTrue("the top indicator names « $name »: « $text »", name in text)
    }

    /** LP-33: Pad Live › Plus › Briques (the Live page), then Retour: Pad Live again, not the studio's screens. */
    @Test
    fun lp33_backFromBriquesComesBackToPadLive() {
        h.start(simple = false, launchChoice = true, build = { session.edit { com.pocketstudio.model.PadLive.newProject() } })
        h.awaitTag("launch_continue")
        shell.tap("launch_continue")
        h.awaitTag("padlive_play")
        shell.tap("padlive_more")
        shell.tap("padlive_live")
        assertTrue("the Live page open", shell.reached(5_000) { shell.has("live_screen") })
        back()
        assertTrue("Retour from Briques: Pad Live again", shell.reached(5_000) { shell.has("padlive_play") })
        assertFalse("Retour from Briques left the Live page on screen", shell.has("live_screen"))
    }
}
