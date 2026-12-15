package com.pocketstudio.app.remix

import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.SongCuts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * A2 (lot ATELIER-RANGEMENT, the model's side): « Je coupe une deuxième chanson dans le même projet : les bouts de la
 * première ne bougent pas. » The project still keeps one song's cuts; the shelf keeps every song's.
 */
class SecondSongKeepsFirstCutsTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val frames = 30L * BOARD_RATE

    @Test
    fun cuttingASecondSongLeavesTheFirstAlone() {
        val store = CutShelfStore(tmp.newFolder("atelier"))
        // What the one project keeps: the last cuts saved, whichever song they are of.
        var project = SongCuts()
        fun open(song: String) = CutModel(song, frames, 120.0, 0.0, project, onChange = { project = it }, mode = AutoCut.Phrases, shelf = store, title = song)

        val a = open("songA")
        listOf(200_000L, 500_000L).forEach { a.cursor = it; assertTrue(a.cutHere()) }
        val firstCuts = store.pieces("songA").map { Triple(it.id, it.start, it.end) }
        assertEquals(3, firstCuts.size)

        val b = open("songB")
        b.cursor = 700_000
        assertTrue(b.cutHere())
        assertEquals("songB", project.setId)
        assertEquals(2, store.pieces("songB").size)
        assertEquals("the first song's pieces did not move", firstCuts, store.pieces("songA").map { Triple(it.id, it.start, it.end) })

        // Back to the first song, although the project now holds the second one's cuts.
        val back = open("songA")
        assertEquals(firstCuts.map { it.second to it.third }.sortedBy { it.first }, back.pieces.map { it.start to it.end })
        assertEquals(setOf("songA", "songB"), store.songsWithPieces())
    }
}
