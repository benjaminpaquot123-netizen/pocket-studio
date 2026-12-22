package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** CHERCHE-18, zone « rythme »: whole journeys (a track added, the metre changed, a version put back). Red on the frozen code. */
class Cherche18RythmeModelParcoursTest {
    private fun drums(steps: Int) = DrumPattern(steps = steps).toggle(0, 0)

    /** A: 8 bars, with a melody. B: 1 bar of drums. */
    private fun longThenShort(): Project {
        val a = Scene("A", drums = drums(16), synthNotes = NoteClip(steps = 128, notes = listOf(Note(0, 96, 60))))
        val b = Scene("B", drums = drums(16))
        return Project(drums = a.drums, synthNotes = a.synthNotes, scenes = listOf(a, b), song = listOf(SongPart(0), SongPart(1))).sanitized()
    }

    /** Control: looking at the short part does not change its length. */
    @Test
    fun control_aShortPartStaysShortWhenLookedAt() {
        val p = longThenShort()
        assertEquals(16, p.sceneSteps(1))
        assertEquals(16, p.switchScene(1).sceneSteps(1))
    }

    /** An empty track added on the long part: looking at the short one must not make it eight times longer. */
    @Test
    fun aShortPartStaysShortOnceATrackWasAddedOnALongOne() {
        val p = longThenShort().addTrack("Lead")!!.sanitized()
        assertEquals("added: B is still one bar", 16, p.sceneSteps(1))
        assertEquals("looked at: B is still one bar", 16, p.switchScene(1).sceneSteps(1))
    }

    private fun fourBars() = Project(drums = drums(16), song = listOf(SongPart(0, repeats = 4))).sanitized()

    /** Control: the song itself follows the new metre. */
    @Test
    fun control_theSongFollowsTheNewMetre() {
        val p = fourBars().withBeatsPerBar(3)
        assertEquals(12, p.drums.steps)
        assertEquals(12, p.sceneSteps(0))
    }

    /** A version kept in 4/4 and put back in 3/4 plays in 3/4 too. */
    @Test
    fun aVersionPutBackFollowsTheNewMetre() {
        val p = fourBars().withVersionKept(SongVersion.BEFORE_TAKE, 1L).withBeatsPerBar(3).restoreVersion(0, 2L)
        assertEquals(3, p.beatsPerBar)
        assertEquals("one bar stays one bar", p.stepsPerBar, p.sceneSteps(0))
    }

    private fun acidThrough(beats: Int): Int {
        val p = Project(acid = AcidPattern(length = 128, steps = List(AcidPattern.MAX_STEPS) { AcidStep(gate = true) })).sanitized()
        return p.withBeatsPerBar(beats).withBeatsPerBar(4).acid.length
    }

    /** Control: 3/4 tried, then 4/4 again gives the eight bars back. */
    @Test
    fun control_threeFourTriedGivesTheBarsBack() = assertEquals(128, acidThrough(3))

    /** 5/4 tried, then 4/4 again: the 303 still has its eight bars. */
    @Test
    fun fiveFourTriedGivesTheBarsBack() = assertEquals(128, acidThrough(5))
}
