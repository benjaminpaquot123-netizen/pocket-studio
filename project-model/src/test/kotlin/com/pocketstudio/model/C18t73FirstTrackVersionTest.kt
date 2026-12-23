package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** C18T-73 (C18-rythme-413): a version of the song put back leaves the deleted first track deleted. */
class C18t73FirstTrackVersionTest {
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

    /** A file saved before the deletion cleaned the versions still holds the track's notes in them. */
    @Test
    fun aVersionOfAnOlderFileDoesNotBringTheFirstTrackBackEither() {
        val p = Project().copy(song = listOf(SongPart(0)), synthNotes = old).sanitized().withVersionKept(SongVersion.BEFORE_TAKE, 1L)
        val file = p.removeFirstTrack().copy(songVersions = p.songVersions).sanitized()
        assertTrue("control: deleted", file.firstTrackDeleted)
        assertEquals("control: the version still has the notes", old.notes, file.songVersions[0].scenes[0].synthNotes.notes)
        val back = file.restoreVersion(0, 2L)
        assertEquals(emptyList<Note>(), back.track(0).notes.notes)
        assertTrue(back.firstTrackDeleted)
    }
}
