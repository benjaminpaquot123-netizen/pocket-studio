package com.pocketstudio.bentest

import org.junit.Assert.assertEquals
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
