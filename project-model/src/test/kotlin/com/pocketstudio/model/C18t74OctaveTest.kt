package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** C18T-74: the notes moved by an octave and back find the sound they had (C18-rythme-382). */
class C18t74OctaveTest {
    private val start = Project(
        synthEngine = 2, synthNotes = NoteClip(notes = listOf(Note(0, 24, 60))),
        sampled = SampledPatch(file = "a.wav", root = 57f),
    ).sanitized()

    /** « Tout » selected, « ▲ octave » / « ▼ octave » (or a semitone), then what every edit goes through. */
    private fun Project.move(by: Int): Project {
        val clip = track(0).notes
        return withTrack(track(0).copy(notes = NoteEdits.transpose(clip, clip.notes.toSet(), by).clip)).sanitized()
    }

    /** How far from its own pitch the sample is read, in semitones. */
    private fun heard(p: Project) = p.track(0).let { it.notes.notes[0].pitch - it.sampled.root }

    private fun thereAndBack(p: Project, by: Int) {
        val back = p.move(by).move(-by)
        assertEquals("the notes", p.track(0).notes.notes, back.track(0).notes.notes)
        assertEquals("the same note, semitones from the sample's own pitch", heard(p), heard(back), 0.01f)
    }

    @Test
    fun anOctaveUpThenDownSoundsAsBefore() = thereAndBack(start, 12)

    @Test
    fun anOctaveDownThenUpSoundsAsBefore() =
        thereAndBack(start.withTrack(start.track(0).copy(sampled = SampledPatch(file = "a.wav", root = 64f))).sanitized(), -12)

    @Test
    fun control_theOriginalPitchIsKeptAtTheStart() = assertEquals(57f, start.track(0).sampled.root, 0.01f)

    @Test
    fun control_aSemitoneUpThenDown() = thereAndBack(start, 1)

    /** An octave up, saved, then down: the project keeps what it needs. */
    @Test
    fun theWayBackSurvivesASave() {
        val up = start.move(12)
        val read = ProjectJson.decode(ProjectJson.encode(up))
        assertEquals(heard(start), heard(read.move(-12)), 0.01f)
    }

    /** A layer's sound comes back too. */
    @Test
    fun aLayerComesBackToo() {
        val t = start.track(0)
        val p = start.withTrack(t.copy(layers = listOf(TrackLayer(LayerSound(engine = t.engine, sampled = t.sampled))))).sanitized()
        fun layer(q: Project) = q.track(0).let { it.notes.notes[0].pitch - it.layers[0].sound.sampled.root }
        assertEquals(layer(p), layer(p.move(12).move(-12)), 0.01f)
    }
}
