package com.pocketstudio.model.tuto

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * L29, SWING-TEXTES: afrobeats, detroit, dubstep, jungle, liquid_dnb and minimal say « N % pile » (like techno), not
 * « environ N % », in the 14 languages; N is the value the tick wants (the tick stays exact, L28Tuto2Test).
 */
class L29Tuto1SwingWordsTest {
    @Test
    fun swingSaysItsValueExactly() {
        val bad = ArrayList<String>()
        for (style in listOf("techno", "afrobeats", "detroit", "dubstep", "jungle", "liquid_dnb", "minimal")) {
            val step = TutoCourse.of(style)!!.chapters.flatMap { it.steps }.first { it.check == "swing" }
            val want = TutoChecks.swingShown(TutoTarget.of(style)!!.style.swing)
            for (text in listOfNotNull(step.text, step.textPro)) {
                if ("$want % pile" !in text || "environ" in text) bad += "$style fr: « $text »"
                for (l in Lang.entries.filter { it != Lang.FR }) {
                    val shown = I18n.table(l)[text]
                    if (shown == null) bad += "$style ${l.code}: no translation"
                    else if ("$want" !in shown) bad += "$style ${l.code}: no $want in « $shown »"
                }
            }
        }
        assertTrue("${bad.size}:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
