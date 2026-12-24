package com.pocketstudio.app.export

import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.MidiFile
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.PadVoice
import com.pocketstudio.model.Project
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-58: the same two calls as « Partager en MIDI » and « Importer des notes » (RhythmViewModel), file to file. */
class C18t58MidiRoundTripTest {
    private fun written(p: Project) = MidiFile.read(MidiFile.export(p))

    /** A melody two bars after the drums, in 3/4: written, then read into another 3/4 song, it is where it was. */
    @Test
    fun aWaltzComesBackInTime() {
        val drums = DrumPattern(steps = 48).toggle(0, 0).toggle(2, 40)
        val p = Project(beatsPerBar = 3, drums = drums, synthNotes = NoteClip(steps = 48, notes = listOf(Note(24 * 24, 24, 60)))).sanitized()
        val back = MidiFile.importInto(Project(beatsPerBar = 3), written(p))
        assertEquals(48, back.drums.steps)
        assertEquals(setOf(0), back.drums.lanes[0].hits.keys)
        assertEquals(setOf(40), back.drums.lanes[2].hits.keys)
        assertEquals(listOf(24 * 24), back.synthNotes.notes.map { it.start })
    }

    /** The pad's 808 line, written then read: a track of notes, no drum hit. */
    @Test
    fun the808LineOfAPadComesBackAsNotes() {
        val drums = DrumPattern().toggle(1, 0).toggle(1, 8).withHitDetail(1, 8, 0f, 5)
        val p = Project(padVoices = mapOf(1 to PadVoice(PadVoice.BASS_808, mapOf(PadVoice.TUNE to 28f))), drums = drums).sanitized()
        val back = MidiFile.importInto(Project(), written(p))
        assertEquals(listOf(28 to 0, 33 to 8 * 24), back.synthNotes.notes.map { it.pitch to it.start })
        assertTrue(back.drums.lanes.all { it.hits.isEmpty() })
    }

    /** « Montant » and « Descendant » heard as such in the file, an 808 track announced as a bass. */
    @Test
    fun rollsAndThe808AreWrittenAsHeard() {
        fun roll(ramp: Int) = written(Project(drums = DrumPattern().toggle(2, 4).withRoll(2, 4, 4, ramp))).notes.map { it.velocity }
        assertEquals(listOf(64, 85, 106, 127), roll(1))
        assertEquals(listOf(127, 106, 85, 64), roll(-1))
        val b = MidiFile.export(Project(synthEngine = InstrumentTrack.ENGINE_808, synthNotes = NoteClip(notes = listOf(Note(0, 24, 40)))).sanitized())
        val at = (1 until b.size - 1).first { b[it - 1].toInt() == 0 && (b[it].toInt() and 0xFF) == 0xC0 }
        assertTrue("program ${b[at + 1]}", b[at + 1] in 32..39)
    }
}
