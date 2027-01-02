package com.pocketstudio.bentest

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Lot L07 (BenStudio Test's robot: the known defects of v16 to v18, and the retour of v18). */
class L07BenTestTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private fun l(kind: String, step: String, text: String = "", at: Long = 0) = Carnet.Ligne(at, kind, step, text)

    /** RV-R4: a step whose last light is grey (not measured) is « non concluant », never a success. */
    @Test
    fun aGreyStepIsNotConclusiveNotASuccess() {
        val steps = listOf(Etape("a", "Étape A", 1_000) { "ok" }, Etape("b", "Étape B", 1_000) { "ok" })
        val lines = listOf(
            l(Carnet.DEBUT, "a"), l(Carnet.FEU, "a", "vert"), l(Carnet.REUSSI, "a", "ok"),
            l(Carnet.DEBUT, "b"), l(Carnet.FEU, "b", "non concluant;pas de son lu"), l(Carnet.REUSSI, "b", "fini"),
        )
        assertEquals("1 réussie, 0 ratée, 0 plantage, 1 non concluante", Rapport.bilan(lines, steps).verdict())
        val md = Rapport.markdown(lines, steps, emptyList())
        val rowB = md.lines().first { it.startsWith("| Étape B") }
        assertTrue(rowB, "⚪ non concluant" in rowB)
        assertFalse(rowB, "réussie" in rowB)
        assertTrue("| Étape A | ✅ réussie" in md)
        val tout = Rapport.markdown(lines, steps, emptyList(), tout = true)
        assertFalse(tout.lines().first { it.startsWith("| Étape B") }.contains("✅"))
    }
    /** V18-9: a note written during a step without its name (a robot helper's) carries the step's name in the logbook. */
    @Test
    fun everyNoteWrittenDuringAStepCarriesItsName() {
        val carnet = Carnet(tmp.newFile("carnet.tsv"))
        val step = Etape("mix_top", "Haut du Mix", 60_000) { carnet.add(Carnet.NOTE, "", "retour en haut du Mix"); "ok" }
        Passage(carnet, listOf(step)).run()
        val note = carnet.lines().first { it.kind == Carnet.NOTE && it.text == "retour en haut du Mix" }
        assertEquals("mix_top", note.step)
        // Outside a step, an empty name stays empty (the run's own lines).
        carnet.add(Carnet.NOTE, "", "après")
        assertEquals("", carnet.lines().last().step)
    }
    /** V17-4: in a run in parts, a crash read during a test stays a crash (not a note, and not played again into a success). */
    @Test
    fun aCrashReadDuringATestInPartsStaysACrash() {
        val carnet = Carnet(tmp.newFile("c.tsv"))
        val played = mutableListOf<String>()
        val steps = (1..3).map { i -> Etape("t$i", "Test $i", 1_000) { played += "t$i"; "ok" } }
        carnet.add(Carnet.DEBUT, "t1")
        Passage(carnet, steps, partie = 30, crashText = { "java.lang.IllegalStateException: boom" }).run()
        val lines = carnet.lines()
        assertEquals(1, lines.count { it.kind == Carnet.PLANTAGE && it.step == "t1" && "boom" in it.text })
        assertEquals(listOf("t2", "t3"), played)
        assertEquals("0 réussie, 0 ratée, 1 plantage", Rapport.bilan(lines, steps.take(1)).verdict())
    }
    /** V17-3: « Envoyer le rapport maintenant » during a run (the share menu over the robot's screen) is not an exit of the app. */
    @Test
    fun sendingTheReportDuringARunIsNotAnExit() {
        val carnet = Carnet(tmp.newFile("s.tsv"))
        var back = 0
        val s = Sorties(carnet) { back++ }
        s.etape = "style_techno"
        s.envoi()
        s.arret()
        s.retour()
        assertTrue(carnet.lines().none { it.kind == Carnet.FAUSSE || it.kind == Carnet.NOTE })
        assertEquals(0, back)
        // Once the studio is in front again, a real exit is noted again.
        s.arret()
        s.retour()
        assertEquals(1, carnet.lines().count { it.kind == Carnet.FAUSSE })
    }

    /** V16-11: the stop of an older studio while a new one is in front (the app's own screen) is not an exit. */
    @Test
    fun anOldStudioStoppingUnderANewOneIsNotAnExit() {
        val carnet = Carnet(tmp.newFile("r.tsv"))
        var back = 0
        val s = Sorties(carnet) { back++ }
        s.etape = "endurance"
        s.arret(remplace = true)
        s.retour()
        assertTrue(carnet.lines().none { it.kind == Carnet.FAUSSE })
        assertEquals(0, back)
    }
}

/** V17-2: the app killed between two tests (no test open, no part over): the home still offers « Reprendre ». */
class L07RepriseTest {
    private fun l(kind: String, step: String) = Carnet.Ligne(0, kind, step, "")
    private val steps = (1..5).map { Etape("t$it", "Test $it", 1_000) { "ok" } }

    @Test
    fun anAppKilledBetweenTwoTestsOffersToResumeAtTheNextOne() {
        val lines = (1..2).flatMap { listOf(l(Carnet.DEBUT, "t$it"), l(Carnet.REUSSI, "t$it")) }
        assertEquals("Test 3", Robot.interrompu(Progression.de(lines, steps), lines, steps))
    }

    @Test
    fun nothingPlayedOrARunOverOffersNothing() {
        assertNull(Robot.interrompu(Progression.de(emptyList(), steps), emptyList(), steps))
        val over = steps.flatMap { listOf(l(Carnet.DEBUT, it.name), l(Carnet.REUSSI, it.name)) } + l(Carnet.FINI, "")
        assertNull(Robot.interrompu(Progression.de(over, steps), over, steps))
    }

    @Test
    fun aTestLeftOpenIsTheOneNamed() {
        val lines = listOf(l(Carnet.DEBUT, "t1"), l(Carnet.REUSSI, "t1"), l(Carnet.DEBUT, "t2"))
        assertEquals("Test 2", Robot.interrompu(Progression.de(lines, steps), lines, steps))
    }
}
