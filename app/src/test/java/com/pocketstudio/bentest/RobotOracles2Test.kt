package com.pocketstudio.bentest

import android.view.inspector.WindowInspector
import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.pocketstudio.app.journey.ComposeRuleDriver
import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.journey.JourneyDriver
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.songWithTracks
import com.pocketstudio.app.rhythm.RhythmViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Lot tour-9 robot-oracles-2-1216: a robot scenario fails only when the app is at fault.
 * RO1: the robot's « retour » closes an open dialog as the phone's Back key does.
 * RO2: C11 reaches « ▶ le morceau » by the button a person sees (the thumbs' bar), not the hidden top_song.
 * RO3: every Pad Live opening of ScenariosV19 and RecetteRobot waits for the same « ready » mark as Tour 10.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "fr-rFR-w360dp-h780dp")
class RobotOracles2Test {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val tmp = TemporaryFolder()

    private val h = AppHarness(compose)

    private val here = object : MainThread {
        override fun <T> run(block: () -> T): T = block()
        override fun pause(ms: Long) {
            runCatching { compose.mainClock.advanceTimeBy(ms) }
            ComposeRuleDriver(compose).idle(minOf(ms, 200L))
        }
    }
    private val driver = InAppDriver(here)

    @After
    fun back() = h.finish()

    private fun retour() {
        RetourTelephone.appuyer(compose.activity, WindowInspector.getGlobalWindowViews())
        compose.waitForIdle()
    }

    /** The phone: real screens through the in-app driver, its « retour » the robot's own; the engine made up from the ▶ touched. */
    private inner class Telephone(private val d: InAppDriver) : JourneyDriver by d, Sonde, Appli {
        var playing = false
        /** A part looping: « ▶ le morceau » then restarts the song from its start (toggleWholeSong), it does not stop. */
        var partie = false
        override fun click(tag: String) {
            if (tag in setOf("thumb_play", "top_song")) { playing = partie || !playing; partie = false }
            if (tag in setOf("live_play", "padlive_play")) playing = !playing
            if (tag.startsWith("part_play_") || tag.startsWith("song_section_play_")) { playing = true; partie = true }
            if (tag in setOf("thumb_stop", "top_stop", "live_stop_all")) { playing = false; partie = false }
            d.click(tag)
        }
        override fun lire() = Sonde.Lecture(0, 0.2f, if (playing) 0.5f else 0f, false, true, playing, cpuWorst = 0.3f, gapWorst = 1f)
        override fun ouvrirStudio() = Unit
        override fun export() = Appli.ExportVu(false, emptyList(), null)
        override fun capture(file: File) = false
        override fun demander(question: String, maxMs: Long): Boolean? = null
        override fun retour() = this@RobotOracles2Test.retour()
        override fun projetId(): String? = h.vm.projectId
        override fun projets(): Map<String, ProjetVu.Disque> = emptyMap()
        override fun projet(): ProjetVu = ProjetVu(h.vm.projectId, h.vm.project.value.name, h.vm.project.value.song.size, emptyList(), null)
    }

    private fun joue(step: String, chant: RhythmViewModel.() -> Unit = { songWithTracks() }) {
        h.start(build = chant)
        val t = Telephone(driver)
        val carnet = Carnet(tmp.newFile())
        val s = Scenarios(
            Journey(t), t, t, carnet, tmp.newFolder(), ecran = driver::ecran, saisir = driver::saisir, regler = driver::regler,
            paquet = Scenarios.TOUS, enHaut = driver::enHaut, texte = driver::texte, taillePolice = driver::taillePolice,
            textes = driver::textes, bornes = driver::bornes, coche = driver::coche,
            ecouteMs = 1_000, decrochagesMs = 1_000, sauvegardeMs = 20_000, liveMs = 5_000, liveEcouteMs = 1_000, effetEcouteMs = 1_000, styleEcouteMs = 1_000, courtMs = 1_000,
        )
        val etape = s.etapes().single { it.name == step }
        driver.deadlineMs = System.currentTimeMillis() + etape.maxMs
        val err = runCatching { etape.work(driver.deadlineMs) }.exceptionOrNull()
        val feu = carnet.lines().lastOrNull { it.kind == Carnet.FEU && it.step == step }?.text
        val notes = carnet.lines().filter { it.step == step && it.kind != Carnet.FEU }.takeLast(3).joinToString(" | ") { it.text.take(200) }
        // A plain scenario writes no light when it passes: no error and no light is its green.
        assertTrue("$step: $feu ${err ?: ""} — $notes", (feu ?: if (err == null) "vert" else "rouge").startsWith("vert"))
    }

    private fun geste(id: String) = Scenarios.liste(Scenarios.TOUS).single { it.id == id }.geste.orEmpty()

    // RO1: the robot's « retour » on a screen with a dialog closes it, as the phone's Back key does.
    @Test
    fun retourClosesAnOpenDialog() {
        compose.setContent {
            var open by remember { mutableStateOf(true) }
            Text("fond")
            if (open) Dialog(onDismissRequest = { open = false }) { Text("dialogue", Modifier.testTag("ro1_dialog")) }
        }
        compose.waitForIdle()
        assertEquals(1, compose.onAllNodesWithTag("ro1_dialog").fetchSemanticsNodes().size)
        retour()
        assertEquals("the dialog is still there after « retour »", 0, compose.onAllNodesWithTag("ro1_dialog").fetchSemanticsNodes().size)
    }

    // A non-focusable popup over the dialog (a hint, the tutorial's ticked toast) never takes the phone's Back.
    @Test
    fun retourClosesTheDialogUnderANonFocusablePopup() {
        compose.setContent {
            var open by remember { mutableStateOf(true) }
            if (open) Dialog(onDismissRequest = { open = false }) {
                Text("dialogue", Modifier.testTag("ro1_dialog"))
                Popup(properties = PopupProperties(focusable = false)) { Text("astuce", Modifier.testTag("ro1_hint")) }
            }
        }
        compose.waitForIdle()
        assertEquals(1, compose.onAllNodesWithTag("ro1_hint").fetchSemanticsNodes().size)
        retour()
        assertEquals("the dialog is still there after « retour »", 0, compose.onAllNodesWithTag("ro1_dialog").fetchSemanticsNodes().size)
    }

    @Test
    fun tutoRetourClosesTheTutorialsChooser() = joue("t10_motive_tuto_retour")

    @Test
    fun tutoSimpleClosesTheTutorialsChooser() = joue("t10_moyen_tuto_simple")

    // RO2: C11 plays the whole song by the button a person sees.
    @Test
    fun c11ReachesTheSongPlayAPersonSees() {
        val g = geste("v16_fix_c11")
        assertTrue("C11 touches top_song (hidden under the thumbs' bar): $g", "tap=top_song" !in g.split(';'))
        joue("v16_fix_c11")
    }

    @Test
    fun c11OnGroupedSections() = joue("v16_fix_c11") { songWithTracks(); duplicateSongPart(0) }

    // RO3: every Pad Live opening waits for the same ready mark as Tour 10's scenarios.
    @Test
    fun padLiveOpeningsWaitForReady() {
        val recettes = ScenariosV19.CONTROLES.map { it.id to it.geste.orEmpty() } + RecetteRobot.RECETTES.toList()
        val ouvertures = recettes.filter { "tap=launch_padlive" in it.second }
        assertTrue("no Pad Live opening found", ouvertures.size >= 4)
        val fautes = ouvertures.filter { (_, g) ->
            g.split("tap=launch_padlive").drop(1).any { !it.startsWith(";" + ScenariosTour10.PADLIVE_PRET) }
        }
        assertTrue("Pad Live touched before its ready mark: ${fautes.map { it.first }}", fautes.isEmpty())
    }
}
