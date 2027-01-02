package com.pocketstudio.model.i18n

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** REP-RESTES-C: one name for one thing in the translations, and no dead entry in the French words. */
class RepRestesCWordsTest {
    /** CHIMBAL: the lot's four catalogues (model.json is REP-T17-MOTS's). */
    @Test
    fun theHiHatHasOneNameInBrazilianPortuguese() {
        val lang = Lang.entries.first { it.code == "pt-BR" }
        val left = listOf("padlive", "restes", "audit1z56", "tuto").flatMap { area ->
            I18n.area(lang, area).values.filter { "chimbal" in it.lowercase() }.map { "$area.json: $it" }
        }
        assertTrue(left.joinToString("\n"), left.isEmpty())
    }

    /** TECHNO-ZH: the guide and the techno tuto call each style as the style list (model.json) does. */
    @Test
    fun eachTechnoStyleHasOneNameInChinese() {
        val lang = Lang.entries.first { it.code == "zh-CN" }
        val names = I18n.area(lang, "model")
        val texts = I18n.area(lang, "guide") + I18n.area(lang, "tuto_techno")
        for ((style, french) in listOf("Techno industrielle" to "techno industrielle", "Rétro techno" to "rétro techno")) {
            val name = names.getValue(style)
            val about = texts.filterKeys { french in it.lowercase() }
            assertTrue("$style: ${about.size} texts", about.size >= 3)
            val other = about.filterValues { name !in it }
            assertEquals("$style is « $name »", emptyMap<String, String>(), other)
        }
    }

    /** MOTS-MORTS: every key of the French words is still written in the code that shows it. */
    @Test
    fun noFrenchWordIsDead() {
        val code = listOf("src/main", "../app/src/main", "../ui-components/src/main").map(::File).filter { it.isDirectory }
            .flatMap { root -> root.walkTopDown().filter { it.extension == "kt" && it.name != "FrenchWords.kt" }.map { it.readText() }.toList() }
        assertTrue("no source found", code.size > 100)
        val dead = L34_FRENCH_WORDS.keys.filter { key -> code.none { "\"" + key + "\"" in it } }
        assertTrue(dead.joinToString("\n"), dead.isEmpty())
    }
}
