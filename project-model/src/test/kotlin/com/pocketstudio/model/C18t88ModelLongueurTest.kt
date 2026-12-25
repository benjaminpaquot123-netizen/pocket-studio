package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot C18T-88: a hummed bar is a bar of the song. */
class C18t88ModelLongueurTest {
    private fun heard(barSteps: Int): Int =
        Transcription.toClip(listOf(HeardNote(0.0, 1.4, 60, .8f)), 120.0, base = NoteClip(steps = barSteps)).steps

    @Test
    fun aHummedBarOfThreeFourIsOneBar() = assertEquals(12, heard(12))

    @Test
    fun control_aHummedBarOfFourFourIsOneBar() = assertEquals(16, heard(16))
}
