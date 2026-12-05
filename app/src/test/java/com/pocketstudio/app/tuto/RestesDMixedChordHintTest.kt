package com.pocketstudio.app.tuto

import com.pocketstudio.model.Note
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * RESTES-D 3 (REV-275): the chord to write mixes soft and loud notes on one start; the « Force » lane under the grid
 * has one bar there for all of them. Acceptance: the hint says to select the soft note first, then the « Force »
 * lane; in each of the 15 languages.
 */
class RestesDMixedChordHintTest {
    @After
    fun back() {
        I18n.lang = Lang.FR
    }

    @Test
    fun aMixedChordSaysToSelectTheNoteFirst() {
        val chord = listOf(Note(0, 96, 60, 1f), Note(0, 96, 64, 0.5f), Note(0, 96, 67, 1f))
        val hint = TutoController.softNotesLeft(chord)
        assertNotEquals("a mixed chord gets its own hint", TutoController.SOFT_NOTES_LEFT, hint)
        assertTrue("the hint says to select the note: $hint", hint.contains("« ⬚ Sélectionner »"))
        assertTrue("then the « Force » lane: $hint", hint.contains("« Force »"))
        assertTrue("translated when shown", hint in TutoController.SOFT_HINTS)
    }

    @Test
    fun softAndLoudOnTheirOwnStartsKeepThePlainHint() {
        val line = listOf(Note(0, 96, 60, 1f), Note(96, 96, 60, 0.5f), Note(192, 96, 64, 1f), Note(192, 96, 67, 0.95f))
        assertEquals(TutoController.SOFT_NOTES_LEFT, TutoController.softNotesLeft(line))
        assertEquals(TutoController.SOFT_NOTES_LEFT, TutoController.softNotesLeft(null))
    }

    @Test
    fun theMixedChordHintIsTranslatedEverywhere() {
        val hint = TutoController.softNotesLeft(listOf(Note(0, 96, 60, 1f), Note(0, 96, 64, 0.5f)))
        val missing = Lang.entries.filter { it != Lang.FR }.filter { I18n.lang = it; tr(hint) == hint }
        I18n.lang = Lang.FR
        assertTrue("no translation in $missing", missing.isEmpty())
    }
}
