package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** C18-rythme: the instrument a MIDI export announces for a track. Red on purpose; the `control_` test is green. */
class Cherche18RythmeModelProgrammeMidiTest {
    /** The programs announced (0xC0, the first track's channel) in the file of a song whose notes are on that track. */
    private fun programs(engine: Int, instrument: InstrumentChoice? = null): List<Int> {
        val p = Project(synthEngine = engine, instrument = instrument, synthNotes = NoteClip(16, listOf(Note(0, 24, 40)))).sanitized()
        val b = MidiFile.export(p)
        return (1 until b.size - 1).filter { b[it - 1].toInt() == 0 && (b[it].toInt() and 0xFF) == 0xC0 }.map { b[it + 1].toInt() }
    }

    @Test
    fun the808IsAnnouncedAsABass() {
        val said = programs(InstrumentTrack.ENGINE_808)
        assertTrue("programs $said: a bass is 32 to 39", said.isNotEmpty() && said.all { it in 32..39 })
    }

    @Test
    fun control_aBankInstrumentKeepsItsProgram() = assertEquals(listOf(33), programs(1, InstrumentChoice(0, 33, "Basse")))
}
