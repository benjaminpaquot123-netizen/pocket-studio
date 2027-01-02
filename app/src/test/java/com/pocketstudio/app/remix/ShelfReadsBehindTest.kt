package com.pocketstudio.app.remix

import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.SongCuts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.util.concurrent.Executor

/**
 * Lot CODE-REMIX (v36), D5: the workshop's shelf was read from the phone while the store was made, on the thread that
 * asked for it (the screen's, when the Remix opened). It is read behind: the store is made at once, empty, and fills
 * when the read is done. Nothing lost: a piece kept, the app killed and opened again, is still there, even when a
 * change came before the read.
 */
class ShelfReadsBehindTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val frames = 30L * BOARD_RATE

    /** The phone's writer thread, run by hand. */
    private class Later : Executor {
        val queue = ArrayDeque<Runnable>()
        override fun execute(command: Runnable) { queue.addLast(command) }
        fun runAll() { while (queue.isNotEmpty()) queue.removeFirst().run() }
    }

    private fun keepFivePieces(dir: java.io.File) {
        val m = CutModel("song", frames, 120.0, 0.0, SongCuts("song"), onChange = {}, mode = AutoCut.Phrases, shelf = CutShelfStore(dir), title = "Ma chanson")
        listOf(200_000L, 500_000L, 800_000L, 1_100_000L).forEach { m.cursor = it; assertTrue(m.cutHere()) }
    }

    @Test
    fun theStoreIsMadeWithoutReadingThePhone() {
        val dir = tmp.newFolder("atelier")
        keepFivePieces(dir)
        val later = Later()
        val store = CutShelfStore(dir, later)
        assertNull("the shelf was read on the thread that made the store", store.shelf.value.song("song"))
        later.runAll()
        assertEquals("the shelf fills once read behind", 5, store.shelf.value.song("song")?.pieces?.size)
    }

    @Test
    fun aChangeBeforeTheReadLosesNothing() {
        val dir = tmp.newFolder("atelier")
        keepFivePieces(dir)
        val later = Later()
        val store = CutShelfStore(dir, later)
        val id = CutShelfStore(dir).pieces("song").first { it.start == 0L }.id
        assertTrue(store.rename("song", id, "Intro"))
        later.runAll()
        // The app killed and opened again.
        val again = CutShelfStore(dir)
        assertEquals(5, again.pieces("song").size)
        assertEquals("Intro", again.shelf.value.piece("song", id)?.name)
    }
}
