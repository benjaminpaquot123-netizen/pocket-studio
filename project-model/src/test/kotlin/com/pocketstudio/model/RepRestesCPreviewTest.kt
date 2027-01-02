package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** REP-RESTES-C, APERCU-TICS: what the song's timeline draws of a part's notes sits where they play, from the first step to the last. */
class RepRestesCPreviewTest {
    private val tick = NoteClip.TICKS_PER_STEP

    /** The two ways to ask for a part's preview give the same picture: nothing is converted twice, nothing is left in ticks. */
    @Test
    fun bothPreviewsAreTheSame() {
        val clip = NoteClip(16, listOf(Note(0, 2 * tick, 48), Note(8 * tick, tick / 2, 72), Note(15 * tick, tick, 60)))
        val p = Project(synthNotes = clip, tracks = listOf(InstrumentTrack(3, "Piste 2", notes = clip))).sanitized()
        for (key in listOf(SongPart.inst(0), SongPart.inst(3))) {
            val preview = p.clipPreview(p.scene, key)
            assertEquals(key, listOf(0 to 2, 8 to 1, 15 to 1), preview.marks.map { it.start to it.length }.sortedBy { it.first })
            assertEquals(key, p.clipPreviewInSteps(p.scene, key), preview)
        }
    }

    @Test
    fun everyNoteIsDrawnAtItsPlaceFromStartToEnd() {
        val notes = NoteClip(32, (0 until 32 step 4).map { Note(it * tick, 2 * tick, 48 + it) } + Note(31 * tick, tick, 90))
        val p = Project(synthNotes = notes).sanitized()
        val preview = p.clipPreviewInSteps(p.scene, SongPart.inst(0))
        assertEquals(32, preview.steps)
        assertEquals((0 until 32 step 4).map { it to 2 } + (31 to 1), preview.marks.map { it.start to it.length }.sortedBy { it.first })
    }
}
