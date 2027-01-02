package com.pocketstudio.model.i18n

import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot TUTO-1: the tutorial's texts read as full sentences in French and in every language. */
class Tuto1TextsTest {
    @After
    fun back() {
        I18n.lang = Lang.FR
    }

    /** The key the piano roll shows once the pattern is placed (TutoPanel.tutoMotifDone). */
    private fun motifDoneKey(): String {
        val src = java.io.File("../app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt").readText()
        val m = Regex("""fun tutoMotifDone\(\): String = tr\("([^"]+)"\)""").find(src)
        assertNotNull("tutoMotifDone() not found", m)
        return m!!.groupValues[1]
    }

    private fun endsOnColon(s: String) = s.trim().let { it.endsWith(":") || it.endsWith("：") }

    /** SONS-41: « Quand le motif est posé, la phrase dit ce qui a été copié, rien ne finit par « : ». » */
    @Test
    fun thePatternPlacedLineNeverEndsOnAColonInAnyLanguage() {
        val key = motifDoneKey()
        assertFalse("FR: $key", endsOnColon(key))
        for (lang in Lang.entries.filter { it != Lang.FR }) {
            assertTrue("$lang has no « $key »", I18n.table(lang).containsKey(key))
            I18n.lang = lang
            val said = tr(key)
            assertFalse("$lang: $said", endsOnColon(said))
        }
    }
}
