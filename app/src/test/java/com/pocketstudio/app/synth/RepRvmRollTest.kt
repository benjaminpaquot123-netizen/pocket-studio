package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** Lot REP-RVM, SONS-31 on the piano roll's own gestures: chosen notes dropped on others of their pitch never overlap them. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class RepRvmRollTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val t = NoteClip.TICKS_PER_STEP
    private var clip by mutableStateOf(NoteClip(steps = 16))

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); compose.waitForIdle() }

    private fun show(notes: List<Note>, selection: Set<Note> = emptySet()) {
        clip = NoteClip(steps = 16, notes = notes).sanitized()
        val actions = PianoRollActions(
            // As the app does (RhythmViewModel.changeNote): a note dragged elsewhere forgets where it was played.
            change = { old, new -> clip = clip.replace(old, if (new.start != old.start) new.copy(played = null) else new) },
            replaceClip = { c, _ -> clip = c.sanitized() },
        )
        compose.setContent {
            PocketStudioTheme { Surface(color = Neon.Background) { PianoRoll(clip, emptyList(), -1, actions, initialSelection = selection) } }
        }
        idle()
    }

    /** Step [step]'s x and row [pitch]'s y, in the grid's own coordinates. */
    private fun at(step: Float, pitch: Int = 72): Offset {
        val key = compose.onNodeWithTag("roll_key_$pitch", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val grid = compose.onNodeWithTag("piano_roll", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        return Offset(grid.width / clip.steps * step, key.center.y - grid.top)
    }

    private fun drag(from: Float, to: Float, toPitch: Int = 72) {
        val (a, b) = at(from) to at(to, toPitch)
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput { swipe(a, b, 600) }
        idle()
    }

    private fun steps(pitch: Int) = clip.notes.filter { it.pitch == pitch }.map { it.start / t to it.end / t }

    private fun chosen() = compose.onAllNodes(androidx.compose.ui.test.hasTestTag("selection_count"), useUnmergedTree = true).fetchSemanticsNodes().size

    private fun count(words: String) = compose.onAllNodes(
        androidx.compose.ui.test.hasTestTag("selection_count") and androidx.compose.ui.test.hasText(words), useUnmergedTree = true,
    ).fetchSemanticsNodes().size

    @Test
    fun aGroupDroppedOnAHeldNoteCutsIt() {
        val group = setOf(Note(0, 2 * t, 72), Note(0, 2 * t, 74))
        show(group.toList() + Note(4 * t, 8 * t, 72), group)
        drag(0.5f, 6.5f)
        assertEquals("the held note stops where the dropped one starts", listOf(4 to 6, 6 to 8), steps(72))
        assertEquals("the other note of the group follows", listOf(6 to 8), steps(74))
        assertEquals("the group stays chosen", 1, count("2 notes"))
    }

    @Test
    fun aGroupDroppedBeforeANoteStopsThere() {
        val group = setOf(Note(0, 4 * t, 72), Note(0, 4 * t, 74))
        show(group.toList() + Note(8 * t, 2 * t, 72), group)
        drag(0.5f, 6.5f)
        assertEquals(listOf(6 to 8, 8 to 10), steps(72))
        assertEquals(listOf(6 to 10), steps(74))
    }

    @Test
    fun aCopyLaidOverANoteStopsThere() {
        val first = Note(0, 4 * t, 72)
        show(listOf(first, Note(6 * t, 2 * t, 72)), setOf(first))
        compose.onNodeWithTag("sel_duplicate", useUnmergedTree = true).performClick()
        idle()
        assertEquals(listOf(0 to 4, 4 to 6, 6 to 8), steps(72))
    }

    @Test
    fun aGroupMovedOverNothingKeepsItsLengths() {
        val group = setOf(Note(0, 2 * t, 72), Note(2 * t, 2 * t, 72))
        show(group.toList(), group)
        drag(0.5f, 2.5f)
        assertEquals(listOf(2 to 4, 4 to 6), steps(72))
    }

    @Test
    fun aChosenNoteCutByTheNextStaysChosen() {
        show(listOf(Note(2 * t, 2 * t, 72), Note(8 * t, 2 * t, 72)))
        val on = at(2.5f)
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput { longClick(on) }
        idle()
        assertEquals("the long press chose the note", 1, chosen())
        androidx.test.espresso.Espresso.pressBack()  // its menu closes
        idle()
        drag(3.7f, 11.7f)
        assertEquals("cut at the next one", listOf(2 to 8, 8 to 10), steps(72))
        assertEquals("still chosen", 1, chosen())
    }

    @Test
    fun aGroupDraggedAcrossARowSparesItsNotes() {
        val group = setOf(Note(0, 2 * t, 72), Note(0, 2 * t, 74))
        show(group.toList() + Note(4 * t, 4 * t, 72), group)
        drag(0.5f, 4.5f, toPitch = 73)
        assertEquals("the note left alone is still there, whole", listOf(4 to 8), steps(72))
        assertEquals("the group moved in time and in pitch", listOf(4 to 6) to listOf(4 to 6), steps(73) to steps(75))
        assertEquals("the group stays chosen", 1, count("2 notes"))
    }

    @Test
    fun aNotePutInTimeStaysChosenWhenDragged() {
        show(listOf(Note(2 * t, 2 * t, 72, played = 2 * t + 1)))
        val on = at(2.5f)
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput { longClick(on) }
        idle()
        androidx.test.espresso.Espresso.pressBack()
        idle()
        drag(2.5f, 6.5f)
        assertEquals("moved", listOf(6 to 8), steps(72))
        assertEquals("still chosen", 1, chosen())
    }
}
