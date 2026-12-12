package com.pocketstudio.app.projects

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Lot RESTES-B. Acidcore grave 3: « Partir de zéro » promised an Acid 303 that no track shows on a blank song; it
 * promises a drum kit and a synth. LOT-TUTO-ECRANS-2: « Nom du morceau : » kept its French colon in every language;
 * the whole line is one translated text with its own punctuation.
 */
class NewSongWordsTest {
    private fun source(path: String) = File("src/main/java/com/pocketstudio/app/$path").readText()

    @Test
    fun startingFromScratchPromisesOnlyWhatTheSongShows() {
        for (path in listOf("projects/NewProjectPage.kt", "onboarding/Welcome.kt")) {
            val s = source(path)
            assertFalse("$path still promises an Acid 303", "une Acid\\u00A0303 et un synthé" in s)
            assertTrue("$path: « Aucune note : une batterie et un synthé attendent les tiennes. »",
                "tr(\"Aucune note : une batterie et un synthé attendent les tiennes.\")" in s)
        }
    }

    @Test
    fun theSongNameLineIsOneTranslatedText() {
        val s = source("projects/NewProjectPage.kt")
        assertFalse("« : » glued in French to every language", "tr(\"Nom du morceau\") + \" : \"" in s)
        assertTrue("the line is tr(\"Nom du morceau : %s\", name)", "tr(\"Nom du morceau : %s\", name)" in s)
    }
}
