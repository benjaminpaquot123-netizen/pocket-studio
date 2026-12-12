package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.util.zip.ZipFile

/**
 * Lot « Moteur seul 2 » (docs/audits/ultra/tri-moteur-seul/VERDICT.md). MS-01: the shared report carries the
 * moteur-seul lines; MS-02: per song, callback load median and 99th percentile, worst block, dropouts, start and
 * final buffer, kick level (« non mesuré » when the engine cannot say); a verdict line per song at the top;
 * MS-03: « Moteur seul long » (the 3 songs looped, about 24 min); MS-04: the end screen says how to send it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class MoteurSeul2Test {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val tmp = TemporaryFolder()

    /** A made-up engine: [lecture] gives reading n (from 1), [parts] the cumulative load bins at call n (from 1). */
    private class Faux(
        val lecture: (Int) -> Sonde.Lecture = { Sonde.Lecture(0, 0.2f, 0.5f, false, true, true, cpuWorst = 0.3f, buffer = 192) },
        val parts: ((Int) -> LongArray)? = { n -> if (n == 1) longArrayOf(50, 0, 0, 0, 0, 0) else longArrayOf(950, 100, 0, 0, 0, 0) },
    ) : MoteurSeul.Moteur {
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
        override fun lire(): Sonde.Lecture { lectures++; return lecture(lectures) }
        override fun parts(): LongArray? { appels++; return parts?.invoke(appels) }
        override fun arreter() = Unit
        override fun liberer() = Unit
        override fun latence() = 30.0
    }

    private fun jouer(moteur: Faux, secondes: Int = 3) = runBlocking {
        MoteurSeul.jouer(
            "techno", MoteurSeul.morceau("techno"), moteur, null, tmp.newFolder(),
            maintenant = { moteur.t }, attendre = { moteur.t += it }, io = Dispatchers.Unconfined, secondes = secondes,
        )
    }

    private fun passer(moteur: Faux, rapport: File, version: String, secondes: Int = 2, noms: List<String> = MoteurSeul.JOUES) = runBlocking {
        MoteurSeul.passage(
            moteur, null, rapport, tmp.newFolder(), version,
            maintenant = { moteur.t }, attendre = { moteur.t += it }, io = Dispatchers.Unconfined, noms = noms, secondes = secondes,
        )
    }

    @Test
    fun ms02_aSongGivesItsLoadMedianP99WorstBlockBuffersAndKick() {
        val r = jouer(Faux())
        // Bins during the song only: 900 under 25 %, 100 under 50 %.
        assertEquals(0, r.mediane)
        assertEquals(1, r.p99)
        assertEquals(0.3f, r.pireBloc, 1e-6f)
        assertEquals(0, r.xruns)
        assertEquals(192, r.tamponDepart)
        assertEquals(192, r.tamponFin)
        assertNull("the engine gives no kick-only meter", r.kickCrete)
        assertNull(r.kickRms)
        assertEquals("OK", r.verdict())
        // Written and read back: the new columns survive the report line.
        val (version, lu) = MoteurSeul.Resultat.de(r.ligne("2026-12-10 10:00", "v27"))!!
        assertEquals("v27", version)
        assertEquals(r.mediane, lu.mediane); assertEquals(r.p99, lu.p99)
        assertEquals(192, lu.tamponDepart); assertEquals(192, lu.tamponFin)
    }

    @Test
    fun ms02_aSongThatStrainsSaysWhyItIsToReview() {
        val moteur = Faux(
            lecture = { n -> Sonde.Lecture(if (n > 4) 2 else 0, 0.5f, 0.5f, false, true, true, cpuWorst = 0.9f, buffer = if (n > 4) 384 else 192) },
            parts = { n -> if (n == 1) longArrayOf(0, 0, 0, 0, 0, 0) else longArrayOf(0, 0, 980, 15, 5, 0) },
        )
        val r = jouer(moteur)
        assertEquals(2, r.mediane)
        assertEquals(3, r.p99)
        assertEquals(2, r.xruns)
        assertEquals(192, r.tamponDepart)
        assertEquals(384, r.tamponFin)
        val v = r.verdict()
        assertTrue(v, v.startsWith("À REVOIR"))
        assertTrue(v, v.contains("2 coupures"))
        // MS28-07 replaces « < 100 % » (this test before): the band now says what it is and what is needed.
        assertTrue(v, v.contains("entre 70 et 100 %, il faut ≤ 50 %"))
        assertTrue(v, v.contains("192 → 384"))
    }

    @Test
    fun ms02_noBinsMeansNotMeasuredSaidPlainlyAndNeverOk() {
        val r = jouer(Faux(parts = null))
        assertNull(r.mediane); assertNull(r.p99)
        val v = r.verdict()
        assertTrue(v, v.startsWith("À REVOIR") && v.contains("non mesuré"))
        // A line of the version before (12 columns) still reads.
        val ancien = "2026-12-01 10:00\tv26\ttechno\t1200\t0\t40\t20\t-6\t0\t-\t-\t40"
        val (_, lu) = MoteurSeul.Resultat.de(ancien)!!
        assertNull(lu.p99)
        assertTrue(lu.verdict().startsWith("À REVOIR"))
    }

    @Test
    fun ms01_theReportStartsWithOneVerdictLinePerSongThenTheTable() {
        val rapport = tmp.root.resolve("rapport.tsv")
        passer(Faux(), rapport, "v26")
        passer(
            Faux(
                lecture = { n -> Sonde.Lecture(n / 3, 0.2f, 0.5f, false, true, true, cpuWorst = 0.3f, buffer = 192) },
                // Bins keep growing across the pass, so every song has its own load measured.
                parts = { n -> longArrayOf(50L * n, 5L * n, 0, 0, 0, 0) },
            ),
            rapport, "v27",
        )
        val md = MoteurSeul.markdown(rapport.readText())!!
        val lignes = md.lines()
        assertEquals("# Moteur seul", lignes[0])
        // The last pass only, one verdict line per song, before anything else.
        val verdicts = lignes.filter { it.startsWith("- ") }.take(MoteurSeul.JOUES.size)
        assertEquals(MoteurSeul.JOUES, verdicts.map { it.removePrefix("- ").substringBefore(" :") })
        assertTrue(verdicts.toString(), verdicts.all { it.contains("À REVOIR") && it.contains("coupure") })
        assertTrue(verdicts.toString(), verdicts.none { it.contains("non mesurée") })
        assertTrue(md, md.lines().count { it.startsWith("| ") && it.contains("< 50 %") } >= MoteurSeul.JOUES.size)
        // A damaged line with an out-of-range bin never breaks the report.
        rapport.appendText(rapport.readLines().last().split("\t").toMutableList().also { it[12] = "9"; it[13] = "9" }.joinToString("\t") + "\n")
        assertTrue(MoteurSeul.markdown(rapport.readText())!!.startsWith("# Moteur seul"))
        assertTrue(md, md.indexOf("- techno") < md.indexOf("| Morceau"))
        listOf("Coupures", "Charge médiane", "Charge 99 %", "Pire bloc", "Tampon", "Kick").forEach { assertTrue(it, md.contains(it)) }
        assertTrue(md, md.contains("non mesuré"))
        assertTrue(md, md.contains("v27"))
        assertNull(MoteurSeul.markdown(""))
    }

    @Test
    fun ms01_generateReportCarriesMoteurSeulAndNoEmptyEssaiEclair() {
        val app = RuntimeEnvironment.getApplication()
        val fichier = File(app.filesDir, MoteurSeul.RAPPORT)
        fichier.delete()
        passer(Faux(), fichier, "v27")
        val zip = Robot.writeReport(app).zip
        ZipFile(zip).use { z ->
            val tsv = z.getEntry("moteur-seul.tsv")
            assertTrue("moteur-seul.tsv in the zip: ${z.entries().toList().map { it.name }}", tsv != null)
            assertEquals(fichier.readText(), z.getInputStream(tsv).readBytes().toString(Charsets.UTF_8))
            val md = z.getInputStream(z.getEntry("rapport.md")).readBytes().toString(Charsets.UTF_8)
            assertTrue(md.take(200), md.startsWith("# Moteur seul"))
            assertFalse(md, md.contains("essai éclair"))
            assertFalse(md, md.contains("0 joué sur"))
        }
        fichier.delete()
        ZipFile(Robot.writeReport(app).zip).use { z -> assertNull("no moteur-seul file, no part", z.getEntry("moteur-seul.tsv")) }
    }

    @Test
    fun ms03_theLongRunLoopsTheThreeSongsForAbout24Minutes() {
        val noms = MoteurSeul.NOMS_LONG
        val secondes = noms.size * MoteurSeul.SECONDES
        assertTrue("$secondes s", secondes in 23 * 60..25 * 60)
        assertEquals(MoteurSeul.JOUES, noms.take(MoteurSeul.JOUES.size))
        assertEquals(MoteurSeul.JOUES.toSet(), noms.toSet())
        assertEquals(noms.size / MoteurSeul.JOUES.size, noms.count { it == "pop" })
        // The long run passes as many lines as songs played, marked long.
        val rapport = tmp.root.resolve("rapport.tsv")
        passer(Faux(), rapport, "v27", secondes = 1, noms = noms)
        val lignes = rapport.readLines().drop(1)
        assertEquals(noms.size, lignes.size)
    }

    @Test
    fun ms03_theLongButtonStartsTheLongRunAndTheShortOneStays() {
        var court = 0
        var long = 0
        compose.setContent { BenTestScreen(Robot.Etat(), emptyList(), BenTestActions(startMoteurSeul = { court++ }, startMoteurSeulLong = { long++ })) }
        compose.onNodeWithTag("bentest_autres").performScrollTo().performClick()
        compose.onNodeWithTag("bentest_moteur_seul_long").performScrollTo().performClick()
        assertEquals(1, long)
        compose.onNodeWithTag("bentest_moteur_seul").performScrollTo().performClick()
        assertEquals(1, court)
    }

    @Test
    fun ms03_theLongScreenSaysItLastsAbout24Minutes() {
        val e = MoteurSeul.Etat(visible = true, enCours = true, morceau = "pop", numero = 3, total = MoteurSeul.NOMS_LONG.size, version = "v27", long = true)
        compose.setContent { MoteurSeulEcran(e) {} }
        compose.onNodeWithTag("moteur_seul_duree").assertTextContains("24 min", substring = true)
    }

    @Test
    fun ms04_theEndScreenSaysHowToSendTheReport() {
        val e = MoteurSeul.Etat(visible = true, enCours = false, total = 3, version = "v27")
        compose.setContent { MoteurSeulEcran(e) {} }
        compose.onNodeWithTag("moteur_seul_rapport").performScrollTo().assertTextContains("Touchez Générer le rapport puis envoyez-le", substring = true)
    }
}
