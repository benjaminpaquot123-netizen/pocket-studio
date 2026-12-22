package com.pocketstudio.app.record

import com.pocketstudio.app.projects.shortDate
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.GregorianCalendar

/** REV-L530: « La date des « Versions du morceau » suit l'ordre de ma langue (12/21 en japonais, pas 21/12). » */
class RepMorceauVersionDateTest {
    @After
    fun french() { I18n.lang = Lang.FR }

    private val at = GregorianCalendar(2026, Calendar.DECEMBER, 21, 14, 32).timeInMillis
    private val now = GregorianCalendar(2026, Calendar.DECEMBER, 25, 9, 0).timeInMillis

    @Test
    fun theDayIsWrittenTheLanguagesWay() {
        fun of(l: Lang) = run { I18n.lang = l; versionTime(at, now) }
        assertEquals("21/12 14:32", of(Lang.FR))
        assertEquals("12/21 14:32", of(Lang.JA))
        assertEquals("12/21 14:32", of(Lang.ZH_CN))
        assertEquals("21.12 14:32", of(Lang.DE).replace("12. ", "12 "))
        assertEquals("21-12 14:32", of(Lang.NL))
        assertEquals("12. 21. 14:32", of(Lang.KO))
    }

    /** Every language: the order and the separator of « Mes projets », without the year. */
    @Test
    fun everyLanguageFollowsMesProjets() {
        val off = Lang.entries.mapNotNull { l ->
            I18n.lang = l
            val whole = shortDate(at, l)
            val day = versionTime(at, now).substringBeforeLast(" ")
            if (whole.contains(day)) null else "$l: « $day » in « $whole »"
        }
        assertEquals(emptyList<String>(), off)
    }

    @Test
    fun todayIsTheTimeAlone() {
        for (l in Lang.entries) {
            I18n.lang = l
            assertEquals(5, versionTime(at, at + 60_000).length)
        }
    }
}
