package com.pocketstudio.model.tuto

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * T01, SWING-PILE (guard): « Dans les tutos afrobeats, detroit, dubstep, jungle, liquid_dnb et minimal, la consigne de
 * swing dit « N % pile » comme techno, plus « environ N % », en 14 langues. » Each language says its own « exactly »
 * word next to N and none of its « about » words.
 */
class T01SwingPileTest {
    private val exact = mapOf(
        Lang.EN to "exactly", Lang.NL to "precies", Lang.ES to "justo", Lang.PT_BR to "exato", Lang.DE to "genau",
        Lang.IT to "esatt", Lang.PL to "dokładnie", Lang.TR to "tam %", Lang.ID to "tepat", Lang.HI to "ठीक",
        Lang.AR to "بالضبط", Lang.JA to "ちょうど", Lang.KO to "정확히", Lang.ZH_CN to "正好",
    )
    private val about = mapOf(
        Lang.EN to listOf("about", "around", "roughly"), Lang.NL to listOf("ongeveer", "rond de"), Lang.ES to listOf("aproximad", "alrededor"),
        Lang.PT_BR to listOf("aproximad", "cerca de"), Lang.DE to listOf("etwa ", "ungefähr", "circa"), Lang.IT to listOf("circa", "intorno"),
        Lang.PL to listOf("około", "mniej więcej"), Lang.TR to listOf("yaklaşık", "civarı"), Lang.ID to listOf("sekitar", "kira-kira"),
        Lang.HI to listOf("लगभग", "करीब"), Lang.AR to listOf("حوالي", "تقريب"), Lang.JA to listOf("約", "くらい", "ほど"),
        Lang.KO to listOf("약 ", "정도"), Lang.ZH_CN to listOf("大约", "左右"),
    )

    @Test
    fun swingSaysExactlyInEveryLanguage() {
        val bad = ArrayList<String>()
        for (style in listOf("afrobeats", "detroit", "dubstep", "jungle", "liquid_dnb", "minimal", "techno")) {
            val step = TutoCourse.of(style)!!.chapters.flatMap { it.steps }.first { it.check == "swing" }
            val want = TutoChecks.swingShown(TutoTarget.of(style)!!.style.swing)
            for (text in listOfNotNull(step.text, step.textPro)) {
                if ("$want % pile" !in text || "environ" in text) bad += "$style fr: « $text »"
                for (l in Lang.entries.filter { it != Lang.FR }) {
                    val shown = I18n.table(l)[text] ?: run { bad += "$style ${l.code}: no translation"; continue }
                    if ("$want" !in shown || exact.getValue(l) !in shown.lowercase()) bad += "$style ${l.code}: not exact « $shown »"
                    about.getValue(l).firstOrNull { it in shown.lowercase() }?.let { bad += "$style ${l.code}: « $it » in « $shown »" }
                }
            }
        }
        assertTrue("${bad.size}:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
