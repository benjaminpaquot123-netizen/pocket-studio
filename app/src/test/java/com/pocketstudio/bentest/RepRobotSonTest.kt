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
 * L-B1: « Robot, Remix : chaque scénario de son écoute dans la durée ; un son qui s'éteint, saute ou baisse après son
 * départ est noté rouge. » L-R7: « Le robot écoute la chanson assez longtemps pour entendre qu'elle s'arrête. »
 * The phone here is made of readings: the nth one since the last play, four a second.
 */
class RepRobotSonTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private class Tel(val joue: (Int) -> Sonde.Lecture) : JourneyDriver, Sonde {
        var playing = false
        var n = 0
        override fun count(tag: String, merged: Boolean) = if (tag == "intro") 0 else 1
        override fun bounds(tag: String) = Rect(0f, 0f, 10f, 10f)
        override fun scrollTo(tag: String) = Unit
        override fun click(tag: String) { if (tag == "remix_play") basculer() }
        override fun idle(ms: Long) { if (playing) n += maxOf(1, (ms / 250).toInt()) }
        override fun tags(pattern: Regex) = emptyList<String>()
        override fun lire() = if (playing) joue(n) else lecture(0f, playing = false)
        fun basculer() { playing = !playing; n = 0 }
    }

    private fun jouer(recette: String, joue: (Int) -> Sonde.Lecture): Pair<Feu?, String> {
        val t = Tel(joue)
        val c = Carnet(File(tmp.root, "c${System.nanoTime()}.tsv"))
        val s = ScenariosTour10(
            Journey(t), t, c, ecran = { emptyList() }, texte = { null },
            auStudio = {}, auChoix = {}, jouer = { t.basculer(); "joue" }, arreter = { t.basculer() },
            retour = {}, orienter = {}, deleguer = { _, g -> "délégué $g" },
            echellePolice = { 1f }, largeurDp = { 360 }, langue = { "fr" }, attenteMs = 50,
        )
        runCatching { s.jouerRecette("x", recette) }
        val feu = c.lines().last { it.kind == Carnet.FEU }.text
        return Feu.of(feu.substringBefore(';')) to feu
    }

    private fun ops(s: Scenarios.Scenario) = s.geste!!.substringAfter('|').split(';')
    private fun remix(id: String) = ScenariosRemix.LISTE.first { it.id == id }

    /** The recipe's own listening: from its play tap to the end of its stop. */
    private fun ecouteDe(id: String): String {
        val o = ops(remix(id))
        val depart = o.indexOfFirst { it == "jouer" || it == "tap=remix_play" }
        return o.subList(depart, o.indexOf("arret") + 1).joinToString(";")
    }

    private val sons = ScenariosRemix.LISTE.filter { "sonne" in ops(it) }

    @Test
    fun everySongScenarioListensOverTime() {
        assertTrue(sons.size >= 10)
        for (s in sons) {
            val o = ops(s)
            o.indices.filter { o[it] == "sonne" }.forEach { i ->
                val suite = o.getOrNull(i + 1).orEmpty()
                assertTrue("${s.id} : « sonne » sans écoute derrière ($suite)", suite.startsWith("ecoute="))
                // A few seconds only for the piece made short on purpose, eight or more for a song.
                val ms = suite.substringAfter('=').substringBefore('@').toLong()
                assertTrue("${s.id} : $ms ms", ms >= if (s.id.endsWith("s_courte")) 3_000 else 8_000)
            }
        }
    }

    /** L-R7: the first step and the long listen hear a song that stops by itself, wherever it stops. */
    @Test
    fun aSongThatStopsByItselfIsRed() {
        for ((id, second) in listOf("remix_chansons" to 1, "remix_chansons" to 7, "remix_chansons" to 11, LONGUE to 25)) {
            val (feu, texte) = jouer(ecouteDe(id)) { n -> lecture(if (n < second * 4) 0.5f else 0f, playing = n < second * 4) }
            assertEquals("$id, arrêt à $second s : $texte", Feu.ROUGE, feu)
            assertTrue(texte, "s'arrête toute seule" in texte)
        }
    }

    @Test
    fun aSongThatGoesSilentWhileTheTransportRunsIsRed() {
        val (feu, texte) = jouer(ecouteDe("remix_chansons")) { n -> lecture(if (n < 16) 0.5f else 0f) }
        assertEquals(texte, Feu.ROUGE, feu)
        assertTrue(texte, "SILENCE" in texte)
    }

    @Test
    fun aSongThatJumpsIsRed() {
        val (feu, texte) = jouer(ecouteDe("remix_chansons")) { n -> lecture(if (n == 20) 0.9f else 0.05f) }
        assertEquals(texte, Feu.ROUGE, feu)
        assertTrue(texte, "SAUT" in texte)
    }

    @Test
    fun aSongThatDropsAndStaysLowIsRed() {
        val (feu, texte) = jouer(ecouteDe("remix_chansons")) { n -> lecture(if (n < 16) 0.5f else 0.05f) }
        assertEquals(texte, Feu.ROUGE, feu)
        assertTrue(texte, "baisse" in texte)
    }

    @Test
    fun aDropoutOrAWrongValueWhileListeningIsRed() {
        assertEquals(Feu.ROUGE, jouer(ecouteDe(LONGUE)) { n -> lecture(0.5f, xruns = if (n > 60) 1 else 0) }.first)
        assertEquals(Feu.ROUGE, jouer(ecouteDe(LONGUE)) { n -> lecture(0.5f, faux = n == 60) }.first)
    }

    /** Garde: a song that lives (beats, a quiet bar, a slow rise) stays green in every scenario's listening. */
    @Test
    fun aSongThatPlaysWellIsGreen() {
        for (s in sons.filter { "arret" in ops(it) }) {
            val (feu, texte) = jouer(ecouteDe(s.id)) { n -> lecture(if (n % 24 == 5) 0.02f else 0.3f + 0.2f * (n % 4) / 4) }
            assertEquals("${s.id} : $texte", Feu.VERT, feu)
        }
    }

    /** Garde: a stem alone (a voice) breathes for a few seconds; one that never comes back is red. */
    @Test
    fun aStemAloneMayBreatheButNotDie() {
        assertEquals(Feu.VERT, jouer("jouer;sonne;ecoute=8000@seule") { n -> lecture(if (n in 8..22) 0f else 0.4f) }.first)
        assertEquals(Feu.ROUGE, jouer("jouer;sonne;ecoute=8000@seule") { n -> lecture(if (n < 4) 0.4f else 0f) }.first)
    }

    @Test
    fun theRunStillFitsItsTime() {
        for (s in sons) {
            val ecoutes = ops(s).filter { it.startsWith("ecoute=") }.sumOf { it.substringAfter('=').substringBefore('@').toLong() }
            assertTrue("${s.id} : $ecoutes ms d'écoute", ecoutes in 1L..minOf(s.estimeS * 1000L / 2, s.maxMs / 3))
        }
        assertFalse(sons.any { s -> ops(s).any { it.startsWith("pause=") && it.substringAfter('=').toLong() >= 10_000 } })
    }

    private companion object {
        const val LONGUE = "remix_mp3_s_longue"

        fun lecture(peak: Float, playing: Boolean = true, xruns: Int = 0, faux: Boolean = false) =
            Sonde.Lecture(xruns, 0.2f, peak, faux, true, playing, cpuWorst = 0.3f, gapWorst = 1f)
    }

    /** A pad or a bass sent to the Live is heard over time too (fresh review of the lot). */
    @Test
    fun theDrumsPadAndTheLiveBassAreHeardOverTimeToo() {
        val geste = Scenarios.TOUTES.first { it.id.endsWith("p_batterie_basse") }.geste.orEmpty()
        assertTrue(geste, Regex("tap=live_full_pad_0;crete;ecoute=\\d+@bout").containsMatchIn(geste))
    }
}
