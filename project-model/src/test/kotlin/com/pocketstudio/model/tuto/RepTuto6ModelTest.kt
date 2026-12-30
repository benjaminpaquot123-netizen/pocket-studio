package com.pocketstudio.model.tuto

import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

/** Lot REP-TUTO-6, defect 4: « Elle n'est acceptée que si elle couvre les trois quarts des mesures. », one point per bar or per beat. */
class RepTuto6ModelTest {
    private val target = TutoTarget.of("acid_techno")!!
    private val step = TutoCourse.of("acid_techno")!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }.first { it.id == "filter" }

    /** Eight bars of Groove, then a Drop of [bars] bars. */
    private fun song(bars: Int): Project {
        val made = TutoPlay.press(TutoPlay.button(step, target.blank(), target, null, TutoLevel.Pro)!!, step, target.blank(), target, TutoLevel.Pro)!!.first
        return made.copy(song = listOf(SongPart(0, 1, bars = 8), SongPart(TutoChecks.sceneLabelled(made, "Drop"), 1, bars = bars)))
    }

    /** A line rising all along the Drop's first [covered] bars: its shape never ticks the step. */
    private fun rising(p: Project, covered: Int, perBeat: Boolean): Project {
        val k = if (perBeat) p.beatsPerBar else 1
        val line = List(8 * k) { null } + List(covered * k) { i -> 0.2f + 0.6f * i / (covered * k - 1f) }
        return p.copy(automation = listOf(AutomationLane(AutoTarget.acid(0), mode = AutomationLane.SONG, songPerBeat = perBeat, songValues = line)))
    }

    private fun away(bars: Int, covered: Int, perBeat: Boolean): IntRange? {
        val p = rising(song(bars), covered, perBeat)
        assertFalse("rising all along is not the step's curve", TutoChecks.done(step, p, target))
        return TutoChecks.curveAway(step, p, target)
    }

    @Test
    fun aCurveIsInPlaceFromThreeQuartersOfTheBarsAtBothDensities() {
        for (perBeat in listOf(false, true)) {
            val density = if (perBeat) "one point per beat" else "one point per bar"
            assertEquals("$density: a fifth of the Drop", 9..28, away(20, 4, perBeat))
            assertEquals("$density: 14 bars of 20", 9..28, away(20, 14, perBeat))
            assertNull("$density: 15 bars of 20", away(20, 15, perBeat))
            assertEquals("$density: 7 bars of 10 are not three quarters", 9..18, away(10, 7, perBeat))
            assertNull("$density: 8 bars of 10", away(10, 8, perBeat))
        }
    }

    /** Minor: « Mettre « Drop » dans le morceau » stays while the curve « Par partie » is still empty (a curve just opened). */
    @Test
    fun anEmptyCurvePerPartKeepsTheWayIntoTheSong() {
        val p = song(8).let { it.copy(song = it.song.take(1)) }
        fun need(values: List<Float?>) = TutoPlay.button(step, p.copy(
            automation = listOf(AutomationLane(AutoTarget.acid(0), mode = AutomationLane.PER_SCENE, sceneValues = mapOf(p.scene to values))),
        ), target, null, TutoLevel.Pro)
        assertEquals("an empty curve", TutoNeed.InSong("Drop"), need(emptyList()))
        assertEquals("points taken off", TutoNeed.InSong("Drop"), need(List(16) { null }))
        assertFalse("a curve drawn on the part needs no song", need(List(16) { 0.5f }) is TutoNeed.InSong)
    }
}
