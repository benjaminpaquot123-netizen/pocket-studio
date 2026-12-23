package com.pocketstudio.model.i18n

import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.StarterWizard
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-01: V1-220 (Korean particle), V1-265 (one name for the cymbal). */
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

    /** « Le tuto et la grille donnent le même nom à la même cymbale. » The course calls that pad « Cymbale ». */
    @Test
    fun theKitsCymbalHasOneNameInEveryLanguage() {
        for (l in Lang.entries) {
            I18n.lang = l
            assertEquals(l.code, tr("Cymbale"), DefaultNames.shownOnPad(DefaultNames.kitPad("Standard", 12)))
        }
    }

    @Test
    fun theAssistantNamesTheCymbalAsTheGridDoes() {
        assertEquals("Cymbale", StarterWizard.Role.Ride.title)
        assertEquals("Cymbale", StarterWizard.RIDE_NAME)
    }
}
