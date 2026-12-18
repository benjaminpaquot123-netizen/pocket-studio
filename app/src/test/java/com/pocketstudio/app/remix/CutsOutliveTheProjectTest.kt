package com.pocketstudio.app.remix

import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.SongCuts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * A1 (lot ATELIER-RANGEMENT): « Je coupe 5 bouts dans une chanson, puis je crée un nouveau projet : mes 5 bouts sont
 * toujours là pour cette chanson. » Synthetic bounds only, no audio.
 */
class CutsOutliveTheProjectTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val frames = 30L * BOARD_RATE

    private fun model(store: CutShelfStore, saved: SongCuts, into: MutableList<SongCuts> = mutableListOf()) =
        CutModel("song", frames, 120.0, 0.0, saved, onChange = { into += it }, mode = AutoCut.Phrases, shelf = store, title = "Ma chanson")

    @Test
    fun fivePiecesAreStillThereInANewProject() {
        val dir = tmp.newFolder("atelier")
        val first = model(CutShelfStore(dir), SongCuts("song"))
        listOf(200_000L, 500_000L, 800_000L, 1_100_000L).forEach {
            first.cursor = it
            assertTrue(first.cutHere())
        }
        assertEquals(5, first.pieces.size)

        // A new project knows nothing of the song's cuts; the app was closed in between (a new store on the same folder).
        val store = CutShelfStore(dir)
        val changes = mutableListOf<SongCuts>()
        val again = model(store, SongCuts(), changes)
        assertEquals(first.pieces.map { it.start to it.end }, again.pieces.map { it.start to it.end })
        assertEquals(5, store.pieces("song").size)
        assertEquals("Ma chanson", store.shelf.value.song("song")!!.title)
        assertTrue("every piece has its name", store.pieces("song").all { it.name.isNotBlank() })
        assertTrue("opening the cut screen writes nothing into the project", changes.isEmpty())
    }
}
