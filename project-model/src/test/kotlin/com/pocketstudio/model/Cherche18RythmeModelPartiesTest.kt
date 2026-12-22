package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone « rythme »: a song started from a later part, a part emptied. Red on the frozen code. */
class Cherche18RythmeModelPartiesTest {
    private val volume = AutoTarget(AutoTarget.VOLUME, 2)

    /** Drums of one bar, a melody of four, the part twice in the song, and a volume curve [loopSteps] long. */
    private fun song(loopSteps: Int, vararg points: Pair<Int, Float>): Project {
        val lane = points.fold(AutomationLane(volume, loopSteps = loopSteps)) { l, (step, v) -> l.withPoint(step, v) }
        return Project(
            synthNotes = NoteClip(notes = listOf(Note(0, 24, 60)), steps = 64),
            song = listOf(SongPart(0), SongPart(0)),
            automation = listOf(lane),
        ).sanitized()
    }

    /** « Sur toute la partie »: the curve's last point is at bar 4; ▶ from part 2 starts from it, as the song does. */
    @Test
    fun partTwoStartsWhereAWholePartCurveEnds() {
        val p = song(64, 4 to 0.2f, 60 to 0.9f)
        assertEquals("the part is four bars", 64, p.sceneSteps(0))
        assertEquals(mapOf(0 to 0.9f), p.automationBefore(1))
    }

    @Test
    fun control_partTwoStartsWhereAOneBarCurveEnds() = assertEquals(mapOf(0 to 0.9f), song(0, 4 to 0.2f, 12 to 0.9f).automationBefore(1))

    private fun emptied(chords: List<Int>): Project {
        val filled = Project(
            scenes = listOf(Scene("A", chords = chords), Scene("B", synthNotes = NoteClip(notes = listOf(Note(0, 24, 62))))),
            scene = 0,
            synthNotes = NoteClip(notes = listOf(Note(0, 24, 60))),
        ).sanitized()
        assertEquals(2, filled.allScenes.size)
        assertFalse(filled.allScenes[0].isEmpty)
        return filled.clearCurrentScene()
    }

    /** A part with written chords, « Vider »: it is empty, and may be taken out. */
    @Test
    fun aPartWithChordsIsEmptyOnceEmptied() {
        val p = emptied(listOf(0, 5, 3, 4))
        assertTrue("chords left: ${p.allScenes[0].chords}", p.allScenes[0].isEmpty)
        assertNotNull(p.removeEmptyScene(0))
    }

    @Test
    fun control_aPartWithoutChordsIsEmptyOnceEmptied() {
        val p = emptied(emptyList())
        assertTrue(p.allScenes[0].isEmpty)
        assertNotNull(p.removeEmptyScene(0))
    }
}
