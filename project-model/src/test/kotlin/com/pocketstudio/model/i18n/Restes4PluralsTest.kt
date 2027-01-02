package com.pocketstudio.model.i18n

import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot RESTES-4, TUTOB-34 (plurals ar and pl): « Quand je lis l'étape des coups à effacer, je vois une seule consigne
 * qui dit ce qu'il y a à faire », for every count, in Arabic and in Polish; and a check of the plurals files
 * themselves: each form is a category of its language and keeps the placeholders of its French key.
 */
class Restes4PluralsTest {
    @After fun back() { I18n.lang = Lang.FR }

    private fun erase(lang: Lang, n: Int): String {
        I18n.lang = lang
        return trCount(n, "Efface %d coup ici (croix rouge)", "Efface %d coups ici (croix rouges)", n)
    }

    @Test
    fun theEraseStepIsOneOrderForEveryCount() {
        val bad = mutableListOf<String>()
        for ((lang, order) in listOf(Lang.AR to "امسح", Lang.PL to "Usuń tutaj")) {
            for (n in 0..120) {
                val s = erase(lang, n)
                val saysCount = "$n" in s || (lang == Lang.AR && n == 2 && "الضربتين" in s)
                if (!s.startsWith(order) || "Efface" in s || ":" in s || !saysCount) bad += "${lang.code} $n: $s"
            }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun eachPluralFormIsACategoryOfItsLanguageAndKeepsItsPlaceholders() {
        val allowed = mapOf(Lang.PL to setOf("few", "many"), Lang.AR to setOf("zero", "two", "few", "many"))
        val placeholder = Regex("""%(\d+\$)?[ds]""")
        val bad = mutableListOf<String>()
        for ((lang, cats) in allowed) {
            for ((key, value) in I18n.table(lang)) {
                val cat = key.substringAfterLast('|', "")
                if (!cat.matches(Regex("[a-z]+"))) continue // a sentence that only shows a « | », not a plural form
                val base = key.substringBeforeLast('|')
                if (cat !in cats) bad += "${lang.code} $key: category $cat"
                val want = placeholder.findAll(base).map { it.value }.toList().sorted()
                val got = placeholder.findAll(value).map { it.value }.toList().sorted()
                // Arabic's dual and zero may say the number in words: they may drop %d, never add one.
                val ok = if (lang == Lang.AR && cat in setOf("two", "zero")) got.all { it in want } else got == want
                if (!ok) bad += "${lang.code} $key: $want vs $got in « $value »"
            }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
