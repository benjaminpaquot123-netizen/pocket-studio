package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** CHERCHE-18, zone « rythme »: what an edit of a part's drums does to its « Fill » copies. Red on the frozen code. */
class Cherche18RythmeModelFillCopiesTest {
    /** A 4-bar part, kick on 1, snares on steps 4 and 12, « Fill à la fin » (Toms). */
    private fun withFill(): Project = Project(drums = DrumPattern().toggle(0, 0).toggle(2, 4).toggle(2, 12)).sanitized()
        .copy(song = listOf(SongPart(0, 4))).sanitized()
        .fillAtEnd(0, null).sanitized()

    private fun Project.heard(part: Int) = allScenes[song[part].sceneFor(SongPart.DRUMS)].drums
    private fun Project.tap(lane: Int, step: Int) = copy(drums = drums.toggle(lane, step)).sanitized()

    /** The snare the fill leaves out, removed from the part then put back. */
    @Test
    fun aHitRemovedThenPutBackLeavesTheFillAsItWas() {
        val p = withFill()
        val fill = p.song.lastIndex
        assertNull("the fill leaves the snare out", p.heard(fill).lanes[2].hits[12])
        val off = p.tap(2, 12)
        assertEquals("the snare removed leaves the fill alone", p.heard(fill), off.heard(fill))
        val back = off.tap(2, 12)
        assertEquals("the part is as before", p.drums, back.drums)
        assertEquals("so is its fill", p.heard(fill), back.heard(fill))
    }

    /** Control: a hit moved where the fill still agrees with the part reaches it, as today. */
    @Test
    fun control_aHitTheFillSharesFollowsThePart() {
        val p = withFill()
        val fill = p.song.lastIndex
        assertNotNull(p.heard(fill).lanes[0].hits[0])
        assertNull(p.tap(0, 0).heard(fill).lanes[0].hits[0])
    }

    /** Two fill bricks, the second made « Celle-ci seulement », then a hat on it. */
    @Test
    fun aFillBrickMadeItsOwnChangesAlone() {
        val v = withFill().let { it.duplicateSongPart(it.song.lastIndex).sanitized() }.let { it.variationOfPart(it.song.lastIndex).sanitized() }
        val mine = v.song.lastIndex
        assertNotEquals("its own scene", v.song[mine - 1].scene, v.song[mine].scene)
        val e = v.tap(5, 0)
        assertNotNull("the hat is in mine", e.heard(mine).lanes[5].hits[0])
        assertEquals("the other brick has not moved", v.heard(mine - 1), e.heard(mine - 1))
    }

    /** The other way round: the first part edited must not reach the brick made its own. */
    @Test
    fun theFirstPartNoLongerWritesInTheBrickMadeItsOwn() {
        val v = withFill().let { it.duplicateSongPart(it.song.lastIndex).sanitized() }.let { it.variationOfPart(it.song.lastIndex).sanitized() }
        val mine = v.song.lastIndex
        val first = v.switchScene(v.song[0].scene).sanitized()
        val e = first.tap(5, 0)
        assertNotNull("the hat is in the first part", e.heard(0).lanes[5].hits[0])
        assertEquals("mine has not moved", v.heard(mine), e.heard(mine))
    }

    /** Control: the same without a fill: only the variation changes. */
    @Test
    fun control_aPlainPartMadeItsOwnChangesAlone() {
        val plain = Project(drums = DrumPattern().toggle(0, 0)).sanitized().copy(song = listOf(SongPart(0, 4), SongPart(0, 4))).sanitized()
        val v = plain.variationOfPart(1).sanitized()
        val e = v.tap(5, 0)
        assertNotNull(e.heard(1).lanes[5].hits[0])
        assertEquals(v.heard(0), e.heard(0))
    }
}
