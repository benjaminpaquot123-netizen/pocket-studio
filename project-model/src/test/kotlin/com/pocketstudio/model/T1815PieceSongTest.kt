package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot T18-15 (V2-124): the shelf keeps the song each place of a piece is in, beside the place. */
class T1815PieceSongTest {
    private val words = ShelfWords(stem = { "Voix" }, kind = { _, n -> "Bout $n" })
    private val made = CutShelf().record(SongCuts("s", listOf(StemCuts(3, span = CutPiece(0, 48_000)))), "Chanson", 96_000, 1, words)
    private val pad = PieceUse(PieceUse.PAD, pad = 4)
    private val matin = PieceSong("1", "Matin")
    private val soir = PieceSong("2", "Soir")
    private fun piece(s: CutShelf) = s.pieces("s", 3).single()
    private fun CutShelf.put(use: PieceUse) = used("s", 3, 0, 48_000, use)

    @Test
    fun aPlaceKeepsTheLastSongItWasPutIn() {
        val one = made.put(pad.of("a.wav").inSong(matin))
        assertEquals(matin, piece(one).songOf(pad))
        assertEquals("the sound stays known", mapOf(4 to "a.wav"), piece(one).padFiles)
        val two = one.put(pad.of("a.wav").inSong(soir))
        assertEquals(soir, piece(two).songOf(pad))
        assertEquals("one place, said once", listOf(pad), piece(two).uses)
    }

    @Test
    fun aPieceKeptBeforeHasNoSongAndTheFileReadsBack() {
        val old = made.put(pad)
        assertNull(piece(old).songOf(pad))
        assertFalse("nothing new is written for it", "useSongs" in kotlinx.serialization.json.Json.encodeToString(CutShelf.serializer(), old))
        val put = made.put(pad.of("a.wav").inSong(matin))
        val text = kotlinx.serialization.json.Json.encodeToString(CutShelf.serializer(), put)
        assertEquals(matin, piece(kotlinx.serialization.json.Json.decodeFromString(CutShelf.serializer(), text)).songOf(pad))
    }

    @Test
    fun aPlaceTakenBackPushedOutOrCopiedTakesItsSongAlong() {
        val put = made.put(pad.inSong(matin))
        assertEquals(emptyMap<String, PieceSong>(), piece(put.unused("s", 3, 0, 48_000, pad)).useSongs)
        val full = listOf("A", "B", "C").fold(put) { s, part -> s.put(PieceUse(PieceUse.TRACK, part = part).inSong(soir)) }
        assertEquals(CutShelf.USES, piece(full).useSongs.size)
        assertNull(piece(full).songOf(pad))
        val copied = put.duplicate("s", piece(put).id, 2)
        assertEquals(emptyMap<String, PieceSong>(), copied.pieces("s", 3).single { it.id != piece(put).id }.useSongs)
    }

    @Test
    fun aRenamedSongIsStillTheSame() {
        assertTrue(matin.isSame(matin.copy(name = "Aube")))
        assertFalse(matin.isSame(soir.copy(name = "Matin")))
        assertTrue(PieceSong(name = "Matin").isSame(matin))
    }
}
