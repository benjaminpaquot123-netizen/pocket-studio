package com.pocketstudio.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * The workshop's shelf (lot ATELIER-RANGEMENT): the pieces cut out of a song live by song, outside any project, with a
 * name, a colour and an identity of their own. Synthetic bounds only, no audio.
 */
class CutShelfTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val frames = 30L * 48_000
    private val words = ShelfWords(
        stem = { listOf("Batterie", "Basse", "Reste", "Voix")[it] },
        kind = { kind, n ->
            when (kind) {
                AutoCut.Phrases.name -> "Phrase $n"
                AutoCut.Attacks.name -> "Coup $n"
                else -> "Bout $n"
            }
        },
    )
    private var made = 0
    private val ids: () -> String = { "id${++made}" }

    private fun voice(vararg bounds: Long, auto: AutoCut = AutoCut.Phrases, stem: Int = 3): SongCuts =
        SongCuts("song", listOf(StemCuts(stem, bounds.toList().zipWithNext { a, b -> CutPiece(a, b) }, auto = auto.name)))

    private fun three(now: Long = 1_000): CutShelf =
        CutShelf().record(voice(0, 100_000, 200_000, frames), "Ma chanson", frames, now, words, ids)

    @Test
    fun namesAndColorsAtCut() {
        val shelf = three()
        val pieces = shelf.pieces("song").sortedBy { it.start }
        assertEquals(listOf("Voix · Phrase 1", "Voix · Phrase 2", "Voix · Phrase 3"), pieces.map { it.name })
        assertTrue("every piece has a colour of the palette", pieces.all { it.color in 1..CutShelf.COLORS })
        assertEquals("pieces of one stem share its colour", 1, pieces.map { it.color }.distinct().size)
        assertEquals("every piece has its own identity", 3, pieces.map { it.id }.filter { it.isNotEmpty() }.distinct().size)
        // The board the cut screen reads back carries the same identity, name and colour.
        val board = shelf.cutsOf("song")!!.of(3)!!.pieces
        assertEquals(pieces.map { Triple(it.id, it.name, it.color) }, board.map { Triple(it.id, it.name, it.color) })
        // Another stem, another colour.
        val both = shelf.record(
            shelf.cutsOf("song")!!.with(StemCuts(0, listOf(CutPiece(0, 50_000), CutPiece(50_000, frames)), auto = AutoCut.Attacks.name)),
            "Ma chanson", frames, 2_000, words, ids,
        )
        val drums = both.pieces("song", 0)
        assertEquals(listOf("Batterie · Coup 1", "Batterie · Coup 2"), drums.sortedBy { it.start }.map { it.name })
        assertTrue(drums.first().color != pieces.first().color)
    }

    @Test
    fun wholeStemIsNoPiece() {
        val shelf = CutShelf().record(SongCuts("song", listOf(StemCuts(3, Cuts.whole(frames)))), "Ma chanson", frames, 1_000, words, ids)
        assertTrue(shelf.pieces("song").isEmpty())
        assertTrue(shelf.songsWithPieces().isEmpty())
    }

    @Test
    fun survivesReload() {
        val a = three()
        val id = a.pieces("song").first { it.start == 100_000L }.id
        val shelf = a.rename("song", id, "Refrain", words).recolor("song", id, 6)
        val dir = tmp.newFolder("atelier")
        assertTrue(CutShelfFile(dir).save(shelf))
        // A new reader, as after the app was killed.
        val file = CutShelfFile(dir)
        val back = file.load()
        assertEquals(shelf, back)
        assertEquals(ShelfHealth.Sound, file.health)
        assertEquals("Refrain", back.piece("song", id)!!.name)
        assertEquals(6, back.piece("song", id)!!.color)
        assertFalse("no temporary file left behind", dir.listFiles()!!.any { it.name.endsWith(".tmp") })
    }

    @Test
    fun emptyFolderIsAnEmptyShelf() {
        val file = CutShelfFile(File(tmp.root, "never-made"))
        assertEquals(CutShelf(), file.load())
        assertEquals(ShelfHealth.Sound, file.health)
    }

    @Test
    fun autoNamesNeverCollide() {
        var shelf = CutShelf().record(voice(0, 10_000, 20_000, 30_000, frames, auto = AutoCut.Attacks, stem = 0), "Ma chanson", frames, 1_000, words, ids)
        assertEquals(
            listOf("Batterie · Coup 1", "Batterie · Coup 2", "Batterie · Coup 3", "Batterie · Coup 4"),
            shelf.pieces("song").sortedBy { it.start }.map { it.name },
        )
        // The user takes the next automatic name by hand, then cuts once more.
        val first = shelf.pieces("song").first { it.start == 0L }.id
        shelf = shelf.rename("song", first, "Batterie · Coup 5", words)
        val board = shelf.cutsOf("song")!!
        val cut = board.with(board.of(0)!!.let { s -> s.copy(pieces = Cuts.split(s.pieces, 500_000)) })
        shelf = shelf.record(cut, "Ma chanson", frames, 2_000, words, ids)
        val names = shelf.pieces("song").map { it.name }
        assertEquals(5, names.size)
        assertEquals("no two pieces of a song share a name: $names", 5, names.distinct().size)
        assertTrue("the name says the stem and the kind: $names", names.all { it.startsWith("Batterie · Coup ") })
    }

    /**
     * Replaces removeThenUndoRestores (ShelfHistory's undo and redo), gone with the workshop's own history in the red
     * of packet 24 (ArchitectureRulesTest#oneUndoPath): the piece removed comes back with [CutShelf.restore].
     */
    @Test
    fun removeThenRestorePutsItBack() {
        val a = three()
        val id = a.pieces("song").first { it.start == 100_000L }.id
        val shelf = a.rename("song", id, "Refrain", words).recolor("song", id, 6)
        val before = shelf.piece("song", id)!!

        val gone = shelf.remove("song", id)
        assertNull(gone.piece("song", id))
        assertEquals(2, gone.pieces("song").size)
        // As « Enlever » does in the cut screen: the piece leaves a gap in the song, its neighbours do not move.
        assertEquals(listOf(0L to 100_000L, 200_000L to frames), gone.cutsOf("song")!!.of(3)!!.pieces.map { it.start to it.end })

        val back = gone.restore("song", before)
        assertEquals(before, back.piece("song", id))
        val board = back.cutsOf("song")!!.of(3)!!.pieces
        assertEquals(listOf(0L, 100_000L, 200_000L), board.map { it.start })
        assertEquals("Refrain", board[1].name)
        assertEquals(6, board[1].color)
        assertEquals(id, board[1].id)
    }

    @Test
    fun removeKeepsTheTicksOnTheRightPieces() {
        val cuts = SongCuts("song", listOf(StemCuts(3, listOf(CutPiece(0, 100_000), CutPiece(100_000, 200_000), CutPiece(200_000, frames)), chosen = listOf(0, 2))))
        val shelf = CutShelf().record(cuts, "Ma chanson", frames, 1_000, words, ids)
        val middle = shelf.pieces("song").first { it.start == 100_000L }
        val gone = shelf.remove("song", middle.id)
        assertEquals("the ticks follow their pieces", listOf(0, 1), gone.cutsOf("song")!!.of(3)!!.chosen)
        val back = gone.restore("song", middle)
        assertEquals(listOf(0, 2), back.cutsOf("song")!!.of(3)!!.chosen)
    }

    /** A17: a list lost at one start is still lost at the next, until a sound one is written again. */
    @Test
    fun aLostListStaysLostAtTheNextStart() {
        val dir = tmp.newFolder("une-fois")
        assertTrue(CutShelfFile(dir).save(three()))  // saved once only: no backup yet
        File(dir, "index.json").writeText("{{{ not json")
        assertEquals(ShelfHealth.Lost, CutShelfFile(dir).also { it.load() }.health)

        // Next start: the broken file was set aside, no index is left.
        val again = CutShelfFile(dir)
        assertEquals(CutShelf(), again.load())
        assertEquals("the pieces of before are not back: still lost", ShelfHealth.Lost, again.health)

        // A sound list written again ends it.
        assertTrue(again.save(three()))
        assertEquals(ShelfHealth.Sound, CutShelfFile(dir).also { it.load() }.health)
        // A phone that never had a list is sound.
        assertEquals(ShelfHealth.Sound, CutShelfFile(tmp.newFolder("neuf")).also { it.load() }.health)
    }

    @Test
    fun brokenIndexFallsBackToBackup() {
        val dir = tmp.newFolder("atelier")
        val older = three()
        val newer = older.rename("song", older.pieces("song").first().id, "Tout neuf", words)
        CutShelfFile(dir).apply {
            assertTrue(save(older))
            assertTrue(save(newer))
        }
        File(dir, "index.json").writeText("{{{ not json")

        val file = CutShelfFile(dir)
        val back = file.load()
        assertEquals("the last sound copy comes back by itself", older, back)
        assertEquals(ShelfHealth.FromBackup, file.health)
        assertTrue("the broken file is set aside, never written over", dir.listFiles()!!.any { it.name.startsWith("index-illisible-") })
        // The shelf goes on being saved after that.
        assertTrue(file.save(back))
        assertEquals(back, CutShelfFile(dir).load())

        // Both copies broken: an empty shelf that says so.
        val lost = tmp.newFolder("perdu")
        File(lost, "index.json").writeText("")
        File(lost, "index.bak").writeText("nope")
        val none = CutShelfFile(lost)
        assertEquals(CutShelf(), none.load())
        assertEquals(ShelfHealth.Lost, none.health)
    }

    @Test
    fun renameIsForgiving() {
        var shelf = three()
        val (a, b, c) = shelf.pieces("song").sortedBy { it.start }.map { it.id }

        shelf = shelf.rename("song", a, "  Mon   refrain  ", words)
        assertEquals("Mon refrain", shelf.piece("song", a)!!.name)

        shelf = shelf.rename("song", a, "   ", words)
        assertEquals("an empty name takes the automatic one again", "Voix · Phrase 1", shelf.piece("song", a)!!.name)

        shelf = shelf.rename("song", b, "x".repeat(60), words)
        assertEquals(CutShelf.MAX_NAME, shelf.piece("song", b)!!.name.length)

        shelf = shelf.rename("song", c, "Voix · Phrase 1", words)
        val name = shelf.piece("song", c)!!.name
        assertTrue("a name already taken gets a number: $name", name != "Voix · Phrase 1" && name.startsWith("Voix · Phrase 1"))
        assertEquals(3, shelf.pieces("song").map { it.name }.distinct().size)

        // The name shows in the cut screen too.
        assertEquals(name, shelf.cutsOf("song")!!.of(3)!!.pieces.first { it.id == c }.name)
        // An unknown piece or song: nothing happens, no error.
        assertSame(shelf, shelf.rename("song", "nobody", "X", words))
        assertSame(shelf, shelf.rename("other", a, "X", words))
        // A colour out of the palette is brought back into it.
        assertTrue(shelf.recolor("song", a, 99).piece("song", a)!!.color in 1..CutShelf.COLORS)
    }

    @Test
    fun recentFirst() {
        val shelf = three(now = 1_000)
        val board = shelf.cutsOf("song")!!
        val cut = board.with(board.of(3)!!.let { s -> s.copy(pieces = Cuts.split(s.pieces, 500_000)) })
        val later = shelf.record(cut, "Ma chanson", frames, 2_000, words, ids)
        val shown = later.pieces("song")
        assertEquals(4, shown.size)
        assertEquals("what was just cut shows first", 500_000L, shown.first().start)
        assertEquals(listOf(0L, 100_000L, 200_000L), shown.drop(1).map { it.start })
        assertEquals("one stem alone can be asked for", 0, later.pieces("song", 0).size)
    }

    @Test
    fun idSurvivesRenameAndRecut() {
        var shelf = three()
        val id = shelf.pieces("song").first { it.start == 100_000L }.id
        shelf = shelf.rename("song", id, "Refrain", words).recolor("song", id, 6)
        // The cut screen moves the piece's start, reading the board the shelf gave it.
        val board = shelf.cutsOf("song")!!
        val moved = board.with(board.of(3)!!.let { s -> s.copy(pieces = Cuts.setStart(s.pieces, 1, 120_000)) })
        shelf = shelf.record(moved, "Ma chanson", frames, 2_000, words, ids)
        val piece = shelf.piece("song", id)!!
        assertEquals(120_000L, piece.start)
        assertEquals("Refrain", piece.name)
        assertEquals(6, piece.color)
        assertEquals("no piece was made or lost on the way", 3, shelf.pieces("song").size)
        // Saving the same board again changes nothing at all.
        assertSame(shelf, shelf.record(shelf.cutsOf("song")!!, "Ma chanson", frames, 3_000, words, ids))
    }

    @Test
    fun aCopyIsFreeAndOutlivesItsModel() {
        var shelf = three()
        val id = shelf.pieces("song").first { it.start == 100_000L }.id
        shelf = shelf.duplicate("song", id, 5_000) { "copy" }
        val copy = shelf.piece("song", "copy")!!
        assertTrue(copy.free)
        assertTrue("the copy has a name of its own", copy.name != shelf.piece("song", id)!!.name)
        // Its model is cut away in the cut screen: the copy stays.
        val board = shelf.cutsOf("song")!!
        shelf = shelf.record(board.with(board.of(3)!!.copy(pieces = Cuts.whole(frames))), "Ma chanson", frames, 6_000, words, ids)
        assertEquals(listOf("copy"), shelf.pieces("song").map { it.id })
    }

    @Test
    fun songKeepsItsTitle() {
        val shelf = three()
        assertEquals("Ma chanson", shelf.song("song")!!.title)
        // The stems are gone from the phone, the song is opened without a title: the card keeps the one it had.
        val board = shelf.cutsOf("song")!!
        val cut = board.with(board.of(3)!!.let { s -> s.copy(pieces = Cuts.split(s.pieces, 500_000)) })
        val later = shelf.record(cut, "", frames, 2_000, words, ids)
        assertEquals("Ma chanson", later.song("song")!!.title)
        assertEquals(4, later.pieces("song").size)
        assertEquals(setOf("song"), later.songsWithPieces())
        assertNotNull(later.cutsOf("song"))
        assertNull(later.cutsOf("unknown"))
    }

    @Serializable
    private data class OldPiece(val start: Long, val end: Long, val loop: Boolean = false)

    @Serializable
    private data class OldStem(val stem: Int, val pieces: List<OldPiece> = emptyList(), val chosen: List<Int> = emptyList(), val auto: String = "", val span: OldPiece? = null)

    @Serializable
    private data class OldCuts(val setId: String? = null, val stems: List<OldStem> = emptyList())

    @Test
    fun oldVersionStillReadsNamedPieces() {
        val stamped = three().cutsOf("song")!!
        val project = ProjectJson.encode(Project(songCuts = stamped))
        // The version of before reads the project as it always did, ignoring what it does not know.
        val old = Json { ignoreUnknownKeys = true }
        val cutsText = Json.parseToJsonElement(project).let { (it as kotlinx.serialization.json.JsonObject)["songCuts"]!!.toString() }
        val read = old.decodeFromString(OldCuts.serializer(), cutsText)
        assertEquals(listOf(0L to 100_000L, 100_000L to 200_000L, 200_000L to frames), read.stems.single().pieces.map { it.start to it.end })
        // And this version reads its own project back whole.
        assertEquals(stamped, ProjectJson.decode(project).songCuts)
        // A piece without a name weighs nothing more than before in the file.
        val plain = ProjectJson.encode(Project(songCuts = SongCuts("song", listOf(StemCuts(3, listOf(CutPiece(0, 100_000)))))))
        val plainCuts = Json.parseToJsonElement(plain).let { (it as kotlinx.serialization.json.JsonObject)["songCuts"]!!.toString() }
        listOf("\"name\"", "\"id\"", "\"color\"").forEach { assertFalse("$it in $plainCuts", it in plainCuts) }
    }

    /** Remix audit 1215, W12: « Supprimer la chanson et ses bouts »: gone, and its old project never brings them back. */
    @Test
    fun aSongRemovedGoesWithItsPiecesAndItsProjectsCutsNeverBringThemBack() {
        val cuts = voice(0, 100_000, 200_000)
        val shelf = CutShelf().record(cuts, "Ma chanson", frames, 1_000, words, ids)
        val gone = shelf.removeSong("song")
        assertNull(gone.song("song"))
        assertTrue(gone.gone("song"))
        assertSame(gone, gone.removeSong("song"))
        assertSame(gone, gone.adopt(SongCuts("song", listOf(StemCuts(3, listOf(CutPiece(0, 100_000))))), "Ma chanson", frames, 2_000, words, ids))
        // A new cut of the song is taken again.
        val back = gone.record(cuts, "Ma chanson", frames, 3_000, words, ids)
        assertEquals(2, back.pieces("song").size)
        assertFalse(back.gone("song"))
    }
}
