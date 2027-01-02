package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** C18T-03: the rules under the pieces sent to the Live, the pads and the tracks. */
class C18t03ModelTest {
    /** C18-live-110: the loop holds the beats of the bar it was cut in; a cell of before finds them back in its sound. */
    @Test
    fun aCellKeepsTheBeatsItWasCutWith() {
        // Cut in four beats, then the project goes to three: still four.
        assertEquals(32, RemixCell(0, "a.wav", "Voix", bars = 2, bpm = 120.0, beats = RemixCell.beatsOf(4)).loopSteps(12))
        // Cut in three, then the project goes to four: still three.
        assertEquals(24, RemixCell(0, "a.wav", "Voix", bars = 2, bpm = 120.0, beats = RemixCell.beatsOf(3)).loopSteps(16))
        // A cell of before, cut in three: its sound of six beats says so.
        val old = RemixCell(0, "a.wav", "Voix", bars = 2, bpm = 120.0)
        assertEquals(24, old.withBeatsOf(3 * 48_000L, 48_000).loopSteps(12))
        assertEquals("nothing known of the sound", 32, old.withBeatsOf(0, 48_000).loopSteps(12))
    }

    /** C18-remix-201: a brick the morceau plays the song with is never the free one, nor one that holds a passage. */
    @Test
    fun theFreeBrickIsNotOneTheSongPlays() {
        val p = Project(name = "p", remix = Remix("s", "Chanson", cells = listOf(RemixCell(1, "b.wav", "Voix"))), song = listOf(SongPart(0, bars = 4)))
        assertEquals(2, p.firstFreeRemixCell())
        assertEquals(0, p.copy(song = emptyList()).firstFreeRemixCell())
        assertNull(p.copy(song = (0 until Scene.MAX).map { SongPart(it, bars = 1) }).firstFreeRemixCell())
    }

    /** C18-remix-11: the shelf keeps the sound a pad was given, and forgets it with the use. */
    @Test
    fun theShelfKnowsTheSoundOfItsPads() {
        val pad = PieceUse(PieceUse.PAD, pad = 4)
        fun files(s: CutShelf) = s.pieces("s", 3).first { it.start == 0L }.padFiles
        val words = ShelfWords(stem = { "Voix" }, kind = { _, n -> "Bout $n" })
        val cut = SongCuts("s", listOf(StemCuts(3, listOf(CutPiece(0, 48_000), CutPiece(48_000, 96_000)), auto = AutoCut.Phrases.name)))
        val shelf = CutShelf().record(cut, "Chanson", 96_000, 1, words).used("s", 3, 0, 48_000, pad.of("one.wav"))
        assertEquals(mapOf(4 to "one.wav"), files(shelf))
        val again = shelf.used("s", 3, 0, 48_000, pad.of("two.wav"))
        assertEquals(mapOf(4 to "two.wav"), files(again))
        assertEquals("the same place, once", listOf(pad), again.pieces("s", 3).first { it.start == 0L }.uses)
        assertEquals("put again by a way that does not say its sound", emptyMap<Int, String>(), files(again.used("s", 3, 0, 48_000, pad)))
        assertEquals(emptyMap<Int, String>(), files(again.unused("s", 3, 0, 48_000, pad)))
    }
}
