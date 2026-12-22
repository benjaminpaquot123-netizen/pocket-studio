package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * C18-rythme: a 303 step with « Glisse » followed by an empty step. The engine
 * (AcidTrack.cpp: holdIntoNext = slide && next.gate) lets it go at half its step, the MIDI file
 * and the ghost of the note editor hold it. Red on purpose; the `control_` tests are green.
 */
class Cherche18RythmeModelGlisseTest {
    private fun acid(gates: Set<Int>, slides: Set<Int>) =
        AcidPattern(length = 16, steps = List(AcidPattern.MAX_STEPS) { i -> AcidStep(gate = i in gates, slide = i in slides, note = if (i == 1) 5 else 0) })

    /** The lengths of the 303's notes in the exported MIDI file, in ticks (24 a step). */
    private fun lengths(a: AcidPattern) =
        MidiFile.read(MidiFile.export(Project(acid = a).sanitized())).notes.filter { it.channel == 1 }.sortedBy { it.start }.map { it.length }

    @Test
    fun aSlideIntoAnEmptyStepStopsInTheFileWhereItIsHeardToStop() =
        assertEquals("a note without slide", listOf(12), lengths(acid(setOf(0), setOf(0))))

    @Test
    fun theGhostOfASlideIntoAnEmptyStepIsHalfAStep() =
        assertEquals(listOf(12), NoteClip.ghostsOf(acid(setOf(0), setOf(0)), 16).map { it.length })

    @Test
    fun control_aNoteWithoutSlideLastsHalfAStep() =
        assertEquals(listOf(12), lengths(acid(setOf(0), emptySet())))

    @Test
    fun control_aSlideIntoANoteOverlapsIt() =
        assertEquals(30, lengths(acid(setOf(0, 1), setOf(0))).first())
}
