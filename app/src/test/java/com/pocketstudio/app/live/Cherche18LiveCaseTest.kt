package com.pocketstudio.app.live

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone live: red proofs on a brick named by its song passage, the empty cell's menu lying down, and TalkBack. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18LiveCaseTest {
    @get:Rule
    val compose = createComposeRule()

    private fun placed(p: Project, name: String): Project =
        LiveRemixCells.withBrickFor(p, 1, name).let { it.copy(remix = it.remix.withCell(1, RemixCell(1, "a.wav", name, bars = 4, bpm = 120.0))) }

    private val song = Project().copy(scenes = listOf(Scene(), Scene()), remix = Remix(setId = "s", name = "Morceau", songBpm = 120.0, seconds = 180.0))

    /** Witness: the first passage names the brick, taken away it leaves it with no name. */
    @Test
    fun onePassageNamesTheBrickAndLeavesIt() {
        val p = placed(song, "Voix")
        assertEquals("Voix", p.allScenes[1].label)
        assertEquals("", LiveRemixCells.withoutBrickFor(p, 1, "Voix").allScenes.getOrNull(1)?.label.orEmpty())
    }

    /** « Voix », then « Batterie » in the same cell: the brick follows. */
    @Test
    fun anotherPassageRenamesTheBrick() = assertEquals("Batterie", placed(placed(song, "Voix"), "Batterie").allScenes[1].label)

    /** « Toute la chanson ici » after two passages: no passage's name stays on the empty brick. */
    @Test
    fun noPassageNameStaysOnTheEmptyBrick() {
        val p = placed(placed(song, "Voix"), "Batterie")
        assertEquals("", LiveRemixCells.withoutBrickFor(p, 1, "Batterie").allScenes.getOrNull(1)?.label.orEmpty())
    }

    private fun menuFits() {
        val p = Project().copy(scenes = listOf(Scene(), Scene()))
        compose.setContent { PocketStudioTheme { LiveScreen(LiveScreenUi(p), LiveActions()) } }
        compose.onNodeWithTag("live_pad_${SongPart.DRUMS}_1").performClick()
        compose.waitForIdle()
        val dp = compose.density.density
        val screen = compose.onNodeWithTag("live_cell_scrim").fetchSemanticsNode().boundsInRoot
        for (tag in listOf("live_cell_record", "live_cell_library", "live_cell_copy", "live_cell_cancel")) {
            val b = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
            assertTrue("$tag is ${b.height / dp} dp high on a ${screen.height / dp} dp screen", b.height / dp >= 47.5f && b.bottom <= screen.bottom)
        }
    }

    /** Witness: standing, the empty cell's menu shows its four buttons whole. */
    @Test
    fun theEmptyCellMenuFitsStanding() = menuFits()

    /** Lying down, the empty cell's menu keeps its four buttons a finger high. */
    @Test
    @Config(qualifiers = "w740dp-h360dp-land-xhdpi")
    fun theEmptyCellMenuFitsLyingDown() = menuFits()

    private fun said(tag: String): String {
        val c = compose.onNodeWithTag(tag).fetchSemanticsNode().config
        return listOf(c.getOrNull(SemanticsProperties.ContentDescription), c.getOrNull(SemanticsProperties.Text)?.map { it.text }, c.getOrNull(SemanticsProperties.StateDescription), c.getOrNull(SemanticsProperties.Selected)).toString()
    }

    /** TalkBack: two tracks' ■ do not say the same thing. */
    @Test
    fun theStopsSayTheirTrack() {
        compose.setContent { PocketStudioTheme { LiveScreen(LiveScreenUi(song), LiveActions()) } }
        assertNotEquals(said("live_stop_${SongPart.DRUMS}"), said("live_stop_${SongPart.inst(0)}"))
    }

    /** TalkBack: a brick playing does not read as when it is off, nor a brick waiting. */
    @Test
    fun aBrickSaysItPlaysOrWaits() {
        var ui by mutableStateOf(LiveScreenUi(song))
        compose.setContent { PocketStudioTheme { LiveScreen(ui, LiveActions()) } }
        val off = listOf("live_row_0", "live_row_1").map(::said)
        ui = LiveScreenUi(song, grid = LiveState.on(0).copy(pendingRow = 1), playing = true)
        compose.waitForIdle()
        assertNotEquals("brick A plays", off[0], said("live_row_0"))
        assertNotEquals("brick B waits", off[1], said("live_row_1"))
    }

    /** Witness: a cell says the same two things. */
    @Test
    fun aCellSaysItPlaysOrWaits() {
        val p = Project().copy(scenes = listOf(Scene(), Scene()))
        var ui by mutableStateOf(LiveScreenUi(p.copy(remix = song.remix)))
        compose.setContent { PocketStudioTheme { LiveScreen(ui, LiveActions()) } }
        val off = said("live_pad_${SongPart.REMIX}_0")
        ui = LiveScreenUi(p.copy(remix = song.remix), grid = LiveState.on(0), playing = true)
        compose.waitForIdle()
        assertNotEquals("the song's cell plays", off, said("live_pad_${SongPart.REMIX}_0"))
    }
}
