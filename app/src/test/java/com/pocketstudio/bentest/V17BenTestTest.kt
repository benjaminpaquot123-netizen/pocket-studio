package com.pocketstudio.bentest

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** BenStudio Test v17 (Benjamin's v16 run, 2026-12-04, test 83 of 240). */
class V17BenTestTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private fun etape(name: String) = Etape(name, "Étape $name", 1_000) { "ok" }
    private fun l(kind: String, step: String, text: String = "") = Carnet.Ligne(0, kind, step, text)

    /**
     * V4: « Guide sur House » begun, left without its end (the run picked up past it), then fifteen tests played:
     * the step in progress is not « Guide sur House » any more.
     */
    @Test
    fun aStepLeftWithoutItsEndIsNotShownAsTheCurrentOneLater() {
        val steps = listOf(etape("guide_house")) + (1..15).map { etape("t$it") }
        val lines = listOf(l(Carnet.DEBUT, "guide_house")) + (1..15).flatMap { listOf(l(Carnet.DEBUT, "t$it"), l(Carnet.REUSSI, "t$it")) }
        val p = Progression.de(lines, steps)
        assertNull(p.enCours)
        assertEquals(15, p.joues)
        // The next test begun is the one shown, with its place.
        val p2 = Progression.de(lines + l(Carnet.DEBUT, "guide_house"), steps)
        assertEquals("Étape guide_house", p2.label)
        assertEquals(1, p2.numero)
    }

    @Test
    fun theLastTestBegunIsTheCurrentOne() {
        val steps = listOf(etape("a"), etape("b"), etape("c"))
        val p = Progression.de(listOf(l(Carnet.DEBUT, "a"), l(Carnet.REUSSI, "a"), l(Carnet.DEBUT, "b")), steps)
        assertEquals("b", p.enCours)
        assertEquals("Étape b", p.label)
        assertEquals(2 to 3, p.numero to p.total)
        assertEquals(1, p.joues)
    }

    @Suppress("unused")
    private fun carnet() = Carnet(File(tmp.root, "c.tsv"))
}

/** V3: « Contrôler puis découvrir » and « Tout tester » in parts of 30 tests at most. */
class V17PartiesTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private fun l(kind: String, step: String, text: String = "") = Carnet.Ligne(0, kind, step, text)
    private val played = ArrayList<String>()
    private fun etapes(n: Int) = (1..n).map { i -> Etape("t$i", "Test $i", 1_000) { played += "t$i"; "ok" } }

    @Test
    fun aLongRunIsPlayedInPartsOfThirtyAndNoTestTwice() {
        val carnet = Carnet(File(tmp.root, "c.tsv"))
        val steps = etapes(70)
        fun passage() = Passage(carnet, steps, compteur = true, partie = 30)
        passage().run()
        assertEquals(30, played.size)
        assertFalse(passage().finished())
        assertEquals("Partie 1 sur 3 finie", Progression.de(carnet.lines(), steps).partieFinie)
        passage().run()
        assertEquals(60, played.size)
        assertEquals("Partie 2 sur 3 finie", Progression.de(carnet.lines(), steps).partieFinie)
        passage().run()
        assertEquals(steps.map { it.name }, played)
        assertTrue(passage().finished())
        assertNull(Progression.de(carnet.lines(), steps).partieFinie)
        assertEquals(70, Progression.de(carnet.lines(), steps).joues)
    }

    /** v16's logbook (83 played, the 84th begun when the update killed the app): the next part plays it again, then 29 more. */
    @Test
    fun aTestCutByAnUpdateResumesInTheNextPart() {
        val carnet = Carnet(File(tmp.root, "c.tsv"))
        val steps = etapes(240)
        (1..83).forEach { carnet.add(Carnet.DEBUT, "t$it"); carnet.add(Carnet.REUSSI, "t$it") }
        carnet.add(Carnet.DEBUT, "t84")
        Passage(carnet, steps, partie = 30).run()
        assertEquals((84..113).map { "t$it" }, played)
        val lines = carnet.lines()
        assertTrue(lines.none { it.kind == Carnet.PLANTAGE })
        assertEquals(113, Progression.de(lines, steps).joues)
        assertEquals("Partie 1 sur 5 finie", Progression.de(lines, steps).partieFinie)
    }

    /** A test that kills the app every time is played twice at most, then noted as a crash: the run always ends. */
    @Test
    fun aTestCutTwiceIsACrash() {
        val carnet = Carnet(File(tmp.root, "c.tsv"))
        val steps = etapes(3)
        carnet.add(Carnet.DEBUT, "t1")
        Passage(carnet, listOf(Etape("t1", "Test 1", 1_000) { throw ThreadDeath() }) + steps.drop(1), partie = 30).let { p ->
            runCatching { p.run() }
        }
        Passage(carnet, steps, partie = 30).run()
        val lines = carnet.lines()
        assertEquals(1, lines.count { it.kind == Carnet.PLANTAGE && it.step == "t1" })
        assertEquals(listOf("t2", "t3"), played)
        assertTrue(lines.any { it.kind == Carnet.FINI })
    }
}
