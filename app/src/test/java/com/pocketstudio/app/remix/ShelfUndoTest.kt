package com.pocketstudio.app.remix

import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.SongCuts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * A7 (lot ATELIER-RANGEMENT): « Couper, annuler, rétablir marchent comme avant ; "Annuler" dans le morceau ne vide
 * jamais l'atelier. » Plus the workshop's own undo (A11) and the identity that outlives a retouch (A15).
 */
class ShelfUndoTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val frames = 30L * BOARD_RATE

    private fun model(store: CutShelfStore?, saved: SongCuts = SongCuts("song"), into: MutableList<SongCuts> = mutableListOf()) =
        CutModel("song", frames, 120.0, 0.0, saved, onChange = { into += it }, mode = AutoCut.Phrases, shelf = store, title = "Ma chanson")

    private fun bounds(m: CutModel) = m.pieces.map { Triple(it.start, it.end, it.loop) }

    @Test
    fun cutUndoCutAgainAsBefore() {
        val store = CutShelfStore(tmp.newFolder("atelier"))
        val with = model(store)
        val without = model(null)
        fun both(act: (CutModel) -> Unit) { act(with); act(without); assertEquals(bounds(without), bounds(with)) }

        both { it.cursor = 100_000; assertTrue(it.cutHere()) }
        assertEquals(2, store.pieces("song").size)
        both { it.undo() }
        assertEquals("the whole stem is no piece", 0, store.pieces("song").size)
        both { it.cursor = 500_000; assertTrue(it.cutHere()) }
        both { it.cursor = 900_000; assertTrue(it.cutHere()) }
        both { it.cursor = 100_000; assertTrue(it.remove()) }
        assertEquals(2, store.pieces("song").size)
        both { it.undo() }
        assertEquals(3, store.pieces("song").size)
        assertEquals(with.undoCount, without.undoCount)
    }

    @Test
    fun undoInTheCutScreenBringsThePieceBackAsItWas() {
        val store = CutShelfStore(tmp.newFolder("atelier"))
        val m = model(store)
        m.cursor = 500_000
        assertTrue(m.cutHere())
        val first = store.pieces("song").first { it.start == 0L }
        assertTrue(store.rename("song", first.id, "Intro"))
        val reopened = model(store, SongCuts())
        reopened.cursor = 100_000
        assertTrue(reopened.remove())
        assertEquals(1, store.pieces("song").size)
        reopened.undo()
        val back = store.shelf.value.piece("song", first.id)
        assertEquals("the same piece, with its name", "Intro", back?.name)
    }

    @Test
    fun theSongsUndoNeverEmptiesTheWorkshop() {
        val store = CutShelfStore(tmp.newFolder("atelier"))
        val saved = mutableListOf<SongCuts>()
        val m = model(store, into = saved)
        m.cursor = 500_000
        assertTrue(m.cutHere())
        assertEquals(2, store.pieces("song").size)
        assertTrue("the project gets pieces that carry their identity", saved.last().of(3)!!.pieces.all { it.id.isNotEmpty() })

        // « Annuler » in the song puts the project back to before the cuts; the cut screen opens again on that project.
        val reopened = model(store, SongCuts("song"))
        assertEquals(2, store.pieces("song").size)
        assertEquals("the cuts as the cut screen left them", bounds(m), bounds(reopened))
        assertEquals(2, reopened.pieces.size)
    }

    @Test
    fun aRetouchedPieceIsStillTheSamePiece() {
        val store = CutShelfStore(tmp.newFolder("atelier"))
        val m = model(store)
        m.cursor = 500_000
        assertTrue(m.cutHere())
        val second = store.pieces("song").first { it.start > 0L }
        assertTrue(store.rename("song", second.id, "Refrain"))
        assertTrue(store.recolor("song", second.id, 6))
        val again = model(store, SongCuts())
        again.cursor = 800_000
        assertTrue(again.setStart())
        val now = store.shelf.value.piece("song", second.id)!!
        assertTrue("its start moved", now.start > second.start)
        assertEquals("Refrain", now.name)
        assertEquals(6, now.color)
        assertEquals(2, store.pieces("song").size)
        // The tick made by the play head is a moment's choice: the shelf never turns it into a kept one.
        assertTrue(store.shelf.value.cutsOf("song")!!.of(3)!!.chosen.isEmpty())
    }

    /**
     * Replaces theWorkshopUndoesItsOwnActs (the workshop's own « Annuler » / « Rétablir » of rename, remove, copy), gone
     * in the red of packet 24 (ArchitectureRulesTest#oneUndoPath: one undo, the project's). The workshop keeps only the
     * piece it removed last, for its banner's « Annuler », and puts it back once, while nothing else changed since.
     */
    @Test
    fun theWorkshopPutsBackOnlyThePieceJustRemoved() {
        val store = CutShelfStore(tmp.newFolder("atelier"))
        val m = model(store)
        m.cursor = 500_000
        assertTrue(m.cutHere())
        val piece = store.pieces("song").first { it.start == 0L }
        assertNull(store.lastRemoved)

        assertTrue(store.rename("song", piece.id, "Intro"))
        assertNull("a rename is not taken back from the workshop", store.lastRemoved)
        assertTrue(store.remove("song", piece.id))
        assertEquals(1, store.pieces("song").size)
        val edit = store.lastRemoved!!
        assertTrue(store.putBack(edit))
        assertEquals("Intro", store.shelf.value.piece("song", piece.id)?.name)
        assertEquals("back at its place in the song", m.pieces.map { it.start to it.end }, store.shelf.value.cutsOf("song")!!.of(3)!!.pieces.map { it.start to it.end })
        assertNull(store.lastRemoved)
        assertFalse("once only", store.putBack(edit))
        assertEquals(2, store.pieces("song").size)

        assertTrue(store.remove("song", piece.id))
        val again = store.lastRemoved!!
        assertTrue(store.duplicate("song", store.pieces("song").first().id) != null)
        assertNull("something else since: nothing to put back", store.lastRemoved)
        assertFalse(store.putBack(again))
        assertEquals(2, store.pieces("song").size)
    }

    @Test
    fun anotherPieceAfterASendKeepsTheFirst() {
        val store = CutShelfStore(tmp.newFolder("atelier"))
        val m = CutModel("song", frames, 120.0, 0.0, SongCuts("song"), mode = AutoCut.Selection, shelf = store, title = "Ma chanson")
        m.ensureSpan()
        // A2: « Un bout » placed by the screen alone is kept nowhere until the user does something with it.
        assertEquals(0, store.pieces("song").size)
        val sel = m.toSend().single()
        m.sent(listOf(sel))
        assertEquals(1, store.pieces("song").size)
        val sent = store.pieces("song").single()
        // Remix code 1215, R1: the piece arrived where it was sent: the two bars now make another one, the first
        // stays in the workshop.
        m.arrived(sel)
        assertEquals("nothing new until the bars move", 1, store.pieces("song").size)
        m.cursor = 960_000
        assertTrue(m.setStart())
        val all = store.pieces("song")
        assertEquals(2, all.size)
        assertEquals(sent.copy(free = true), store.shelf.value.piece("song", sent.id))
        assertEquals(2, all.map { it.name }.distinct().size)
    }
}
