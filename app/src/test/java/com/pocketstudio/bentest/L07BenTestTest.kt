package com.pocketstudio.bentest

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
}
