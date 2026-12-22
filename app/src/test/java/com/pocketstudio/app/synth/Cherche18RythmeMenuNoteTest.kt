package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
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

/** C18-rythme: « Dupliquer » in a note's menu, with no room left, does nothing and says nothing. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class Cherche18RythmeMenuNoteTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val t = NoteClip.TICKS_PER_STEP
    private var clip by mutableStateOf(NoteClip(steps = 16))

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); compose.waitForIdle() }
    private fun saysNoRoom() = compose.onAllNodesWithText("Plus de place", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /** A long press on the note at [step], then « Dupliquer » in its menu. */
    private fun duplicateFromMenu(step: Int) {
        clip = NoteClip(steps = 16, notes = listOf(Note(step * t, 4 * t, 72)))
        val actions = PianoRollActions(replaceClip = { c, _ -> clip = c })
        compose.setContent {
            PocketStudioTheme { androidx.compose.material3.Surface(color = com.pocketstudio.ui.Neon.Background) { PianoRoll(clip, emptyList(), -1, actions) } }
        }
        idle()
        val key = compose.onNodeWithTag("roll_key_72", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val grid = compose.onNodeWithTag("piano_roll", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val at = Offset(grid.left + grid.width / 16f * (step + 0.8f), key.center.y)
        compose.onRoot().performTouchInput { longClick(at, durationMillis = 900) }
        idle()
        compose.onNodeWithTag("roll_note_duplicate").performClick()
        idle()
    }

    @Test
    fun duplicatingTheLastNoteFromItsMenuSaysThereIsNoRoom() {
        duplicateFromMenu(12)
        assertEquals("nothing could be copied", 1, clip.notes.size)
        assertTrue("« Dupliquer » did nothing, without a word", saysNoRoom())
    }

    @Test
    fun control_duplicatingAnEarlyNoteFromItsMenuCopiesIt() {
        duplicateFromMenu(0)
        assertEquals(2, clip.notes.size)
        assertTrue("no message", !saysNoRoom())
    }
}
