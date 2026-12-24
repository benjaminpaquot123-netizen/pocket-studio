package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** C18-rythme-97: a duplicated track plays where its model plays, with its curves. */
class C18t90CopiedTrackTest {
    private fun melody(): Pair<Project, Int> {
        val p = Project().addTrack()!!
        val id = p.tracks.last().id
        val key = SongPart.inst(id)
        return p.copy(song = listOf(SongPart(0, muted = setOf(key)), SongPart(0))).sanitized() to id
    }

    /** A track silent in the first part of the song, copied: the copy is silent there too. */
    @Test
    fun aCopiedTrackIsSilentWhereItsModelIs() {
        val (p, id) = melody()
        assertFalse("the model", p.song[0].plays(SongPart.inst(id)))
        val d = p.duplicateTrack(id)!!
        val copy = d.tracks.map { it.id }.first { n -> p.tracks.none { it.id == n } }
        assertTrue("the copy, part 2", d.song[1].plays(SongPart.inst(copy)))
        assertFalse("the copy, part 1", d.song[0].plays(SongPart.inst(copy)))
    }

    /** A track whose volume is drawn, copied: the copy has the same curve. */
    @Test
    fun aCopiedTrackKeepsItsCurves() {
        val (p, id) = melody()
        val lane = AutomationLane(AutoTarget(AutoTarget.VOLUME, InstrumentTrack.mixerChannel(id)), List(AutomationLane.STEPS) { 0.2f })
        val q = p.copy(automation = listOf(lane)).sanitized()
        assertEquals("the model's", 1, q.automation.size)
        val d = q.duplicateTrack(id)!!
        val copy = d.tracks.map { it.id }.first { n -> p.tracks.none { it.id == n } }
        assertEquals("the copy's", 1, d.automation.count { it.target.ch == InstrumentTrack.mixerChannel(copy) })
    }
}
