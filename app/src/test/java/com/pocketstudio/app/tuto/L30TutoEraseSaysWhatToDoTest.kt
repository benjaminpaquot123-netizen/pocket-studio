package com.pocketstudio.app.tuto

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * L30-TUTO-1, TUTOB-34: on a step whose hits are to erase, the grid's count read « 4 coups en trop ici (barrés) », like
 * a fault of the user's (t9-06), and « barré » while the cells show red crosses (t9-34). It is the step's order, in the
 * words of its consigne: « Efface … (croix rouges) », in every language.
 */
class L30TutoEraseSaysWhatToDoTest {
    @After
    fun end() { I18n.lang = Lang.FR }

    @Test
    fun theCountToEraseIsAnOrderNamingTheRedCrosses() {
        I18n.lang = Lang.FR
        for (n in listOf(1, 4)) {
            val said = tutoNotesStray(n)
            assertTrue(said, said.startsWith("Efface") && "croix rouge" in said && "$n" in said)
            assertFalse(said, "en trop" in said || "barré" in said)
        }
        val bad = ArrayList<String>()
        for (lang in Lang.entries.filter { it != Lang.FR }) {
            I18n.lang = lang
            for (n in listOf(1, 2, 3, 5, 11, 22)) {
                val said = tutoNotesStray(n)
                if ("Efface" in said || "$n" !in said && !(lang == Lang.AR && n == 2)) bad += "$lang/$n: $said"
            }
        }
        assertTrue("not said in the language:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
