package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Benjamin (2026-12-16): « ajoute une série de scénarios pour tester la refonte de remix ». One « Remix » button in the
 * test build's home (one button per function, no sub-menu) plays a series of guided scenarios over the Remix rework:
 * each in simple French, 3 to 8 gestures, an answer judged at a glance or by ear, every screen path real.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class ScenariosRemixTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val gestures = setOf("tap", "tapsi", "long", "unde", "retour", "jouer", "arreter", "saisir")
    private val tagged = setOf("tap", "tapsi", "long", "vu", "pasvu", "memo", "change", "egal", "coche", "pascoche", "pos", "fixe", "texte", "unde")

    private fun ops(s: Scenarios.Scenario) = s.geste.orEmpty().removePrefix(ScenariosRemix.PREFIXE).split(';').filter { it.isNotBlank() }

    /** The tags a recipe touches or reads (« texte:… » finds a word, not a tag). */
    private fun tags(op: String): List<String> {
        val name = op.substringBefore('=')
        if (name !in tagged || '=' !in op) return emptyList()
        val arg = op.substringAfter('=')
        return when (name) {
            "unde" -> arg.split(',')
            "texte" -> listOf(arg.substringBefore('~'))
            else -> listOf(arg.substringBefore('@'))
        }.filterNot { it.startsWith("texte:") }
    }

    /** REMIX-PRET: the run starts once both songs are prepared (without them: PreparerChansonsTest.theRemixRunWaitsForTheSongs). */
    @Test
    fun theHomeHasOneRemixButton() {
        var started = 0
        val deux = listOf("remix-exemple-1", "remix-exemple-2")
        compose.setContent { BenTestScreen(Robot.Etat(), emptyList(), BenTestActions(startRemix = { started++ }), chansonsRemix = deux) }
        compose.onNodeWithTag("bentest_remix").performScrollTo().performClick()
        assertEquals(1, started)
    }

    @Test
    fun theRemixScenariosAreAFullSeriesInTheRobotsPacks() {
        val liste = ScenariosRemix.LISTE
        val ids = liste.map { it.id }
        assertTrue("au moins 10 scénarios : ${ids.size}", ids.size >= 10)
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ScenariosRemix.PAQUET in Scenarios.PAQUETS)
        assertEquals(ids, Scenarios.liste(ScenariosRemix.PAQUET).map { it.id })
        val toutes = Scenarios.TOUTES.map { it.id }
        assertTrue(toutes.containsAll(ids))
        assertEquals(toutes.size, toutes.toSet().size)
        for (s in liste) {
            assertTrue(s.id, s.id.startsWith("remix_") && s.geste.orEmpty().startsWith(ScenariosRemix.PREFIXE))
            assertTrue("${s.id}: ses gestes", s.label.isNotBlank())
            assertTrue("${s.id}: sa réponse attendue", s.oracle.isNotBlank())
            // REMIX-PLANTAGE (4): « tapsi=import_go » confirms the sheet of « tapexpsans=use_… » (the robot puts the song in
            // the project itself when the reset left none): setup, not one of the scenario's gestures, as tapexpsans.
            // REMIX-BANC-V374: the same for quitting a tutorial left open, a notice or a cut screen ([ScenariosRemix.MISE_EN_PLACE]).
            val n = ops(s).count { it.substringBefore('=') in gestures && it !in ScenariosRemix.MISE_EN_PLACE }
            // The « Remix MP3 » series first goes to its mode and back home to reopen: its own bounds (ScenariosRemixMp3Test).
            assertTrue("${s.id}: $n gestes", n in (if (s in ScenariosRemixMp3.LISTE) 3..18 else 3..9))
            for (op in ops(s)) assertTrue("${s.id}: $op", op.substringBefore('=') in ScenariosTour10.OPS)
        }
    }

    // REMIX-PRET (2026-12-17) replaced theFirstStepBringsTheSongsAndNoLaterOneAsksAgain and theButtonSaysToBringTheMp3sFirst:
    // the songs are prepared once from the home's « Préparer mes 2 chansons » (PreparerChansonsTest).

    /** Every tag a scenario touches is one the app's screens carry (a literal, or a « prefix_$… » built one). */
    @Test
    fun everyScreenPathExistsInTheApp() {
        val code = File("src/main/java").walkTopDown().filter { it.extension == "kt" }.joinToString("\n") { it.readText() }
        val prefixes = Regex("\"([A-Za-z0-9_]+)\\$").findAll(code).map { it.groupValues[1] }.toSet()
        for (s in ScenariosRemix.LISTE) for (op in ops(s)) for (t in tags(op)) {
            // A menu's options: « ${tag}_$i » under a literal tag (cut_auto_1 is the second option of « cut_auto »).
            val option = Regex("(.+)_\\d+").matchEntire(t)?.groupValues?.get(1)?.let { "\"$it\"" in code && "\"\${tag}_\$i\"" in code } == true
            assertTrue("${s.id}: « $t » n'est sur aucun écran", "\"$t\"" in code || option || prefixes.any { t.startsWith(it) && t.length > it.length })
        }
    }

    /**
     * REMIX-PLANTAGE (5): on a phone the Live's « Pads » tab opens the pads on the whole screen (LiveScreen « choose »),
     * the pads card (live_pads, its « Plein écran ») is never shown there; « Mes bouts » only shows once the Structure
     * is up. Each recipe waits for the studio (launch_page gone), then for the tag it touches.
     */
    @Test
    fun thePadsAndPiecesStepsFollowThePhonesScreens() {
        val byId = ScenariosRemix.LISTE.associateBy { it.id }
        for (id in listOf("remix_pads_carte", "remix_pads_plein_ecran", "remix_mes_bouts")) {
            val o = ops(byId.getValue(id))
            // REMIX-FABLE-V376: the tidying comes first (a cut left open hides the studio's bars), then the studio.
            assertEquals(o.toString(), listOf("studio", "pasvu=launch_page@5000"), o.dropWhile { it in ScenariosRemix.MISE_EN_PLACE }.take(2))
            assertTrue(o.toString(), o.none { it == "tap=live_pads_fullscreen" || it.startsWith("vu=live_pads@") })
            val pads = o.indexOf("tap=live_tab_Pads")
            if (pads >= 0) assertTrue(o.toString(), o.getOrNull(pads + 1)?.startsWith("vu=live_pads_full@") == true)
            val pieces = o.indexOf("tap=my_pieces")
            if (pieces >= 0) assertTrue(o.toString(), o.getOrNull(pieces - 1)?.startsWith("vu=my_pieces@") == true)
        }
    }

    /** No scenario replays a recipe the robot already has. */
    @Test
    fun noScenarioDuplicatesAnother() {
        val others = (Scenarios.TOUTES - ScenariosRemix.LISTE.toSet()).mapNotNull { it.geste?.substringAfter('|') }.toSet()
        val mine = ScenariosRemix.LISTE.map { it.geste.orEmpty().removePrefix(ScenariosRemix.PREFIXE) }
        assertEquals(mine.size, mine.toSet().size)
        for (r in mine) assertTrue(r, r !in others && r !in RecetteRobot.RECETTES.values)
    }
}
