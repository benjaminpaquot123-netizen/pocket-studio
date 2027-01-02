package com.pocketstudio.model.learn

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Test

/**
 * RESTES-1, TUTOA-45: « Quand le guide me donne une gamme, elle va avec les accords et les touches
 * affichés. » The guide's « Gamme » word is the same text for every song, so in no language may it
 * name a fixed scale (the Hindi seat read « यहाँ a माइनर », "here A minor", on a song in another key).
 * Extends [ScaleWordTest] (French and English only) to the 14 languages.
 */
class Restes1Tutoa45ScaleWordTest {
    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    private val latinKey = Regex("(?i)\\b([A-G]|do|ré|re|mi|fa|sol|la|si)\\s*(mineur|majeur|minor|major|moll|dur|menor|mayor|maior|minore|maggiore|mineur|majeur|mol|majeur)\\b")
    private val otherKey = listOf("माइनर", "मेजर", "マイナー", "メジャー", "단조", "장조", "小调", "大调", "مينور", "ماجور")

    @Test
    fun theScaleWordNamesNoFixedScaleInAnyLanguage() {
        I18n.lang = Lang.FR
        val fr = SoundGlossary.ALL.first { it.key == "scale" }.text
        Lang.entries.forEach { lang ->
            I18n.lang = lang
            val text = SoundGlossary.ALL.first { it.key == "scale" }.text
            if (lang != Lang.FR) assertNotEquals("${lang.code}: not translated", fr, text)
            assertFalse("${lang.code}: $text", latinKey.containsMatchIn(text))
            otherKey.forEach { assertFalse("${lang.code}: $text", text.contains(it)) }
        }
    }
}
