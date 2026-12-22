package com.pocketstudio.app.rhythm

import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addTrack
import org.junit.Assert.assertEquals
import org.junit.Test

/** CHERCHE-18, zone « rythme »: « Écouter seul » on a track that plays in another part. Red on the frozen code. */
class Cherche18RythmeSeulTest {
    /** Two parts, A shown; the melody has notes in part [notesIn] only. */
    private fun looped(notesIn: Int, song: List<SongPart>): Int {
        val base = Project().addTrack()!!
        val id = base.tracks.last().id
        val melody = NoteClip(notes = listOf(Note(0, 24, 60)))
        val scenes = listOf("A", "B").mapIndexed { i, n -> Scene(n, trackNotes = mapOf(id to if (i == notesIn) melody else NoteClip())) }
        val p = base.copy(
            tracks = base.tracks.map { it.copy(notes = if (notesIn == 0) melody else NoteClip()) },
            scenes = scenes, scene = 0, song = song,
        ).sanitized()
        assertEquals("notes of part B", if (notesIn == 1) 1 else 0, p.scenes[1].trackNotes[id]?.notes?.size ?: 0)
        return AloneTarget.ofSongKey(SongPart.inst(id)).sceneIn(p)
    }

    @Test
    fun aMelodyHeardAloneLoopsThePartWhereItPlays() = assertEquals(1, looped(notesIn = 1, song = emptyList()))

    @Test
    fun aMelodyOfASongHeardAloneLoopsThePartWhereItPlays() = assertEquals(1, looped(notesIn = 1, song = listOf(SongPart(0), SongPart(1))))

    @Test
    fun control_aMelodyOfThePartShownLoopsThere() = assertEquals(0, looped(notesIn = 0, song = listOf(SongPart(0), SongPart(1))))
}
