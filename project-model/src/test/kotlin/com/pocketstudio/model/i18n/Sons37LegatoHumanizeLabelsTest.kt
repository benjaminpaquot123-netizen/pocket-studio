package com.pocketstudio.model.i18n

import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * SONS-37 (reste): « Legato et Humanize ont une aide ou une étiquette qui dit ce qu'ils font. » The piano roll's
 * selection buttons, in English (en/synth.json): the bare words « Legato » and « Humanize » now say what they do.
 */
class Sons37LegatoHumanizeLabelsTest {
    @After
    fun back() {
        I18n.lang = Lang.FR
    }

    @Test
    fun englishLegatoSaysItJoinsTheNotes() {
        I18n.lang = Lang.EN
        val label = tr("Legato")
        assertTrue("Legato reads « $label »", label.contains("join", ignoreCase = true) && label.contains("note", ignoreCase = true))
    }

    @Test
    fun englishHumanizeSaysItLoosensTheTiming() {
        I18n.lang = Lang.EN
        val label = tr("Humaniser")
        assertTrue("Humanize reads « $label »", label.contains("timing", ignoreCase = true))
    }
}
