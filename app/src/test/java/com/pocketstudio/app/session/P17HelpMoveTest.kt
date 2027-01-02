package com.pocketstudio.app.session

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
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

/** Lot P-17, V2-346: « Je touche « ? » sur la ligne du temps et je lis comment déplacer une partie. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class P17HelpMoveTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    /** Two parts of four bars; the second's second bar is at 200 dp. */
    private val song = Project(drums = DrumPattern(steps = 16).toggle(0, 0), song = listOf(SongPart(0, 4), SongPart(0, 4))).sanitized()

    private fun help(embedded: Boolean): List<String> {
        compose.setContent { PocketStudioTheme { TimelineScreen(TimelineUi(song, timelineRows(song)), TimelineActions(), barDp = 40.dp, embedded = embedded) } }
        compose.onNodeWithTag("timeline_help").performClick()
        compose.waitForIdle()
        return compose.onNodeWithTag("timeline_help_text").fetchSemanticsNode().children.flatMap { n -> n.config[SemanticsProperties.Text].map { it.text } }
    }

    private fun saysHowToMoveAPart(embedded: Boolean) {
        val lines = help(embedded)
        assertTrue("$lines", lines.any { "glisser" in it && "drapeau" in it && "déplacer la partie" in it })
    }

    @Test
    fun theFullScreensHelpSaysHowToMoveAPart() = saysHowToMoveAPart(embedded = false)

    @Test
    fun theHelpInsideTheSongSaysItToo() = saysHowToMoveAPart(embedded = true)
}
