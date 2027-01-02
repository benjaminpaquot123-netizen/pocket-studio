package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-91A (C18-rythme-238): importing a MIDI file too long or with too many channels tells what was left out. */
class C18t91aMidiLeftOutTest {
    private val step = NoteClip.TICKS_PER_STEP
    private fun note(channel: Int, pitch: Int, atStep: Int) = MidiNote(channel, pitch, atStep * step, step, 100)
    private fun import(notes: List<MidiNote>) = MidiFile.importCounted(Project(), MidiFile.Content(notes, 120.0))

    /** 32 bars of one note: the second half is past the longest loop. */
    @Test fun aFileTooLongCountsTheNotesPastTheLoop() {
        val r = import((0 until 32).map { note(0, 60, it * 16) })
        assertEquals(16, r.project.synthNotes.notes.size)
        assertEquals(MidiFile.LeftOut(notes = 16), r.leftOut)
        assertTrue(r.leftOut.any)
    }

    /** The drums past the loop count as well. */
    @Test fun drumHitsPastTheLoopAreCounted() = assertEquals(MidiFile.LeftOut(notes = 4), import((0 until 20).map { note(9, 36, it * 16) }).leftOut)

    /** More notes than a clip takes: the ones cut are counted. */
    @Test fun notesPastTheClipsRoomAreCounted() {
        val notes = (0 until 256).flatMap { s -> listOf(60, 64, 67).map { note(0, it, s) } }
        val r = import(notes)
        assertEquals(MidiFile.LeftOut(notes = notes.size - r.project.synthNotes.notes.size), r.leftOut)
        assertEquals(NoteClip.MAX_NOTES, r.project.synthNotes.notes.size)
    }

    /** Nine channels: the project holds eight tracks, one channel stays out. */
    @Test fun aFileWithTooManyChannelsCountsTheOnesLeftOut() {
        val r = import((0 until 9).flatMap { c -> listOf(note(c, 60, 0), note(c, 62, 4)) })
        assertEquals(8, r.project.instrumentTracks.size)
        assertEquals(MidiFile.LeftOut(channels = 1), r.leftOut)
    }

    /** The drum notes no pad plays. */
    @Test fun drumNotesWithoutAPadAreCounted() = assertEquals(MidiFile.LeftOut(drumsWithoutPad = 2), import(listOf(note(9, 36, 0), note(9, 27, 4), note(9, 27, 8))).leftOut)

    /** A short file arrives whole: nothing to say, a roll read as one step included. */
    @Test fun controlAShortFileLeavesNothingOut() {
        val roll = listOf(0, 12).map { MidiNote(9, 36, it, 6, 100) }
        assertFalse(import(roll + note(0, 60, 0) + note(1, 64, 20)).leftOut.any)
    }

    /** The import as it was is the same project. */
    @Test fun controlImportIntoGivesTheSameProject() {
        val content = MidiFile.Content((0 until 32).map { note(0, 60, it * 16) }, 120.0)
        assertEquals(MidiFile.importCounted(Project(), content).project, MidiFile.importInto(Project(), content))
    }
}
