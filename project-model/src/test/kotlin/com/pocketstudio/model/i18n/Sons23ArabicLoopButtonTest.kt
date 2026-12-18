package com.pocketstudio.model.i18n

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * SONS-23: « En arabe, le bouton de boucle est écrit « تكرار », pas « Loop ». » The loop buttons (« Boucler » on the
 * play strip, « Boucle » on the timeline, the piano roll and the curves), in the Mode pro and the Mode simple, and
 * the Mode simple's own word for « Loop » (ar/mots_simples.json).
 */
class Sons23ArabicLoopButtonTest {
    @After
    fun back() {
        I18n.everyday = false
        I18n.lang = Lang.FR
    }

    @Test
    fun theLoopButtonsReadTakrarInBothModes() {
        I18n.lang = Lang.AR
        for (simple in listOf(false, true)) {
            I18n.everyday = simple
            assertEquals("« Boucler », simple=$simple", "تكرار", tr("Boucler"))
            assertEquals("« Boucle », simple=$simple", "تكرار", tr("Boucle"))
        }
    }

    @Test
    fun theSimpleModeTurnsLoopIntoTakrar() {
        assertEquals("تكرار", EverydayWords.apply(Lang.AR, "Loop"))
    }
}
