package com.pocketstudio.app.session

import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.ui.timelineRows
import com.pocketstudio.model.*
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot P-17, V2-173: « Je vois toutes mes parties, les loupes ne couvrent rien. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class P17ZoomClearTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun top(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.top

    @Test
    fun theZoomButtonsNeverLieOverATrack() {
        val p = Project(drums = DrumPattern(steps = 16).toggle(0, 0), song = listOf(SongPart(0, 4), SongPart(0, 4))).sanitized()
        val rows = List(24) { TimelineRow("row$it", "Piste $it", Color.Blue) }
        compose.setContent { PocketStudioTheme { TimelineScreen(TimelineUi(p, rows), TimelineActions(), barDp = 40.dp) } }
        fun gridBottom() = compose.onNodeWithTag("timeline_grid").fetchSemanticsNode().boundsInRoot.bottom
        assertTrue("before any scroll: tracks until ${gridBottom()}, buttons from ${top("timeline_zoom_in")}", gridBottom() <= top("timeline_zoom_in"))
        compose.onNodeWithTag("timeline_header_row0", useUnmergedTree = true).performTouchInput { swipeUp(startY = 40f, endY = -200f) }
        compose.waitForIdle()
        assertTrue("while scrolled: tracks until ${gridBottom()}, buttons from ${top("timeline_zoom_in")}", gridBottom() <= top("timeline_zoom_in"))
    }
}
