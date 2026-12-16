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
 * BenStudio Test v36, SONNE-CRETE: `sonne` asks for the transport playing, so a preview alone (a Pad Live pad, a
 * library sound, the Slice peak) could never pass it. `crete` reads the peak alone: a preview that sounds is green,
 * a mute one red; `sonne` keeps its meaning.
 */
class BancSonneV36Test {
    @get:Rule
    val tmp = TemporaryFolder()

    private class Ecran : JourneyDriver, Sonde {
        var playing = false
        var peak = 0f
        override fun count(tag: String, merged: Boolean) = 0
        override fun bounds(tag: String) = Rect(0f, 0f, 10f, 10f)
        override fun scrollTo(tag: String) = Unit
        override fun click(tag: String) = Unit
        override fun idle(ms: Long) = Unit
        override fun tags(pattern: Regex) = emptyList<String>()
        override fun lire() = Sonde.Lecture(xruns = 0, cpu = 0.3f, peak = peak, nonFinite = false, running = true, playing = playing, buffer = 192, rate = 48_000)
    }

    private fun joueur(e: Ecran, c: Carnet) = ScenariosTour10(
        Journey(e), e, c, ecran = { emptyList() }, texte = { null },
        auStudio = {}, auChoix = {}, jouer = { "joue" }, arreter = {},
        retour = {}, orienter = {}, deleguer = { _, g -> "délégué $g" },
        echellePolice = { 1f }, largeurDp = { 360 }, langue = { "fr" }, attenteMs = 50,
    )

    private fun feux(c: Carnet, step: String) = c.lines().filter { it.kind == Carnet.FEU && it.step == step }.map { Feu.of(it.text.substringBefore(';')) }

    @Test
    fun aPreviewThatSoundsIsGreenWithoutTheTransport() {
        val c = Carnet(File(tmp.root, "c.tsv"))
        val e = Ecran().apply { peak = 0.2f }
        assertTrue("crete" in ScenariosTour10.OPS)
        assertTrue(joueur(e, c).jouerRecette("p", "crete").startsWith("vérifié"))
        assertEquals(listOf(Feu.VERT), feux(c, "p"))
    }

    @Test
    fun aMutePreviewIsRed() {
        val c = Carnet(File(tmp.root, "c.tsv"))
        val e = Ecran()
        assertTrue(runCatching { joueur(e, c).jouerRecette("m", "crete") }.isFailure)
        assertEquals(listOf(Feu.ROUGE), feux(c, "m"))
    }

    @Test
    fun sonneStillAsksForTheTransport() {
        val c = Carnet(File(tmp.root, "c.tsv"))
        val e = Ecran().apply { peak = 0.2f }
        assertTrue(runCatching { joueur(e, c).jouerRecette("s", "sonne") }.isFailure)
        assertEquals(listOf(Feu.ROUGE), feux(c, "s"))
        e.playing = true
        assertTrue(joueur(e, c).jouerRecette("s2", "sonne").startsWith("vérifié"))
    }

    @Test
    fun thePreviewRecipesReadThePeakAlone() {
        for (id in listOf("DIALOG-16", "DIALOG-17", "LP-29")) {
            val ops = RecetteRobot.RECETTES.getValue(id).split(';').map { it.substringBefore('=') }
            assertTrue(id, "crete" in ops)
            assertFalse(id, "sonne" in ops)
        }
        // Elsewhere `sonne` keeps its sense: the recipes that start the transport still use it.
        assertTrue(RecetteRobot.RECETTES.values.any { r -> r.split(';').any { it == "sonne" } })
    }
}
