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

    /** The bass pushed with the drums: no bar for the push alone either. */
    @Test
    fun aBassPushedWithTheDrumsHasNoEmptyBar() {
        val ticks = (0 until 4).map { 384 + it * 96 - 9 }
        val p = P38Midi.foreign(*(ticks.map { P38Midi.hit(it) } + ticks.map { P38Midi.note(it, 36, 20) }).toTypedArray()).project
        assertEquals(16 to 16, p.drums.steps to p.synthNotes.steps)
        assertEquals(listOf(0, 4, 8, 12), P38Midi.run { p.on(0) })
        assertEquals(listOf(0, 87, 183, 279), P38Midi.run { p.synthNotes.places() })
    }

    /** Swung very hard by hand, no two alike: each hat on its step, and the swing not taken is said. */
    @Test
    fun aVeryLateSwingByHandKeepsEveryHit() {
        val late = listOf(13, 17, 15, 14, 16, 13, 17, 15)
        val imported = P38Midi.foreign(*(0 until 16).map { P38Midi.hit(it * 24 + if (it % 2 == 1) late[it / 2] else it / 2 % 3, 42) }.toTypedArray())
        assertEquals((0..15).toList(), P38Midi.run { imported.project.on(5) })
        assertEquals(true, imported.swingLeft)
    }

    /** A file of very many hits just before a bar line is read in no time. */
    @Test(timeout = 10_000)
    fun aHugeFileIsReadQuickly() {
        assertEquals(16, P38Midi.foreign(*Array(150_000) { P38Midi.hit(if (it == 0) 0 else 384 - 8, 36 + it % 3) }).project.drums.steps)
    }

    /** Straight eighths played some five ticks early: no hard swing, whatever side of a hair each hit is on. */
    @Test
    fun straightEighthsPlayedEarlyStayOnTheirSteps() {
        val hats = listOf(379, 427, 475, 522, 571, 618, 667, 714, 763, 811, 859, 906, 955, 1003, 1052, 1100)
        val kicks = listOf(379, 571, 764, 955)
        val p = P38Midi.foreign(*(hats.map { P38Midi.hit(it, 42) } + kicks.map { P38Midi.hit(it) }).toTypedArray()).project
        assertEquals((0 until 32 step 2).toList(), P38Midi.run { p.on(5) })
        assertEquals(listOf(0, 8, 16, 24), P38Midi.run { p.on(0) })
        assertEquals(32, p.drums.steps)
    }

    /** Sixteenths played loosely: two of them near each other are no roll. */
    @Test
    fun looseSixteenthsKeepEveryStep() {
        for ((step, ticks) in listOf(5 to (125 to 136), 4 to (98 to 109), 4 to (98 to 110))) {
            val played = IntArray(16) { if (it == step) ticks.first else if (it == step + 1) ticks.second else it * 24 }
            assertEquals("$ticks", (0..15).toList(), P38Midi.run { played(*played).project.on(0) })
        }
    }

    /** Two hits near each other on the very last step, by hand: no bar of music is added for the second. */
    @Test
    fun aLooseRollOnTheLastStepAddsNoBar() {
        val imported = played(*(0 until 31).map { it * 24 }.toIntArray(), 743, 757)
        assertEquals(32 to 33, imported.project.drums.steps to imported.drumHits)
    }

    /** A pickup on the last sixteenth of a bar, swung hard: it stays there, and the file starts on its bar. */
    @Test
    fun aHardSwungPickupKeepsItsStep() {
        for (late in 4..16) for (pitch in listOf(36, 38)) {
            val hats = (16 until 48).map { P38Midi.hit(it * 24 + if (it % 2 == 1) late else 0, 42) }
            val kicks = listOf(16, 24, 32, 40).map { P38Midi.hit(it * 24) }
            val imported = P38Midi.foreign(P38Midi.hit(15 * 24 + late, pitch), *(kicks + hats).toTypedArray())
            P38Midi.run {
                assertEquals("$late", (if (pitch == 36) listOf(15) else emptyList()) + listOf(16, 24, 32, 40), imported.project.on(0))
                if (pitch == 38) assertEquals("$late", listOf(15), imported.project.on(MidiFile.padFor(38)!!))
            }
            assertEquals("$late", 48, imported.project.drums.steps)
        }
    }
}
