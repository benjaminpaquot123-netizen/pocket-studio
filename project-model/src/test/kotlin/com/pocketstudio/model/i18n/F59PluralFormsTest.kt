package com.pocketstudio.model.i18n

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** F59: the Polish and Arabic counts say every form of their language (TUTOB-34, LP-69). */
class F59PluralFormsTest {
    @After
    fun french() { I18n.lang = Lang.FR }

    private val eraseOne = "Efface %d coup ici (croix rouge)"
    private val eraseMany = "Efface %d coups ici (croix rouges)"

    private fun erase(lang: Lang, n: Int): String {
        I18n.lang = lang
        return trCount(n, eraseOne, eraseMany)
    }

    /** TUTOB-34 (ar): the hits to erase in each Arabic form: zero, one, the dual, few, many, other. */
    @Test
    fun arabicEraseHitsSaysEachForm() {
        assertEquals("امسح 0 ضربة هنا (علامات × حمراء)", erase(Lang.AR, 0))
        assertEquals("امسح 1 ضربة هنا (علامة × حمراء)", erase(Lang.AR, 1))
        assertEquals("امسح الضربتين هنا (علامتا × حمراوان)", erase(Lang.AR, 2))
        assertEquals("امسح 3 ضربات هنا (علامات × حمراء)", erase(Lang.AR, 3))
        assertEquals("امسح 10 ضربات هنا (علامات × حمراء)", erase(Lang.AR, 10))
        assertEquals("امسح 11 ضربة هنا (علامات × حمراء)", erase(Lang.AR, 11))
        assertTrue(erase(Lang.AR, 100).contains("100"))
    }

    /** TUTOB-34 (pl): one, few, many (2–4 and 22–24 take « uderzenia », 5–21 « uderzeń »). */
    @Test
    fun polishEraseHitsSaysEachForm() {
        assertEquals("Usuń tutaj 1 uderzenie (czerwony krzyżyk)", erase(Lang.PL, 1))
        assertEquals("Usuń tutaj 2 uderzenia (czerwone krzyżyki)", erase(Lang.PL, 2))
        assertEquals("Usuń tutaj 4 uderzenia (czerwone krzyżyki)", erase(Lang.PL, 4))
        assertEquals("Usuń tutaj 5 uderzeń (czerwone krzyżyki)", erase(Lang.PL, 5))
        assertEquals("Usuń tutaj 12 uderzeń (czerwone krzyżyki)", erase(Lang.PL, 12))
        assertEquals("Usuń tutaj 22 uderzenia (czerwone krzyżyki)", erase(Lang.PL, 22))
        assertEquals("Usuń tutaj 0 uderzeń (czerwone krzyżyki)", erase(Lang.PL, 0))
    }

    /** LP-69: the Mode simple's tabs counted in Polish: « 5 zakładek », « 2 zakładki ». */
    @Test
    fun polishTabsCount() {
        val blurb = "Pour débuter : %d onglets, de gros boutons et des mots de tous les jours."
        I18n.lang = Lang.PL
        val five = trCount(5, blurb, blurb)
        assertTrue(five, five.contains("5 zakładek"))
        val two = trCount(2, blurb, blurb)
        assertTrue(two, two.contains("2 zakładki"))
        I18n.lang = Lang.AR
        val arTwo = trCount(2, blurb, blurb)
        assertTrue(arTwo, arTwo.contains("تبويبان"))
    }

    /** Every Polish and Arabic count has all its language's extra forms (one and other are its two keys). */
    @Test
    fun everyCountHasAllItsForms() {
        val missing = mutableListOf<String>()
        for ((lang, forms) in listOf(Lang.PL to listOf("few", "many"), Lang.AR to listOf("zero", "two", "few", "many"))) {
            val plurals = I18n.area(lang, "plurals")
            val counts = plurals.keys.map { it.substringBeforeLast('|') }.toSet()
            for (count in counts) forms.filter { "$count|$it" !in plurals }.forEach { missing += "${lang.code}: « $count|$it »" }
        }
        assertTrue("${missing.size} forms missing:\n" + missing.joinToString("\n"), missing.isEmpty())
    }
}
