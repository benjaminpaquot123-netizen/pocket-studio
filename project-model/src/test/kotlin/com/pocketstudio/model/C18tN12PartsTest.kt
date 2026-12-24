package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-N12, defects 5 and 6: a part made in 3/4 lasts a bar of 3/4, and a copy is known wherever there was room for it. */
class C18tN12PartsTest {
    private val drums = DrumPattern(steps = 16).toggle(0, 0).toggle(1, 4)
    private val other = DrumPattern(steps = 16).toggle(2, 2).toggle(3, 6)

    private fun checkBars(p: Project, what: String) = p.allScenes.forEachIndexed { i, s ->
        assertEquals("$what: drums of brick $i", 0, s.drums.steps % p.stepsPerBar)
        assertEquals("$what: 303 of brick $i", 0, s.acid.length % p.stepsPerBar)
        assertEquals("$what: notes of brick $i", 0, s.synthNotes.steps % p.stepsPerBar)
    }

    @Test
    fun theBricksMadeByAFillOrAVariationLastABarOfTheSignature() {
        for (beats in listOf(3, 5)) {
            val p = Project(drums = drums, song = listOf(SongPart(0, 4))).sanitized().withBeatsPerBar(beats).sanitized()
            checkBars(p.fillAtEnd(0), "fill in $beats/4")
            checkBars(p.variationOfPart(0), "variation in $beats/4")
            checkBars(p.copyScene(0, 5, "Loin"), "copy further in $beats/4")
        }
    }

    /** An empty brick before « Intro »: made its own, the part's fill is still its fill. */
    @Test
    fun aCopyMadeWithAnEmptyBrickBeforeTheOriginalIsKnown() {
        val p = Project(
            drums = drums, scenes = listOf(Scene("A"), Scene("B"), Scene("C", drums, label = "Intro"), Scene("D", other, label = "Drop")), scene = 2,
            song = listOf(SongPart(2, 4), SongPart(3, 4)),
        ).sanitized().fillAtEnd(0) // the fill takes brick A, the copy finds B
        assertTrue("control: the fill is there", p.endsOnFill(0))
        checkKnown(p)
    }

    /** The same with every brick after it taken: only the one before is left. */
    @Test
    fun aCopyMadeWhenOnlyTheBrickBeforeIsFreeIsKnown() {
        val full = List(Scene.MAX) { i ->
            when (i) {
                0 -> Scene("A")
                1 -> Scene("B", drums, label = "Intro")
                2 -> Scene("C", DrumPattern(steps = 16).toggle(5, 0), label = "Fill")
                else -> Scene("S$i", other, label = "Drop $i")
            }
        }
        val p = Project(
            drums = drums, scenes = full, scene = 1,
            song = listOf(SongPart(1, 3), SongPart(1, 1, bars = 1, from = mapOf(SongPart.ACID to 3), play = mapOf(SongPart.DRUMS to 2)), SongPart(3, 4)),
        ).sanitized()
        assertTrue("control: the fill is known", p.endsOnFill(0))
        checkKnown(p)
    }

    private fun checkKnown(p: Project) {
        val from = p.song[0].scene
        val q = p.variationOfPart(0)
        assertTrue("control: a copy was made", q.song[0].scene != from)
        assertTrue("the copy (brick ${q.song[0].scene}) is not known as the same part", q.variedFrom(q.song[0].scene, from))
        assertTrue("its fill is no longer known", q.endsOnFill(0))
        assertEquals("a second fill is added", q.song.size, q.fillAtEnd(0).song.size)
    }
}
