package com.pocketstudio.model.learn

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Lot REP-T17-PETITS, T17-07: the 303's own words in « Les mots de la musique ». */
class RepT17PetitsGlossaryTest {
    @Before
    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    @Test
    fun accentAndSlideAreExplained() {
        val wanted = listOf("accent" to "accent", "Accents" to "accent", "glisse" to "slide", "glissé" to "slide", "slide" to "slide")
        assertEquals(wanted, wanted.map { (query, _) -> query to SoundGlossary.search(query).firstOrNull()?.key })
    }

    /** Each word is heard on one same line, without it then with it: nothing else of the project changes. */
    @Test
    fun theTwoTakesDifferByTheWordAlone() {
        val accent = SoundGlossary.ALL.first { it.key == "accent" }.example().takes
        assertTrue(accent[0].acid.steps.none { it.accent } && accent[1].acid.steps.any { it.accent && it.gate })
        assertEquals(accent[0], accent[1].copy(acid = accent[1].acid.copy(steps = accent[1].acid.steps.map { it.copy(accent = false) })))
        val slide = SoundGlossary.ALL.first { it.key == "slide" }.example().takes
        assertTrue(slide[0].acid.steps.none { it.slide } && slide[1].acid.steps.any { it.slide && it.gate })
        assertEquals(slide[0], slide[1].copy(acid = slide[1].acid.copy(steps = slide[1].acid.steps.map { it.copy(slide = false) })))
    }
}
