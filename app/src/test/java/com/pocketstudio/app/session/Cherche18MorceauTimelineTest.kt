package com.pocketstudio.app.session

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.ui.timelineRows
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone « morceau »: the timeline under quick fingers, and what its help says. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class Cherche18MorceauTimelineTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val cut = mutableListOf<Pair<Int, String>>()
    private val opened = mutableListOf<Pair<Int, String>>()
    private val played = mutableListOf<Int>()

    private fun show(embedded: Boolean = true) {
        val p = Project(drums = DrumPattern(steps = 16).toggle(0, 0), song = listOf(SongPart(0, 4), SongPart(0, 4))).sanitized()
        compose.setContent {
            PocketStudioTheme {
                TimelineScreen(
                    TimelineUi(p, timelineRows(p)),
                    TimelineActions(
                        togglePartTrack = { i, k -> cut += i to k },
                        openEditor = { i, k -> opened += i to k },
                        playPart = { played += it },
                    ),
                    embedded = embedded,
                )
            }
        }
        compose.waitForIdle()
    }

    /** Two tracks cut one after the other, fast: two clips touched once each, not one clip touched twice. */
    @Test
    fun twoClipsTouchedFastAreBothCut() {
        show()
        // One touch alone first: a touch on a clip cuts it (the control).
        compose.onNodeWithTag("timeline_grid").performTouchInput { click(Offset(20f, 20f)) }
        compose.mainClock.advanceTimeBy(1000)
        compose.waitForIdle()
        assertEquals("the control: one touch cuts", 1, cut.size)
        cut.clear()
        compose.onNodeWithTag("timeline_grid").performTouchInput {
            click(Offset(20f, 20f))
            advanceEventTime(120)
            click(Offset(width * 0.8f, 20f))
        }
        compose.mainClock.advanceTimeBy(1000)
        compose.waitForIdle()
        assertTrue("two clips far apart opened an editor: $opened, cut: $cut", opened.isEmpty() && cut.size == 2)
    }

    /** A touch on a part's flag opens its sheet and plays nothing (P-g8): the help must say so. */
    @Test
    fun theHelpSaysWhatATouchOnAFlagDoes() {
        show(embedded = false)
        compose.onNodeWithTag("timeline_ruler").performTouchInput { click(Offset(12f, 8f)) }
        compose.mainClock.advanceTimeBy(1000)
        compose.waitForIdle()
        assertEquals("the flag plays nothing", emptyList<Int>(), played)
        androidx.test.espresso.Espresso.pressBack()
        compose.waitForIdle()
        compose.onNodeWithTag("timeline_help").performScrollTo().performClick()
        compose.waitForIdle()
        val lines = compose.onAllNodes(hasAnyAncestor(hasTestTag("timeline_help_text")) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes().map { n -> n.config.getOrNull(SemanticsProperties.Text)!!.joinToString("") { it.text } }
        assertTrue("nothing in the help about touching a flag: $lines", lines.any { "drapeau" in it && ("Toucher" in it || "touche" in it.lowercase()) && !it.startsWith("• Appui long") })
    }
}
