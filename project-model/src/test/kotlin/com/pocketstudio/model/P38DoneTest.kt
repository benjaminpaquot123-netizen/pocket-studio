package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot P-38: what earlier lots had already repaired, played again from the phrase. */
class P38DoneTest {
    /** S-58-1: « J'importe un MIDI qui commence un cheveu avant la barre : pas de première mesure presque vide. » */
    @Test
    fun aFileThatStartsAHairBeforeTheBarHasNoNearlyEmptyBar() {
        val p = P38Midi.foreign(P38Midi.note(384 - 4), P38Midi.note(480), P38Midi.note(576), P38Midi.hit(384 - 3), P38Midi.hit(576)).project
        assertEquals("the loop", listOf(16, 16), listOf(p.synthNotes.steps, p.drums.steps))
        assertEquals(listOf(0, 96, 192), P38Midi.run { p.synthNotes.places() })
        assertEquals(listOf(0, 8), P38Midi.run { p.on(0) })
    }

    /** S-58-2: « J'exporte puis réimporte une ligne 303 qui finit par un glissé : la boucle garde sa longueur. » */
    @Test
    fun a303LineThatEndsOnASlideKeepsItsLength() {
        val acid = AcidPattern(length = 16, steps = List(AcidPattern.MAX_STEPS) { i -> AcidStep(note = i % 5, gate = i % 4 == 0 || i == 15, slide = i == 15) })
        assertEquals(16, P38Midi.back(Project(acid = acid)).synthNotes.steps)
    }

    /** S-58-5: « Des notes de batterie sans pad n'allongent pas la boucle importée. » */
    @Test
    fun drumNotesWithoutAPadDoNotLengthenTheLoop() {
        val p = P38Midi.foreign(P38Midi.hit(0), P38Midi.hit(5 * 384, 27), P38Midi.note(0), P38Midi.note(192))
        assertEquals(listOf(16, 16), listOf(p.project.drums.steps, p.project.synthNotes.steps))
        assertTrue("told", p.leftOut.drumsWithoutPad == 1)
    }
}
