package com.pocketstudio.app.tuto

import com.pocketstudio.app.tuto.TutoReadability.PanelState.OPEN
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.tuto.TutoCourse
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 11, FIN-2: « Les consignes tiennent dans le panneau à 100 % » : every step's words (Facile and Pro), in the
 * 14 languages, fit the open panel at 100 % on a 360 dp phone, without « Lire la suite » (the sweep's trop-long-100).
 */
class T11Fin2ConsignesFitTest {
    @After fun french() { I18n.lang = Lang.FR }

    @Test
    fun everyConsigneFitsTheOpenPanelAt100() {
        val bad = mutableListOf<String>()
        for (style in TutoCourse.STYLES) for (c in TutoCourse.of(style)!!.chapters) for (s in c.steps) {
            for ((field, fr) in listOf("text" to s.text, "textPro" to s.textPro)) {
                if (fr.isNullOrEmpty()) continue
                for (lang in Lang.entries) {
                    I18n.lang = lang
                    val shown = tr(fr)
                    if (!TutoReadability.fits(shown, OPEN, lang, 1f, 360)) bad += "$style/${s.id} $field ${lang.code}: ${shown.length} signs"
                }
            }
        }
        assertTrue("${bad.size} consignes cut at 100 % on 360 dp:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
