package com.pocketstudio.app.live

import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C18T-51: the brick follows the passage it plays, and the empty cell menu fits lying down. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t51CaseTest {
    @get:Rule
    val compose = createComposeRule()

    private fun placed(p: Project, name: String): Project =
        LiveRemixCells.withBrickFor(p, 1, name).let { it.copy(remix = it.remix.withCell(1, RemixCell(1, "a.wav", name, bars = 4, bpm = 120.0))) }

    private val song = Project().copy(scenes = listOf(Scene(), Scene()), remix = Remix(setId = "s", name = "Morceau", songBpm = 120.0, seconds = 180.0))

    private fun Project.whole(name: String): Project =
        LiveRemixCells.withSongFor(this, 1, name, remix.name).let { it.copy(remix = it.remix.withCell(1, null)) }

    private fun named(name: String): Project = song.copy(scenes = listOf(Scene(), Scene(label = name)))

    private val Project.brick: String get() = allScenes.getOrNull(1)?.label.orEmpty()

    /** Witness: the first passage names the brick; taken away, the brick has the song's name (V1-003: with none it would be tidied away). */
    @Test
    fun onePassageNamesTheBrickAndLeavesIt() {
        val p = placed(song, "Voix")
        assertEquals("Voix", p.brick)
        assertEquals("Morceau", p.whole("Voix").brick)
    }

    /** « Voix », then « Batterie » in the same cell: the brick follows. */
    @Test
    fun anotherPassageRenamesTheBrick() = assertEquals("Batterie", placed(placed(song, "Voix"), "Batterie").brick)

    /** « Toute la chanson ici » after two passages: no passage's name stays on the empty brick. */
    @Test
    fun noPassageNameStaysOnTheEmptyBrick() = assertEquals("Morceau", placed(placed(song, "Voix"), "Batterie").whole("Batterie").brick)

    /** A passage, the whole song, then another passage: the brick says the passage it plays, not the song. */
    @Test
    fun aPassageAfterTheWholeSongNamesTheBrick() = assertEquals("Batterie", placed(placed(song, "Voix").whole("Voix"), "Batterie").brick)

    /** The brick given notes since: it still follows its passage, and has no passage's name once it goes. */
    @Test
    fun aBrickWithNotesFollowsItsPassageToo() {
        val drums = DrumPattern(steps = 16).toggle(0, 0)
        val p = placed(song, "Voix").let { it.copy(scenes = it.allScenes.mapIndexed { i, s -> if (i == 1) s.copy(drums = drums) else s }) }
        assertEquals("Batterie", placed(p, "Batterie").brick)
        assertEquals("", p.whole("Voix").brick)
    }

    /** The name written by hand stays, whatever passage comes and goes. */
    @Test
    fun theNameWrittenByHandStays() {
        val p = placed(placed(named("Refrain"), "Voix"), "Batterie")
        assertEquals("Refrain", p.brick)
        assertEquals("Refrain", p.whole("Batterie").brick)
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

}
