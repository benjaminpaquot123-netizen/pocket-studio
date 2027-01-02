package com.pocketstudio.app.session

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.ui.timelineRows
import com.pocketstudio.model.*
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot P-17, V2-421: « Je touche une mesure : la lecture part de là, ou un mot dit qu'elle part du début de la partie. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class P17PartStartSaidTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    /** Two parts of four bars; the second's second bar is at 200 dp. */
    private val song = Project(drums = DrumPattern(steps = 16).toggle(0, 0), song = listOf(SongPart(0, 4), SongPart(0, 4))).sanitized()

    private fun touchBar(x: Float) {
        compose.setContent { PocketStudioTheme { TimelineScreen(TimelineUi(song, timelineRows(song)), TimelineActions(), barDp = 40.dp) } }
        compose.onNodeWithTag("timeline_ruler").performTouchInput { click(Offset(x, height - 4f)) }
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
    }

    private fun said() = compose.onAllNodesWithTag("tl_said", useUnmergedTree = true).fetchSemanticsNodes()
        .map { n -> n.config[SemanticsProperties.Text].joinToString("") { it.text } }

    @Test
    fun aBarInsideAPartSaysThePartStartsOver() {
        touchBar(260f)
        assertEquals(listOf("La lecture part du début de la partie."), said())
        compose.mainClock.advanceTimeBy(10_000)
        compose.waitForIdle()
        assertEquals("the word goes by itself", emptyList<String>(), said())
    }

    @Test
    fun aPartsFirstBarNeedsNoWord() {
        touchBar(170f)
        assertEquals(emptyList<String>(), said())
    }

    @Test
    fun theHelpSaysItToo() {
        compose.setContent { PocketStudioTheme { TimelineScreen(TimelineUi(song, timelineRows(song)), TimelineActions(), barDp = 40.dp) } }
        compose.onNodeWithTag("timeline_help").performClick()
        compose.waitForIdle()
        assertEquals(1, compose.onAllNodesWithText("Toucher la règle : jouer depuis le début de cette partie.", substring = true).fetchSemanticsNodes().size)
    }
}
