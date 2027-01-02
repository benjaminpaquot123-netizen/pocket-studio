package com.pocketstudio.app.remix

import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * A5, the words: a piece cut by « Phrases » is called a phrase (« Voix · Phrase 2 »), a piece cut by « Attaques » a hit,
 * any other piece a « Bout », in every language of the app.
 */
class ShelfNamesSayPhraseTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val frames = 30L * BOARD_RATE

    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    private fun namesOf(auto: AutoCut): List<String> {
        val store = CutShelfStore(tmp.newFolder())
        val pieces = listOf(CutPiece(0, 480_000), CutPiece(480_000, 960_000), CutPiece(960_000, frames))
        store.sync(SongCuts("song", listOf(StemCuts(3, pieces, auto = auto.name))), "Ma chanson", frames)
        return store.pieces("song").sortedBy { it.start }.map { it.name }
    }

    @Test
    fun aPieceCutByPhrasesIsCalledAPhrase() {
        assertEquals(listOf("Voix · Phrase 1", "Voix · Phrase 2", "Voix · Phrase 3"), namesOf(AutoCut.Phrases))
        assertEquals(listOf("Voix · Coup 1", "Voix · Coup 2", "Voix · Coup 3"), namesOf(AutoCut.Attacks))
        assertEquals(listOf("Voix · Bout 1", "Voix · Bout 2", "Voix · Bout 3"), namesOf(AutoCut.Bars))
    }

    @Test
    fun everyLanguageHasItsOwnWordForAPhrase() {
        val frenchPiece = CutShelfStore.WORDS.kind(AutoCut.Bars.name, 2)
        // English and German write the word like French does; every other language must not show the French one.
        val sameSpelling = setOf(Lang.FR, Lang.EN, Lang.DE)
        Lang.entries.forEach { lang ->
            I18n.lang = lang
            val phrase = CutShelfStore.WORDS.kind(AutoCut.Phrases.name, 2)
            assertTrue("$lang keeps the number: $phrase", "2" in phrase)
            assertNotEquals("$lang: a phrase is not just a piece", CutShelfStore.WORDS.kind(AutoCut.Bars.name, 2), phrase)
            if (lang !in sameSpelling) assertNotEquals("$lang still shows the French word", "Phrase 2", phrase)
            if (lang != Lang.FR) assertNotEquals("$lang: a piece has its translation", frenchPiece, CutShelfStore.WORDS.kind(AutoCut.Bars.name, 2))
        }
    }
}
