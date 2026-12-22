package com.pocketstudio.model

import com.pocketstudio.model.guide.GuideActions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** C18-rythme: a new track takes the number of the deleted one, and what was kept under that number with it. */
class Cherche18RythmeModelNumeroRepriseTest {
    private val volume = InstrumentTrack.mixerChannel(1)

    /** A song whose second track fades to silence, its version kept. */
    private fun kept(): Project {
        val lane = AutomationLane(AutoTarget(AutoTarget.VOLUME, volume), mode = AutomationLane.SONG, songValues = listOf(1f, 0f))
        val p = Project().addTrack()!!.copy(automation = listOf(lane), song = listOf(SongPart(0)))
        return p.withVersionKept(SongVersion.BEFORE_TAKE, 1L)
    }

    private fun Project.fades() = automation.filter { it.target.ch == volume }

    @Test
    fun aVersionBroughtBackPutsNoCurveOfADeletedTrackOnTheNewOne() {
        val p = kept().removeTrack(1).sanitized().addTrack()!!.sanitized()
        assertTrue("the new track starts with no curve", p.fades().isEmpty())
        val back = p.restoreVersion(0, 2L)
        assertTrue("a fade nobody drew on it: ${back.fades()}", back.fades().isEmpty())
    }

    @Test
    fun control_aVersionBroughtBackGivesTheTrackItsOwnCurve() {
        assertEquals(1, kept().copy(automation = emptyList()).restoreVersion(0, 2L).fades().size)
    }

    private fun Project.playing(id: Int, clip: NoteClip) = copy(tracks = tracks.map { if (it.id == id) it.copy(notes = clip) else it }).sanitized()

    /** The same, with one note on the second track, in the version kept only. */
    private fun keptWithNotes(): Project {
        val p = Project().addTrack()!!.copy(song = listOf(SongPart(0)))
        return p.playing(1, NoteClip(16, listOf(Note(0, 24, 60)))).withVersionKept(SongVersion.BEFORE_TAKE, 1L)
    }

    @Test
    fun control_theNotesOfADeletedTrackStayGone() {
        val p = keptWithNotes().removeTrack(1).sanitized().addTrack()!!.sanitized()
        assertEquals("the new track starts empty", 0, p.track(1).notes.notes.size)
        assertEquals("notes nobody wrote on it", 0, p.restoreVersion(0, 2L).track(1).notes.notes.size)
    }

    @Test
    fun control_aVersionBroughtBackGivesTheTrackItsOwnNotes() {
        val p = keptWithNotes().let { it.playing(1, NoteClip(16, emptyList())) }
        assertEquals(1, p.restoreVersion(0, 2L).track(1).notes.notes.size)
    }

    private val air = LayerSound.synth(SoundLibrary.SYNTH.first().sound)

    /** A layer put on the second track then taken off: two lines in its history. */
    private fun layered(): Project {
        val p = Project().addTrack()!!
        val a = GuideActions.withTrackEdit(p, p.addLayer(1, air, LayerRole.AIR)!!, at = 1L)
        return GuideActions.withTrackEdit(a, a.removeLayer(1, 0), at = 2L)
    }

    @Test
    fun aNewTrackHasNoHistoryOfTheDeletedOne() {
        val n = layered().removeTrack(1).sanitized().addTrack()!!.sanitized()
        assertEquals(emptyList<String>(), n.guide.historyOf("inst:1").map { it.track })
    }

    @Test
    fun aLineOfTheDeletedTrackPutsNothingOnTheNewOne() {
        val b = layered()
        val n = b.removeTrack(1).sanitized().addTrack()!!.sanitized()
        val back = GuideActions.tryRevert(n, b.guide.history.last().id, 3L).project
        assertEquals("layers on the new track", 0, back.layersOf(1).size)
    }

    @Test
    fun control_theTrackThatStaysGetsItsLayerBack() {
        val b = layered()
        assertEquals(1, GuideActions.tryRevert(b, b.guide.history.last().id, 3L).project.layersOf(1).size)
    }
}
