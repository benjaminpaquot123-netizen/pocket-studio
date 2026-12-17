package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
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

    @Test
    fun theHomeHasOneRemixButton() {
        var started = 0
        compose.setContent { BenTestScreen(Robot.Etat(), emptyList(), BenTestActions(startRemix = { started++ })) }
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
            val n = ops(s).count { it.substringBefore('=') in gestures }
            // The « Remix MP3 » series first goes to its mode and back home to reopen: its own bounds (ScenariosRemixMp3Test).
            assertTrue("${s.id}: $n gestes", n in (if (s in ScenariosRemixMp3.LISTE) 3..16 else 3..8))
            for (op in ops(s)) assertTrue("${s.id}: $op", op.substringBefore('=') in ScenariosTour10.OPS)
        }
    }

    /**
     * REMIX-IMPORT (Benjamin, 2026-12-17: he reached scenario 12 without ever being asked to import): the very first
     * step asks to bring both example MP3s through the app's Remix screen and to let them split, and waits as long as
     * it takes; no later step asks to import again (the refonte then has music).
     */
    @Test
    fun theFirstStepBringsTheSongsAndNoLaterOneAsksAgain() {
        val first = ScenariosRemix.LISTE.first()
        assertEquals("remix_importer", first.id)
        assertTrue(first.label, first.label.startsWith("Apporte"))
        for (n in listOf("remix-exemple-1.mp3", "remix-exemple-2.mp3")) assertTrue("$n: ${first.label}", n in first.label)
        assertTrue(first.label, "Remix" in first.label && "sépar" in first.label)
        val wait = ops(first).single { it.startsWith("vu=remix_song_title@") }.substringAfter('@').toLong()
        assertTrue("attente $wait", wait >= 30 * 60_000L && first.maxMs >= wait + 60_000L)
        for (s in ScenariosRemix.LISTE.drop(1)) assertTrue(s.id, !Regex("[Ii]mporte|[Aa]pporte").containsMatchIn(s.label + s.geste))
    }

    @Test
    fun theButtonSaysToBringTheMp3sFirst() {
        compose.setContent { BenTestScreen(Robot.Etat(), emptyList(), BenTestActions()) }
        compose.onNodeWithTag("bentest_remix").performScrollTo()
        compose.onNodeWithText("Apporte d'abord tes 2 MP3", substring = true).assertExists()
    }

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

    /** No scenario replays a recipe the robot already has. */
    @Test
    fun noScenarioDuplicatesAnother() {
        val others = (Scenarios.TOUTES - ScenariosRemix.LISTE.toSet()).mapNotNull { it.geste?.substringAfter('|') }.toSet()
        val mine = ScenariosRemix.LISTE.map { it.geste.orEmpty().removePrefix(ScenariosRemix.PREFIXE) }
        assertEquals(mine.size, mine.toSet().size)
        for (r in mine) assertTrue(r, r !in others && r !in RecetteRobot.RECETTES.values)
    }
}
