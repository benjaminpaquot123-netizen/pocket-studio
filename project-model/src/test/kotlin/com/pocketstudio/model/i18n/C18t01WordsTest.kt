package com.pocketstudio.model.i18n

import com.pocketstudio.model.StarterWizard
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-01: V1-220 (Korean particle), V1-175 (Gabber), V1-265 (one name for the cymbal). */
class C18t01WordsTest {
    @After
    fun french() { I18n.lang = Lang.FR }

    /** « En coréen, le message sur « 드림 » s'écrit avec la particule 이. » */
    @Test
    fun theDreamMacroTakesTheRightKoreanParticle() {
        I18n.lang = Lang.KO
        val said = tr("« %s » règle aussi :", tr("Rêve"))
        assertTrue(said, "드림”이 " in said)
    }

    @Test
    fun aNameEndingInAVowelKeepsTheOtherParticle() {
        I18n.lang = Lang.KO
        val said = tr("« %s » règle aussi :", "에코")
        assertTrue(said, "에코”가 " in said)
    }

    /** « La description de Gabber ne dit plus « le plus rapide » tant qu'un autre style va plus vite. » */
    @Test
    fun gabberIsNotTheFastestWhileAnotherStyleIsFaster() {
        val gabber = StarterWizard.style("gabber")!!
        assertTrue("a faster style exists", StarterWizard.STYLES.any { it.bpm > gabber.bpm })
        assertFalse(gabber.description, "le plus rapide" in gabber.description)
        for (l in Lang.entries) if (l != Lang.FR) assertTrue("${l.code}: no text", !I18n.table(l)[gabber.description].isNullOrBlank())
    }

    /** « Le tuto et la grille donnent le même nom à la même cymbale. » The course calls that pad « Cymbale ». */
    @Test
    fun theKitsCymbalHasOneNameInEveryLanguage() {
        val wrong = Lang.entries.mapNotNull { l ->
            I18n.lang = l
            if (tr("Crash") == tr("Cymbale")) null else "${l.code}: « ${tr("Crash")} » / « ${tr("Cymbale")} »"
        }
        assertEquals("", wrong.joinToString("\n"))
    }

    @Test
    fun theAssistantNamesTheCymbalAsTheGridDoes() {
        assertEquals("Cymbale", StarterWizard.Role.Ride.title)
        assertEquals("Cymbale", StarterWizard.RIDE_NAME)
    }
}
