package com.pocketstudio.app.rhythm

import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addTrack
import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot C18T-62, C18-rythme-117: « Écouter seul » on a track that plays in another part. */
class C18t62AloneTest {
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

    /** The song skips the only part with the melody: that part is looped all the same, never a silent one. */
    @Test
    fun aMelodyTheSongSkipsLoopsWhereItHasNotes() = assertEquals(0, looped(notesIn = 0, song = listOf(SongPart(1))))

    /** No note anywhere: the part shown. */
    @Test
    fun control_aMelodyWithoutNotesStaysInThePartShown() {
        val base = Project().addTrack()!!
        val p = base.copy(scenes = listOf(Scene("A"), Scene("B", DrumPattern().setHit(0, 0, true)))).sanitized()
        assertEquals(2, p.scenes.size)
        assertEquals(0, AloneTarget.ofSongKey(SongPart.inst(base.tracks.last().id)).sceneIn(p))
    }

    private fun scenesOf(b: Scene, a: Scene = Scene("A"), song: List<SongPart> = emptyList()) =
        Project(scenes = listOf(a, b), scene = 0, song = song).sanitized()

    /** The 303 and the drums as a whole follow the same rule. */
    @Test
    fun theAcidLineAndTheDrumsToo() {
        val steps = AcidPattern().steps.toMutableList().also { it[0] = AcidStep(gate = true) }
        val lanes = DrumPattern().lanes.toMutableList().also { it[0] = DrumLane(mapOf(0 to Hit(1f))) }
        val p = scenesOf(Scene("B", acid = AcidPattern(steps = steps), drums = DrumPattern(lanes = lanes)))
        assertEquals(1, AloneTarget.ofSongKey(SongPart.ACID).sceneIn(p))
        assertEquals(1, AloneTarget.ofSongKey(SongPart.DRUMS).sceneIn(p))
    }

    /** An audio track has no notes in a part: only the song says where it plays. */
    @Test
    fun anAudioTrackStaysInThePartShown() = assertEquals(0, AloneTarget.ofSongKey(SongPart.audio(0)).sceneIn(scenesOf(Scene("B"))))
}
