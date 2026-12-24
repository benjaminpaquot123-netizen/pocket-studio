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
        val d = p.duplicateTrackInSong(id)!!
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
        val d = q.duplicateTrackInSong(id)!!
        val copy = d.tracks.map { it.id }.first { n -> p.tracks.none { it.id == n } }
        assertEquals("the copy's", 1, d.automation.count { it.target.ch == InstrumentTrack.mixerChannel(copy) })
    }

    /** The scene and the bar that the model plays in a part are the copy's too. */
    @Test
    fun aCopiedTrackPlaysTheScenesOfItsModel() {
        val (p, id) = melody()
        val key = SongPart.inst(id)
        val q = p.copy(scenes = listOf(Scene("A"), Scene("B")), song = listOf(SongPart(0, play = mapOf(key to 1), from = mapOf(key to 1)), SongPart(0))).sanitized()
        assertEquals("the model", 1 to 1, q.song[0].sceneFor(key) to q.song[0].fromBars(key))
        val d = q.duplicateTrackInSong(id)!!.sanitized()
        val copy = SongPart.inst(d.tracks.map { it.id }.first { n -> q.tracks.none { it.id == n } })
        assertEquals("the copy, part 1", 1 to 1, d.song[0].sceneFor(copy) to d.song[0].fromBars(copy))
        assertEquals("the copy, part 2", 0 to 0, d.song[1].sceneFor(copy) to d.song[1].fromBars(copy))
    }

    /** Sixteen curves at most: the ones already drawn stay, the copy takes what is left. */
    @Test
    fun control_aCopyNeverTakesTheRoomOfTheCurvesAlreadyThere() {
        val (p, id) = melody()
        val ch = InstrumentTrack.mixerChannel(id)
        val all = (0..15).flatMap { kind -> (0..3).map { c -> AutoTarget(kind, if (kind == 0 && c == 0) ch else c) } }.filter { it.isValid }.distinct()
        val lanes = (listOf(AutoTarget(AutoTarget.VOLUME, ch)) + all).distinct().take(AutomationLane.MAX_LANES).map { AutomationLane(it, List(AutomationLane.STEPS) { 0.2f }) }
        val q = p.copy(automation = lanes)
        assertEquals("the control: no room left", AutomationLane.MAX_LANES, lanes.size)
        assertEquals(lanes, q.duplicateTrackInSong(id)!!.automation)
    }

    /** « Ma mélodie » takes the sound of the song's melody, not the parts where it is silent: it is heard everywhere. */
    @Test
    fun control_myMelodyIsHeardInEveryPart() {
        val (p, id) = melody()
        val d = SimpleMelody.add(p, id, null)!!
        assertTrue(d.song.all { it.plays(SongPart.inst(SimpleMelody.trackOf(d)!!)) })
    }
}
