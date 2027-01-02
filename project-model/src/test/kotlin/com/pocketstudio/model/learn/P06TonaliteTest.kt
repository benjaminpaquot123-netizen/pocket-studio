package com.pocketstudio.model.learn

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot P-06, V2-168: « Je cherche « tonalité » dans le lexique : je lis sa définition. » */
class P06TonaliteTest {
    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    @Test
    fun lookingForTheKeyFindsItsDefinitionFirst() {
        for (typed in listOf("tonalité", "Tonalité", "tonalite")) {
            val first = SoundGlossary.search(typed).firstOrNull()
            assertEquals("« $typed »", "key", first?.key)
            assertTrue(first!!.text, "maison" in first.text && "gamme" in first.text)
        }
        val french = SoundGlossary.search("tonalité").first().let { it.term to it.text }
        for (l in Lang.entries.filter { it != Lang.FR }) {
            I18n.lang = l
            val word = SoundGlossary.ALL.first { it.key == "key" }
            assertNotEquals("$l: translated", french.second, word.text)
            assertEquals("$l: found by its own name « ${word.term} »", "key", SoundGlossary.search(word.term).firstOrNull()?.key)
        }
    }

    /** Its example lets the same tune be heard in two keys: every note moved by as much. */
    @Test
    fun itsExampleIsOneTuneInTwoKeys() {
        val takes = SoundGlossary.ALL.first { it.key == "key" }.example().takes
        assertEquals(2, takes.size)
        val tunes = takes.map { p -> p.synthNotes.notes.map { it.pitch } }
        assertEquals("every note moves by as much", 1, tunes[0].zip(tunes[1]) { a, b -> b - a }.distinct().size)
        assertNotEquals(tunes[0], tunes[1])
    }
}
