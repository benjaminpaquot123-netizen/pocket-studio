package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** L34 reste 8: the library's search folds Latin accents only; a Hindi vowel sign or a Japanese dakuten is part of the word. */
class RestesAFoldTest {
    @Test
    fun latinAccentsAreFoldedButNotHindiVowelSignsNorDakuten() {
        assertEquals("caisse claire", PackSearch.fold("Caisse  CLAIRÉ".replace("CLAIRÉ", "Clairé")))
        // « स्नेयर » keeps its vowel signs and virama (they made other words out of it).
        assertEquals("स्नेयर", PackSearch.fold("स्नेयर"))
        // « ガ » (ga) is not « カ » (ka); « スネア » stays whole.
        assertNotEquals(PackSearch.fold("カ"), PackSearch.fold("ガ"))
        assertEquals("ガ", PackSearch.fold("ガ"))
        assertEquals("スネア", PackSearch.fold("スネア"))
        assertEquals("ελληνικα", PackSearch.fold("Ελληνικά"))
    }
}
