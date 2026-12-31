package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot P-10, S-51-3: « Je change la mesure de 4 à 3 temps : un passage déjà coupé joue comme avant. » */
class P10CellBeatsTest {
    @Test
    fun aPassageCutBeforeKeepsItsLengthInThreeFour() {
        val cell = RemixCell(0, "a.wav", "a", bars = 2, bpm = 120.0)
        assertEquals(32, cell.loopSteps(16))
        assertEquals(32, cell.loopSteps(12))
    }

    /** The same for the passages of a whole project whose time signature changes, saved and opened again. */
    @Test
    fun theProjectsPassagesKeepTheirLength() {
        val four = Project(remix = Remix(setId = "s", cells = listOf(RemixCell(0, "a.wav", "a", bars = 2, bpm = 120.0)))).sanitized()
        val three = ProjectJson.decode(ProjectJson.encode(four.copy(beatsPerBar = 3).sanitized()))
        assertEquals(12, three.stepsPerBar)
        assertEquals(four.remix.cells.map { it.loopSteps(four.stepsPerBar) }, three.remix.cells.map { it.loopSteps(three.stepsPerBar) })
    }
}
