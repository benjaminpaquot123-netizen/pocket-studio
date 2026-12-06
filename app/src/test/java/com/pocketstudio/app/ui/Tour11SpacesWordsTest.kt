package com.pocketstudio.app.ui

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 11, lot C, mo4-esp: « Plus de "l'export"/mot technique dans les espaces ». The Plus page's lines say « morceau »
 * and « partager » (the app's lexicon, tour 10 T10-MOTS), never « projet » nor « renvoyer », in both modes; and every
 * language has those lines in its own words (not the French left as is).
 */
class Tour11SpacesWordsTest {
    @After fun french() { I18n.lang = Lang.FR }

    private fun lines(simple: Boolean) = plusEntries(
        home = {}, projects = {}, glossary = {}, missions = {}, simple = simple, setSimple = {}, bugReport = {},
        simpleWays = if (simple) SimplePlusWays({}, {}, {}, {}, {}) else null, files = {},
    ).filter { it.key in setOf("projects", "files") }.map { it.line }

    @Test fun noProjectNorResendInFrench() {
        I18n.lang = Lang.FR
        for (simple in listOf(false, true)) {
            val l = lines(simple)
            assertTrue("$l", l.size == 2)
            l.forEach { assertTrue("« $it » (simple=$simple)", "projet" !in it && "renvoyer" !in it) }
        }
    }

    @Test fun everyLanguageHasItsOwnWords() {
        I18n.lang = Lang.FR
        val french = lines(false)
        for (lang in Lang.entries - Lang.FR) {
            I18n.lang = lang
            lines(false).zip(french).forEach { (t, fr) -> assertTrue("$lang: « $t » left in French", t != fr) }
        }
    }
}
