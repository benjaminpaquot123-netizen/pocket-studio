package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.NoteClipboard
import com.pocketstudio.ui.PocketStudioTheme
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
 * Lot F17 (SYNTH 1), the piano roll's gestures:
 * - SONS-15: a finger on a note's right edge (just past its end too, where it is a thin line) drawn right lengthens it.
 * - SONS-33: a finger drawn across empty cells in Draw mode writes one note as long as the drag (heard: actions.add).
 * - SONS-44: 5 notes pasted on the bar playing, which holds them already, are 5 more notes; none lost.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class F17RollGesturesTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val t = NoteClip.TICKS_PER_STEP

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); compose.waitForIdle() }

    private var clip by mutableStateOf(NoteClip(steps = 16))
    private val added = ArrayList<Note>()
    private val actions = PianoRollActions(
        add = { n -> added += n; clip = clip.copy(notes = clip.notes + n) },
        remove = { n -> clip = clip.copy(notes = clip.notes - n) },
        change = { old, new -> clip = clip.copy(notes = clip.notes - old + new) },
        replaceClip = { c, _ -> clip = c },
    )

    private fun show(playStep: Int = -1, board: NoteClipboard? = null, selection: Set<Note> = emptySet()) {
        compose.setContent {
            PocketStudioTheme {
                androidx.compose.material3.Surface(color = com.pocketstudio.ui.Neon.Background) {
                    PianoRoll(clip, emptyList(), playStep, actions, initialSelection = selection, clipboard = board)
                }
            }
        }
        idle()
    }

    /** Step [step]'s x and row 72's y, in the grid's own coordinates. */
    private fun at(step: Float): Offset {
        val key = compose.onNodeWithTag("roll_key_72", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val grid = compose.onNodeWithTag("piano_roll", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        return Offset(grid.width / clip.steps * step, key.center.y - grid.top)
    }

    private fun drag(from: Offset, to: Offset) {
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput { swipe(from, to, 600) }
        idle()
    }

    @Test
    fun theRightEdgeDrawnRightLengthensTheNote() {
        clip = NoteClip(steps = 16, notes = listOf(Note(0, 2 * t, 72)))
        show()
        // Just past the note's end (its edge line), drawn three steps right.
        drag(at(2.15f), at(5.15f))
        assertEquals("the note moved or a new one was written: ${clip.notes}", 1, clip.notes.size)
        val n = clip.notes.single()
        assertEquals("the note's start", 0, n.start)
        assertTrue("the note did not lengthen: $n", n.length >= 4 * t)
    }

    @Test
    fun aDragInDrawModeWritesOneNoteAsLongAsTheDrag() {
        clip = NoteClip(steps = 16)
        show()
        drag(at(2.5f), at(6.5f))
        assertEquals("one note written by the drag: ${clip.notes}", 1, clip.notes.size)
        val n = clip.notes.single()
        assertEquals(2 * t, n.start)
        assertEquals(72, n.pitch)
        assertEquals("as long as the drag (steps 3 to 7)", 5 * t, n.length)
        assertEquals("written through add (heard)", listOf(n), added)
    }

    @Test
    fun fiveNotesPastedAreFiveMoreNoneLost() {
        val five = (0 until 5).map { Note(it * 2 * t, t, 72 + it) }
        clip = NoteClip(steps = 16, notes = five)
        // Playing bar 1, which holds the five notes copied: the paste lands on them.
        show(playStep = 0, board = NoteClipboard(five, bars = 1, fromBar = 0), selection = setOf(five.first()))
        compose.onNodeWithTag("sel_paste").performClick()
        idle()
        assertEquals("5 notes pasted, 5 more: ${clip.notes}", 10, clip.notes.size)
        assertTrue("a note was lost", clip.notes.containsAll(five))
    }

    @Test
    fun aFreeBarIsTheFirstOneWhereNoPastedNoteLandsOnAnother() {
        val five = (0 until 5).map { Note(it * 2 * t, t, 72 + it) }
        val c = NoteClip(steps = 32, notes = five)
        val board = NoteClipboard(five, bars = 1, fromBar = 0)
        assertEquals(1, freePasteBar(c, board, 0, 16 * t, 15))
        assertEquals("an empty bar stays", 1, freePasteBar(c, board, 1, 16 * t, 15))
        assertEquals("no free bar: the bar asked", 0, freePasteBar(c, board, 0, 16 * t, 0))
    }
}
