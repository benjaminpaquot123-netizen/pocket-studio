package com.pocketstudio.model.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 9, series 3, N7 (seats lotT/pl, lotT/de): language slips met in the tuto. Acceptance: « Les consignes du tuto se
 * lisent sans faute en polonais et en allemand. »
 * - Polish: the tuto's « écris N notes » was « zapisz » (save, store) where it means « wpisz » (write in, enter);
 * - Polish: « %d onglets » with 5 tabs said « 5 karty » (2 to 4 only), it is « 5 kart »;
 * - German: « … warten auf deine. » read as cut; it ends with « deine Noten. ».
 */
class T9S3LanguageSlipsTest {
    private val tutoAreas = I18n.AREAS.filter { it.startsWith("tuto") }

    @Test
    fun polishTutoSaysWriteInNotesNotSave() {
        val bad = tutoAreas.flatMap { a ->
            I18n.area(Lang.PL, a).values.filter { Regex("""(?U)\b[Zz]apisz(esz)?\b(?! utwór)""").containsMatchIn(it) }.map { "$a: $it" }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun polishTabCountAgreesWithFive() {
        val v = I18n.area(Lang.PL, "mode")["Pour débuter : %d onglets, de gros boutons et des mots de tous les jours."]!!
        assertTrue(v, v.contains("%d kart,"))
    }

    @Test
    fun germanNoNotesLineIsWhole() {
        val v = I18n.area(Lang.DE, "tour1nav")["Aucune note : une batterie, une Acid 303 et un synthé attendent les tiennes."]!!
        assertEquals(true, v.endsWith("warten auf deine Noten."))
    }
}
