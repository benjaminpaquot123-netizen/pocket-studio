package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.log10

/**
 * Lot MS-4 (tri moteur seul v28). MS28-05: the « Kick » column gives the kick's peak and RMS over its hits (dB),
 * never « non mesuré »; MS28-06: the long-pass button shows on the « Moteur seul » screen without scrolling and
 * says its length, and a long pass's report says « long » and its total of dropouts.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class MoteurSeul4Test {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val tmp = TemporaryFolder()

    /** A made-up engine whose kick meter gives [kick] at call n (from 1): peak taken, cumulative sum of squares, frames. */
    private class Faux(val kick: (Int) -> DoubleArray?, val xruns: Int = 0) : MoteurSeul.Moteur {
        var t = 0L
        var lectures = 0
        var appels = 0
        override fun disponible() = true
        override fun demarrer() = true
        override fun son(id: Int, data: FloatArray, canaux: Int, rate: Int) = Unit
        override fun poser(genre: String, index: Int, id: Int) = Unit
        override fun instrument(a: Int) = Unit
        override fun stems() = Unit
        override fun envoyer(type: Int, value: Float, a: Int, b: Int) = true
        override fun swaps() = (t / 2000).toInt()
        override fun lire(): Sonde.Lecture { lectures++; return Sonde.Lecture(xruns * lectures, 0.2f, 0.5f, false, true, true, cpuWorst = 0.3f, buffer = 192) }
        override fun parts(): LongArray? = longArrayOf(50L * lectures + 1, 0, 0, 0, 0, 0)
        override fun kick(): DoubleArray? { appels++; return kick(appels) }
        override fun arreter() = Unit
        override fun liberer() = Unit
        override fun latence() = 30.0
    }

    private fun passer(moteur: Faux, noms: List<String> = MoteurSeul.JOUES): String {
        val rapport = tmp.root.resolve("rapport-${System.nanoTime()}.tsv")
        runBlocking {
            MoteurSeul.passage(
                moteur, null, rapport, tmp.newFolder(), "v29",
                maintenant = { moteur.t }, attendre = { moteur.t += it }, io = Dispatchers.Unconfined, noms = noms, secondes = 2,
            )
        }
        return rapport.readText()
    }

    @Test
    fun ms28_05_theKickColumnGivesPeakAndRmsOnItsHits() {
        // Each song: peak 0.5 (-6 dB), 4800 frames of hits adding 48 to the sum of squares (mean square 0.01: -20 dB).
        val moteur = Faux(kick = { n -> doubleArrayOf(0.5, 48.0 * (n / 2), 4800.0 * (n / 2)) })
        val tsv = passer(moteur)
        val r = MoteurSeul.Resultat.de(tsv.lines().last { it.isNotBlank() })!!.second
        assertEquals(20 * log10(0.5).toFloat(), r.kickCrete!!, 0.05f) // the report keeps one decimal
        assertEquals(-20f, r.kickRms!!, 0.01f)
        val md = MoteurSeul.markdown(tsv)!!
        val lignes = md.lines().filter { it.startsWith("| ") && !it.startsWith("| Morceau") }
        assertEquals(MoteurSeul.JOUES.size, lignes.size)
        lignes.forEach { l -> assertTrue(l, l.contains("-6") && l.contains("-20") && l.contains("dB")) }
        assertFalse(md, md.contains("ne donne pas encore le niveau du kick"))
        val kick = md.lines().first { it.startsWith("Kick") }
        assertFalse(kick, kick.contains("non mesuré"))
    }

    @Test
    fun ms28_05_aSongWithoutKickHitsSaysSoNotNotMeasured() {
        val tsv = passer(Faux(kick = { doubleArrayOf(0.0, 0.0, 0.0) }))
        val md = MoteurSeul.markdown(tsv)!!
        val lignes = md.lines().filter { it.startsWith("| ") && !it.startsWith("| Morceau") }
        lignes.forEach { l -> assertTrue(l, l.contains("aucun coup")) }
    }

    @Test
    fun ms28_05_thePhoneEngineTurnsItsKickMeterOn() {
        val src = java.io.File("src/benTest/java/com/pocketstudio/bentest/MoteurSeul.kt").readText()
        assertTrue(src.contains("NativeEngine.setKickMeter(true)"))
        assertTrue(src.contains("NativeEngine.kickMeter("))
    }

    @Test
    fun ms28_06_theLongReportSaysLongAndItsTotalOfDropouts() {
        val tsv = passer(Faux(kick = { null }, xruns = 1), noms = MoteurSeul.NOMS_LONG.take(6))
        val total = tsv.lines().mapNotNull { MoteurSeul.Resultat.de(it)?.second }.sumOf { it.xruns }
        assertTrue("the fake engine drops out", total > 0)
        val md = MoteurSeul.markdown(tsv)!!
        assertTrue(md, md.lines()[2].contains("long"))
        assertTrue(md, md.contains("Total des coupures : $total"))
    }

    @Test
    fun ms28_06_theLongButtonShowsWithoutScrollingAndSaysItsLength() {
        val resultats = MoteurSeul.JOUES.map { MoteurSeul.Resultat(it, 1000, 0, 0.3f, 0.2f, 0.5f, false, 30.0, null, 40.0) }
        val e = MoteurSeul.Etat(visible = true, enCours = false, total = 3, version = "v29", resultats = resultats)
        var long = 0
        compose.setContent { MoteurSeulEcran(e, retour = {}, long = { long++ }) }
        compose.onNodeWithTag("moteur_seul_long").assertIsDisplayed().assertTextContains("24 min", substring = true)
        compose.onNodeWithTag("moteur_seul_long").assertTextContains("${MoteurSeul.NOMS_LONG.size / MoteurSeul.JOUES.size} × 40 s", substring = true)
        compose.onNodeWithTag("moteur_seul_long").performClick()
        assertEquals(1, long)
        assertNotNull(MoteurSeul.NOMS_LONG)
    }
}
