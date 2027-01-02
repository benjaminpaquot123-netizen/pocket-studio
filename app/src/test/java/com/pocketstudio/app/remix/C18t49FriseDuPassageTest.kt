package com.pocketstudio.app.remix

import com.pocketstudio.app.ui.remixRows
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.remixCellOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** Lot C18T-49 (C18-remix-202): in a part that plays a passage, the structure shows that passage, not the song's four tracks. */
class C18t49FriseDuPassageTest {
    private fun twoParts(): Project = Project(
        tempoBpm = 120.0, scenes = listOf(Scene("A"), Scene("B")), scene = 0,
        song = listOf(SongPart(0, bars = 4), SongPart(1, bars = 4)),
        remix = Remix(setId = "s", name = "Ma chanson", songBpm = 120.0, seconds = 60.0, atStep = 16, placed = true),
    )

    /** Brick B holds a passage of the voice (stem 3), or of the whole song. */
    private fun withPassage(p: Project, stem: Int = 3) =
        p.copy(remix = p.remix.withCell(1, RemixCell(1, "voix.wav", "Voix", bars = 2, bpm = 120.0, stem = stem)))

    private fun shownIn(p: Project, part: Int): List<Boolean> = (0 until Remix.STEMS).map { stem ->
        remixRows(p).first { it.key == Remix.stemKey(stem) }.spans!![part].isNotEmpty()
    }

    @Test
    fun theStructureShowsThePassageNotTheFourTracksOfTheSong() {
        val p = withPassage(twoParts())
        assertEquals("the part plays the passage", 1, p.remixCellOf(p.song[1].sceneFor(SongPart.REMIX)))
        assertEquals("drums, bass, other are not heard there", listOf(false, false, false, true), shownIn(p, 1))
    }

    /** The passage plays from the part's first bar to its last, wherever the song would be. */
    @Test
    fun thePassageFillsItsPartPastTheSongsEnd() {
        val short = twoParts().let { it.copy(remix = it.remix.copy(seconds = 4.0)) }
        assertFalse("the song has ended there", shownIn(short, 1).any { it })
        assertEquals(listOf(false, false, false, true), shownIn(withPassage(short), 1))
    }

    @Test
    fun aPassageOfTheWholeSongShowsItsFourTracks() =
        assertEquals(List(Remix.STEMS) { true }, shownIn(withPassage(twoParts(), stem = -1), 1))

    /** The song's curve at that place is not the passage's: that part's block has none (the song's own parts keep theirs). */
    @Test
    fun aPassagesBlockDoesNotDrawTheSongsCurve() {
        fun curves(p: Project) = remixRows(p).first { it.key == Remix.stemKey(3) }.let { r -> p.song.indices.map { it !in r.noWave } }
        assertEquals(listOf(true, false), curves(withPassage(twoParts())))
        assertEquals(listOf(true, true), curves(twoParts()))
    }

    @Test
    fun control_theStructureShowsTheFourTracksWhereTheSongIsHeard() {
        assertEquals(List(Remix.STEMS) { true }, shownIn(twoParts(), 1))
        assertEquals(List(Remix.STEMS) { true }, shownIn(withPassage(twoParts()), 0))
    }
}
