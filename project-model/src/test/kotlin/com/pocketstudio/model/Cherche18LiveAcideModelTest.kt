package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** CHERCHE-18, zone live: a 303 cell recorded from the Live page plays back the notes played, whatever the 303's root. */
class Cherche18LiveAcideModelTest {
    /** Bricks A (shown) and B, their 303 empty; the 303's root moved to A (45) while A is shown. */
    private fun rootMoved(): Project {
        val p = Project(scenes = listOf(Scene("A", drums = DrumPattern().toggle(0, 0)), Scene("B", drums = DrumPattern().toggle(1, 4))), scene = 0, drums = DrumPattern().toggle(0, 0)).sanitized()
        return p.copy(acid = p.acid.copy(root = 45)).sanitized()
    }

    /** The pitch heard for the first step of brick [scene], once shown, after an A (45) was recorded in it. */
    private fun heard(p: Project, scene: Int): Int {
        val played = listOf(PlayedMemory.KeptNote(LiveCells.ACID_TRACK, 45, 0.6f, 0.0, 1.0))
        val acid = p.withRecordedCell(SongPart.ACID, scene, played, emptyList(), 0.0, 16.0)!!.sceneView(scene).acid
        return acid.root + acid.steps[0].note + 12 * acid.steps[0].octave
    }

    @Test
    fun aNewBrickPlaysTheNoteRecorded() = assertEquals(45, heard(rootMoved(), 2))

    @Test
    fun aBrickNotShownPlaysTheNoteRecorded() = assertEquals(45, heard(rootMoved(), 1))

    /** Witness: the brick shown keeps the note. */
    @Test
    fun theBrickShownPlaysTheNoteRecorded() = assertEquals(45, heard(rootMoved(), 0))
}
