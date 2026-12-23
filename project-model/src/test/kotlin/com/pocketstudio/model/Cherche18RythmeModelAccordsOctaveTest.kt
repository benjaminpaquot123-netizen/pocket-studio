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
        for (s in q.allScenes.indices) {
            val b = q.notes(s, bass)
            println("SUB $id $to scene $s bass=${b.map { it.pitch }.distinct()} sub=${q.notes(s, sub).map { it.pitch }.distinct()}")
        }
        assertTrue("still linked to its bass", LinkedNotes.followers(q, bass).any { it.id == sub })
        val low = q.allScenes.indices.flatMap { q.notes(it, sub) }.minOf { it.pitch }
        assertTrue("never under Do1, found $low", low >= 24)
    }

    @Test
    fun theSubStaysUnderTheBassInGrime() = subStays("grime", Progression.Epic)

    @Test
    fun theSubStaysUnderTheBassInDrumAndBass() = subStays("dnb", Progression.Sad)

    @Test
    fun control_theSubStaysUnderTheBassInDubstep() = subStays("dubstep", Progression.Epic)
}
