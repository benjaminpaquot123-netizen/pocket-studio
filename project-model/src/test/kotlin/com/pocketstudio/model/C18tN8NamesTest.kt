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

    /** S-n9-2 (REP-GEL): as long as a pad's, for a kit's name to be whole (40 letters before); the take's below too. */
    @Test
    fun aLivePadsName() = assertEquals(letters(PadSample.MAX_NAME), LiveClip("a.wav", long(PadSample.MAX_NAME)).sanitized().name)

    @Test
    fun aTakesName() = assertEquals(letters(PadSample.MAX_NAME), AudioClip("a.wav", long(PadSample.MAX_NAME), 1.0).sanitized().name)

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
        val clip = Freeze.frozen(p, 0, "f.wav", 2.0, long(PadSample.MAX_NAME))!!
        assertEquals(letters(PadSample.MAX_NAME), Freeze.audioOf(clip, 0)!!.clip!!.name)
        val named = Freeze.frozen(p, 0, "f.wav", 2.0, long(track))!!
        assertEquals(letters(track), Freeze.audioOf(named, 0)!!.name)
    }
}
