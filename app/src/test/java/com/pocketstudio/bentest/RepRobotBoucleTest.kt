package com.pocketstudio.bentest

import androidx.compose.ui.geometry.Rect
import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.journey.JourneyDriver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * L-B2: « Découpe, « Boucle » : une boucle qu'on entend est verte ; une boucle qui tourne encore après le deuxième appui
 * est rouge. » The loop is a preview: the transport never runs (CutScreen, `play(it, loop = true)`).
 */
class RepRobotBoucleTest {
    @get:Rule
    val tmp = TemporaryFolder()

    /** [son]: the peak of the nth reading since the last tap, loop on or off. */
    private class Tel(val son: (Boolean, Int) -> Float) : JourneyDriver, Sonde {
        var boucle = false
        var n = 0
        override fun count(tag: String, merged: Boolean) = if (tag == "intro") 0 else 1
        override fun bounds(tag: String) = Rect(0f, 0f, 10f, 10f)
        override fun scrollTo(tag: String) = Unit
        override fun click(tag: String) { if (tag == "cut_loop") { boucle = !boucle; n = 0 } }
        override fun idle(ms: Long) { n += maxOf(1, (ms / 250).toInt()) }
        override fun tags(pattern: Regex) = emptyList<String>()
        override fun lire() = Sonde.Lecture(0, 0.2f, son(boucle, n), false, true, false, cpuWorst = 0.3f, gapWorst = 1f)
    }

    private fun ops(s: Scenarios.Scenario) = s.geste!!.substringAfter('|').split(';')
    private val boucles = ScenariosRemix.LISTE.filter { "tap=cut_loop" in ops(it) }

    /** Plays the recipe from its first « Boucle » to what follows the second one. */
    private fun jouer(s: Scenarios.Scenario, son: (Boolean, Int) -> Float): Pair<Feu?, String> {
        val o = ops(s)
        val bout = o.subList(o.indexOf("tap=cut_loop"), minOf(o.size, o.lastIndexOf("tap=cut_loop") + 2))
        val t = Tel(son)
        val c = Carnet(File(tmp.root, "c${System.nanoTime()}.tsv"))
        val joueur = ScenariosTour10(
            Journey(t), t, c, ecran = { emptyList() }, texte = { null },
            auStudio = {}, auChoix = {}, jouer = { "joue" }, arreter = {},
            retour = {}, orienter = {}, deleguer = { _, g -> "délégué $g" },
            echellePolice = { 1f }, largeurDp = { 360 }, langue = { "fr" }, attenteMs = 50,
        )
        runCatching { joueur.jouerRecette(s.id, bout.joinToString(";")) }
        val feu = c.lines().last { it.kind == Carnet.FEU }.text
        return Feu.of(feu.substringBefore(';')) to feu
    }

    @Test
    fun theLoopIsHeardAsAPreview() {
        assertEquals(listOf("remix_boucle", "remix_mp3_p_coupes_mesures"), boucles.map { it.id })
        for (s in boucles) {
            val o = ops(s)
            val bout = o.subList(o.indexOf("tap=cut_loop"), o.lastIndexOf("tap=cut_loop"))
            assertFalse("${s.id} attend le morceau : $bout", "sonne" in bout)
            assertTrue("${s.id} : $bout", "crete" in bout)
        }
    }

    @Test
    fun aLoopOneHearsIsGreen() {
        for (s in boucles) {
            // A piece with a short hole at its end, and what rings a moment after the second tap.
            val (feu, texte) = jouer(s) { on, n -> if (on) (if (n % 12 == 11) 0f else 0.4f) else if (n < 3) 0.2f else 0f }
            assertEquals("${s.id} : $texte", Feu.VERT, feu)
        }
    }

    @Test
    fun aLoopStillGoingAfterTheSecondTapIsRed() {
        for (s in boucles) {
            val (feu, texte) = jouer(s) { _, n -> if (n % 12 == 11) 0f else 0.4f }
            assertEquals("${s.id} : $texte", Feu.ROUGE, feu)
            assertTrue(texte, "tourne encore" in texte)
        }
    }

    @Test
    fun aLoopThatPlaysOnceOrNeverIsRed() {
        for (s in boucles) {
            assertEquals(s.id, Feu.ROUGE, jouer(s) { on, n -> if (on && n < 16) 0.4f else 0f }.first)
            assertEquals(s.id, Feu.ROUGE, jouer(s) { _, _ -> 0f }.first)
        }
    }
}
