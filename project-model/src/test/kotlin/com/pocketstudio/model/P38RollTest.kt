package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** S-58-7: « J'importe un MIDI d'un autre logiciel avec un roulement : aucun coup du roulement ne traîne sur la case d'à côté. » */
class P38RollTest {
    private fun kick(vararg ticks: Int) = P38Midi.run { foreign(*ticks.map { hit(it) }.toTypedArray()).project.on(0) }

    @Test fun aRollOfTwoStaysOnItsStep() = assertEquals(listOf(0, 8), kick(0, 12, 192))
    @Test fun aRollOfThreeStaysOnItsStep() = assertEquals(listOf(0, 8), kick(0, 8, 16, 192))
    @Test fun aRollOfFourStaysOnItsStep() = assertEquals(listOf(0, 8), kick(0, 6, 12, 18, 192))
    @Test fun aRollOfEightStaysOnItsStep() = assertEquals(listOf(4), kick(*IntArray(8) { 96 + 3 * it }))
    @Test fun aRollOnTheLastStepAddsNoBar() = assertEquals(16, P38Midi.foreign(P38Midi.hit(0), P38Midi.hit(360), P38Midi.hit(372)).project.drums.steps)

    /** Several rolls one after the other, a snare's fill in 1/32. */
    @Test fun aFillOfRollsFillsItsStepsOnly() = assertEquals(listOf(12, 13, 14, 15), kick(*IntArray(8) { 288 + 12 * it }))

    /** Green control: two hits a step apart, one of them early, are two hits. */
    @Test fun control_twoHitsStayTwo() = assertEquals(listOf(3, 4), kick(72, 89))
    @Test fun control_twoPadsAreNotARoll() = assertEquals(listOf(1), P38Midi.run { foreign(hit(0), hit(16, 38)).project.on(2) })

    /** A roll with a hit missing is still one: none of it on the next step. */
    @Test fun aRollWithAHoleStaysOnItsStep() {
        assertEquals(listOf(0, 8), kick(0, 12, 18, 192))
        assertEquals(listOf(0, 8), kick(0, 6, 18, 192))
    }

    /** The hit of the next step is not the roll's last one. */
    @Test fun aRollLeavesTheNextStepItsHit() = assertEquals(listOf(1, 2), kick(27, 29, 32, 34, 37, 40, 42, 45, 48))
}
