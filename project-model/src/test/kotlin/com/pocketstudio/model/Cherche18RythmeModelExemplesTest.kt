package com.pocketstudio.model

import com.pocketstudio.model.learn.SoundGlossary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * C18-rythme: the notes of the shipped examples (glossary, demos), in the key and on the chords
 * their own code names. Red on purpose; the `control_` tests are green.
 */
class Cherche18RythmeModelExemplesTest {
    private fun example(key: String) = SoundGlossary.ALL.first { it.key == key }.example().takes[0]

    /** The pitch class of the lowest note of each chord (or note), in the order they play. */
    private fun roots(clip: NoteClip) = clip.notes.groupBy { it.start }.toSortedMap().values.map { c -> Math.floorMod(c.minOf { it.pitch }, 12) }

    @Test
    fun theChorusExampleStartsOnTheKeysNote() {
        val p = example("chorus")
        assertEquals("the project's key", Harmony(9, Scale.Minor).root, p.harmony.root)
        assertEquals("the bass's first note (9 = La)", 9, roots(p.synthNotes).first())
    }

    @Test
    fun theExamplesOfTheGlossaryStayInTheirKey() {
        val out = SoundGlossary.ALL.flatMap { w ->
            w.example().takes.filter { it.harmony.scale != Scale.Off }.flatMap { p ->
                (listOf(p.synthNotes) + p.tracks.map { it.notes }).flatMap { it.notes }.filter { !p.harmony.inScale(it.pitch) }.map { w.key }
            }
        }.distinct()
        assertEquals("examples with a note outside their key", emptyList<String>(), out)
    }

    @Test
    fun control_theScaleExampleIsInItsKey() {
        val p = example("scale")
        assertTrue(p.synthNotes.notes.isNotEmpty())
        assertTrue(p.synthNotes.notes.all { p.harmony.inScale(it.pitch) })
    }

    @Test
    fun theFunkDemoPlaysTheProgressionItAsksFor() {
        val p = Demos.ALL[1].third()
        val asked = Progression.Sad.let { ChordTrack.degreesOf(p, it) }.map { Math.floorMod(p.harmony.degreeRoot(it, 48), 12) }
        assertEquals(asked, roots(p.synthNotes))
    }

    @Test
    fun theFunkDemoHasNoDiminishedChord() {
        val p = Demos.ALL[1].third()
        val chords = p.synthNotes.notes.groupBy { it.start }.toSortedMap().values.map { c -> c.map { it.pitch }.sorted() }
        assertEquals(emptyList<List<Int>>(), chords.filter { c -> c.none { it == c.first() + 7 } })
    }

    @Test
    fun control_theChillDemoPlaysTheProgressionItAsksFor() {
        val p = Demos.ALL[2].third()
        assertEquals(listOf(9, 5, 0, 7), roots(p.synthNotes))
    }
}
