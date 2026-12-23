package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** CHERCHE-18, zone « rythme »: « Accords du morceau » changed, applied, then the first chord put back. Red on the frozen code. */
class Cherche18RythmeModelAccordsRetourTest {
    private fun Project.on(vararg degrees: Int) = degrees.fold(this) { p, d -> ChordTrack.withChords(p, 0, listOf(d)).sanitized() }

    /** A 303 line on its root; the steps in [low] put « Octave plus bas ». */
    private fun acid(low: Boolean) = Project(
        harmony = Harmony(0, Scale.Major), acidFollowChords = true,
        acid = AcidPattern(length = 16, steps = List(AcidPattern.MAX_STEPS) { i ->
            if (i < 16) AcidStep(gate = true, note = 0, octave = if (low && i % 2 == 1) -1 else 0) else AcidStep()
        }).sanitized(),
    ).sanitized().on(0)

    private fun line(p: Project) = p.acid.steps.take(16).map { p.acid.root + it.note + 12 * it.octave }

    private fun acidThereAndBack(p: Project) {
        val moved = p.on(4)
        assertNotEquals("the 303 follows the chord", line(p), line(moved))
        val back = moved.on(0)
        assertEquals("the same chord is shown", p.allScenes[0].chords, back.allScenes[0].chords)
        assertEquals("the same line", line(p), line(back))
    }

    @Test
    fun the303sLowStepsComeBackLow() = acidThereAndBack(acid(low = true))

    @Test
    fun control_aFlat303LineComesBack() = acidThereAndBack(acid(low = false))

    private fun noteThereAndBack(scale: Scale, pitch: Int, degree: Int) {
        val p = Project(
            harmony = Harmony(0, scale), synthFollowChords = true,
            synthNotes = NoteClip(steps = 16, notes = listOf(Note(0, 16 * NoteClip.TICKS_PER_STEP, pitch))),
        ).sanitized().on(0)
        val moved = p.on(degree)
        assertNotEquals("the track follows the chord", p.synthNotes.notes[0].pitch, moved.synthNotes.notes[0].pitch)
        val back = moved.on(0)
        assertEquals("the same chord is shown", p.allScenes[0].chords, back.allScenes[0].chords)
        assertEquals("the same note", pitch, back.synthNotes.notes[0].pitch)
    }

    /** Fa#, the blue note of Do Blues, a note of the scale the app itself lights on the keys. */
    @Test
    fun theBlueNoteComesBack() = noteThereAndBack(Scale.Blues, 66, 5)

    @Test
    fun aPassingNoteComesBack() = noteThereAndBack(Scale.Major, 61, 2)

    @Test
    fun control_aNoteOfTheKeyComesBack() {
        noteThereAndBack(Scale.Blues, 60, 5)
        noteThereAndBack(Scale.Major, 60, 2)
    }
}
