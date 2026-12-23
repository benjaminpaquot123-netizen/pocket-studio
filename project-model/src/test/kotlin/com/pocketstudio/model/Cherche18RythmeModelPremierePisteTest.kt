package com.pocketstudio.model

import com.pocketstudio.model.guide.GuideAnalyzer
import com.pocketstudio.model.guide.GuideStart
import com.pocketstudio.model.guide.GuideStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone « rythme »: what is done for an added track and forgotten for the first one. Red on the frozen code. */
class Cherche18RythmeModelPremierePisteTest {
    private val old = NoteClip(16, listOf(Note(0, 24, 60)))

    /** A song whose first track plays, a version of it kept, the first track then deleted. */
    private fun firstTrackGone(): Project {
        val p = Project().copy(song = listOf(SongPart(0)), synthNotes = old).sanitized().withVersionKept(SongVersion.BEFORE_TAKE, 1L)
        val gone = p.removeFirstTrack().sanitized()
        assertTrue("deleted", gone.firstTrackDeleted)
        return gone
    }

    @Test
    fun aVersionDoesNotBringTheDeletedFirstTrackBack() {
        val back = firstTrackGone().restoreVersion(0, 2L)
        assertEquals("the deleted track's notes", emptyList<Note>(), back.track(0).notes.notes)
        assertTrue("« Synthé » is back", back.firstTrackDeleted)
    }

    @Test
    fun aVersionDoesNotGiveTheDeletedTracksNotesToTheNewTrack() {
        val gone = firstTrackGone()
        val added = gone.addTrack("Lead")!!
        val next = added.intoFirstTrack(added.tracks.last().id).sanitized()
        assertEquals("the new track is silent", emptyList<Note>(), next.track(0).notes.notes)
        val back = next.restoreVersion(0, 2L)
        assertEquals("the new track plays the deleted one's notes", emptyList<Note>(), back.track(0).notes.notes)
    }

    /** Control: an added track, deleted the same way, stays gone. */
    @Test
    fun control_anAddedTrackStaysGone() {
        val a = Project().copy(song = listOf(SongPart(0)), synthNotes = old).addTrack("Lead")!!
        val id = a.tracks.last().id
        val p = a.withTrack(a.track(id).copy(notes = old)).sanitized().withVersionKept(SongVersion.BEFORE_TAKE, 1L)
        val back = p.removeTrack(id).sanitized().restoreVersion(0, 2L)
        assertTrue(back.tracks.none { it.id == id })
        assertTrue(back.allScenes.all { it.trackNotes[id]?.notes.isNullOrEmpty() })
    }

    private fun begun(id: String): Project {
        val style = StarterWizard.style(id)!!
        val made = StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
        return GuideStart.begin(made, GuideStart.FIRST)
    }

    private fun SynthPatch.moved() = with(0, (get(0) + 0.3f) % 1f)

    private fun soundCard(p: Project) = GuideAnalyzer.analyze(p).status("start.sound")!!.status

    @Test
    fun changingTheFirstTracksSoundTicksTheCard() {
        val p = begun("house")
        assertEquals(GuideStatus.TODO, soundCard(p))
        assertEquals(GuideStatus.DONE_ELSEWHERE, soundCard(p.withTrack(p.track(0).copy(synth = p.track(0).synth.moved()))))
    }

    @Test
    fun control_changingAnAddedTracksSoundTicksIt() {
        val p = begun("house")
        val t = p.tracks.last()
        assertEquals(GuideStatus.DONE_ELSEWHERE, soundCard(p.withTrack(t.copy(synth = t.synth.moved()))))
    }

    /** The assistant puts the melody itself on the first track in jersey club: its sound must tick the card. */
    @Test
    fun changingTheMelodyOfAJerseyClubSongTicksTheCard() {
        val p = begun("jersey_club")
        assertEquals("Lead", p.track(0).name)
        assertEquals(GuideStatus.DONE_ELSEWHERE, soundCard(p.withTrack(p.track(0).copy(synth = p.track(0).synth.moved()))))
    }
}
