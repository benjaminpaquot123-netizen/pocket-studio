package com.pocketstudio.model.tuto

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tour 14, lot T14-TUTO-3: the tutorial's words, in every language. */
class T14Tuto3TextsTest {
    private val others = Lang.entries - Lang.FR

    private fun area(lang: Lang, prefix: String): Map<String, String> =
        I18n.AREAS.filter { it.startsWith(prefix) }.flatMap { I18n.area(lang, it).entries }.associate { it.key to it.value }

    private fun tuto(lang: Lang) = area(lang, "tuto")

    /** Item 2: the tutorial never says « projet » (the app calls it a « morceau »), French key and translations. */
    @Test
    fun tutorialNeverSaysProject() {
        val word = Regex("projet|project|projekt|proyecto|progetto|projeto|proje|proyek|प्रोजेक्ट|プロジェクト|프로젝트|项目|مشروع", RegexOption.IGNORE_CASE)
        val bad = (listOf(Lang.FR to area(Lang.EN, "tuto").keys.joinToString("\n")) + others.map { it to tuto(it).values.joinToString("\n") })
            .flatMap { (l, all) -> all.lines().filter { word.containsMatchIn(it) }.map { "$l: $it" } }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** Item 2: the mode is « Simple » on screen, so the way back says « Simple », not « Facile ». */
    @Test
    fun wayBackNamesTheSimpleMode() {
        val bad = others.filter { l -> tuto(l)["Revenir en Simple"] == null }.map { "$it: no « Revenir en Simple »" } +
            listOfNotNull(tuto(Lang.EN)["Revenir en Facile"]?.let { "« Revenir en Facile » still there" })
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** Item 4: synthwave, the hats on the beats are cells 1, 5, 9 and 13 of the 16-cell grid. */
    @Test
    fun synthwaveHatVelocityNamesTheBeatCells() {
        val texts = TutoCourse.of("synthwave")!!.chapters.flatMap { it.steps }.filter { it.id == "hat_vel" }.flatMap { listOfNotNull(it.text, it.textPro) }
        assertTrue(texts.isNotEmpty())
        val bad = texts.flatMap { fr -> listOf("fr" to fr) + others.map { l -> l.code to (tuto(l)[fr] ?: "MISSING $fr") } }
            .filter { (_, t) -> !t.contains("13") || Regex("1[،,、] ?2[،,、] ?3").containsMatchIn(t) }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** Item 8 (N31): no English or wrong word left in Arabic, German and Spanish where testers found them. */
    @Test
    fun noEnglishWordInArabicGermanSpanish() {
        val rules = listOf(
            Lang.AR to Regex("\\(Tempo\\)|Dorian|Phrygian|Streaming|Distortion|أو Live\\)|♯m\\b"),
            Lang.DE to Regex("Distortion"),
            Lang.ES to Regex("a B♭ para|Volver a Fácil"),
        )
        val bad = rules.flatMap { (l, rx) ->
            I18n.AREAS.flatMap { a -> I18n.area(l, a).values.filter { rx.containsMatchIn(it) }.map { "$l/$a: ${rx.find(it)!!.value} in $it" } }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
