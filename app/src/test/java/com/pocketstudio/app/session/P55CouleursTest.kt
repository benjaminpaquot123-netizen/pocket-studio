package com.pocketstudio.app.session

import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot P-55, S-n9-3: « Un pad live garde sa couleur et son icône quel que soit la langue. » */
@RunWith(RobolectricTestRunner::class)
class P55CouleursTest {
    private val was = I18n.lang

    @After
    fun back() { I18n.lang = was }

    @Test
    fun aPadKeepsItsColourInEveryLanguage() {
        val names = listOf("Basse", "Nappe", "Voix", "Caisse claire", "Kick", "Batterie", "Piano")
        I18n.lang = Lang.FR
        val french = names.map { livePadColor(LiveClip("a.wav", it, 4), 5) }
        for (lang in Lang.entries) {
            I18n.lang = lang
            val here = names.map { livePadColor(LiveClip("a.wav", it, 4), 5) }
            val moved = names.indices.filter { here[it] != french[it] }.map { names[it] + " = " + DefaultNames.shownSample(names[it]) }
            assertEquals("$lang: pads whose colour changed", emptyList<String>(), moved)
        }
    }
}
