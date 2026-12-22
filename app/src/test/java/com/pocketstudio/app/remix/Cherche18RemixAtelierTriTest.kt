package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Defect hunt 18, remix: a song's line in the workshop, touched while a filter is on. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixAtelierTriTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private lateinit var board: WorkshopTestKit.ShelfBoard

    private fun open() {
        board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 4)
        WorkshopTestKit.seed(board.store, "b", "Chanson B", 4)
        val root = tmp.newFolder("stems")
        val sets = listOf(WorkshopTestKit.song(root, "a", "Chanson A"), WorkshopTestKit.song(root, "b", "Chanson B"))
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, sets, onClose = {}) } }
    }

    private fun shown(): List<String> = listOf("a", "b").flatMap { s -> board.store.pieces(s).map { it.id } }
        .filter { compose.onAllNodesWithTag("workshop_tile_$it").fetchSemanticsNodes().isNotEmpty() }

    private fun filter(tag: String) { compose.onNodeWithTag("workshop_filter_$tag").performScrollTo().performClick(); compose.waitForIdle() }
    private fun line(song: String) { compose.onNodeWithTag("workshop_song_$song").performScrollTo().performClick(); compose.waitForIdle() }

    /** Folded at once, or nothing at all: never a touch that shows nothing and folds the song later. */
    private fun touchUnderAFilter(song: String) {
        open()
        val all = shown()
        val tag = WorkshopFilter.entries.first { f -> f.stem != null && board.store.pieces(song).any { it.stem == f.stem } }.tag
        filter(tag)
        val before = shown()
        line(song)
        val after = shown()
        filter("all")
        if (before == after) assertEquals("the touch showed nothing, yet what is open has changed", all, shown())
    }

    @Test fun theOpenSongTouchedUnderAFilterAnswers() = touchUnderAFilter("b")

    @Test fun theFoldedSongTouchedUnderAFilterAnswers() = touchUnderAFilter("a")

    @Test fun aFilterAloneChangesNothing() {
        open()
        val all = shown()
        filter("voice"); filter("all")
        assertEquals(all, shown())
    }

    @Test fun withoutAFilterTheSongFoldsAtOnce() {
        open()
        val all = shown()
        line("b")
        assertNotEquals(all, shown())
    }
}
