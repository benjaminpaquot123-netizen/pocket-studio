package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * SONS-21 (lot A): « Quand la tonalité du morceau est F ou A, la 303 part de cette note et
 * « Génère » donne des notes de cette tonalité. »
 */
class LotASons21Test {
    private fun check(harmony: Harmony) {
        repeat(20) { seed ->
            val project = Project().copy(harmony = harmony, acid = AcidPattern())  // a line on C
            val line = WizardAcid.generateFor(project, Random(seed))
            assertEquals("the 303 starts from the key's note", Math.floorMod(harmony.root, 12), Math.floorMod(line.root, 12))
            line.steps.take(line.length).filter { it.gate }.forEach { s ->
                val pitch = line.root + s.note + 12 * s.octave
                assertTrue("note $pitch in ${harmony.root} ${harmony.scale}", harmony.inScale(pitch))
            }
        }
    }

    @Test
    fun inFTheLineStartsOnFAndStaysInF() = check(Harmony(5, Scale.Major))

    @Test
    fun inATheLineStartsOnAAndStaysInA() = check(Harmony(9, Scale.Minor))

    @Test
    fun aLockedStepKeepsItsPitchWhenTheRootMoves() {
        val base = AcidPattern()
        val steps = base.steps.toMutableList().also { it[0] = AcidStep(note = 7, gate = true) }  // G over C
        val project = Project().copy(harmony = Harmony(5, Scale.Major), acid = base.copy(steps = steps, locked = setOf(0)))
        val line = WizardAcid.generateFor(project, Random(1))
        val s = line.steps[0]
        assertEquals(base.root + 7, line.root + s.note + 12 * s.octave)
    }
}
