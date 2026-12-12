package com.pocketstudio.bentest

import com.pocketstudio.app.report.Journal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.File
import java.util.zip.ZipFile

/**
 * Lot « Moteur seul 3 » (docs/audits/ultra/tri-moteur-seul-v28/VERDICT.md). MS28-03: each song plays to the end of
 * its reference, else the report says « morceau coupé à X % »; MS28-04: each line gives the audio mode obtained;
 * MS28-07: the load band reads « entre 50 et 70 %, il faut ≤ 50 % »; MS28-08: a Moteur seul run alone leaves its
 * start and end in the journal and no « 0 joué sur 5 ».
 */
@RunWith(RobolectricTestRunner::class)
class MoteurSeul3Test {
    @get:Rule
    val tmp = TemporaryFolder()

    /** A made-up engine whose scene swaps come every [msParSwap] (0: never) and that reports [mode]. */
    private class Faux(val msParSwap: Long = 2000, val mode: String? = null) : MoteurSeul.Moteur {
        var t = 0L
        override fun disponible() = true
        override fun demarrer() = true
        override fun son(id: Int, data: FloatArray, canaux: Int, rate: Int) = Unit
        override fun poser(genre: String, index: Int, id: Int) = Unit
        override fun instrument(a: Int) = Unit
        override fun stems() = Unit
        override fun envoyer(type: Int, value: Float, a: Int, b: Int) = true
        override fun swaps() = if (msParSwap <= 0) 0 else (t / msParSwap).toInt()
        override fun lire() = Sonde.Lecture(0, 0.2f, 0.5f, false, true, true, cpuWorst = 0.3f, buffer = 192)
        override fun parts(): LongArray? = longArrayOf(50L * t, 0, 0, 0, 0, 0)
        override fun arreter() = Unit
        override fun liberer() = Unit
        override fun latence() = 30.0
        override fun modeAudio() = mode
    }

    private fun jouer(moteur: Faux, nom: String = "pop", secondes: Int = MoteurSeul.SECONDES) = runBlocking {
        MoteurSeul.jouer(
            nom, MoteurSeul.morceau(nom), moteur, null, tmp.newFolder(),
            maintenant = { moteur.t }, attendre = { moteur.t += it }, io = Dispatchers.Unconfined, secondes = secondes,
        )
    }

    private fun passer(moteur: Faux, rapport: File, version: String = "v29", secondes: Int = 2) = runBlocking {
        MoteurSeul.passage(
            moteur, null, rapport, tmp.newFolder(), version,
            maintenant = { moteur.t }, attendre = { moteur.t += it }, io = Dispatchers.Unconfined, secondes = secondes,
        )
    }

    private fun resultat(p99: Int?) = MoteurSeul.Resultat(
        "pop", 17940, 0, 0.3f, 0.2f, 0.5f, false, 30.0, null, 40.0, mediane = 0, p99 = p99, tamponDepart = 192, tamponFin = 192, total = 17940,
    )

    @Test
    fun ms28_03_popPlaysToTheEndOfItsReferenceEvenWhenItsSwapsComeLate() {
        // On the phone pop's 4th scene swap came after 40 s: it stopped at 13803 of 18038 commands.
        val r = jouer(Faux(msParSwap = 12_000))
        assertEquals(17940, r.total)
        assertEquals("every command of the reference sent", 17940, r.commandes)
        assertFalse(r.verdict(), r.verdict().contains("coupé"))
        assertTrue("played at least the 40 s asked: ${r.secondes}", r.secondes >= 39.0)
    }

    @Test
    fun ms28_03_aSongThatCannotEndSaysWhereItWasCut() {
        // Swaps that never come: the song stops at its first swap wait (5714 of 17940), and says so.
        val r = jouer(Faux(msParSwap = 0), secondes = 2)
        assertEquals(5714, r.commandes)
        assertTrue(r.verdict(), r.verdict().contains("morceau coupé à 32 %"))
        val (_, lu) = MoteurSeul.Resultat.de(r.ligne("2026-12-10 10:00", "v29"))!!
        assertEquals(17940, lu.total)
        val rapport = tmp.root.resolve("r.tsv")
        rapport.writeText(MoteurSeul.Resultat.ENTETE + "\n" + r.ligne("2026-12-10 10:00", "v29") + "\n")
        assertTrue(MoteurSeul.markdown(rapport.readText())!!.contains("- pop : À REVOIR (morceau coupé à 32 %"))
    }

    @Test
    fun ms28_04_eachLineGivesTheAudioModeObtainedOrUnknown() {
        assertEquals("AAudio exclusif, MMAP oui", MoteurSeul.modeDe(aaudio = true, exclusif = true, mmap = true))
        assertEquals("AAudio partagé, MMAP non", MoteurSeul.modeDe(aaudio = true, exclusif = false, mmap = false))
        assertEquals("OpenSL ES partagé, MMAP non", MoteurSeul.modeDe(aaudio = false, exclusif = false, mmap = false))
        val rapport = tmp.root.resolve("rapport.tsv")
        passer(Faux(mode = "AAudio exclusif, MMAP oui"), rapport)
        val md = MoteurSeul.markdown(rapport.readText())!!
        assertTrue(md, md.contains("Mode audio"))
        assertEquals(md, MoteurSeul.JOUES.size, md.lines().count { it.startsWith("| ") && it.contains("AAudio exclusif, MMAP oui") })
        val lu = rapport.readLines().drop(1).map { MoteurSeul.Resultat.de(it)!!.second }
        assertTrue(lu.all { it.mode == "AAudio exclusif, MMAP oui" })
        // An engine that cannot say, and the lines of the versions before: « inconnu », never a guess.
        val autre = tmp.root.resolve("autre.tsv")
        passer(Faux(mode = null), autre)
        val md2 = MoteurSeul.markdown(autre.readText())!!
        assertEquals(md2, MoteurSeul.JOUES.size, md2.lines().count { it.startsWith("| ") && it.contains("inconnu") })
        val ancien = "2026-12-01 10:00\tv26\ttechno\t1200\t0\t40\t20\t-6\t0\t-\t-\t40"
        assertEquals(null, MoteurSeul.Resultat.de(ancien)!!.second.mode)
    }

    @Test
    fun ms28_07_theLoadBandSaysWhatIsNeeded() {
        // Replaces MoteurSeul2Test.ms02_aSongThatStrainsSaysWhyItIsToReview's « < 100 % » (now « entre 70 et 100 % »).
        assertEquals("OK", resultat(1).verdict())
        assertEquals("À REVOIR (charge 99 % entre 50 et 70 %, il faut ≤ 50 %)", resultat(2).verdict())
        assertEquals("À REVOIR (charge 99 % entre 70 et 100 %, il faut ≤ 50 %)", resultat(3).verdict())
        assertEquals("À REVOIR (charge 99 % entre 100 et 150 %, il faut ≤ 50 %)", resultat(4).verdict())
        assertEquals("À REVOIR (charge 99 % de 150 % ou plus, il faut ≤ 50 %)", resultat(5).verdict())
    }

    @Test
    fun ms28_08_aMoteurSeulRunAloneIsInTheJournalWithoutZeroPlayed() {
        val app = RuntimeEnvironment.getApplication()
        val fichier = File(app.filesDir, MoteurSeul.RAPPORT)
        fichier.delete()
        Journal.clear()
        passer(Faux(), fichier)
        ZipFile(Robot.writeReport(app).zip).use { z ->
            fun texte(n: String) = z.getInputStream(z.getEntry(n)).readBytes().toString(Charsets.UTF_8)
            val journal = texte("journal.json")
            assertTrue(journal, journal.contains("Moteur seul : début"))
            assertTrue(journal, journal.contains("Moteur seul : fin"))
            assertTrue(journal, journal.indexOf("Moteur seul : début") < journal.indexOf("Moteur seul : fin"))
            assertFalse(journal, journal.contains("joué sur"))
            val mesures = texte("mesures.json")
            assertFalse(mesures, mesures.contains("joué sur"))
        }
        fichier.delete()
    }
}
