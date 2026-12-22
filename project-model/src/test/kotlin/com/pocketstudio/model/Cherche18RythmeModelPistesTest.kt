package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone « rythme »: takes kept and tracks copied, in the project. Red on the frozen code. */
class Cherche18RythmeModelPistesTest {
    private fun clip(file: String) = AudioClip(file, file, seconds = 4.0, start = 16, loopSteps = 32)

    private fun twoTakes(): Project = Project().addAudioTrack("Voix")!!.let { p ->
        p.withAudioTrack(p.audioTracks.last().copy(clip = clip("b.wav"), previous = clip("a.wav")))
    }.sanitized()

    private fun placeOf(c: AudioClip) = c.start to c.loopSteps

    /** 4/4 then 3/4: the other take chosen sits on the bars as the one playing does (bar 2, two bars). */
    @Test
    fun theOtherTakeFollowsTheNewMetre() {
        val p = twoTakes().withBeatsPerBar(3)
        val id = p.audioTracks.last().id
        assertEquals(12 to 24, placeOf(p.chooseTake(id, 0).audioTracks.last().clip!!))
    }

    @Test
    fun control_thePlayingTakeFollowsTheNewMetre() =
        assertEquals(12 to 24, placeOf(twoTakes().withBeatsPerBar(3).audioTracks.last().clip!!))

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

    /** A melody of four bars and its curve « Sur toute la partie », in 4/4 then in 3/4: both last four bars. */
    private fun fourBarsIn3(): Project {
        val lane = AutomationLane(AutoTarget(AutoTarget.VOLUME, 2), List(AutomationLane.STEPS) { 0.2f }, loopSteps = 64)
        val p = Project(synthNotes = NoteClip(steps = 64), automation = listOf(lane)).sanitized()
        assertEquals("the curve in 4/4", 64, p.automation.single().loopSteps)
        return p.withBeatsPerBar(3)
    }

    @Test
    fun aCurveOverTheWholePartFollowsTheNewMetre() = assertEquals(48, fourBarsIn3().automation.single().loopSteps)

    @Test
    fun control_theMelodyFollowsTheNewMetre() = assertEquals(48, fourBarsIn3().synthNotes.steps)
}
