package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** S-58-4: « Une 808 en retard à la toute fin du morceau s'entend entière dans l'autre logiciel, pas presque muette. » */
class P38TailTest {
    /** The last step, moved 50 ms late at 300 BPM, a sixteenth: past the end of the song. */
    private fun late() = P38Midi.with808(P38Midi.beat(1 to P38Midi.line(15, offset = 50f))).copy(tempoBpm = 300.0)
    private fun last(p: Project) = P38Midi.file(p).notes.maxBy { it.start }

    @Test
    fun aLate808AtTheEndRingsInTheFile() = assertTrue("its length: ${last(late())}", last(late()).length >= 2 * P38Midi.STEP)

    /** 0,8 s at 120 BPM: as long as the one before it would ring alone. */
    @Test
    fun the808OfTheLastStepRingsAsLongAsAnother() {
        fun length(step: Int) = last(P38Midi.with808(P38Midi.beat(1 to P38Midi.line(step)))).length
        assertEquals(length(0), length(15))
    }

    @Test
    fun itComesBackAtTheEndOfTheSameLoop() {
        val back = P38Midi.back(late())
        assertEquals("the loop", 16, back.synthNotes.steps)
        val n = back.synthNotes.notes.single()
        assertTrue("at ${n.start}, ${n.length} long", n.start in 15 * P38Midi.STEP until 16 * P38Midi.STEP && n.length >= 2 * P38Midi.STEP)
    }

    /** Green control: a hit before another still ends where that one starts. */
    @Test
    fun control_an808EndsWhereTheNextStarts() {
        val notes = P38Midi.file(P38Midi.with808(P38Midi.beat(1 to P38Midi.line(0, 4)))).notes.sortedBy { it.start }
        assertEquals(96, notes.first().length)
    }
}
