package com.pocketstudio.app.settings

import com.pocketstudio.app.ui.SimpleTab
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * REP-BARRES, the first steps say where things really are.
 * T17-115: « L'aide dit où est « Partager » sur l'écran que je vois, dans les 15 langues. »
 * T17-116: « L'aide compte les onglets du Mode simple comme ils sont à l'écran, Mix compris. »
 */
class RepBarresGuideTest {
    @After fun back() { I18n.lang = Lang.FR }

    private fun lines(simple: Boolean) = guidePages(simple).flatMap { it.lines }

    /** The share button sits in the thumb's bar, above the tabs; at the very top only on a turned or wide screen. */
    @Test
    fun theHelpSaysWhereShareIsInEveryLanguage() {
        val wrong = mutableListOf<String>()
        for (lang in Lang.entries) {
            I18n.lang = lang
            val said = lines(simple = false).filter { "⤴" in it }
            val wanted = tr("Pour partager : ⤴, juste au-dessus des onglets ; écran couché ou tablette : tout en haut.")
            if (said != listOf(wanted)) wrong += "${lang.code}: $said"
            if (lang != Lang.FR && "juste au-dessus" in said.joinToString()) wrong += "${lang.code}: still in French"
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }

    @Test
    fun theSimpleMenuIsSaidWhereItIsInEveryLanguage() {
        for (lang in Lang.entries) {
            I18n.lang = lang
            val wanted = tr("⋮, juste au-dessus des onglets (tout en haut si l'écran est couché) : tes morceaux, le Live, le Remix, les réglages et l'aide.")
            assertTrue("${lang.code}: ${lines(simple = true)}", wanted in lines(simple = true))
            if (lang != Lang.FR) assertTrue(lang.code, "juste au-dessus" !in wanted)
        }
    }

    @Test
    fun theHelpCountsTheSimpleTabsAsTheScreenDoes() {
        assertEquals("« cinq » below follows the tabs of the Mode simple", 5, SimpleTab.entries.size)
        val pro = lines(simple = false).single { "Le Mode simple" in it }
        assertTrue(pro, "cinq" in pro && "quatre" !in pro)
        for (tab in listOf("Mon morceau", "Rythme", "Clavier", "Mix", "Partager")) {
            assertTrue("the full guide names « $tab »: $pro", tab in pro)
            val own = lines(simple = true).filter { it.startsWith(tab) }
            assertEquals("the Simple guide has its line for « $tab »: ${lines(simple = true)}", 1, own.size)
        }
    }
}
