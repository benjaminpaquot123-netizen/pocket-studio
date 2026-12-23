package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-59, after its review: a bass on an inversion, a doubled bass asked to follow later, a take that starts inside its part. */
class C18t59ReviewTest {
    private fun Project.notesOf(id: Int) = allScenes.map { s -> (if (id == 0) s.synthNotes else s.trackNotes[id])?.notes }

    /** A bass made by hand, one bar on the chord of Do. */
    private fun basses(vararg pitches: Int): Pair<Project, Int> {
        val p = Project(harmony = Harmony(0, Scale.Major)).sanitized().addTrack("Basse")!!
        val clip = NoteClip(notes = pitches.mapIndexed { i, n -> Note(i * 48, 48, n) })
        val q = p.withTrack(p.track(1).copy(notes = clip, followChords = false)).sanitized()
        return ChordTrack.withChordsOf(q, mapOf(0 to listOf(0)), emptySet()) to 1
    }

    /** Do over Mi (Mi then Sol) is on the chord of Do already. */
    @Test
    fun aBassOnAnInversionStaysWhenAskedToFollow() {
        val (p, id) = basses(40, 43)
        assertEquals(p.notesOf(id), ChordTrack.withFollow(p, id, true).notesOf(id))
    }

    /** Control: a bass on Ré is not on the chord of Do, it joins it. */
    @Test
    fun control_aBassOffTheChordJoinsIt() {
        val (p, id) = basses(38, 45)
        assertNotEquals(p.notesOf(id), ChordTrack.withFollow(p, id, true).notesOf(id))
    }

    /** Do held alone under La m: a note of its chord, but no inversion said, the bass takes the root. */
    @Test
    fun aBassHeldOnOneNoteJoinsTheChord() {
        val (p, id) = basses(36, 36)
        val asked = ChordTrack.withFollow(ChordTrack.withChordsOf(p, mapOf(0 to listOf(5)), emptySet()), id, true)
        assertEquals(listOf(9, 9), asked.notesOf(id)[0]!!.map { it.pitch % 12 })
    }

    /** The Sub alone left out of new chords, then asked to follow: it doubles its bass again. */
    @Test
    fun theSubLeftOutAloneDoublesItsBassAgain() {
        var seen = 0
        val lost = StarterWizard.STYLES.flatMap { style ->
            val song = StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
                StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }).sanitized()
            val bass = song.instrumentTracks.firstOrNull { it.name == "Basse" }?.id ?: return@flatMap emptyList()
            val sub = LinkedNotes.followers(song, bass).firstOrNull { it.sub }?.id ?: return@flatMap emptyList()
            seen++
            Progression.entries.filter { pr ->
                val left = ChordTrack.withProgression(ChordTrack.withFollow(song, sub, false), pr)
                LinkedNotes.followers(ChordTrack.withFollow(left, sub, true).sanitized(), bass).none { it.id == sub }
            }.map { "${style.id} $it" }
        }
        assertTrue("some song has a Sub", seen > 0)
        assertEquals(emptyList<String>(), lost)
    }

    /** The grime song's Basse and Sub left out of new chords, then asked to follow in the order [subFirst]. */
    private fun bothAskedLater(subFirst: Boolean) {
        val style = StarterWizard.style("grime")!!
        val song = StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }).sanitized()
        val bass = song.instrumentTracks.first { it.name == "Basse" }.id
        val sub = song.instrumentTracks.first { it.name == StarterWizard.SUB_TRACK }.id
        for (pr in Progression.entries) {
            val left = ChordTrack.withProgression(ChordTrack.withFollow(ChordTrack.withFollow(song, bass, false), sub, false), pr)
            val order = if (subFirst) listOf(sub, bass) else listOf(bass, sub)
            val q = order.fold(left) { p, id -> ChordTrack.withFollow(p, id, true) }.sanitized()
            assertTrue("$pr: the Sub no longer doubles its bass", LinkedNotes.followers(q, bass).any { it.id == sub })
            assertTrue("$pr: under Do1", q.notesOf(sub).filterNotNull().flatten().all { it.pitch >= 24 })
        }
    }

    @Test
    fun theSubStillDoublesItsBassWhenTheBassIsAskedFirst() = bothAskedLater(subFirst = false)

    @Test
    fun theSubStillDoublesItsBassWhenItIsAskedFirst() = bothAskedLater(subFirst = true)

    /** A take of four bars that starts on the third bar of its part gets the chords from the third one on. */
    @Test
    fun aLongTakeStartedInsideItsPartPlaysThePartsChords() {
        val chord = NoteClip(notes = listOf(60, 64, 67).map { Note(0, 96, it) })
        var p = Project(harmony = Harmony(0, Scale.Major), drums = DrumPattern(steps = 64)).sanitized().addTrack("Nappe")!!
        p = p.withTrack(p.track(1).copy(notes = chord, followChords = true)).sanitized().copySceneTo(1)
        val key = SongPart.inst(1)
        val part = SongPart(0, play = mapOf(key to 1), from = mapOf(SongPart.DRUMS to 2))
        val q = p.copy(song = listOf(part)).sanitized()
        assertEquals("the case is the one meant", 2, q.song.single().fromBars(SongPart.DRUMS))
        val chords = ChordTrack.progressionChords(q, listOf(0, 4, 5, 3))
        assertEquals(listOf(0, 4, 5, 3), chords[0])
        assertEquals(listOf(5, 3, 0, 4), chords[1])
    }
}
