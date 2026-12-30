package com.pocketstudio.app.session

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** V2-088: « Je touche deux fois « Descendre » et ma partie descend de deux places. » (the app's own view model) */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class T1808MoveTwiceTest {
    @get:Rule val compose = createComposeRule()
    private val screens = TestScreens()

    @After
    fun close() = screens.closeAll()

    private fun show(song: List<SongPart>): RhythmViewModel = screens.t1808Model(t1808Project(song)).also { compose.t1808Show(it) }

    /** The one arrow of the sheet open, whatever part it now shows. */
    private fun touch(prefix: String, parts: Int) {
        val tag = (0 until parts).map { "$prefix$it" }.first { compose.onAllNodesWithTag(it).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag(tag).performScrollTo().performClick()
        compose.waitForIdle()
    }

    private fun open(tag: String) {
        compose.onNodeWithTag(tag).performScrollTo().performClick()
        compose.waitForIdle()
    }

    private val simple = listOf(SongPart(0, 3), SongPart(1), SongPart(0, 2), SongPart(1, 2), SongPart(0))

    @Test
    fun aSimplePartGoesDownTwoPlaces() {
        val vm = show(simple)
        open("part_menu_0")
        repeat(2) { touch("part_down_", simple.size) }
        assertEquals(2, vm.project.value.song.indexOf(SongPart(0, 3)))
        compose.onNodeWithTag("part_sheet_title").assertExists()
    }

    @Test
    fun aSimplePartGoesUpTwoPlaces() {
        val vm = show(simple)
        open("part_menu_3")
        repeat(2) { touch("part_up_", simple.size) }
        assertEquals(1, vm.project.value.song.indexOf(SongPart(1, 2)))
    }

    @Test
    fun aPartGoesDownTwoPlacesWhileTheSongPlays() {
        val vm = show(simple)
        vm.toggleSong()
        open("part_menu_0")
        repeat(2) { touch("part_down_", simple.size) }
        assertEquals(2, vm.project.value.song.indexOf(SongPart(0, 3)))
    }

    /** A folded part goes past two whole neighbours, its pieces together. */
    @Test
    fun aFoldedPartGoesDownTwoPlaces() {
        val song = listOf(SongPart(1, 4), SongPart(2, 3), SongPart(0), SongPart(1), SongPart(0, 2))
        val vm = show(song)
        open("part_menu_0")
        touch("part_down_", song.size)
        assertEquals(listOf(SongPart(0), SongPart(1, 4), SongPart(2, 3), SongPart(1), SongPart(0, 2)), vm.project.value.song)
        // Now beside another « Refrain »: one part with it, that goes on as one.
        touch("part_down_", song.size)
        assertEquals(listOf(SongPart(0), SongPart(0, 2), SongPart(1, 4), SongPart(2, 3), SongPart(1)), vm.project.value.song)
    }

    @Test
    fun anUnfoldedPieceGoesDownTwoPlaces() {
        val song = listOf(SongPart(1, 4), SongPart(2), SongPart(1, 2), SongPart(0))
        val vm = show(song)
        open("song_section_open_0")
        open("part_menu_0")
        repeat(2) { touch("part_down_", song.size) }
        assertEquals(2, vm.project.value.song.indexOf(SongPart(1, 4)))
    }
}
