package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot C18T-42 (C18-remix-172): the shelf knows whether a pad was given a piece as it is now, or as it was before. */
class C18t42ShelfTest {
    private val words = ShelfWords(stem = { "Voix" }, kind = { _, n -> "Bout $n" })
    private val pad = PieceUse(PieceUse.PAD, pad = 4)
    private val made = CutShelf().record(SongCuts("s", listOf(StemCuts(3, span = CutPiece(0, 48_000)))), "Chanson", 96_000, 1, words)
    private fun piece(s: CutShelf) = s.pieces("s", 3).single()

    /** The piece's end moved to [end] on the cut screen, its identity kept. */
    private fun CutShelf.endAt(end: Long) = record(
        cutsOf("s")!!.let { c -> c.copy(stems = c.stems.map { it.copy(span = it.span!!.copy(end = end)) }) }, "Chanson", 96_000, 2, words,
    )

    @Test
    fun aPieceWhoseEndMovedIsNoLongerTheOneOnThePad() {
        val put = made.used("s", 3, 0, 48_000, pad.of("one.wav", listOf(0L, 48_000L)))
        assertEquals(mapOf(4 to "one.wav"), piece(put).padsAsCut)
        val moved = put.endAt(60_000)
        assertEquals("the same piece", piece(put).id, piece(moved).id)
        assertEquals(emptyMap<Int, String>(), piece(moved).padsAsCut)
        assertEquals("an update still knows its pad", mapOf(4 to "one.wav"), piece(moved).padFiles)
        assertEquals("back where it was", mapOf(4 to "one.wav"), piece(moved.endAt(48_000)).padsAsCut)
    }

    @Test
    fun aMarkPutBackDoesNotPassForTheSoundOfNow() {
        val moved = made.used("s", 3, 0, 48_000, pad.of("one.wav", listOf(0L, 48_000L))).endAt(60_000)
        val before = piece(moved)
        val again = moved.used("s", 3, 0, 60_000, pad.of("two.wav", listOf(0L, 60_000L)))
        assertEquals(mapOf(4 to "two.wav"), piece(again).padsAsCut)
        val back = again.used("s", 3, 0, 60_000, pad.of("one.wav", before.padCuts[4]))
        assertEquals(before.padFiles, piece(back).padFiles)
        assertEquals(emptyMap<Int, String>(), piece(back).padsAsCut)
        assertEquals("bounds not known", emptyMap<Int, String>(), piece(again.used("s", 3, 0, 60_000, pad.of("old.wav"))).padsAsCut)
    }
}
