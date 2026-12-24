package com.pocketstudio.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-N6: « Fill à la fin » tells a part's own fill from the one another Drop left behind. */
class C18tN6PartsModelTest {
    private val drums = DrumPattern(steps = 16).toggle(0, 0).toggle(1, 4)
    private val other = DrumPattern(steps = 16).toggle(2, 2).toggle(3, 6)

    /** Two Drops of four bars, the second one given its fill, then only that fill kept behind the first. */
    private fun leftBehind(first: String, second: String, secondDrums: DrumPattern = drums): Project {
        val p = Project(
            drums = drums, scenes = listOf(Scene("A", drums, label = first), Scene("B", secondDrums, label = second)),
            song = listOf(SongPart(0, 4), SongPart(1, 4)),
        ).sanitized().fillAtEnd(1)
        assertTrue("control: the fill is there", p.song.size == 3 && p.isFillPart(p.song[2]))
        return p.copy(song = listOf(p.song[0], p.song[2]))
    }

    private fun checkStillOffered(p: Project) {
        assertFalse("the part is said to end on a fill", p.endsOnFill(0))
        assertTrue("its own fill cannot be added", p.fillAtEnd(0).song.size == p.song.size + 1)
    }

    @Test
    fun theFillLeftByDrop2IsNotTheOneOfDrop1() = checkStillOffered(leftBehind("Drop 1", "Drop 2"))

    @Test
    fun theFillLeftByDrop2IsNotTheOneOfDrop() = checkStillOffered(leftBehind("Drop", "Drop 2"))

    /** The other way round, the two Drops having nothing in common. */
    @Test
    fun theFillLeftByDrop1IsNotTheOneOfDrop2() = checkStillOffered(leftBehind("Drop 2", "Drop 1", other))

    /** The fill's bar plays another 303 since: it is still the part's fill. */
    @Test
    fun aFillWhose303ChangedIsStillKnown() {
        val p = Project(
            drums = drums, scenes = listOf(Scene("A", drums, label = "Drop"), Scene("B", other, label = "Pont")),
            song = listOf(SongPart(0, 4), SongPart(1, 4)),
        ).sanitized().fillAtEnd(0)
        assertTrue("control", p.endsOnFill(0))
        val changed = p.copy(song = p.song.mapIndexed { i, s -> if (i == 1) s.withScene(SongPart.ACID, 1) else s })
        assertTrue("the fill is no longer known", changed.endsOnFill(0))
    }

    /** Control: varied, its beat worked on since, the part keeps its fill. */
    @Test
    fun controlAVariedPartWorkedOnKeepsItsFill() {
        for (name in listOf("Drop 1", "Drop", "")) {
            val p = Project(
                drums = drums, scenes = listOf(Scene("A", drums, label = name), Scene("B", other, label = "Drop 2")),
                song = listOf(SongPart(0, 4), SongPart(1, 4)),
            ).sanitized().fillAtEnd(0).variationOfPart(0)
            val worked = p.copy(drums = p.drums.toggle(1, 12)).syncScenes()
            assertTrue("« $name »", worked.endsOnFill(0))
        }
    }

    /** With C18T-69 the song's first part keeps its name when made its own, the scene it leaves is « Intro 2 »: its fill is still its own. */
    @Test
    fun theFirstPartMadeItsOwnKeepsItsFill() {
        val p = Project(
            drums = drums, scenes = listOf(Scene("A", drums, label = "Intro"), Scene("B", other, label = "Drop")),
            song = listOf(SongPart(0, 4), SongPart(1, 4)),
        ).sanitized().fillAtEnd(0).variationOfPart(0)
        assertTrue("control: the names", p.sceneLabel(p.song[0].scene) == "Intro" && p.sceneLabel(p.song[1].scene) == "Intro 2")
        assertTrue("its fill is no longer known", p.endsOnFill(0))
        assertTrue("a second fill is added", p.fillAtEnd(0).song.size == p.song.size)
    }

    /** The same first part, another one put before it since: its fill is still its own, for the ending of the part and the break after it. */
    @Test
    fun theFirstPartMadeItsOwnThenMovedKeepsItsFill() {
        val p = Project(
            drums = drums, scenes = listOf(Scene("A", drums, label = "Intro"), Scene("B", other, label = "Drop")),
            song = listOf(SongPart(0, 4), SongPart(1, 4)),
        ).sanitized().fillAtEnd(0).variationOfPart(0)
        val moved = p.copy(song = listOf(p.song.last()) + p.song.dropLast(1))
        assertTrue("control: « Intro » is second", moved.sceneLabel(moved.song[1].scene) == "Intro" && moved.isFillPart(moved.song[2]))
        assertTrue("its fill is no longer known", moved.endsOnFill(1))
    }
}
