package com.pocketstudio.app.tuto

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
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

    // FIX-T144: T14-TUTO-4 and RESTES-D both made REV-275; T14-TUTO-4's phrase is kept (TutoChecks.softInMixedChord
    // picks it, covered by T14Tuto4* tests): this checks the kept phrase's words and translations.
    @Test
    fun theMixedChordHintSaysToSelectTheNoteFirst() {
        val hint = TutoController.SOFT_CHORD_LEFT
        assertNotEquals("a mixed chord gets its own hint", TutoController.SOFT_NOTES_LEFT, hint)
        assertTrue("the hint says to select the note: $hint", hint.contains("« ⬚ Sélectionner »"))
        assertTrue("then the « Force » lane: $hint", hint.contains("« Force »"))
        assertTrue("translated when shown", hint in TutoController.SOFT_HINTS)
    }

    @Test
    fun theMixedChordHintIsTranslatedEverywhere() {
        val hint = TutoController.SOFT_CHORD_LEFT
        val missing = Lang.entries.filter { it != Lang.FR }.filter { I18n.lang = it; tr(hint) == hint }
        I18n.lang = Lang.FR
        assertTrue("no translation in $missing", missing.isEmpty())
    }
}
