package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** C18T-74 (C18-rythme-139): a track added or duplicated never makes a part longer, in 3/4 and 2/4 too. */
class C18t74PartsTest {
    /** Two parts of one bar, nothing longer in them, the second one without notes. */
    private fun song(beats: Int): Project {
        val bar = beats * 4
        val one = Scene(drums = DrumPattern(steps = bar), acid = AcidPattern(length = bar), synthNotes = NoteClip(steps = bar))
        val p = Project(beatsPerBar = beats, drums = one.drums, acid = one.acid, synthNotes = one.synthNotes,
            scenes = listOf(one, one.copy(label = "Vide")), song = listOf(SongPart(0), SongPart(1))).sanitized()
        assertEquals("control: parts of one bar", listOf(bar, bar), p.parts())
        return p
    }

    private fun Project.parts() = song.map { partSteps(it) }

    private fun added(beats: Int) {
        val p = song(beats)
        assertEquals("the parts once a track is added", p.parts(), p.addTrack()!!.sanitized().parts())
    }

    private fun duplicated(beats: Int) {
        val p = song(beats).addTrack()!!.let { q -> q.withTrack(q.tracks[0].copy(notes = NoteClip(beats * 4, listOf(Note(0, 24, 60))))) }.syncScenes().sanitized()
        val bare = p.copy(scenes = p.scenes.mapIndexed { i, s -> if (i == 1) s.copy(trackNotes = emptyMap()) else s })
        for (id in listOf(0, bare.tracks[0].id)) {
            assertEquals("the parts once track $id is duplicated", bare.parts(), bare.duplicateTrack(id)!!.sanitized().parts())
        }
    }

    @Test
    fun aTrackAddedInThreeFourLengthensNoPart() = added(3)

    @Test
    fun aTrackAddedInTwoFourLengthensNoPart() = added(2)

    @Test
    fun control_aTrackAddedInFourFour() = added(4)

    @Test
    fun aTrackDuplicatedInThreeFourLengthensNoPart() = duplicated(3)

    @Test
    fun aTrackDuplicatedInTwoFourLengthensNoPart() = duplicated(2)

    @Test
    fun control_aTrackDuplicatedInFourFour() = duplicated(4)
}
