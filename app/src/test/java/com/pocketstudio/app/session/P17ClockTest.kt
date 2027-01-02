package com.pocketstudio.app.session

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.ui.timelineRows
import com.pocketstudio.model.*
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot P-17, V2-272: « Je lis la même durée partout pour le même morceau. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class P17ClockTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun theLengthIsRoundedAsEverywhereElse() {
        // One bar at 140 BPM lasts 1.71 s: « 0:02 » on the song's clock and the home.
        val p = Project(tempoBpm = 140.0, drums = DrumPattern(steps = 16).toggle(0, 0), song = listOf(SongPart(0, 1))).sanitized()
        assertEquals(2, SongLength.seconds(p.partSpans.last().end.toLong(), p.tempoBpm))
        compose.setContent { PocketStudioTheme { TimelineScreen(TimelineUi(p, timelineRows(p)), TimelineActions()) } }
        val words = compose.onNodeWithTag("timeline_clock", useUnmergedTree = true).fetchSemanticsNode().children
            .flatMap { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }
        assertTrue("$words", "0:00 / 0:02" in words)
    }
}
