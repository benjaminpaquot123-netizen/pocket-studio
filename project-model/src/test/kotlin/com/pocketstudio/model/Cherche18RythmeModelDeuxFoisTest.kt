package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** CHERCHE-18, zone « rythme »: the same button of a part touched twice, and the name a variation takes. Red on the frozen code. */
class Cherche18RythmeModelDeuxFoisTest {
    /** One scene called [name], played four bars, then a second scene. */
    private fun song(name: String = "Drop"): Project {
        val p = Project().copy(drums = DrumPattern().toggle(0, 0).toggle(2, 4)).sanitized().renameScene(0, name).copySceneTo(1).renameScene(1, "Fin")
        return p.copy(song = listOf(SongPart(0, 4), SongPart(1, 4))).sanitized()
    }

    /** The bars of the song that play a fill. */
    private fun Project.fills() = song.count { isFillPart(it) }

    @Test
    fun aFillAskedTwiceForTheSamePartIsWrittenOnce() {
        val twice = song().fillAtEnd(0, "Techno").fillAtEnd(0, "Techno")
        assertEquals(1, twice.fills())
    }

    @Test
    fun control_aFillAskedOnceIsWrittenOnce() = assertEquals(1, song().fillAtEnd(0, "Techno").fills())

    @Test
    fun control_twoPartsEachTakeTheirFill() = assertEquals(2, song().fillAtEnd(1, "Techno").fillAtEnd(0, "Techno").fills())

    private fun namesAfterAVariation(name: String): Pair<String, String> {
        val v = song(name).variationOfPart(0)
        return v.sceneLabel(0) to v.sceneLabel(v.song[0].scene)
    }

    @Test
    fun theVariationOfALongNameHasItsOwnName() {
        val (original, variation) = namesAfterAVariation("Refrain avec choeurs")
        assertNotEquals(original, variation.trim())
    }

    @Test
    fun control_theVariationOfAShortNameHasItsOwnName() = assertEquals("Refrain" to "Refrain 2", namesAfterAVariation("Refrain"))
}
