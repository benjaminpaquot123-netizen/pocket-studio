package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** REP-V1-GRAVES (V1-001, V1-003): what a remix cell says is what the engine plays in it. */
class RepV1RemixCellTest {
    private val drums = DrumPattern().toggle(0, 0)
    private fun passage(scene: Int) = RemixCell(scene, "voix$scene.wav", "Voix", bars = 2, bpm = 113.0, stem = 3, from = 42.5)
    private fun song(vararg cells: RemixCell): Project = Project(
        scenes = listOf(Scene("A", drums), Scene("B", drums), Scene("C", drums)), scene = 0, drums = drums,
        remix = Remix(setId = "boys", name = "Boys", songBpm = 113.0, seconds = 180.0, cells = cells.toList()),
    ).sanitized()

    /** The bricks whose remix cell the grid shows with something in it. */
    private fun Project.full(): List<Int> = (0..3).filter { cellHasContent(SongPart.REMIX, it) && !remixCellEmpty(it) }

    @Test
    fun aPassageInOneBrickLeavesTheSongInTheOthers() {
        assertEquals(listOf(0, 1, 2), song().full())
        val p = song(passage(1))
        assertEquals(listOf(0, 1, 2), p.full())
        assertEquals("the engine: the whole song, the passage, the whole song", listOf(-1, 1, -1), (0..2).map { p.remixCellOf(it) })
    }

    @Test
    fun theWholeSongGivenBackIsShownWhateverTheOtherBricksHold() {
        val p = song(passage(0), passage(1))
        val back = p.copy(remix = p.remix.withCell(1, null)).sanitized()
        assertFalse(back.remixCellEmpty(1))
        assertEquals(listOf(0, 1, 2), back.full())
        assertEquals(-1, back.remixCellOf(1))
    }

    /** A project saved before this fix opens with every passage where it was, and the song in the other bricks. */
    @Test
    fun aSavedProjectOpensWithItsPassagesAndTheSong() {
        val p = song(passage(1))
        val back = ProjectJson.decode(ProjectJson.encode(p)).sanitized()
        assertEquals(p.remix.cells, back.remix.cells)
        assertEquals(listOf(0, 1, 2), back.full())
    }

    /** What plays nothing still says so: a row past the last brick, a project with no song. */
    @Test
    fun aRowWithNoBrickIsEmptyAndAProjectWithNoSongHoldsNothing() {
        assertTrue(song(passage(1)).remixCellEmpty(3))
        val none = song().copy(remix = Remix())
        assertEquals(emptyList<Int>(), none.full())
    }

    /** « Vider la case » on another track is no remix matter: the cell emptied on purpose stays empty. */
    @Test
    fun aCellEmptiedOnPurposeStaysEmpty() {
        val p = song(passage(1)).withClearedCell(SongPart.DRUMS, 2)!!
        assertFalse(p.cellHasContent(SongPart.DRUMS, 2))
        assertFalse(ProjectJson.decode(ProjectJson.encode(p)).sanitized().cellHasContent(SongPart.DRUMS, 2))
        assertTrue(p.cellHasContent(SongPart.DRUMS, 1))
    }

    /** V1-004: the last brick, unnamed, loses its drums but keeps its passage: it stays, and its cell with it. */
    @Test
    fun aBrickWithOnlyAPassageLeftStays() {
        val p = song(passage(2)).withClearedCell(SongPart.DRUMS, 2)!!.sanitized()
        assertTrue(p.allScenes[2].isEmpty)
        assertEquals(3, p.allScenes.size)
        assertEquals(2, p.remixCellOf(2))
        assertFalse(p.remixCellEmpty(2))
        assertEquals(3, ProjectJson.decode(ProjectJson.encode(p)).sanitized().allScenes.size)
        assertEquals("a brick with a passage is not taken out", null, p.removeEmptyScene(2))
    }

    /** A brick with nothing at all, no passage either, is tidied away as before. */
    @Test
    fun aBrickWithNothingIsStillTidiedAway() {
        assertEquals(2, song().withClearedCell(SongPart.DRUMS, 2)!!.sanitized().allScenes.size)
        assertEquals(2, song(passage(1)).withClearedCell(SongPart.DRUMS, 2)!!.sanitized().allScenes.size)
    }

    /** The brick moved to a far slot, its passage with it (as the app does in one edit): the cell keeps its brick. */
    @Test
    fun aBrickWithOnlyAPassageKeepsItWhenMoved() {
        val p = song(passage(2)).withClearedCell(SongPart.DRUMS, 2)!!.sanitized()
        val moved = p.moveScene(2, 5).let { it.copy(remix = it.remix.copy(cells = listOf(passage(5)))) }.sanitized()
        assertEquals(6, moved.allScenes.size)
        assertFalse(moved.remixCellEmpty(5))
        assertEquals(5, moved.remixCellOf(5))
    }

    /** A project saved with a passage whose brick had been tidied away gets the brick back, even down to one brick. */
    @Test
    fun aSavedPassageThatLostItsBrickGetsItBack() {
        val p = Project(drums = drums, remix = song().remix.copy(cells = listOf(passage(1)))).sanitized()
        assertEquals(2, p.allScenes.size)
        assertEquals(drums.lanes[0].hits, p.allScenes[0].drums.lanes[0].hits)
        assertEquals(1, p.remixCellOf(1))
        assertEquals("only brick A's passage: still one brick", 1, p.copy(scenes = emptyList(), remix = p.remix.copy(cells = listOf(passage(0)))).sanitized().allScenes.size)
    }
}
