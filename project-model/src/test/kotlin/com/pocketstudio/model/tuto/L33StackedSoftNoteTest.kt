package com.pocketstudio.model.tuto

import com.pocketstudio.model.Note
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * L33, REV-275: two notes stacked on one place (same pitch, same start), the loud one hid the soft one the user had
 * set in the « Force » lane: the step stayed undone with nothing to see. Acceptance: deux notes superposées dans le
 * tuto, la douce n'est pas masquée.
 */
class L33StackedSoftNoteTest {
    private val wanted = listOf(Note(0, 24, 60, 0.9f), Note(24, 24, 62, 0.5f))

    @Test
    fun theSoftNoteUnderALoudCopyCounts() {
        val mine = listOf(Note(0, 24, 60, 0.9f), Note(24, 24, 62, 0.4f), Note(24, 24, 62, 0.9f))
        assertTrue("my soft note hidden by its loud copy", TutoChecks.notesNuanced(mine, wanted))
    }

    @Test
    fun aLoudNoteAloneStillDoesNot() {
        assertFalse(TutoChecks.notesNuanced(listOf(Note(0, 24, 60, 0.9f), Note(24, 24, 62, 0.9f)), wanted))
    }
}
