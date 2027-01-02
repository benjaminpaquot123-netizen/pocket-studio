package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot P-08 (S-67-5): past what a loop holds, the last notes played stay, not the first ones. */
class P08LastNotesTest {
    /** 600 notes over eight bars; the last bar is the only one above 100. */
    private fun played(): List<PlayedMemory.KeptNote> = (0 until 600).map { i ->
        PlayedMemory.KeptNote(0, if (i >= 525) 101 + i % 20 else 30 + i % 60, 0.8f, i * 128.0 / 600, 0.5)
    }

    @Test
    fun aRecordedCellKeepsTheLastNotesPlayed() {
        val p = Project().withRecordedCell("inst:0", 0, played(), emptyList(), 0.0, 128.0)!!
        val notes = p.sceneView(0).synthNotes.notes
        assertTrue("${notes.size}", notes.size <= NoteClip.MAX_NOTES)
        assertEquals("the last bar whole", 75, notes.count { it.pitch > 100 })
    }

    @Test
    fun whatWasJustPlayedKeepsItsLastNotes() {
        val before = NoteClip(128, listOf(Note(0, 24, 20)))
        val clip = before.withCaptured(PlayedMemory.Capture(played(), emptyList(), 0, 8, true), 0, 16)!!
        assertTrue("the note there before", clip.notes.any { it.pitch == 20 })
        assertEquals("the last bar whole", 75, clip.notes.count { it.pitch > 100 })
    }
}
