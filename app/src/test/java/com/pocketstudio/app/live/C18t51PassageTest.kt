package com.pocketstudio.app.live

import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.RemixCell
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C18T-51: the song cell menu says the bar chosen and keeps the length of the passage. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t51PassageTest {
    @get:Rule
    val compose = createComposeRule()

    /** In 3/4, the passage chosen from bar 9 is said to start at bar 9 when its menu opens again. */
    @Test
    fun aPassageInThreeFourSaysTheBarItStartsAt() {
        val bar = 3 * 60.0 / 120.0
        val cell = RemixCell(0, "b.wav", "Passage", bars = 1, bpm = 120.0, from = 8 * bar)
        val p = Project().copy(tempoBpm = 120.0, beatsPerBar = 3, remix = Remix(setId = "s", name = "Morceau", songBpm = 120.0, seconds = 180.0).withCell(0, cell))
        compose.setContent { PocketStudioTheme { RemixCellMenu(project = p, track = "Morceau", scene = 0, busy = false, choose = { _, _, _ -> }, clear = {}, cancel = {}) } }
        compose.onNodeWithTag("remix_cell_from", useUnmergedTree = true).assertTextContains("mesure 9", substring = true)
    }

    /** In 4/4 too: a passage cut on the sample (130 BPM: its bar is no whole number of them) says the bar it was cut at. */
    @Test
    fun aPassageCutOnTheSampleSaysItsBar() {
        val from = 12 * RemixCell.framesFor(1, 130.0, 4, 48_000) / 48_000.0
        val remix = Remix(setId = "s", name = "Morceau", songBpm = 130.0, seconds = 180.0).withCell(0, RemixCell(0, "b.wav", "Passage", bars = 1, bpm = 130.0, from = from))
        compose.setContent { PocketStudioTheme { RemixCellMenu(project = Project().copy(tempoBpm = 130.0, remix = remix), track = "Morceau", scene = 0, busy = false, choose = { _, _, _ -> }, clear = {}, cancel = {}) } }
        compose.onNodeWithTag("remix_cell_from", useUnmergedTree = true).assertTextContains("mesure 13", substring = true)
    }

    /** A passage of three bars: another stem chosen for it, it still lasts three bars. */
    @Test
    fun anotherStemKeepsTheLengthOfThePassage() {
        val cell = RemixCell(0, "b.wav", "Passage", bars = 3, bpm = 120.0)
        val p = Project().copy(tempoBpm = 120.0, remix = Remix(setId = "s", name = "Morceau", songBpm = 120.0, seconds = 180.0).withCell(0, cell))
        val chosen = ArrayList<Int>()
        compose.setContent { PocketStudioTheme { RemixCellMenu(project = p, track = "Morceau", scene = 0, busy = false, choose = { _, _, bars -> chosen += bars }, clear = {}, cancel = {}) } }
        compose.onNodeWithTag("remix_cell_stem_0").performScrollTo().performClick()
        compose.onNodeWithTag("remix_cell_put").performScrollTo().performClick()
        assertEquals("the bars of the passage", listOf(3), chosen)
    }
}
