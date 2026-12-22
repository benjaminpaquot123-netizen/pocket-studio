package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Scale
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

/** CHERCHE-18, zone « rythme »: one note dragged along one axis keeps the other one. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class Cherche18RythmeNoteGlisseeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val t = NoteClip.TICKS_PER_STEP
    private var clip by mutableStateOf(NoteClip(steps = 16))

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); compose.waitForIdle() }

    private fun show(notes: List<Note>, selection: Set<Note> = emptySet(), harmony: Harmony = Harmony()) {
        clip = NoteClip(steps = 16, notes = notes).sanitized()
        val actions = PianoRollActions(
            // As the app does (RhythmViewModel.changeNote).
            change = { old, new -> clip = clip.replace(old, if (new.start != old.start) new.copy(played = null) else new) },
            replaceClip = { c, _ -> clip = c.sanitized() },
        )
        compose.setContent {
            PocketStudioTheme {
                Surface(color = Neon.Background) { PianoRoll(clip, emptyList(), -1, actions, harmony = harmony, initialSelection = selection) }
            }
        }
        idle()
    }

    private fun at(step: Float, pitch: Int): Offset {
        val key = compose.onNodeWithTag("roll_key_$pitch", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val grid = compose.onNodeWithTag("piano_roll", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        return Offset(grid.width / clip.steps * step, key.center.y - grid.top)
    }

    private fun drag(from: Offset, to: Offset) {
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput { swipe(from, to, 600) }
        idle()
    }

    private fun places() = clip.notes.map { it.start to it.pitch }.sortedBy { it.first }

    @Test
    fun aNoteMovedStraightUpKeepsItsPlaceInTime() {
        show(listOf(Note(2 * t + 8, 2 * t, 72)))
        drag(at(3f, 72), at(3f, 74))
        assertEquals(listOf(2 * t + 8 to 74), places())
    }

    @Test
    fun aNoteMovedSidewaysKeepsItsPitch() {
        show(listOf(Note(2 * t, 2 * t, 73)), harmony = Harmony(0, Scale.Major, lock = false))
        drag(at(2.5f, 73), at(6.5f, 73))
        assertEquals(listOf(6 * t to 73), places())
    }

    @Test
    fun control_aNoteOnTheGridMovedStraightUpStaysThere() {
        show(listOf(Note(2 * t, 2 * t, 72)))
        drag(at(3f, 72), at(3f, 74))
        assertEquals(listOf(2 * t to 74), places())
    }

    @Test
    fun control_twoChosenNotesKeepTheirPlaceInTimeAndTheirPitch() {
        val two = setOf(Note(2 * t + 8, 2 * t, 73), Note(8 * t + 8, 2 * t, 73))
        show(two.toList(), two, Harmony(0, Scale.Major, lock = false))
        drag(at(3f, 73), at(3f, 75))
        assertEquals(listOf(2 * t + 8 to 75, 8 * t + 8 to 75), places())
    }
}
