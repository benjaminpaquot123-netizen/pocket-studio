package com.pocketstudio.app.help

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tour 11, lot T11-RESTES1, MISC-24b: « Le glossaire n'a plus de mot anglais oublié » (the tuner's title). */
class Tour11RestesTunerWordTest {
    @After
    fun tearDown() {
        I18n.lang = Lang.FR
    }

    @Test
    fun theTunerTermIsNotEnglishOutsideEnglish() {
        val english = Lang.entries.filter { it != Lang.EN }.filter { lang ->
            I18n.lang = lang
            Glossary.TUNER.term.equals("Tuner", ignoreCase = true)
        }
        assertTrue("the glossary still says « Tuner » in: $english", english.isEmpty())
    }
}
