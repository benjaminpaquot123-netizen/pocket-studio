package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.synth.PianoRoll
import com.pocketstudio.app.synth.PianoRollActions
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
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
 * Tour 9, T8 (blocker, tuto notes steps): a tap on a note already written chose it, the one-row tool line gave way
 * to the selection's two (three on a tablet) and the line, the bar numbers and the grid jumped 75 to 225 px down:
 * the next taps landed beside the dotted notes. While dotted notes are left (and « Choisir » is off), a tap on a
 * written note, a long press on it and a touch on a bar number never swap the tools: the grid stays where it is.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class Tour9TutoWrittenNoteTapTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val t = NoteClip.TICKS_PER_STEP

    @After
    fun end() = TutoHints.reset()

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); compose.waitForIdle() }

    private val first = Note(0, t, 72)
    private val second = Note(4 * t, t, 72)
    private val third = Note(8 * t, t, 74)

    private fun show(): () -> NoteClip {
        TutoHints.active = true
        var clip by mutableStateOf(NoteClip(steps = 16, notes = listOf(first)))
        val actions = PianoRollActions(add = { clip = clip.add(it) }, replaceClip = { c, _ -> clip = c })
        compose.setContent {
            PocketStudioTheme {
                Surface(color = Neon.Background) {
                    PianoRoll(clip, emptyList(), -1, actions, hints = listOf(first, second, third))
                }
            }
        }
        idle()
        return { clip }
    }

    private fun bounds(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private fun writtenNoteAt(): Offset {
        val key = bounds("roll_key_72")
        val grid = bounds("piano_roll")
        return Offset(grid.left + grid.width / 16f * 0.5f, key.center.y)
    }

    private fun assertNothingMoved(line: androidx.compose.ui.geometry.Rect, grid: androidx.compose.ui.geometry.Rect, what: String) {
        assertEquals("$what: the tutorial's line stays put", line, bounds("tuto_notes_left"))
        assertEquals("$what: the grid stays put", grid, bounds("piano_roll"))
        assertTrue("$what: no selection bar", compose.onAllNodes(androidx.compose.ui.test.hasTestTag("selection_count"), useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun aTapOnAWrittenNoteKeepsTheGridStill() {
        val clip = show()
        val line = bounds("tuto_notes_left")
        val grid = bounds("piano_roll")
        compose.onRoot().performTouchInput { click(writtenNoteAt()) }
        idle()
        assertNothingMoved(line, grid, "tap on a written note")
        assertEquals("nothing written, nothing removed", listOf(first), clip().notes)
    }

    @Test
    @Config(qualifiers = "w800dp-h1280dp")
    fun onATabletATapOnAWrittenNoteKeepsTheGridStill() = aTapOnAWrittenNoteKeepsTheGridStill()

    @Test
    @Config(fontScale = 2.0f)
    fun atTwiceTheFontATapOnAWrittenNoteKeepsTheGridStill() = aTapOnAWrittenNoteKeepsTheGridStill()

    @Test
    fun aLongPressOnAWrittenNoteOpensItsMenuWithoutMovingTheGrid() {
        show()
        val line = bounds("tuto_notes_left")
        val grid = bounds("piano_roll")
        compose.onRoot().performTouchInput { longClick(writtenNoteAt()) }
        idle()
        compose.onNodeWithTag("roll_note_menu", useUnmergedTree = true).assertExists()
        assertNothingMoved(line, grid, "long press on a written note")
    }

    @Test
    fun aTouchOnABarNumberKeepsTheGridStill() {
        show()
        val line = bounds("tuto_notes_left")
        val grid = bounds("piano_roll")
        compose.onNodeWithTag("roll_bar_0", useUnmergedTree = true).performClick()
        idle()
        assertNothingMoved(line, grid, "touch on a bar number")
    }

    @Test
    fun theNextDottedNoteStillWritesAfterATapOnAWrittenOne() {
        val clip = show()
        compose.onRoot().performTouchInput { click(writtenNoteAt()) }
        idle()
        val key = bounds("roll_key_72")
        val grid = bounds("piano_roll")
        compose.onRoot().performTouchInput { click(Offset(grid.left + grid.width / 16f * 4.5f, key.center.y)) }
        idle()
        assertEquals(listOf(first, second), clip().notes.sortedBy { it.start })
    }
}
