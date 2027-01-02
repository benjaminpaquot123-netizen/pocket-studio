package com.pocketstudio.app.rhythm

import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot C18T-01, V1-265: « Le tuto et la grille donnent le même nom à la même cymbale. » The course says « le pad « Cymbale » ». */
class C18t01CymbalNameTest {
    @After
    fun tidy() { I18n.lang = Lang.FR }

    private val lane = StarterWizard.Role.Ride.lane

    private fun withSample(name: String?): Project {
        val start = Project()
        val lanes = start.drums.lanes.toMutableList()
        lanes[lane] = (lanes.getOrNull(lane) ?: DrumLane()).copy(sample = name?.let { PadSample(file = "x.wav", name = it) })
        return start.copy(drums = start.drums.copy(lanes = lanes))
    }

    private fun sameName(sample: String?) {
        for (l in Lang.entries) {
            I18n.lang = l
            assertEquals("${l.code}, « $sample »", tr("Cymbale"), padName(withSample(sample), lane))
        }
    }

    @Test fun theKitsOwnVoice() = sameName(null)
    @Test fun theTutorialsKitSound() = sameName(DefaultNames.kitPad("Drum & bass", StarterWizard.Role.Ride.lane))
    @Test fun theAssistantsShapedCymbal() = sameName(StarterWizard.kitShaped(StarterWizard.Role.Ride, PadSample("x.wav", "Crash")).name)

    @Test
    fun aFileOfTheUsersKeepsItsName() {
        I18n.lang = Lang.EN
        assertEquals("Ma ride", padName(withSample("Ma ride"), lane))
    }
}
