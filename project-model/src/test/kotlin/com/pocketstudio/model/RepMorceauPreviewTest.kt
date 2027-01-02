package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T17-97: the notes of a block of the timeline sit where they play, in steps (the piano roll keeps ticks). */
class RepMorceauPreviewTest {
    private val tick = NoteClip.TICKS_PER_STEP

    @Test
    fun notesArePlacedInSteps() {
        val p = Project(synthNotes = NoteClip(16, listOf(Note(0, 2 * tick, 48), Note(8 * tick, tick / 2, 72)))).sanitized()
        val preview = p.clipPreviewInSteps(p.scene, "inst:0")
        assertEquals(16, preview.steps)
        assertEquals(listOf(0 to 2, 8 to 1), preview.marks.map { it.start to it.length }.sortedBy { it.first })
    }

    @Test
    fun drumsAreLeftAsTheyAre() {
        val p = Project().sanitized()
        assertEquals(p.clipPreview(p.scene, SongPart.DRUMS), p.clipPreviewInSteps(p.scene, SongPart.DRUMS))
    }

    @Test
    fun anUnknownTrackOrSceneIsEmpty() {
        val p = Project().sanitized()
        assertTrue(p.clipPreviewInSteps(p.scene, "inst:99").isEmpty)
        assertTrue(p.clipPreviewInSteps(99, "inst:0").isEmpty)
    }
}
