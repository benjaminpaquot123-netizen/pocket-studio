package com.pocketstudio.bentest

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** FABLE-PADS-V20, 5: the top of rapport.md says, in plain French, what was tested, what is the app's and what to do next. */
class RapportEnBrefTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val etapes = listOf("vert", "bug", "plante", "robot", "voiture", "gris", "orange", "reste1", "reste2").map { Etape(it, "Test $it", 1_000) { "ok" } }
    private val car = SortieSon.VOITURE + " (sortie : Bluetooth (A2DP))"

    private fun carnet(): Carnet {
        val c = Carnet(File(tmp.root, "carnet.tsv"))
        c.add(Carnet.DEBUT, "vert"); c.add(Carnet.REUSSI, "vert", "ok")
        c.add(Carnet.DEBUT, "bug"); c.add(Carnet.ECHEC, "bug", "le pad ne joue pas")
        c.add(Carnet.DEBUT, "plante"); c.add(Carnet.PLANTAGE, "plante", "IllegalStateException")
        c.add(Carnet.DEBUT, "robot"); c.add(Carnet.ECHEC, "robot", "pad_3 touché sous une autre fenêtre")
        c.add(Carnet.DEBUT, "voiture"); c.add(Carnet.FEU, "voiture", Feu.GRIS.mot + ";" + car); c.add(Carnet.REUSSI, "voiture", "non mesuré : $car")
        c.add(Carnet.DEBUT, "gris"); c.add(Carnet.FEU, "gris", Feu.GRIS.mot + ";micro refusé"); c.add(Carnet.REUSSI, "gris", "passée")
        c.add(Carnet.DEBUT, "orange"); c.add(Carnet.FEU, "orange", Feu.ORANGE.mot + ";61.00 ms"); c.add(Carnet.REUSSI, "orange", "ok")
        return c
    }

    @Test
    fun theSummaryCountsWhatIsTheAppsAndWhatIsSetAside() {
        val lines = Rapport.enBref(carnet().lines(), etapes)
        assertEquals(
            listOf(
                "9 tests prévus, 7 joués, 2 pas encore joués.",
                "2 verts (dont 1 à surveiller, feu orange).",
                // v21: a red seen once is to confirm; the crash stays a real bug.
                "1 vrai bug de l'appli : Test plante.",
                "1 rouge à confirmer (raté une seule fois, peut-être pas l'appli) : Test bug.",
                "3 mis de côté, ce n'est pas l'appli : 1 raté à cause du robot, 1 pas mesurable (le son passe par la voiture ou un casque), 1 non concluant.",
                "À faire ensuite : relance « Tout tester », il reprend où il s'est arrêté ; refais les tests de son hors de la voiture, " +
                    "téléphone posé, sans Bluetooth ni casque ; envoie ce rapport, les bugs de la liste sont à corriger.",
            ),
            lines,
        )
    }

    @Test
    fun theSummaryIsTheFirstThingRead() {
        val md = Rapport.markdown(carnet().lines(), etapes, listOf("Version" to "0.22.1 (20)"), tout = true)
        val head = md.lines()
        assertEquals("# BenStudio Test : tout tester", head[0])
        assertEquals("## En bref", head[2])
        assertEquals("- 9 tests prévus, 7 joués, 2 pas encore joués.", head[4])
        assertTrue("before the version and the table", md.indexOf("## En bref") < md.indexOf("- Version") && md.indexOf("- Version") < md.indexOf("| Étape |"))
        assertTrue("the former verdict stays", md.contains("**Verdict : "))
    }

    @Test
    fun aRedLightOnATestThatEndedIsABugAndAllGreenSaysSo() {
        val c = Carnet(File(tmp.root, "c2.tsv"))
        val two = etapes.take(2)
        c.add(Carnet.DEBUT, "vert"); c.add(Carnet.REUSSI, "vert", "ok")
        c.add(Carnet.DEBUT, "bug"); c.add(Carnet.REUSSI, "bug", "ok")
        assertEquals(
            listOf("2 tests prévus, 2 joués.", "2 verts.", "0 vrai bug de l'appli.", "0 mis de côté.", "À faire ensuite : rien, tout est vert."),
            Rapport.enBref(c.lines(), two),
        )
        c.add(Carnet.DEBUT, "bug"); c.add(Carnet.FEU, "bug", Feu.ROUGE.mot + ";412.00 ms"); c.add(Carnet.REUSSI, "bug", "ok")
        val after = Rapport.enBref(c.lines(), two)
        assertEquals("1 vrai bug de l'appli : Test bug.", after[2])
        assertEquals("1 vert.", after[1])
    }

    @Test
    fun nothingPlayedYetSaysToStart() {
        assertEquals(
            listOf("2 tests prévus, 0 joué, 2 pas encore joués.", "0 vert.", "0 vrai bug de l'appli.", "0 mis de côté.", "À faire ensuite : relance « Tout tester », il reprend où il s'est arrêté."),
            Rapport.enBref(emptyList(), etapes.take(2)),
        )
    }

    /** Review: the summary speaks of « Tout tester »; the microphone and scenario reports do not carry it. */
    @Test
    fun onlyToutTesterCarriesTheSummary() {
        val about = listOf("Version" to "0.22.1 (20)")
        assertTrue("## En bref" in Rapport.markdown(carnet().lines(), etapes, about, tout = true))
        assertFalse("## En bref" in Rapport.markdown(carnet().lines(), etapes, about, tout = true, micro = true))
        assertFalse("## En bref" in Rapport.markdown(carnet().lines(), etapes, about, tout = true, scenarios = true))
        assertFalse("## En bref" in Rapport.markdown(carnet().lines(), etapes, about, tout = true, enBref = false))
    }

    /** Review: a test the robot failed again after its one replay is not promised another one. */
    @Test
    fun aRobotFailureAlreadyReplayedIsNotPromisedAgain() {
        val c = Carnet(File(tmp.root, "c3.tsv"))
        val one = etapes.filter { it.name == "robot" }
        c.add(Carnet.DEBUT, "robot"); c.add(Carnet.ECHEC, "robot", "pad_3 touché sous une autre fenêtre")
        assertEquals("À faire ensuite : relance « Tout tester », les ratés du robot se rejouent une fois.", Rapport.enBref(c.lines(), one).last())
        c.add(Carnet.NOTE, "robot", Reprise.REJOUEE_ROBOT)
        c.add(Carnet.DEBUT, "robot"); c.add(Carnet.ECHEC, "robot", "pad_3 touché sous une autre fenêtre")
        assertEquals("À faire ensuite : rien, aucun bug de l'appli.", Rapport.enBref(c.lines(), one).last())
    }
}
