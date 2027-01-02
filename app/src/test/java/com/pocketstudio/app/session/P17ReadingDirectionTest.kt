package com.pocketstudio.app.session

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.LayoutDirection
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

/** Lot P-17, V2-422: « En arabe, j'ouvre une partie en plein écran : les titres sont à droite, comme ailleurs. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class P17ReadingDirectionTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    /** Two parts of four bars; the second's second bar is at 200 dp. */
    private val song = Project(drums = DrumPattern(steps = 16).toggle(0, 0), song = listOf(SongPart(0, 4), SongPart(0, 4))).sanitized()

    private fun sheet(direction: LayoutDirection) {
        compose.setContent {
            PocketStudioTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    TimelineScreen(TimelineUi(song, timelineRows(song)), TimelineActions(), barDp = 40.dp)
                }
            }
        }
        compose.onNodeWithTag("timeline_ruler").performTouchInput { click(Offset(12f, 8f)) }
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
    }

    private fun middle(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.center.x

    @Test
    fun anArabicSheetReadsFromTheRight() {
        sheet(LayoutDirection.Rtl)
        assertTrue("title ${middle("part_sheet_title")}, close ${middle("part_sheet_close")}", middle("part_sheet_title") > middle("part_sheet_close"))
    }

    @Test
    fun aFrenchSheetReadsFromTheLeft() {
        sheet(LayoutDirection.Ltr)
        assertTrue("title ${middle("part_sheet_title")}, close ${middle("part_sheet_close")}", middle("part_sheet_title") < middle("part_sheet_close"))
    }

    /** The time itself still runs from left to right: the first part's flag opened it at 12 dp. */
    @Test
    fun theSongStillRunsFromTheLeft() {
        sheet(LayoutDirection.Rtl)
        assertTrue(middle("timeline_header_${SongPart.DRUMS}") < middle("timeline_grid"))
    }
}
