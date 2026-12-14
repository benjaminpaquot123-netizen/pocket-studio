package com.pocketstudio.model.learn

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Test

/**
 * DIALOG-80: « Quand j'ai choisi une ambiance joyeuse, la gamme annoncée et le clavier vont avec. »
 * The "scale" word is a fixed text shown whatever the song's mood: it must not name a scale
 * (it said « Ici, La mineur. », wrong for a happy major song).
 */
class ScaleWordTest {
    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    private val scaleNames = Regex("(?i)\\b(do|ré|re|mi|fa|sol|la|si)\\s+(mineur|majeur|dorien)")

    @Test
    fun scaleWordNamesNoFixedScale() {
        val word = SoundGlossary.ALL.first { it.key == "scale" }
        assertFalse(word.text, scaleNames.containsMatchIn(word.text))
        I18n.lang = Lang.EN
        val en = SoundGlossary.ALL.first { it.key == "scale" }.text
        assertFalse(en, Regex("(?i)\\b[A-G]\\s+(minor|major)").containsMatchIn(en))
    }
}
