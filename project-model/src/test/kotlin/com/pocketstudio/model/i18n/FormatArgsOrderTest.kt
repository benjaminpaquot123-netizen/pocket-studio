package com.pocketstudio.model.i18n

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * I18N-03: hi/learn.json said « “%s” के आस-पास %d सेकंड » for « %d secondes autour de « %s » »: the
 * placeholders swapped, String.format threw on the text given to %d, and the video sheet crashed in Hindi.
 * Every translation of a text with placeholders gives each argument the same conversion as English:
 * argument n is read as the same type (a language may move it with %n$, never change it). A plain
 * « 15 % de filtre » is no placeholder (no space flag, as I18nCatalogTest reads them).
 */
class FormatArgsOrderTest {
    private val spec = Regex("""%(\d+\$)?[-#+0,(]*\d*(\.\d+)?([sdfxcbSXB])""")

    /** Argument number → conversion (« d », « s »…), as java.util.Formatter reads them. */
    private fun args(s: String): Map<Int, Char> {
        val out = sortedMapOf<Int, Char>()
        var next = 1
        spec.findAll(s).forEach { m ->
            val conv = m.groupValues[3][0]
            val index = m.groupValues[1].takeIf { it.isNotEmpty() }?.dropLast(1)?.toInt() ?: next++
            out[index] = conv.lowercaseChar()
        }
        return out
    }

    @Test
    fun everyLanguageReadsTheArgumentsAsEnglishDoes() {
        val en = I18n.table(Lang.EN)
        val problems = mutableListOf<String>()
        (Lang.entries - Lang.FR).forEach { lang ->
            I18n.table(lang).forEach { (key, value) ->
                // A plural form may leave its count out (« one » said as a word).
                if ('|' in key || value.isEmpty()) return@forEach
                // English is read against the French key itself, every other language against English.
                val reference = args(if (lang == Lang.EN) key else en[key]?.takeIf { it.isNotEmpty() } ?: key)
                if (args(key).isEmpty()) return@forEach
                if (args(value) != reference) problems += "${lang.code}: \"$key\" -> \"$value\" (${args(value)} ≠ $reference)"
            }
        }
        assertTrue("${problems.size} translations read their arguments in another order or type:\n" + problems.joinToString("\n"), problems.isEmpty())
    }

    /** The guard on the crash itself: the Hindi line formats with a number and a part's name. */
    @Test
    fun hindiVideoSheetLineFormats() {
        I18n.lang = Lang.HI
        try {
            val text = String.format(Lang.HI.locale, I18n.t("%d secondes autour de « %s »"), 12, "Refrain")
            assertTrue(text, "12" in text && "Refrain" in text)
        } finally {
            I18n.lang = Lang.FR
        }
    }
}
