package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * Lot F47 (SONS-14): a finger drawn down on the roll's grid, the page scrolled past its tools, brings the tools back
 * first (only the left margin did); then the grid scrolls. A drag up still stays with the grid (F112).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class F47RollScrollTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); compose.waitForIdle() }

    private val page = ScrollState(0)
    private val clip = NoteClip(steps = 16, notes = listOf(Note(0, NoteClip.TICKS_PER_STEP, 60)))

    private fun show() {
        compose.setContent {
            PocketStudioTheme {
                androidx.compose.material3.Surface(color = com.pocketstudio.ui.Neon.Background) {
                    Column(Modifier.verticalScroll(page)) {
                        Box(Modifier.fillMaxWidth().height(300.dp).testTag("tools"))
                        PianoRoll(clip, emptyList(), -1, PianoRollActions())
                    }
                }
            }
        }
        idle()
        runBlocking { page.scrollTo(page.maxValue) }
        idle()
    }

    private fun swipeOnGrid(dy: Float) {
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput {
            val from = Offset(width * 0.6f, height * 0.4f)
            swipe(from, from + Offset(0f, dy), 400)
        }
        idle()
    }

    @Test
    fun aDragDownOnTheGridBringsTheToolsBackFirst() {
        show()
        val before = page.value
        assertTrue("the page scrolled past its tools", before > 0)
        swipeOnGrid(250f)
        assertTrue("the page came back toward the tools: $before -> ${page.value}", page.value < before - 100)
    }

    @Test
    fun aDragUpOnTheGridStillStaysWithTheGrid() {
        show()
        runBlocking { page.scrollTo(page.maxValue / 2) }
        idle()
        val before = page.value
        swipeOnGrid(-250f)
        assertEquals("F112: the page under the roll does not move", before, page.value)
    }
}
