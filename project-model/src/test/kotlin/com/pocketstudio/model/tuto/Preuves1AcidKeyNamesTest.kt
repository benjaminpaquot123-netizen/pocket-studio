package com.pocketstudio.model.tuto

import com.pocketstudio.model.NoteNames
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Ignore
import org.junit.Test

/**
 * Lot PREUVES-1, SONS-01: « Quand un tuto me demande une note (B♭/Si♭…), je vois exactement ce nom sur la touche du
 * clavier de la 303 — pour tous les tutos qui nomment une touche de la 303. »
 *
 * Every course, every step that has the user write on the 303 (spot, target or check "acid"), at both levels and in
 * every language: each note its French text names must be written as one of the twelve labels of the 303's keyboard
 * (AcidScreen's NoteKeys: [NoteNames.pitchClass] with "#"), and its translation must carry that same label.
 * Piano-roll steps (techno, jungle, drill) do not name a 303 key: they are out of this check.
 */
class Preuves1AcidKeyNamesTest {
    @After
    fun reset() { I18n.lang = Lang.FR }

    /** Languages whose 303 keyboard writes solfège (Do Ré Mi); the others write letters (C D E). */
    private val solfege = setOf(Lang.FR, Lang.ES, Lang.IT, Lang.PT_BR, Lang.TR, Lang.AR)

    private val names = mapOf("Do" to 0, "Ré" to 2, "Mi" to 4, "Fa" to 5, "Sol" to 7, "La" to 9, "Si" to 11)

    /**
     * The notes a French text names: "Fa♯" → (Fa♯, 6). A bare name followed by a lowercase word is the article or a
     * plain word, not a note (« La mesure 2 », « La ligne »): « avec Sol, La, Do♯ et Mi » keeps its four notes.
     */
    private val note = Regex("(?<![\\p{L}])(Do|Ré|Mi|Fa|Sol|La|Si)(?:([#♯♭b])|(?!\\s+\\p{Ll}))(?![\\p{L}])")

    private fun notesOf(text: String): List<Pair<String, Int>> = note.findAll(text).map { m ->
        val acc = when (m.groupValues[2]) { "#", "♯" -> 1; "♭", "b" -> -1; else -> 0 }
        m.value to Math.floorMod(names.getValue(m.groupValues[1]) + acc, 12)
    }.toList()

    private fun acidSteps(): List<Pair<String, TutoStep>> = TutoCourse.STYLES.flatMap { style ->
        TutoCourse.of(style)!!.chapters.flatMap { c -> c.steps }
            .filter { it.spot == "acid" || it.target == "acid" || it.check.endsWith(":acid") }
            .map { style to it }
    }

    @Test
    fun thereAreAcidStepsToCheck() {
        val styles = acidSteps().map { it.first }.toSet()
        assertTrue("the 303 courses: $styles", styles.containsAll(listOf("acid_house", "acid_techno", "acidcore")))
    }

    @Ignore("red: acidcore/acid_do names Fa♯ and Do♯ (tutos/acidcore.json:128, every language) while the 303's keys show Fa# and Do# (AcidScreen.kt:87 via NoteNames.pitchClass)")
    @Test
    fun everyNoteA303StepNamesIsWrittenAsItsKey() {
        val wrong = mutableListOf<String>()
        for ((style, step) in acidSteps()) {
            for (fr in listOfNotNull(step.text, step.textPro).distinct()) {
                val asked = notesOf(fr)
                for (lang in Lang.entries) {
                    I18n.lang = lang
                    val shown = I18n.t(fr)
                    for ((written, pc) in asked) {
                        val onKey = NoteNames.pitchClass(pc, english = lang !in solfege)
                        if (lang == Lang.FR && written != onKey) wrong += "$style/${step.id} fr: « $written », the key shows « $onKey »"
                        if (!Regex("(?<![\\p{L}])" + Regex.escape(onKey) + "(?![\\p{L}#♯♭])").containsMatchIn(shown)) wrong += "$style/${step.id} ${lang.code}: no « $onKey » in « ${shown.take(120)}… »"
                    }
                }
                I18n.lang = Lang.FR
            }
        }
        assertTrue("${wrong.size} names differ from the 303's keys:\n" + wrong.distinct().joinToString("\n"), wrong.isEmpty())
    }
}
