package com.pocketstudio.app.export

import com.pocketstudio.model.ArpMode
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.MidiFile
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Performance
import com.pocketstudio.model.Project
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The MIDI file the export writes (the same call as the app's « MIDI » export), read back. */
class L20MidiTest {
    private fun written(p: Project) = MidiFile.read(MidiFile.export(p)).notes

    /** REV-20: « L'export MIDI garde deux notes identiques qui se chevauchent. » */
    @Test
    fun twoOverlappingNotesOfOnePitchAreBothKept() {
        val clip = NoteClip(steps = 16, notes = listOf(Note(0, 96, 60), Note(48, 24, 60)))
        val notes = written(Project(synthNotes = clip)).filter { it.channel == 0 && it.pitch == 60 }
        assertEquals(listOf(0, 48), notes.map { it.start })
        notes.zipWithNext().forEach { (a, b) -> assertTrue(a.start + a.length <= b.start) }
    }

    /** REV-60: « L'export MIDI contient arpèges et roulements. » */
    @Test
    fun arpeggiosAndRollsAreInTheFile() {
        val chord = listOf(Note(0, 96, 60), Note(0, 96, 64), Note(0, 96, 67))
        val arp = NoteClip(steps = 16, notes = chord, performance = Performance(arp = ArpMode.Up, arpRate = 24))
        assertEquals(listOf(60, 64, 67, 60), written(Project(synthNotes = arp)).filter { it.channel == 0 }.take(4).map { it.pitch })
        val drums = DrumPattern().toggle(2, 4).cycleRepeats(2, 4).cycleRepeats(2, 4).cycleRepeats(2, 4)
        val hits = written(Project(drums = drums)).filter { it.channel == MidiFile.DRUM_CHANNEL && it.start < 16 * NoteClip.TICKS_PER_STEP }
        assertEquals(4, hits.size)
    }
}
