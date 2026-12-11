package com.pocketstudio.model.i18n

import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * TUTOB-34, Arabic part: the step of the hits to erase says one order, « امسح … », with the number forms of
 * ar/plurals.json (two, few for 3 to 10, many for 11 to 99), never the French words nor a form of another count.
 * One and « other » (100) come from ar/tuto.json:211-212, outside this lot.
 */
class Tutob34ArabicErasePluralsTest {
    @After
    fun end() { I18n.lang = Lang.FR }

    @Test
    fun eachArabicCountHasItsForm() {
        I18n.lang = Lang.AR
        val said = listOf(2, 3, 10, 11, 99).associateWith { trCount(it, "Efface %d coup ici (croix rouge)", "Efface %d coups ici (croix rouges)") }
        val bad = said.filter { (n, s) ->
            "Efface" in s || !s.startsWith("امسح") || (n != 2 && "$n" !in s) ||
                when (n) {
                    2 -> "الضربتين" !in s
                    in 3..10 -> "ضربات" !in s
                    else -> "ضربة" !in s || "ضربات" in s
                }
        }
        assertTrue(bad.entries.joinToString("\n") { "${it.key}: ${it.value}" }, bad.isEmpty())
    }
}
