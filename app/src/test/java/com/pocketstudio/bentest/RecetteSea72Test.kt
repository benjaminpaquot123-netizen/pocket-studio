package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.journey.ComposeRuleDriver
import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.journey.JourneyDriver
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.Project
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * V26-12 (SEA-72): « Quand le guide me dit de générer la ligne Acid, je vois sa carte avec le bouton nommé. » The
 * recipe lays a beat down first, then waits for the guide's « start.bassline » card and touches « guide_open_acid ».
 * Robolectric cannot follow « start_empty » (opening the new project rebuilds the activity, see
 * [RecetteVraieAppliTest.HORS_ROBOLECTRIC]), so the harness opens the empty simple song and the robot plays the rest of
 * the recipe, as written in [RecetteRobot.RECETTES], against the real screens.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "fr-rFR-w360dp-h780dp")
class RecetteSea72Test {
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

    /** The phone without an engine: nothing plays, nothing is exported. */
    private inner class Telephone(private val d: InAppDriver) : JourneyDriver by d, Sonde {
        override fun lire() = Sonde.Lecture(0, 0.2f, 0f, false, true, false)
        fun retour() {
            compose.activity.onBackPressedDispatcher.onBackPressed()
            compose.waitForIdle()
        }
    }

    /** What the recipe plays once its empty song is open (everything after « start_empty »). */
    private fun suite(recette: String): String {
        val ouvre = "tap=start_empty;"
        check(ouvre in recette) { "the recipe no longer opens an empty song: $recette" }
        return recette.substringAfter(ouvre)
    }

    /** Plays [recette]'s rest on an empty simple song; its light (« vert;… », « rouge;… »). */
    private fun jouer(recette: String): String {
        h.start(simple = true) { session.edit { Project(name = "À la main") } }
        val tel = Telephone(driver)
        val c = Carnet(tmp.newFile())
        val t10 = ScenariosTour10(
            Journey(tel), tel, c, ecran = driver::ecran, texte = driver::texte,
            auStudio = {}, auChoix = {}, jouer = { "joue" }, arreter = {},
            retour = { tel.retour() }, orienter = {}, deleguer = { _, g -> error("no gesture here: $g") },
            echellePolice = { 1f }, largeurDp = { 360 }, langue = { "fr" },
            textes = driver::textes, bornes = driver::bornes, coche = driver::coche, saisir = driver::saisir,
        )
        val step = RecetteRobot.scenarioId("SEA-72")
        driver.deadlineMs = System.currentTimeMillis() + RecetteRobot.maxMs(recette)
        val err = runCatching { t10.jouerRecette(step, suite(recette)) }.exceptionOrNull()
        val feu = c.lines().lastOrNull { it.kind == Carnet.FEU && it.step == step }?.text
        return "$feu ${err ?: ""}".trim()
    }

    @Test
    fun theRecipeLaysABeatThenOpensTheAcidLineFromItsCard() {
        val feu = jouer(RecetteRobot.RECETTES.getValue("SEA-72"))
        assertTrue("SEA-72: $feu", feu.startsWith("vert"))
    }

    @Test
    fun withoutItsBeatTheGuideAsksForTheBeatFirst() {
        // The recipe before V26-12: straight to the guide on an empty song, whose first card is « start.beat ».
        val avant = "simple;choix;tap=launch_new;tap=start_empty;tapsi=guide_bar;vu=guide_card_start.bassline@3000;" +
            "pasvu=guide_card_status;tap=guide_open_acid;vu=acid_generate@3000;retour"
        val feu = jouer(avant)
        assertTrue("the old recipe should fail on an empty song: $feu", feu.startsWith("rouge") || feu.startsWith("gris"))
    }
}
