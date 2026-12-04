package com.pocketstudio.app.rhythm

import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Tour 14, T14-TUTO-2, N14: an afrobeats project borrows boom bap's kick; « Kit : … » said « Boom bap ».
 * Acceptance: « Le nom du kit correspond au style du projet. »
 */
class T14KitNameFollowsStyleTest {
    private fun project(style: String?, kit: String): Project {
        val start = Project(style = style)
        val lanes = start.drums.lanes.toMutableList()
        lanes[0] = (lanes.getOrNull(0) ?: DrumLane()).copy(sample = PadSample(file = "x.wav", name = DefaultNames.kitPad(kit, 0)))
        return start.copy(drums = start.drums.copy(lanes = lanes))
    }

    @Test fun afrobeatsKitIsNamedAfrobeats() = assertEquals(tr("Afrobeats"), kitName(project("afrobeats", "Boom bap")))

    @Test fun boomBapKitStaysBoomBap() = assertEquals(tr("Boom bap"), kitName(project("boom_bap", "Boom bap")))

    @Test fun aPackNotNamedAfterAStyleKeepsItsName() = assertEquals("Standard", kitName(project("afrobeats", "Standard")))
}
