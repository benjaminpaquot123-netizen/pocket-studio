package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot C18T-N8 (rest of C18T-74): a long name, cut, never ends on half an emoji. */
class C18tN8NamesTest {
    private val emoji = "\uD83C\uDFB9"

    /** One letter short of [max], then an emoji: what must be left is the letters alone. */
    private fun letters(max: Int) = "a".repeat(max - 1)
    private fun long(max: Int) = letters(max) + emoji + " piano"
    private val track = InstrumentTrack.MAX_NAME

    @Test
    fun aLivePadsName() = assertEquals(letters(40), LiveClip("a.wav", long(40)).sanitized().name)

    @Test
    fun aTakesName() = assertEquals(letters(40), AudioClip("a.wav", long(40), 1.0).sanitized().name)

    @Test
    fun anAudioTracksName() = assertEquals(letters(track), AudioTrack(id = 0, name = long(track)).sanitized().name)

    @Test
    fun anInstrumentTracksName() = assertEquals(letters(track), Project().track(0).copy(name = long(track)).sanitized().name)

    @Test
    fun aSampledSoundsName() = assertEquals(letters(40), SampledPatch(file = "a.wav", name = long(40)).sanitized().name)

    @Test
    fun aNumberedTracksName() {
        assertEquals(letters(track), Project().freeTrackName(long(track)))
        // « base 2 »: the emoji falls where the number needs its room.
        val base = "a".repeat(track - 3) + emoji + "bcd"
        assertEquals("a".repeat(track - 3) + " 2", Project().freeTrackName(base, numbered = true))
    }

    @Test
    fun aFrozenTracksNames() {
        val p = Project(song = listOf(SongPart()))
        val clip = Freeze.frozen(p, 0, "f.wav", 2.0, long(40))!!
        assertEquals(letters(40), Freeze.audioOf(clip, 0)!!.clip!!.name)
        val named = Freeze.frozen(p, 0, "f.wav", 2.0, long(track))!!
        assertEquals(letters(track), Freeze.audioOf(named, 0)!!.name)
    }
}
