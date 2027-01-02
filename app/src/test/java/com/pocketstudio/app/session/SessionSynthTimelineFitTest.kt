package com.pocketstudio.app.session

import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot SESSION-SYNTH, P-g9: « Voir tout le morceau » shows the whole song, and says when it already does. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class SessionSynthTimelineFitTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun fitShowsTheWholeSongAndSaysSo() {
        var p = Project(drums = DrumPattern().toggle(0, 0)).sanitized().copySceneTo(1).copySceneTo(2)
        p = p.copy(song = listOf(SongPart(0, 1), SongPart(1, 1), SongPart(2, 1))).sanitized()
        compose.setContent {
            PocketStudioTheme {
                TimelineScreen(TimelineUi(p, rows = listOf(TimelineRow(SongPart.DRUMS, "Batterie", androidx.compose.ui.graphics.Color.Blue))), TimelineActions(), barDp = 40.dp)
            }
        }
        compose.onNodeWithTag("timeline_fit").assertIsSelected()
        compose.onNodeWithTag("timeline_zoom_in").performClick()
        compose.onNodeWithTag("timeline_zoom_in").performClick()
        compose.onNodeWithTag("timeline_zoom_in").performClick()
        compose.mainClock.advanceTimeBy(1000)
        compose.onNodeWithTag("timeline_fit").assertIsNotSelected()
        compose.onNodeWithTag("timeline_fit").performClick()
        compose.mainClock.advanceTimeBy(1000)
        compose.onNodeWithTag("timeline_fit").assertIsSelected()
    }
}
