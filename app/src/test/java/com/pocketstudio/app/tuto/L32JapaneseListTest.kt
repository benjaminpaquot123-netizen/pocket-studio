package com.pocketstudio.app.tuto

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot L32 (REV-252): the parts still to add were listed with latin commas in Japanese (« イントロ, ヴァース »).
 * Seen by the user: « En japonais, la liste des parties à ajouter s'écrit avec 、 ».
 */
class L32JapaneseListTest {
    @After
    fun end() { I18n.lang = Lang.FR }

    @Test
    fun theLeftPartsUseTheJapaneseComma() {
        I18n.lang = Lang.JA
        val line = TutoController.orderLine(listOf("Intro", "Couplet", "Refrain"), emptyList())
        assertFalse("no latin comma in « $line »", line.contains(", "))
        assertTrue("the Japanese one in « $line »", line.contains("、"))
    }

    @Test
    fun frenchKeepsItsComma() {
        I18n.lang = Lang.FR
        assertTrue(TutoController.orderLine(listOf("Intro", "Couplet", "Refrain"), emptyList()).contains(", "))
    }
}
