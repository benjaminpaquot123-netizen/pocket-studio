package com.pocketstudio.app.session

import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.renameScene
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tour 12, pro seat: « Montée avant · 8 mes. » before a part whose part before is short really rises over 8 bars. */
class SessionSynthBuildUpTest {
    private fun song(): Project {
        var p = Project().sanitized().addTrack("Basse")!!
        p = p.withTrack(p.track(1).copy(notes = NoteClip(notes = listOf(Note(0, 24, 36)))))
        p = p.sanitized().renameScene(0, "A").copySceneTo(1).renameScene(1, "B")
        // A lasts 2 bars, then B.
        return p.copy(song = listOf(SongPart(0, 2), SongPart(1, 4))).sanitized()
    }

    @Test
    fun aBuildUpOfEightBarsRisesOverEightBarsEvenAfterAShortPart() {
        val p = song()
        val m = PartIntent.BuildUp(8).applyTo(p, 1)
        val lane = m.automation.first { it.target == AutoTarget.live(AutoTarget.LIVE_BUILD_UP) }
        val b = m.song.indexOfLast { it.scene == 1 }
        val start = m.song.take(b).sumOf { m.partSteps(it) } / m.stepsPerBar
        assertTrue("8 bars before B: $start", start >= 8)
        val curve = lane.songCurve(start + 1)
        assertEquals(0f, curve[start - 8], 1e-6f)
        assertTrue("rising over the 8 bars", curve[start - 7] > 0f && curve[start - 1] > curve[start - 4])
        // A is still there, B still follows.
        assertEquals(0, m.song.first().scene)
        assertEquals(1, m.song.last().scene)
    }
}
