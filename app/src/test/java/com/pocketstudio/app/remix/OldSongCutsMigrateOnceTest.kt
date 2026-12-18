package com.pocketstudio.app.remix

import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * A6 (lot ATELIER-RANGEMENT): « Un ancien projet qui a des coupes les retrouve dans l'atelier à sa première ouverture,
 * une seule fois, sans doublon, et le projet reste lisible par l'ancienne version. » (The old version's reading is
 * proved in project-model: CutShelfTest#oldVersionStillReadsNamedPieces.)
 */
class OldSongCutsMigrateOnceTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val frames = 30L * BOARD_RATE

    /** A project of before the shelf: pieces without a name or an identity. */
    private val old = SongCuts(
        "song",
        listOf(StemCuts(3, listOf(CutPiece(0, 240_000), CutPiece(240_000, 480_000), CutPiece(480_000, frames)), auto = AutoCut.Phrases.name)),
    )

    private fun open(store: CutShelfStore, saved: SongCuts, into: MutableList<SongCuts> = mutableListOf()) =
        CutModel("song", frames, 120.0, 0.0, saved, onChange = { into += it }, mode = AutoCut.Phrases, shelf = store, title = "Ma chanson")

    @Test
    fun anOldProjectBringsItsCutsOnceOnly() {
        val store = CutShelfStore(tmp.newFolder("atelier"))
        val written = mutableListOf<SongCuts>()
        val m = open(store, old, written)
        assertEquals(3, store.pieces("song").size)
        assertEquals(old.of(3)!!.pieces.map { it.start to it.end }, m.pieces.map { it.start to it.end })
        assertTrue("every piece arrives with a name and a colour", store.pieces("song").all { it.name.isNotBlank() && it.color > 0 })
        assertTrue("opening rewrites nothing in the old project", written.isEmpty())

        // Opened again and again: no double.
        open(store, old)
        open(store, old)
        assertEquals(3, store.pieces("song").size)

        // A piece thrown away in the workshop does not come back with the old project.
        val gone = store.pieces("song").first { it.start == 240_000L }
        assertTrue(store.remove("song", gone.id))
        val after = open(store, old)
        assertEquals(2, store.pieces("song").size)
        assertEquals(listOf(0L to 240_000L, 480_000L to frames), after.pieces.map { it.start to it.end })
    }

    @Test
    fun aSecondOldProjectAddsOnlyWhatIsNew() {
        val store = CutShelfStore(tmp.newFolder("atelier"))
        open(store, old)
        // Another old project of the same song: one piece the shelf has, one it has not.
        val other = SongCuts("song", listOf(StemCuts(3, listOf(CutPiece(0, 240_000), CutPiece(600_000, 900_000)), auto = AutoCut.Phrases.name)))
        val m = open(store, other)
        assertEquals(4, store.pieces("song").size)
        assertEquals("the new one waits in the workshop, without moving the song's cuts", 1, store.pieces("song").count { it.free })
        assertEquals(3, m.pieces.size)
        open(store, other)
        assertEquals(4, store.pieces("song").size)
        assertEquals(4, store.pieces("song").map { it.name }.distinct().size)
    }
}
