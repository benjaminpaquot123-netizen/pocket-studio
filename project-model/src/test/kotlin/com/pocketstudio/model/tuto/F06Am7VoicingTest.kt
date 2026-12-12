package com.pocketstudio.model.tuto

import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.withTrack
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot F06, SONS-49 (afro house, Pro: « Em9 deux mesures, puis Am7 (La Do Mi Sol) et Gmaj7 »). Acceptance: quand le
 * tuto demande un Am7 en mesure 3, les pointillés forment un Am7 et mon Am7 compte. The Pro text names the chord and
 * its notes, not their octave: an Am7 written an octave up, or turned over, at the dotted bar is that Am7; another
 * chord there is not.
 */
class F06Am7VoicingTest {
    private val bar = 16 * NoteClip.TICKS_PER_STEP
    private val target = TutoTarget.of("afro_house")!!
    private val step = TutoCourse.of("afro_house")!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }.first { it.id == "pad_do" }

    /** The dotted chords written, then bar 3's (both loops) replaced by [pitches]. */
    private fun withBar3(pitches: List<Int>): Project {
        var p = target.blank()
        for (s in TutoCourse.of("afro_house")!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }) {
            if (s.id == "pad_do") break
            if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
        }
        p = TutoChecks.show(step, p, target)!!
        assertTrue("the dotted chords tick the step", TutoChecks.done(step, p, target))
        val track = p.instrumentTracks.first { t -> t.notes.notes.any { it.pitch == 66 } }
        val notes = track.notes.notes.flatMap { n ->
            if (n.start / bar % 4 != 2) listOf(n)
            else if (n.pitch != 45) emptyList()
            else pitches.map { n.copy(pitch = it) }
        }
        return p.withTrack(track.copy(notes = track.notes.copy(notes = notes)))
    }

    @Test
    fun anAm7AnOctaveUpCounts() =
        assertTrue("A3 C4 E4 G4 at bar 3", TutoChecks.done(step, withBar3(listOf(57, 60, 64, 67)), target))

    @Test
    fun anAm7TurnedOverCounts() =
        assertTrue("C3 E3 G3 A3 at bar 3", TutoChecks.done(step, withBar3(listOf(48, 52, 55, 57)), target))

    @Test
    fun anotherChordDoesNotCount() {
        assertFalse("Am (no G) at bar 3", TutoChecks.done(step, withBar3(listOf(45, 48, 52)), target))
        assertFalse("Em7 at bar 3", TutoChecks.done(step, withBar3(listOf(52, 55, 59, 62)), target))
    }
}
