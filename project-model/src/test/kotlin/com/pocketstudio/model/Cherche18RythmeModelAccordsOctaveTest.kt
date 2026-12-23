package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone « rythme »: « Accords du morceau » applied several times, and the Sub under its bass. Red on the frozen code. */
class Cherche18RythmeModelAccordsOctaveTest {
    private val bar = 16 * NoteClip.TICKS_PER_STEP

    /** A bass of [bars] bars on Do, one note a bar, following the chords. */
    private fun bass(bars: Int, pitch: Int) = Project(
        harmony = Harmony(0, Scale.Major), synthFollowChords = true,
        synthNotes = NoteClip(steps = 16 * bars, notes = List(bars) { Note(it * bar, bar, pitch) }).sanitized(),
    ).sanitized()

    private fun pitches(p: Project) = p.synthNotes.notes.sortedBy { it.start }.map { it.pitch }

    private fun Project.with(vararg progressions: Progression) = progressions.fold(this) { p, g -> ChordTrack.withProgression(p, g) }

    @Test
    fun theFirstChordsAgainGiveTheFirstNotesAgain() {
        val first = bass(4, 36).with(Progression.Pop)
        val again = first.with(Progression.Jazz, Progression.Sad, Progression.Pop)
        assertEquals("the same chords are shown", first.allScenes[0].chords, again.allScenes[0].chords)
        assertEquals("but not the same notes", pitches(first), pitches(again))
    }

    @Test
    fun goingRoundTheChordsDoesNotSinkTheBass() {
        var p = bass(1, 60)
        repeat(4) { for (degree in listOf(4, 1, 0)) p = ChordTrack.withChords(p, 0, listOf(degree)) }
        assertEquals("Do again, four rounds later", listOf(60), pitches(p))
    }

    /** The other way round, the bar climbs by an octave. */
    @Test
    fun theOtherWayRoundDoesNotClimb() {
        val first = bass(4, 36).with(Progression.Pop)
        assertEquals(pitches(first), pitches(first.with(Progression.Sad, Progression.Jazz, Progression.Pop)))
    }

    @Test
    fun control_thereAndBackIsRight() {
        val first = bass(4, 36).with(Progression.Pop)
        assertEquals(pitches(first), pitches(first.with(Progression.Sad, Progression.Pop)))
    }

    private fun song(id: String): Project {
        val style = StarterWizard.style(id)!!
        return StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
    }

    private fun Project.notes(scene: Int, track: Int) = allScenes[scene].let { if (track == 0) it.synthNotes else it.trackNotes[track] ?: NoteClip() }.notes

    @Test
    fun theAssistantsSongComesBackToo() {
        val p = song("house").with(Progression.Pop)
        val q = p.with(Progression.Jazz, Progression.Sad, Progression.Pop)
        for (t in p.instrumentTracks) for (s in p.allScenes.indices)
            assertEquals("${t.name}, ${p.allScenes[s].label}", p.notes(s, t.id).map { it.pitch }, q.notes(s, t.id).map { it.pitch })
    }

    /** One change of chords on the song of style [id]: the Sub stays under its bass, as the assistant puts it, and still follows it. */
    private fun subStays(id: String, to: Progression) {
        val p = song(id)
        val bass = p.instrumentTracks.first { it.name == "Basse" }.id
        val sub = p.instrumentTracks.first { it.name == StarterWizard.SUB_TRACK }.id
        assertTrue("linked at first", LinkedNotes.followers(p, bass).any { it.id == sub })
        val q = p.with(to).sanitized()
        assertTrue("still linked to its bass", LinkedNotes.followers(q, bass).any { it.id == sub })
        val low = q.allScenes.indices.flatMap { q.notes(it, sub) }.minOf { it.pitch }
        assertTrue("never under Do1, found $low", low >= 24)
    }

    /** The bass emptied in every part after new chords: the Sub, untouched by hand, does not play on alone. */
    private fun subFallsSilentWithItsBass(to: Progression?) {
        val p = song("grime").let { if (to == null) it else it.with(to) }.sanitized()
        val bass = p.instrumentTracks.first { it.name == "Basse" }.id
        val sub = p.instrumentTracks.first { it.name == StarterWizard.SUB_TRACK }.id
        val scene = p.allScenes.indices.first { p.notes(it, bass).isNotEmpty() }
        val shown = p.switchScene(scene).sanitized()
        val t = shown.track(bass)
        val q = LinkedNotes.sync(shown, shown.withTrack(t.copy(notes = t.notes.copy(notes = emptyList()))), bass)
        assertEquals("the Sub plays alone", emptyList<Note>(), q.track(sub).notes.notes)
    }

    @Test
    fun theSubFallsSilentWithItsBassAfterNewChords() = subFallsSilentWithItsBass(Progression.Epic)

    @Test
    fun control_beforeNewChordsTheSubFallsSilentWithItsBass() = subFallsSilentWithItsBass(null)

    /** Everywhere the assistant put the Sub under the bass, it is still under it, never on the same pitch above Do2. */
    @Test
    fun theSubNeverPlaysTheBasssOwnPitchHigherUp() {
        val q = song("grime").with(Progression.Epic).sanitized()
        val bass = q.instrumentTracks.first { it.name == "Basse" }.id
        val sub = q.instrumentTracks.first { it.name == StarterWizard.SUB_TRACK }.id
        for (s in q.allScenes.indices) {
            val under = q.notes(s, sub).associate { it.start to it.pitch }
            val same = q.notes(s, bass).filter { it.pitch >= 36 && under[it.start] == it.pitch }.map { it.pitch }.distinct()
            assertEquals("scene $s: same pitch as the bass", emptyList<Int>(), same)
        }
    }

    @Test
    fun theSubStaysUnderTheBassInGrime() = subStays("grime", Progression.Epic)

    @Test
    fun theSubStaysUnderTheBassInDrumAndBass() = subStays("dnb", Progression.Sad)

    @Test
    fun control_theSubStaysUnderTheBassInDubstep() = subStays("dubstep", Progression.Epic)
}
