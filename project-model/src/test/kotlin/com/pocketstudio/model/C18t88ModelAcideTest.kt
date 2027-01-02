package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.random.Random

/** Lot C18T-88: a new line in one part leaves the others as they sound. */
class C18t88ModelAcideTest {
    private fun line(vararg gates: Int) = AcidPattern(length = 16, root = 36, steps = List(AcidPattern.MAX_STEPS) { AcidStep(gate = it in gates) })

    /** Two parts: the 303 written in the first, the second shown and empty; « Générer » there. The pitches of the first. */
    private fun firstPartAfterGenerate(harmony: Harmony): Pair<List<Int>, List<Int>> {
        val p = Project(acid = line(0, 4, 8), harmony = harmony).sanitized().switchScene(1).sanitized()
        assertEquals("the second part is shown", 1, p.scene)
        fun pitches(q: Project) = q.sceneView(0).acid.let { a -> a.steps.take(a.length).filter { it.gate }.map { a.root + it.note + 12 * it.octave } }
        val q = WizardAcid.generatedIn(p, Random(1)).sanitized()
        return pitches(p) to pitches(q)
    }

    @Test
    fun generateInOnePartLeavesTheLineOfTheOthers() {
        val (before, after) = firstPartAfterGenerate(Harmony(9, Scale.Minor))
        assertEquals(before, after)
    }
}
