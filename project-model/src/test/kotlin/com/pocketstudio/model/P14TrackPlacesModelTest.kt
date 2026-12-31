package com.pocketstudio.model

import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** P-14, C18-rythme-137: seven tracks left of eight, the first one deleted: the new track is the first one. */
class P14TrackPlacesModelTest {
    private fun full() = generateSequence(Project()) { it.addTrack("Piste") }.last()

    private fun sevenLeft() = full().removeFirstTrack().also { assertTrue(it.firstTrackDeleted) }

    @Test
    fun everyKindIsAddedInTheFirstPlace() = TrackKind.entries.forEach { kind ->
        val p = sevenLeft()
        val made = requireNotNull(NewTracks.add(p, kind, null, write = true)) { "$kind refused" }
        assertFalse(made.firstTrackDeleted)
        assertEquals(kind.trackName, made.track(0).name)
        assertEquals(p.tracks, made.tracks)
        assertTrue("$kind: no melody", made.track(0).notes.notes.isNotEmpty())
        assertNull("a ninth track", NewTracks.add(made, kind, null))
    }

    @Test
    fun myMelodyIsAddedInTheFirstPlace() = listOf(null, 3).forEach { like ->
        val p = sevenLeft().let { it.withTrack(it.track(3).copy(engine = 1, notes = NoteClip(16, listOf(Note(0, 60, 2))))) }
        val made = requireNotNull(SimpleMelody.add(p, like, null)) { "refused (like $like)" }
        assertEquals(SimpleMelody.NAME, made.track(0).name)
        assertEquals(p.tracks, made.tracks)
        assertTrue(made.track(0).notes.notes.isEmpty())
        assertEquals(false, made.track(0).followChords)
        if (like != null) assertEquals(1, made.track(0).engine)
        assertTrue("the first track's notes are the part's own", made.scenes.none { 0 in it.trackNotes })
    }

    /** The course makes its part there too (« Montre-moi » with seven tracks and the first one deleted). */
    @Test
    fun theCoursesPartIsMadeInTheFirstPlace() {
        val target = TutoTarget.of("house")!!
        val p = sevenLeft()
        val (made, id) = requireNotNull(TutoChecks.partTrack(p, "bass", target)) { "refused" }
        assertEquals(0, id)
        assertFalse(made.firstTrackDeleted)
        assertEquals(p.tracks, made.tracks)
    }

    @Test
    fun controlEightTracksStayEight() {
        assertNull(NewTracks.add(full(), TrackKind.Melody, null))
        assertNull(SimpleMelody.add(full(), 3, null))
        assertNull(TutoChecks.partTrack(full(), "bass", TutoTarget.of("house")!!))
    }
}
