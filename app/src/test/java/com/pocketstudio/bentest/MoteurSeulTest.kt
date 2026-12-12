package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.util.Base64
import java.util.zip.GZIPInputStream

/**
 * Lot « Moteur seul » (PLAN.md step 3). MS-1: 3 fixed songs of 40 s straight into the engine, no app screen;
 * MS-2: per song, 7 lights; MS-3: one report line per song and pass, « version d'avant → cette version »;
 * MS-4 (Kotlin side): the embedded songs and sounds are exactly the Linux ones (engine/bench/data/moteur-seul).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class MoteurSeulTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val tmp = TemporaryFolder()

    private val data = File("../engine/bench/data/moteur-seul")
    private val reference = data.resolve("reference.tsv").readLines().filter { !it.startsWith("#") }.map { it.split("\t") }

    @Test
    fun theEmbeddedSongsAreTheLinuxFilesAndCountTheSameCommands() {
        for (nom in listOf("techno", "acid_techno", "pop")) {
            val embarque = GZIPInputStream(Base64.getDecoder().decode(MoteurSeulMorceaux.gz64(nom)).inputStream()).readBytes().toString(Charsets.UTF_8)
            assertEquals("$nom: embedded copy differs", data.resolve("$nom.pslive").readText(), embarque)
            val attendu = reference.first { it[0] == nom }[1].toInt()
            assertEquals("$nom: commands", attendu, MoteurSeul.commandes(MoteurSeul.morceau(nom)))
        }
        assertEquals(listOf("techno", "acid_techno", "pop"), MoteurSeulMorceaux.NOMS)
    }

    /**
     * MS29-01: the songs play the app's own sounds (a default sound named by its sha, or a built-in kit voice), the
     * same ones reference.tsv lists; never a made-up stand-in.
     */
    @Test
    fun ms29_01_theSongsPlayTheAppsRealSounds() {
        val sha = reference.filter { it[0] == "sound" }.associate { it[1] to it[2] }
        val sons = MoteurSeulMorceaux.NOMS.flatMap { MoteurSeul.morceau(it) }.filterIsInstance<MoteurSeul.Ligne.Son>()
        assertEquals(sha.keys, sons.map { it.fichier }.toSet())
        assertTrue(sons.none { it.fichier.startsWith("syn_") })
        val gradle = File("build.gradle.kts").readText()
        val defauts = gradle.substringAfter("// default-sounds:begin").substringBefore("// default-sounds:end")
            .lines().mapNotNull { Regex("""([0-9a-f]{64})""").find(it)?.value }
        for (s in sons) when (s.genre) {
            "flac" -> assertEquals(s.fichier, 1, defauts.count { it.startsWith(s.cle) })
            "kit" -> assertTrue(s.fichier, s.cle.toInt() in 0..15)
            else -> error("unknown sound ${s.fichier}")
        }
        for (s in sons) assertTrue(s.fichier, s.images > 0 && s.canaux in 1..2)
    }

    /** A made-up engine and clock: [attendre] moves the clock, the engine counts what it gets. */
    private class Faux(
        val xrunsParLecture: Int = 0, val crete: Float = 0.5f, val cpu: Float = 0.2f,
        /** When set, the reading number n (from 1) instead of the fixed one. */
        val lecture: ((Int) -> Sonde.Lecture)? = null,
    ) : MoteurSeul.Moteur {
        var t = 0L
        val recues = ArrayList<Int>()
        var demarre = 0; var arrete = 0; var libere = 0; var lectures = 0
        override fun disponible() = true
        override fun demarrer(): Boolean { demarre++; return true }
        override fun son(id: Int, data: FloatArray, canaux: Int, rate: Int) { recues += -1 }
        override fun poser(genre: String, index: Int, id: Int) { recues += -2 }
        override fun instrument(a: Int) { recues += -3 }
        override fun stems() { recues += -4 }
        override fun envoyer(type: Int, value: Float, a: Int, b: Int): Boolean { recues += type; return true }
        override fun swaps() = (t / 2000).toInt()
        override fun lire(): Sonde.Lecture {
            lectures++
            return lecture?.invoke(lectures) ?: Sonde.Lecture(xrunsParLecture * lectures, cpu, crete, false, true, true, cpuWorst = cpu * 2)
        }
        override fun arreter() { arrete++ }
        override fun liberer() { libere++ }
        override fun latence() = 42.0
    }

    private fun passer(moteur: Faux, rapport: File, version: String, secondes: Int = MoteurSeul.SECONDES) = runBlocking {
        MoteurSeul.passage(
            moteur, null, rapport, tmp.newFolder(), version,
            maintenant = { moteur.t }, attendre = { moteur.t += it }, io = Dispatchers.Unconfined, secondes = secondes,
        )
    }

    @Test
    fun ms1_threeSongsOf40sStraightIntoTheEngineNoScreenOpened() {
        val moteur = Faux()
        val rapport = tmp.root.resolve("rapport.tsv")
        passer(moteur, rapport, "v26")
        val e = MoteurSeul.etat.value
        assertNull(e.erreur)
        assertEquals(MoteurSeul.JOUES, e.resultats.map { it.morceau })
        e.resultats.forEach {
            assertTrue("${it.morceau}: ${it.secondes} s", it.secondes in 39.0..41.0)
            assertTrue("${it.morceau}: no command sent", it.commandes > 1000)
        }
        // Each song 40 s on the clock, nothing more: JOUES.size × 40 s.
        val attendu = MoteurSeul.JOUES.size * 40_000L
        assertTrue("clock ${moteur.t} ms", moteur.t in attendu..attendu + 1_000L)
        assertTrue(moteur.recues.count { it >= 0 } > 3000)
        assertEquals(1, moteur.demarre); assertEquals(1, moteur.libere)
        // No activity of the app was started.
        assertNull(shadowOf(RuntimeEnvironment.getApplication()).nextStartedActivity)
    }

    @Test
    fun ms2_theScreenShowsSevenLightsPerSong() {
        val moteur = Faux(xrunsParLecture = 0, crete = 1.5f)
        passer(moteur, tmp.root.resolve("rapport.tsv"), "v26", secondes = 2)
        val e = MoteurSeul.etat.value
        compose.setContent { MoteurSeulEcran(e) {} }
        for (r in e.resultats) {
            compose.onNodeWithTag("moteur_seul_${r.morceau}").performScrollTo()
            val mots = listOf("Coupures", "Pire bloc", "Charge moyenne", "Crête", "Valeur non finie", "Latence aller-retour (mesure seule)", "Trous entendus au micro")
            mots.forEachIndexed { i, m -> compose.onNodeWithTag("moteur_seul_${r.morceau}_$i").performScrollTo().assertTextContains(m, substring = true) }
            compose.onNodeWithTag("moteur_seul_${r.morceau}_3").assertTextContains("🔴", substring = true)
            compose.onNodeWithTag("moteur_seul_${r.morceau}_5").assertTextContains("42 ms", substring = true)
            compose.onNodeWithTag("moteur_seul_${r.morceau}_6").assertTextContains("micro non autorisé", substring = true)
            assertEquals(Feu.ROUGE, r.feu)
        }
    }

    private fun jouer(moteur: Faux, micro: Micro? = null, secondes: Int = 4) = runBlocking {
        MoteurSeul.jouer(
            "techno", MoteurSeul.morceau("techno"), moteur, micro, tmp.newFolder(),
            maintenant = { moteur.t }, attendre = { moteur.t += it }, io = Dispatchers.Unconfined, secondes = secondes,
        )
    }

    @Test
    fun ms2_theNumbersAreTheEnginesWorstAndOnlyThisSongs() {
        // Reading 1 is the song's start: 5 dropouts already, the rest of the process's. One spike mid-song.
        val moteur = Faux(lecture = { n ->
            val pic = n == 6
            Sonde.Lecture(5 + n / 4, if (pic) 0.4f else 0.3f, if (pic) 0.98f else 0.2f, n >= 8, true, true, cpuWorst = if (pic) 1.7f else 0.5f)
        })
        val r = jouer(moteur)
        assertEquals(1.7f, r.pireBloc, 1e-6f)
        assertEquals(0.98f, r.crete, 1e-6f)
        assertTrue("non-finite turned on mid-song", r.nonFini)
        val dernier = 5 + moteur.lectures / 4
        assertEquals(dernier - 5, r.xruns)
        assertTrue(r.charge in 0.3f..0.4f)
    }

    @Test
    fun ms2_aCleanSongStaysCleanAndNonFiniteAlreadyOnIsNotHidden() {
        val propre = jouer(Faux(lecture = { Sonde.Lecture(2, 0.2f, 0.3f, false, true, true, cpuWorst = 0.4f) }))
        assertEquals(0, propre.xruns)
        assertTrue(!propre.nonFini)
        assertEquals(0.4f, propre.pireBloc, 1e-6f)
        // Sticky for the whole process: already on at the start, it cannot be read as clean.
        val colle = jouer(Faux(lecture = { Sonde.Lecture(0, 0.2f, 0.3f, true, true, true) }))
        assertTrue(colle.nonFini)
    }

    @Test
    fun ms2_aMicrophoneThatFailsShowsNoGapCountNotZero() {
        val enPanne = object : Micro {
            override val rate = 48_000
            override fun autorise() = true
            override fun ecouter(ms: Long, avant: () -> Unit, recevoir: (FloatArray, Int) -> Unit) = error("no microphone")
        }
        val r = jouer(Faux(), enPanne)
        assertNull(r.trous)
        assertEquals(Feu.GRIS, r.feuTrous)
    }

    @Test
    fun ms1_aCommandTheQueueNeverTakesIsNotCounted() {
        val plein = object : MoteurSeul.Moteur by Faux() {
            var t = 0L
            override fun envoyer(type: Int, value: Float, a: Int, b: Int) = false
        }
        val r = runBlocking {
            MoteurSeul.jouer(
                "techno", MoteurSeul.morceau("techno"), plein, null, tmp.newFolder(),
                maintenant = { plein.t }, attendre = { plein.t += it }, io = Dispatchers.Unconfined, secondes = 1,
            )
        }
        val avantLaPremiere = MoteurSeul.morceau("techno").takeWhile { it !is MoteurSeul.Ligne.Cmd }
            .count { it !is MoteurSeul.Ligne.AttendreMs && it !is MoteurSeul.Ligne.AttendreSwaps }
        assertEquals(avantLaPremiere, r.commandes)
    }

    @Test
    fun ms1_theHomeButtonStartsMoteurSeul() {
        var lance = 0
        compose.setContent { BenTestScreen(Robot.Etat(), emptyList(), BenTestActions(startMoteurSeul = { lance++ })) }
        compose.onNodeWithTag("bentest_autres").performScrollTo().performClick()
        compose.onNodeWithTag("bentest_moteur_seul").performScrollTo().performClick()
        assertEquals(1, lance)
    }

    @Test
    fun ms3_oneReportLinePerSongAndPassAndTheVersionBefore() {
        val rapport = tmp.root.resolve("rapport.tsv")
        passer(Faux(), rapport, "v25", secondes = 2)
        passer(Faux(xrunsParLecture = 1), rapport, "v26", secondes = 2)
        val lignes = rapport.readLines()
        assertEquals(MoteurSeul.Resultat.ENTETE, lignes[0])
        assertEquals(2 * MoteurSeul.JOUES.size, lignes.size - 1)
        assertTrue(lignes.drop(1).take(MoteurSeul.JOUES.size).all { it.split("\t")[1] == "v25" })
        assertEquals(MoteurSeul.JOUES, lignes.drop(1 + MoteurSeul.JOUES.size).map { it.split("\t")[2] })
        val e = MoteurSeul.etat.value
        assertEquals("v25", e.versionAvant)
        assertEquals(0, e.avant.getValue("techno").xruns)
        assertTrue(e.resultats.first().xruns > 0)
        compose.setContent { MoteurSeulEcran(e) {} }
        compose.onNodeWithTag("moteur_seul_versions").assertTextContains("v25 → v26", substring = true)
        compose.onNodeWithTag("moteur_seul_techno_0").performScrollTo().assertTextContains("0 → ", substring = true)
    }

    @Test
    fun ms29_06_theHeaderNamesEachColumnOfTheLinesWithNoDuplicate() {
        val r = MoteurSeul.Resultat("techno", 10, 0, 0.1f, 0.05f, 0.5f, false, null, null, 40.0, long = true, total = 12, mode = "exclusif")
        val noms = MoteurSeul.Resultat.ENTETE.removePrefix("# ").split("\t")
        assertEquals(r.ligne("2026-12-10 10:00", "v").split("\t").size, noms.size)
        assertEquals(noms.size, noms.toSet().size)
        // A report started by an older version keeps its lines but gets the header of today's columns.
        val rapport = tmp.root.resolve("ancien.tsv")
        rapport.writeText("# date\tversion\tsong\nancienne\tligne\n")
        passer(Faux(), rapport, "v29", secondes = 2)
        val lignes = rapport.readLines()
        assertEquals(MoteurSeul.Resultat.ENTETE, lignes[0])
        assertEquals("ancienne\tligne", lignes[1])
        assertEquals(1, lignes.count { it.startsWith("#") })
    }

    @Test
    fun ms29_04_theReportSaysTheAppVersionName() {
        assertEquals("0.9.129 abc1234", MoteurSeul.version("0.9.129", "abc1234def"))
        assertEquals("0.9.129", MoteurSeul.version("0.9.129", ""))
        assertEquals("?", MoteurSeul.version(null, ""))
    }

    @Test
    fun whilePlayingTheScreenSaysWhichSongAndHasNoBackButton() {
        val e = MoteurSeul.Etat(visible = true, enCours = true, morceau = "pop", numero = 3, total = 3, version = "v26")
        compose.setContent { MoteurSeulEcran(e) {} }
        compose.onNodeWithTag("moteur_seul_en_cours").assertTextContains("Morceau 3 sur 3", substring = true)
        compose.onNodeWithTag("moteur_seul_retour").assertDoesNotExist()
    }
}
