package com.pocketstudio.app.acid

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot RESTES-2, SONS-01: « Quand le tuto me demande une note (B♭/Si♭, F♯/Fa♯, C♯/Do♯…), je vois exactement ce nom
 * sur la touche du clavier de la 303, dans tous les tutos qui nomment une touche (tuto_techno, acid_techno, jungle, drill). »
 */
class Restes2AcidKeyNamesTest {
    @After fun done() { I18n.lang = Lang.FR }

    /** A note with its sharp or flat, in solfège or in letters (« La# », « F♯ », « Si♭ »). */
    private val accidental = Regex("""(?<![\p{L}])(Do|Ré|Mi|Fa|Sol|La|Si|[A-H])[#♯♭b](?![\p{L}])""")

    @Test
    fun everyNoteATutoAsksOnThe303IsAKeysName() {
        val checked = mutableListOf<String>()
        val wrong = mutableListOf<String>()
        listOf("techno", "acid_techno", "jungle", "drill").forEach { style ->
            val course = TutoCourse.of(style) ?: error("no tuto $style")
            Lang.entries.forEach { lang ->
                I18n.lang = lang
                val keys = (0 until 12).flatMap { pc -> listOf(noteName(pc, false), noteName(pc, true)) }.toSet()
                course.chapters.flatMap { it.steps }.forEach { step ->
                    listOf(TutoLevel.Facile, TutoLevel.Pro).map { step.textFor(it) }.distinct().forEach { fr ->
                        // The 303's steps: those that point at it, or speak of it.
                        if ("acid" !in step.target && "303" !in fr) return@forEach
                        accidental.findAll(tr(fr)).forEach { m ->
                            checked += "$style/${lang.code}/${step.id}: ${m.value}"
                            if (m.value !in keys) wrong += "$style/${lang.code}/${step.id}: « ${m.value} » not on a key ($keys)"
                        }
                    }
                }
            }
        }
        assertTrue("some 303 note is asked (else this test proves nothing)", checked.any { it.startsWith("acid_techno/fr/") })
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }
}
