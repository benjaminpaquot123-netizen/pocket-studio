package com.pocketstudio.model.tuto

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * L29-TUTO-2, TUTOA-50: in Mode simple (Facile), the tutorial explains its trade words and figures (« −14 », « LUFS »,
 * « 909 », « Dorienne », « fantôme ») in everyday words, in the 14 languages; in Pro it says nothing more.
 */
class L29Tuto2PlainWordsTest {
    @Test
    fun theHouseShareStepExplainsMinusFourteen() {
        val share = TutoCourse.of("house")!!.chapters.flatMap { it.steps }.first { it.id == "share" }
        val notes = TutoKit.plainNotes(share.textFor(TutoLevel.Facile), TutoLevel.Facile)
        assertTrue(notes.toString(), notes.any { "près de 0" in it })
        assertEquals(emptyList<String>(), TutoKit.plainNotes(share.text, TutoLevel.Pro))
    }

    @Test
    fun everyFacileStepWithATradeWordGetsItsNoteTranslated() {
        val bad = ArrayList<String>()
        val jargon = Regex("""LUFS|−14|−\d+(,\d+)? dB|\b(909|808|707|303)\b|[Dd]orien|fantôme""")
        for (style in TutoCourse.STYLES) {
            for (step in TutoCourse.of(style)!!.chapters.flatMap { it.steps }) {
                val text = step.textFor(TutoLevel.Facile)
                val notes = TutoKit.plainNotes(text, TutoLevel.Facile)
                if (jargon.containsMatchIn(text) && notes.isEmpty()) bad += "$style/${step.id}: no note for « $text »"
                for (n in notes) for (l in Lang.entries.filter { it != Lang.FR })
                    if (I18n.table(l)[n] == null) bad += "${l.code}: no translation of « $n »"
            }
        }
        assertTrue("${bad.size}:\n" + bad.distinct().take(40).joinToString("\n"), bad.isEmpty())
    }
}
