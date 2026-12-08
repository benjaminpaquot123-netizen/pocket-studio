package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** DIALOG-101: a melody written "in the song's key" never changes the song's scale. */
class C01KeyKeptTest {
    @Test
    fun aWrittenMelodyLeavesASongWithoutAScaleWithoutOne() {
        val house = StarterWizard.style("house")!!
        val free = Project(name = "House", harmony = Harmony(root = 4))
        val next = NewTracks.add(free, TrackKind.Melody, house, write = true)!!
        assertEquals(free.harmony, next.harmony)
        assertTrue(next.tracks.last().notes.notes.isNotEmpty())
    }
}
