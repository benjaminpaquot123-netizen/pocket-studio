package com.pocketstudio.app.live

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F12-D (the take's line kept one height from ● to ■ Fin, Lot F12 CMA-103, cost the grid its rows):
 * - lying down, after a take, the grid keeps its rows and « Tout » in view with the take's line;
 * - upright on a 360 dp phone, the line leaves no empty band and the scenes keep their names under their letters.
 */
@RunWith(RobolectricTestRunner::class)
class F12DLiveTest {
    @get:Rule
    val compose = createComposeRule()

    private val drums = DrumPattern().toggle(0, 0).toggle(2, 4)

    private fun song(parts: Int): Project = Project(
        tempoBpm = 120.0, drums = drums,
        scenes = listOf(
            Scene("A", drums, label = "Intro"), Scene("B", drums, label = "Couplet"),
            Scene("C", drums, label = "Refrain"), Scene("D", drums, label = "Drop"),
        ),
        song = List(parts) { SongPart(it % 3) },
    ).sanitized()

    private fun bounds(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    @Test
    @Config(qualifiers = "w790dp-h360dp-land-xxhdpi")
    fun lyingDownTheTakeLineLeavesTheGridItsRows() {
        compose.setContent { PocketStudioTheme { LiveScreen(LiveScreenUi(song(parts = 2), LiveState.on(0), clock = 5), LiveActions()) } }
        compose.onNodeWithTag("live_take").assertIsDisplayed()
        val bottom = compose.onRoot().fetchSemanticsNode().boundsInRoot.bottom
        assertTrue("« Tout » cut: ${bounds("live_stop_all")} past $bottom", bounds("live_stop_all").bottom <= bottom + 0.5f)
        // Rows A to C whole above « Tout » (40 dp each at least), as before the line held its height.
        for (r in 0..2) {
            val row = bounds("live_row_$r")
            assertTrue("row $r squeezed or out of view: $row", row.height >= 40f * 3 - 0.5f && row.bottom <= bounds("live_stop_all").top)
        }
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun uprightTheTakeLineHasNoEmptyBandAndScenesKeepTheirNames() {
        compose.setContent { PocketStudioTheme { LiveScreen(LiveScreenUi(song(parts = 0), LiveState.on(1), clock = 45, playing = true), LiveActions()) } }
        // The tag sits inside the line's 4 dp padding (its ground is drawn under it): 8 dp are the line's own.
        val band = bounds("live_take_slot").height - bounds("live_take").height
        assertTrue("an empty band under the take's line: $band px", band <= 8f * 3 + 0.5f)
        for (name in listOf("Intro", "Couplet", "Refrain", "Drop")) compose.onNodeWithText(name, useUnmergedTree = true).assertExists()
    }
}
