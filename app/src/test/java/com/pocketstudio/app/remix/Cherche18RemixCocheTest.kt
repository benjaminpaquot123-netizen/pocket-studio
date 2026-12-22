package com.pocketstudio.app.remix

import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.SongCuts
import org.junit.Assert.assertEquals
import org.junit.Test

/** CHERCHE-18, zone remix (red test, nothing repaired): « Enlever » after the cut screen's ↶ gave a tick back. */
class Cherche18RemixCocheTest {
    private val beat = 24_000L

    @Test
    fun removeTakesThePieceTheUndoTickedAgain() {
        val m = CutModel("song", 48_000L * 60, 120.0, 0.0, SongCuts("song", emptyList()), mode = AutoCut.Phrases)
        m.cursor = 8 * beat
        m.cutHere()
        m.toggleChosen(0)
        m.cursor = 20 * beat
        m.cutHere()
        m.toggleChosen(0)
        m.undo()
        assertEquals("the undo shows the first piece ticked again", listOf(0), m.chosen)
        val ticked = m.pieces[0]
        val under = m.pieces[1]
        m.cursor = 12 * beat
        m.remove()
        assertEquals("the ticked piece goes, the other stays", false to true, (ticked in m.pieces) to (under in m.pieces))
    }
}
