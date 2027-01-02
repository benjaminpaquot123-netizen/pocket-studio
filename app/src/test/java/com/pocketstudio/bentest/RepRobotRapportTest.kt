package com.pocketstudio.bentest

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.zip.ZipFile

/**
 * L-B4a: « Robot, rapport : la raison d'une fermeture de l'appli se lit en français, sans phrase anglaise d'Android. »
 * L-B4b: « Robot, rapport : après un plantage, le journal de l'appli d'avant (applog-previous.txt) est joint. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class RepRobotRapportTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val journal = File(app.filesDir, "applog-previous.txt")

    @After
    fun clean() {
        Robot.dir(app).deleteRecursively()
        journal.delete()
    }

    @Test
    fun theReasonOfAnExitHoldsNoEnglish() {
        for ((reason, phrase) in listOf(13 to "stop com.example due to installPackage", 6 to "bg anr: Input dispatching timed out", 3 to "low memory", 99 to "unknown thing")) {
            val texte = Reprise.raisonSortie(reason, 0, phrase)
            assertFalse(texte, phrase in texte)
            assertFalse(texte, Regex("due to|timed out|low memory|unknown", RegexOption.IGNORE_CASE).containsMatchIn(texte))
            assertTrue(texte, texte.isNotBlank())
        }
        // Garde: the phone closing the app keeps its own words.
        assertEquals(Reprise.TELEPHONE_FERME, Reprise.raisonSortie(13, 0, "SwipeUpClean"))
    }

    /** A check of the first pack. */
    private val essai = PaquetsListe.TOUS[0].ids.first { !Paquets.pourBenjamin(it) }

    /** The robot's own screen opens (not in the debug manifest: built by hand). */
    private fun demarre() {
        Robolectric.buildActivity(BenTestActivity::class.java).use { it.setup() }
    }

    /** The app dies in a test, comes back on the robot's screen, the report is sent. */
    private fun rapport(fin: String?, entre: () -> Unit = {}): String {
        // The first start of a version wipes the old results, once: not what is looked at here.
        Robot.nettoyerUneFois(app)
        Robot.carnet(app).add(Carnet.DEBUT, essai)
        if (fin == Carnet.REUSSI) Robot.carnet(app).add(fin, essai, "ok")
        journal.writeText("12:00 ouvre « Ma chanson.mp3 »\n12:00 Piste supprimée : Titre perso\n12:00 Packs installés : Marque perso\n12:00 Pack marque-perso : mémoire insuffisante\n12:00 Piste gelée : Titre perso, 3.0 s\n12:00 2 packs installés ; 1 n'a pas pu venir (Marque perso)\n12:01 le dernier geste avant l'arret\n")
        demarre()
        if (fin == Carnet.PLANTAGE) Robot.carnet(app).add(fin, essai, "plantage (exception Java)")
        entre()
        // Lot BENTEST-NEUF (Benjamin, 2026-12-29: « quand on clique en bas sur générer rapport il prend uniquement les vert »): its pack is finished, the crash is its ❌.
        PaquetsListe.TOUS[0].ids.forEach { Robot.repondre(app, it, if (it == essai && fin == Carnet.PLANTAGE) Recette.Reponse.NON else Recette.Reponse.OUI) }
        return ZipFile(Robot.writeReport(app)!!.zip).use { z -> z.getInputStream(z.getEntry("rapport.md")).readBytes().toString(Charsets.UTF_8) }
    }

    @Test
    fun afterACrashTheAppsJournalGoesWithTheReport() {
        val md = rapport(Carnet.PLANTAGE)
        assertTrue(md, "le dernier geste avant l'arret" in md)
        assertTrue(md, "applog-previous.txt" in md)
        for (nom in listOf("Ma chanson", "Titre perso", "Marque perso", "marque-perso")) assertFalse("« $nom » part dans le rapport", nom in md)
        assertTrue("la cause est coupée avec le nom : $md", "Pack … mémoire insuffisante" in md)
    }

    /** The app closed and opened again before the report is sent: the crash's journal is the one that goes. */
    @Test
    fun anotherStartBeforeTheReportKeepsTheCrashsJournal() {
        val md = rapport(Carnet.PLANTAGE) {
            journal.writeText("13:00 un autre demarrage\n")
            demarre()
        }
        assertTrue(md, "le dernier geste avant l'arret" in md)
        assertFalse(md, "un autre demarrage" in md)
    }

    /** Garde: no crash, no journal. */
    @Test
    fun withoutACrashNothingIsJoined() {
        assertFalse("applog-previous.txt" in rapport(Carnet.REUSSI))
    }
}
