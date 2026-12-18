package com.pocketstudio.app.session

import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.renameScene
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot L28, acidcore grave 2: « Montée avant · 8 mes. » said « Fait » but only drew a curve over the bars already
 * there. Acceptance: « Montée avant ajoute bien 8 mesures de montée juste avant la partie, et je les vois dans la liste. »
 */
class L28BuildUpAddsBarsTest {
    /** A lasts 16 bars (room enough before B), then B. */
    private fun song(): Project {
        val p = Project().sanitized().renameScene(0, "A").copySceneTo(1).renameScene(1, "B")
        return p.copy(song = listOf(SongPart(0, 1, bars = 16), SongPart(1, 4)))
    }

    @Test
    fun eightBarsOfBuildUpAreAddedJustBeforeThePart() {
        val p = song()
        assertEquals(2, p.song.size)
        val m = PartIntent.BuildUp(8).applyTo(p, 1)
        assertEquals("one part more in the list", p.song.size + 1, m.song.size)
        val added = m.song[1]
        assertEquals("the new part lasts 8 bars", 8, m.partSteps(added) / m.stepsPerBar)
        assertEquals("B still follows it", 1, m.song[2].scene)
        assertEquals("A keeps its 16 bars", 16, m.partSteps(m.song[0]) / m.stepsPerBar)
        // The rise is over the new bars: nothing at their first, climbing to their last.
        val lane = m.automation.first { it.target == AutoTarget.live(AutoTarget.LIVE_BUILD_UP) }
        val curve = lane.songCurve(26)
        assertEquals(0f, curve[16], 1e-6f)
        assertTrue("rising over the 8 new bars", curve[17] > 0f && curve[23] > curve[20])
        assertEquals("A itself does not rise", 0f, curve[15], 1e-6f)
    }
}
