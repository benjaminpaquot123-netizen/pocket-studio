package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** S-91-1: « J'importe un rythme joué en avance ou très swingué : chaque coup garde sa case, aucun ne disparaît sans être compté, et aucune mesure vide ne s'ajoute. » */
class P38EarlyTest {
    private fun back(steps: IntArray, ms: Float, swing: Double = 0.0, bpm: Double = 120.0, repeats: Int = 1, length: Int = 16) =
        P38Midi.back(Project(tempoBpm = bpm, swing = swing, drums = P38Midi.beat(0 to steps.associateWith { Hit(0.8f, offset = ms, repeats = repeats) }, steps = length)))

    /** Every push of the app (50 ms at most), with every swing, slow or fast: the same steps, the same loop. */
    @Test
    fun aBeatPushedOrPulledComesBackOnItsSteps() {
        val steps = intArrayOf(0, 3, 4, 7, 8, 11, 15)
        for (ms in listOf(-50f, -30f, -12f, 25f, 50f)) for (swing in listOf(0.0, 0.33, 0.6, 0.75)) for (bpm in listOf(80.0, 140.0, 200.0)) {
            val back = back(steps, ms, swing, bpm)
            assertEquals("moved $ms ms, swing $swing, $bpm BPM", steps.toList() to 16, P38Midi.run { back.on(0) } to back.drums.steps)
        }
    }

    @Test
    fun rollsPlayedEarlyKeepTheirSteps() {
        val back = back(intArrayOf(1, 6, 9), -40f, 0.5, 140.0, repeats = 3)
        assertEquals(listOf(1, 6, 9), P38Midi.run { back.on(0) })
    }

    /** Two hits of one pad moved onto one instant: one note in the file, both steps back. */
    @Test
    fun twoHitsOnOneInstantAreBothBack() {
        val hits = mapOf(4 to Hit(0.8f, offset = 50f), 5 to Hit(0.8f, offset = -50f))
        val back = P38Midi.back(Project(tempoBpm = 150.0, drums = P38Midi.beat(0 to hits)))
        assertEquals(listOf(4, 5), P38Midi.run { back.on(0) })
    }

    // Another program's file.

    private fun played(vararg ticks: Int) = P38Midi.foreign(*ticks.map { P38Midi.hit(it) }.toTypedArray())

    /** The first hit pushed before its bar line: no bar for it alone, and the whole beat stays on its steps. */
    @Test
    fun aBeatPushedBeforeItsBarHasNoEmptyBar() {
        val p = played(384 - 9, 480 - 9, 576 - 9, 672 - 9).project
        assertEquals(listOf(0, 4, 8, 12) to 16, P38Midi.run { p.on(0) } to p.drums.steps)
    }

    /** Swung as hard as it goes: the odd steps are nearer to the next one. */
    @Test
    fun aVeryLateSwingStaysOnTheOddSteps() {
        val p = played(*IntArray(16) { it * 24 + if (it % 2 == 1) 16 else 0 }).project
        assertEquals((0..15).toList() to 16, P38Midi.run { p.on(0) } to p.drums.steps)
    }

    /** A pickup of the next bar, its pad already on the last step: it is not lost under the other. */
    @Test
    fun aHitPushedIntoATakenStepIsNotLost() {
        val p = played(0, 360, 384 - 8)
        assertEquals(listOf(0, 15, 16), P38Midi.run { p.project.on(0) })
        assertEquals(0, p.leftOut.notes)
    }

    /** Green control: alone there, it adds no bar. */
    @Test
    fun control_aHitPushedAtTheEndAddsNoBar() = assertEquals(16, played(0, 384 - 8).project.drums.steps)
}
