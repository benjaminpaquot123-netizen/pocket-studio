package com.pocketstudio.bentest

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Lot R2 (docs/audits/ultra/PLAN-ROBOT.md, D4 D6 D8 D10): who is at fault. A control the robot could not play is the
 * robot's (never « ❌ ça ne marche pas »), a phone that closed the app is no crash, one missing mark is said once, and
 * the report speaks French only.
 */
@RunWith(RobolectricTestRunner::class)
class ClassementFauteTest {
    @get:Rule val tmp = TemporaryFolder()

    private val ids = RecetteRobot.RECETTES.keys.toList()

    private fun feu(id: String, at: Long, mot: String, why: String) =
        Carnet.Ligne(at, Carnet.FEU, RecetteRobot.scenarioId(id), "$mot;$why")

    private fun recette() = Recette.Carnet(File(tmp.newFolder(), "recette.tsv"))

    private fun noter(vararg lines: Carnet.Ligne): Map<String, Recette.Note> {
        val r = recette()
        RecetteRobot.reporter(lines.toList(), r)
        return r.lire()
    }

    // D4: a mark the robot could not find, reach or read is the robot's, never « ça ne marche pas ».
    @Test fun aMarkTheRobotCouldNotFindIsNeverTheAppsFault() {
        val causes = listOf(
            "rouge" to "« pad_x » introuvable (pas à l'écran)",
            "rouge" to "nothing tagged pad_x after 15000 ms",
            "rouge" to "« pad_x » est hors de l'écran : sa place ne se lit pas",
            "rouge" to "« pad_x » : coupé par le bord de l'écran",
            "non concluant" to "« pad_x » introuvable (pas à l'écran)",
        )
        for ((mot, why) in causes) {
            val n = noter(feu(ids[0], 1, mot, why))[ids[0]]
            assertNotNull("$why: no answer", n)
            assertTrue("$why: ${n!!.reponse}", n.reponse != Recette.Reponse.NON)
            assertTrue("$why: ${n.texte}", "🤖 le robot n'a pas pu vérifier" in n.texte)
        }
    }

    // D4 limit: « n'apparaît pas » after gestures that worked is not sorted alone: it stays ❌, « à confirmer ».
    @Test fun aMarkThatNeverShowsStaysRedToConfirm() {
        val n = noter(feu(ids[0], 1, "rouge", "« pad_x » n'apparaît pas [écran : launch_demo, launch_learn]"))[ids[0]]!!
        assertEquals(Recette.Reponse.NON, n.reponse)
        assertTrue(n.texte, "à confirmer" in n.texte)
        assertFalse(n.texte, "n'a pas pu vérifier" in n.texte)
    }

    private fun plantage(text: String) = listOf(
        Carnet.Ligne(1, Carnet.DEBUT, "s", ""),
        Carnet.Ligne(2, Carnet.FAUSSE, "s", ""),
        Carnet.Ligne(3, Carnet.PLANTAGE, "s", text),
    )

    // D10: the four ways Android writes a swipe from the recent apps.
    @Test fun aSwipedAwayAppIsThePhonesDoingNotACrash() {
        val sorties = listOf(
            Reprise.raisonSortie(10, 0, "SwipeUpClean"),
            Reprise.raisonSortie(13, 0, "SwipeUpClean"),
            Reprise.raisonSortie(2, 9, "SwipeUpClean"),
            Reprise.raisonSortie(11, 0, "OneKeyClean"),
        )
        for (s in sorties) {
            assertTrue(s, s.startsWith(Reprise.TELEPHONE_FERME))
            val lines = plantage(s)
            assertTrue(s, Reprise.causeTelephone(lines, "s"))
            assertTrue(s, Reprise.causeRobot(lines, "s"))
            // Never « crash » and « played again » at once.
            assertTrue(s, Reprise.aRejouer(lines, listOf("s")).isEmpty())
            assertEquals(s, 0, Rapport.bilan(lines, listOf(Etape("s", "S", 1000) { "" })).plantages)
            assertTrue(s, Reprise.messageRetour(lines)!!.contains("le téléphone a fermé l'appli"))
        }
        // An older logbook: v24 wrote Android's words raw.
        assertTrue(Reprise.causeTelephone(plantage("arrêtée par l'utilisateur : SwipeUpClean"), "s"))
    }

    // D10 limit: a real exception of the app stays the app's.
    @Test fun aRealExceptionStaysTheApps() {
        val lines = plantage("java.lang.IllegalStateException: boom\n\tat com.pocketstudio.app.Main.run(Main.kt:12)")
        assertFalse(Reprise.causeTelephone(lines, "s"))
        assertFalse(Reprise.causeRobot(lines, "s"))
        assertEquals(1, Rapport.bilan(lines, listOf(Etape("s", "S", 1000) { "" })).plantages)
        assertEquals(null, Reprise.messageRetour(lines))
    }

    // D6: the same mark missing three times in a row is said once, then « même cause que le contrôle d'avant ».
    @Test fun theSameMissingMarkIsSaidOnce() {
        val why = "« tab_Plus » introuvable (pas à l'écran)"
        val notes = noter(feu(ids[0], 1, "rouge", why), feu(ids[1], 2, "rouge", why), feu(ids[2], 3, "rouge", why))
        val textes = ids.take(3).map { notes[it]!!.texte }
        assertEquals(textes.toString(), 1, textes.count { "introuvable" in it })
        assertTrue(textes[0], "introuvable" in textes[0])
        for (t in textes.drop(1)) assertTrue(t, "même cause que le contrôle d'avant" in t)
    }

    // D8: no English sentence in what the report shows of the robot's messages.
    @Test fun theReportSpeaksFrenchOnly() {
        val anglais = Regex("\\b(nothing|tagged|after|still|there|once|busy|thread|neither|nor|closed|enabled|or)\\b", RegexOption.IGNORE_CASE)
        val messages = listOf(
            "nothing tagged pad_x after 15000 ms",
            "nothing enabled tagged pad_x after 15000 ms",
            "nothing tagged pad_x after 15000 ms (pad)",
            "pad_x still there after 5000 ms",
            "pad_x is not there once after 5000 ms",
            "part sheet neither said « Fait » nor closed after 3000 ms",
            "main thread busy for 5000 ms",
            "nothing tagged pad_a or pad_b after 15000 ms",
        )
        for (m in messages) {
            val fr = Reprise.enFrancais(m)
            assertFalse("$m → $fr", anglais.containsMatchIn(fr))
            val n = noter(feu(ids[0], 1, "rouge", m))[ids[0]]!!
            assertFalse("$m → ${n.texte}", anglais.containsMatchIn(n.texte))
        }
        // The robot's own driver speaks French.
        val src = listOf("src/benTest/java/com/pocketstudio/bentest/InAppDriver.kt", "app/src/benTest/java/com/pocketstudio/bentest/InAppDriver.kt")
            .map(::File).first { it.exists() }.readText()
        val dits = Regex("(?:error|check|require)\\([^)]*\\)\\s*\\{?\\s*\"([^\"]*)\"|error\\(\"([^\"]*)\"").findAll(src)
            .map { it.groupValues[1] + it.groupValues[2] }.toList()
        assertTrue(dits.isNotEmpty())
        for (d in dits) assertFalse(d, anglais.containsMatchIn(d))
    }

    // Review of R2: a hand answer, or a different kind of cause, breaks the « same cause » chain.
    @Test fun theChainOnlyFollowsTheSameWrittenCause() {
        val r = recette()
        r.noter(ids[1], Recette.Reponse.OUI, "vu de mes yeux")
        val why = "« tab_Plus » introuvable (pas à l'écran)"
        RecetteRobot.reporter(listOf(feu(ids[0], 1, "rouge", why), feu(ids[1], 2, "rouge", why), feu(ids[2], 3, "rouge", why)), r)
        val n = r.lire()
        assertEquals("vu de mes yeux", n[ids[1]]!!.texte)
        assertTrue(n[ids[2]]!!.texte, "introuvable" in n[ids[2]]!!.texte)
        val m = noter(feu(ids[0], 1, "rouge", why), feu(ids[1], 2, "rouge", "« tab_Plus » n'apparaît pas [écran : x]"))
        assertEquals(Recette.Reponse.NON, m[ids[1]]!!.reponse)
        assertFalse(m[ids[1]]!!.texte, "même cause" in m[ids[1]]!!.texte)
    }

    // Review of R2: a « n'apparaît pas » mixed with a missing mark stays red; a swiped test is not replayed after an exit.
    @Test fun aMixedRedStaysRedAndASwipeIsNotReplayed() {
        val n = noter(feu(ids[0], 1, "rouge", "« a » n'apparaît pas [écran : x], « b » introuvable"))[ids[0]]!!
        assertEquals(Recette.Reponse.NON, n.reponse)
        assertFalse(Reprise.aRejouerApresSortie(plantage(Reprise.raisonSortie(10, 0, "SwipeUpClean")), "s"))
    }
}
