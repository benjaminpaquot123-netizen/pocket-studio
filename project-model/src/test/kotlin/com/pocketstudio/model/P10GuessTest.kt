package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot P-10, V2-204: « Je change le son d'une piste : les accords du morceau restent les mêmes. » */
class P10GuessTest {
    private val bar = 16 * NoteClip.TICKS_PER_STEP

    /** Am, F, C, G on one track, a tune over them on another, a low line on a third; [names] of the tracks. */
    private fun song(vararg names: String): Project {
        val chords = listOf(listOf(57, 60, 64), listOf(53, 57, 60), listOf(48, 52, 55), listOf(55, 59, 62))
        val pad = NoteClip(64, chords.flatMapIndexed { i, c -> c.map { Note(i * bar, bar, it) } }).sanitized()
        // The tune leans on notes that are not the chord's.
        val tune = NoteClip(64, listOf(74, 76, 74, 76).mapIndexed { i, n -> Note(i * bar, bar, n) }).sanitized()
        val low = NoteClip(64, listOf(33, 41, 36, 43).mapIndexed { i, n -> Note(i * bar, bar, n) }).sanitized()
        return Project(
            harmony = Harmony(0, Scale.Major),
            tracks = names.mapIndexed { i, n -> InstrumentTrack(i + 1, n) },
            scenes = listOf(Scene("A", trackNotes = mapOf(1 to pad, 2 to tune, 3 to low))),
        )
    }

    @Test
    fun theChordsStayTheSameWhenATracksSoundChanges() {
        val plain = ChordTrack.guess(song("Accords", "Mélodie", "Basse"), 0)
        assertEquals(listOf(5, 3, 0, 4), plain)
        // Another sound names the track after it: a lead on the chords, a pad on the tune, a bass sound on the tune, bells below.
        for (names in listOf(
            arrayOf("Lead", "Mélodie", "Basse"), arrayOf("Accords", "Nappe", "Basse"), arrayOf("Accords", "Basse 303", "Basse"),
            arrayOf("Accords", "Mélodie", "Cloches"), arrayOf("Basse ronde", "Nappe", "Lead"),
        )) assertEquals(names.joinToString(), plain, ChordTrack.guess(song(*names), 0))
    }
}
