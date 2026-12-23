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

    /** The Basse asked to follow alone: the Sub still left out keeps its notes. */
    @Test
    fun theSubLeftOutStaysWhenItsBassIsAsked() {
        val style = StarterWizard.style("grime")!!
        val song = StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }).sanitized()
        val bass = song.instrumentTracks.first { it.name == "Basse" }.id
        val sub = song.instrumentTracks.first { it.name == StarterWizard.SUB_TRACK }.id
        val left = ChordTrack.withProgression(ChordTrack.withFollow(ChordTrack.withFollow(song, bass, false), sub, false), Progression.Epic)
        val q = ChordTrack.withFollow(left, bass, true)
        assertNotEquals("the bass joins", left.notesOf(bass), q.notesOf(bass))
        assertEquals(left.notesOf(sub), q.notesOf(sub))
    }

    /** The assistant's 303, already on the chords, taken off them then put back: it keeps its steps. */
    @Test
    fun the303AlreadyOnTheChordsDoesNotMoveWhenAskedAgain() {
        var seen = 0
        val moved = StarterWizard.STYLES.flatMap { style ->
            val song = StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
                StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }).sanitized()
            if (song.allScenes.none { s -> s.acid.steps.any { it.gate } }) return@flatMap emptyList()
            Progression.entries.filter { pr ->
                seen++
                val p = ChordTrack.withProgression(song, pr)
                val q = ChordTrack.withFollow(ChordTrack.withFollow(p, ChordTrack.ACID, false), ChordTrack.ACID, true)
                p.allScenes.map { it.acid } != q.allScenes.map { it.acid }
            }.map { "${style.id} $it" }
        }
        assertTrue("some song has a 303", seen > 0)
        assertEquals(emptyList<String>(), moved)
    }

    /** The assistant's 303 left out of new chords, then asked to follow: it moves to them. */
    @Test
    fun the303AskedLaterJoinsTheChords() {
        var asked = 0
        val behind = StarterWizard.STYLES.flatMap { style ->
            val song = StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
                StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }).sanitized()
            Progression.entries.filter { pr ->
                val with = ChordTrack.withProgression(song, pr).allScenes.map { it.acid }
                val left = ChordTrack.withProgression(ChordTrack.withFollow(song, ChordTrack.ACID, false), pr)
                if (left.allScenes.map { it.acid } == with) return@filter false
                asked++
                ChordTrack.withFollow(left, ChordTrack.ACID, true).allScenes.map { it.acid } == left.allScenes.map { it.acid }
            }.map { "${style.id} $it" }
        }
        assertTrue("some 303 was left out", asked > 0)
        assertEquals("of $asked", emptyList<String>(), behind)
    }

    private fun built(id: String): Project {
        val style = StarterWizard.style(id)!!
        return StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }).sanitized()
    }

    /** The Sub asked alone while its bass stays left out: it plays what it would have played, not the old bass. */
    @Test
    fun theSubAskedAloneJoinsTheChordsWithoutItsBass() {
        val song = built("grime")
        val bass = song.instrumentTracks.first { it.name == "Basse" }.id
        val sub = song.instrumentTracks.first { it.name == StarterWizard.SUB_TRACK }.id
        val left = ChordTrack.withProgression(ChordTrack.withFollow(ChordTrack.withFollow(song, bass, false), sub, false), Progression.Epic)
        val q = ChordTrack.withFollow(left, sub, true)
        assertNotEquals("the Sub joins", left.notesOf(sub), q.notesOf(sub))
        assertEquals("the bass stays", left.notesOf(bass), q.notesOf(bass))
    }

    /** A second bass put an octave up by hand, off then on again: it stays an octave up. */
    @Test
    fun aSecondBassAnOctaveUpStaysThere() {
        var seen = 0
        val moved = StarterWizard.STYLES.mapNotNull { style ->
            val song = ChordTrack.withProgression(built(style.id), Progression.Epic)
            val second = song.instrumentTracks.firstOrNull { it.name == StarterWizard.BASS_SWITCH_TRACK }?.id ?: return@mapNotNull null
            seen++
            fun up(c: NoteClip) = c.copy(notes = c.notes.map { it.copy(pitch = it.pitch + 12) })
            val p = song.showing(song.allScenes.map { s -> s.trackNotes[second]?.let { s.copy(trackNotes = s.trackNotes + (second to up(it))) } ?: s }, song.scene).sanitized()
            val q = ChordTrack.withFollow(ChordTrack.withFollow(p, second, false), second, true)
            style.id.takeIf { p.notesOf(second) != q.notesOf(second) }
        }
        assertTrue("some song has a second bass", seen > 0)
        assertEquals("of $seen", emptyList<String>(), moved)
    }

    /** A second bass left out of two changes of chords in a row, then asked to follow: it doubles its bass, octave included. */
    @Test
    fun aSecondBassLeftOutOfSeveralChangesDoublesItsBassAgain() {
        var seen = 0
        val lost = StarterWizard.STYLES.flatMap { style ->
            val song = built(style.id)
            val bass = song.instrumentTracks.firstOrNull { it.name == "Basse" }?.id ?: return@flatMap emptyList()
            val second = LinkedNotes.followers(song, bass).firstOrNull { !it.sub }?.id ?: return@flatMap emptyList()
            Progression.entries.flatMap { a -> Progression.entries.flatMap { b -> Progression.entries.map { c -> listOf(a, b, c) } } }.filter { changes ->
                seen++
                val left = changes.fold(ChordTrack.withFollow(song, second, false)) { p, pr -> ChordTrack.withProgression(p, pr) }
                val q = ChordTrack.withFollow(left, second, true)
                q.notesOf(second) != changes.fold(song) { p, pr -> ChordTrack.withProgression(p, pr) }.notesOf(second)
            }.map { "${style.id} $it" }
        }
        assertTrue("some song has a second bass", seen > 0)
        assertEquals("of $seen", emptyList<String>(), lost)
    }

    /** A Sub with a note changed by hand is its own line: asked to follow, it is not written again from its bass. */
    @Test
    fun aSubChangedByHandIsNotWrittenAgainFromItsBass() {
        val style = StarterWizard.style("grime")!!
        val song = StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }).sanitized()
        val bass = song.instrumentTracks.first { it.name == "Basse" }.id
        val sub = song.instrumentTracks.first { it.name == StarterWizard.SUB_TRACK }.id
        val scene = song.allScenes.indices.first { s -> song.notesOf(sub)[s].orEmpty().let { n -> n.count { it.start < 384 } > 1 } }
        val shown = song.switchScene(scene).sanitized()
        val t = shown.track(sub)
        val first = t.notes.notes.minBy { it.start }
        val edited = shown.withTrack(t.copy(notes = t.notes.copy(notes = t.notes.notes.map { if (it == first) it.copy(pitch = it.pitch + 2) else it }), followChords = false)).sanitized()
        val q = ChordTrack.withFollow(ChordTrack.withProgression(edited, Progression.Epic), sub, true).sanitized()
        assertTrue(LinkedNotes.followers(q, bass).none { it.id == sub })
    }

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
