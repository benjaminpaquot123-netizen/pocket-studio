package com.pocketstudio.model.tuto

import com.pocketstudio.model.AutomationLane
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 10, REV-1 (rest of F138): a song curve written from the live grid has a point per beat. « Je le fais » on a
 * curve step threw that lane away and drew a new one. Acceptance: « Je le fais » sur l'étape de courbe n'efface pas
 * ma courbe du morceau entier.
 */
class Tour10L6SongCurvePerBeatTest {
    @Test
    fun myPerBeatSongCurveIsKept() {
        var seen = 0
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style)!!
            val base = target.song.copy(automation = emptyList())
            for (s in TutoCourse.of(style)!!.chapters.flatMap { it.steps }.filter { it.check.startsWith("automation") }) {
                val knob = TutoChecks.show(s, base, target)?.automation?.singleOrNull()?.target ?: continue
                val spans = TutoChecks.spansOf(base, TutoChecks.partsOf(s).first()).ifEmpty { listOf(0 to 8) }
                val far = (spans.maxOf { (at, bars) -> at + bars } + 3) * base.beatsPerBar + 1
                val mine = AutomationLane(knob, mode = AutomationLane.SONG, songPerBeat = true).withSongPoint(far, 0.42f)
                val over = TutoChecks.show(s, base.copy(automation = listOf(mine)), target)!!
                assertTrue("$style/${s.id}: does not tick over my per-beat song curve", TutoChecks.done(s, over, target))
                val lane = over.automation.single { it.target == knob }
                if (lane.mode != AutomationLane.SONG) continue
                seen++
                assertTrue("$style/${s.id}: my per-beat curve became per bar", lane.songPerBeat)
                assertEquals("$style/${s.id}: my song point lost", 0.42f, lane.songValues.getOrNull(far))
            }
        }
        assertTrue("song curve steps: $seen", seen >= 5)
    }
}
