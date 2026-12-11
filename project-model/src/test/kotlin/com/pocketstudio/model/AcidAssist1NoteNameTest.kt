package com.pocketstudio.model

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot ACID-ASSIST-1, SONS-01: « Quand le tuto me demande un B♭ (ou Si♭), je vois exactement ce nom sur la touche du
 * clavier de la 303. » The tutorials ask the 303 for one black note only, the minor second of A Phrygian; every
 * language's text names it as the 303's keyboard labels key 10 ([NoteNames.pitchClass], AcidScreen's noteName).
 */
class AcidAssist1NoteNameTest {
    @After
    fun reset() { I18n.lang = Lang.FR }

    private val keys = listOf(
        "À toi : règle la tonalité sur La phrygien : la 303 tourne sur La, son octave et la seconde mineure La#.",
        "La mesure 2 est la variante : La# à la place du Sol, la dernière case vide.",
    )

    /** Languages whose tutorials write notes in solfège (Do Ré Mi); the others write letters (C D E). */
    private val solfege = setOf(Lang.FR, Lang.ES, Lang.IT, Lang.PT_BR, Lang.TR, Lang.AR)

    @Test
    fun theTutorialNamesThe303sBlackKeyAsItsKeyboardDoes() {
        for (lang in Lang.entries) {
            val text = javaClass.getResource("/i18n/${lang.code}/tuto_techno.json")?.readText()
                ?: if (lang == Lang.FR) null else error("no tuto_techno for ${lang.code}")
            I18n.lang = lang
            val onKey = NoteNames.pitchClass(10, english = lang !in solfege)
            for (key in keys) {
                val said = if (text == null) key else text.lineSequence().first { it.contains(key.take(40)) }.substringAfter("\": ")
                assertTrue("${lang.code}: the tutorial says « $said », the key shows « $onKey »", said.contains(onKey))
            }
        }
    }
}
