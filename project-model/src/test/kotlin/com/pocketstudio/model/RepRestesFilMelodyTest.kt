package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** V2-056, what was left: a melody taken on the first track plays in the other parts too. */
class RepRestesFilMelodyTest {
    private val melody = NoteClip(16, listOf(Note(0, 96, 64)))

    /** A song A then B, the melody of A on the track [id]. */
    private fun sung(id: Int): Project {
        val beat = DrumPattern().toggle(0, 0)
        var p = Project(drums = beat).addTrack("Mélodie")!!
        p = p.copy(scenes = listOf(Scene("A", drums = beat), Scene("B", drums = beat)), scene = 0, song = listOf(SongPart(0), SongPart(1))).sanitized()
        return p.withTrack(p.track(id).copy(notes = melody))
    }

    @Test
    fun aMelodyOnTheFirstTrackPlaysInTheOtherParts() =
        assertEquals("part B plays it", 0, SimpleMelody.spread(sung(0), 0, 0).song[1].sceneFor(SongPart.inst(0)))

    @Test
    fun control_aMelodyOnAnotherTrackDoes() {
        val p = sung(1)
        assertEquals("part B plays it", 0, SimpleMelody.spread(p, 1, 0).song[1].sceneFor(SongPart.inst(1)))
    }
}
