package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * Lot F48 (TUTOB-47, guard): the tutorial asks for a dotted note (« Je le fais », a touch on its line): that note is
 * framed in yellow on the grid, also when it is already in sight.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class F48TutoLitNoteTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @org.junit.Before
    fun clean() = com.pocketstudio.app.tuto.TutoHints.reset()

    @After
    fun end() = TutoHints.reset()

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); compose.waitForIdle() }

    /** The ask, then a moment (the frame goes after 2.6 s: the clock is moved by hand, not run until idle). */
    private fun ask() {
        compose.mainClock.autoAdvance = false
        TutoHints.focus++
        repeat(20) { compose.mainClock.advanceTimeBy(32); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(32)) }
    }

    @Test
    fun theNoteAskedForIsFramedWhenAlreadyInSight() {
        val t = NoteClip.TICKS_PER_STEP
        val hints = listOf(Note(0, 2 * t, 72), Note(4 * t, 2 * t, 70))
        compose.setContent {
            PocketStudioTheme { PianoRoll(NoteClip(steps = 16), emptyList(), -1, PianoRollActions(), hints = hints, trackName = "Mélodie") }
        }
        idle()
        compose.onNodeWithTag("roll_lit", useUnmergedTree = true).assertDoesNotExist()
        ask()
        compose.onNodeWithTag("roll_lit", useUnmergedTree = true).assertExists()
    }

    @Test
    fun theNoteAskedForIsFramedWhenOutOfSight() {
        val t = NoteClip.TICKS_PER_STEP
        val hints = listOf(Note(0, 2 * t, 40), Note(4 * t, 2 * t, 38))
        compose.setContent {
            PocketStudioTheme { PianoRoll(NoteClip(steps = 16), emptyList(), -1, PianoRollActions(), hints = hints, trackName = "Mélodie") }
        }
        idle()
        ask()
        compose.onNodeWithTag("roll_lit", useUnmergedTree = true).assertExists()
    }
}
