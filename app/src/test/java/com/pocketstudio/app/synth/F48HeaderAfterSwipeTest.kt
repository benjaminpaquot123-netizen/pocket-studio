package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * Lot F48 (CMA-37, t9-20): on « Notes », a finger drawn up (on the grid or on the keys at its left) leaves the roll's
 * header, « mes. » and its bars' chips, in sight: they did not go away for good.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class F48HeaderAfterSwipeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); compose.waitForIdle() }

    private val clip = NoteClip(16, listOf(Note(start = 0, length = 48, pitch = 60, velocity = 1f)))

    private fun show() {
        val tracks = Project().instrumentTracks.map { it.copy(notes = clip) }
        compose.setContent {
            PocketStudioTheme {
                SynthScreen(Project().synth, 4, SynthActions(), notes = NotesUi(clip, emptyList(), -1, PianoRollActions()),
                    tracks = TracksUi(tracks, selected = tracks.first().id, clear = {}, scene = "B"))
            }
        }
        idle()
        compose.onNodeWithTag("mode_notes").performClick()
        idle()
    }

    private fun assertChipsInSight(after: String) {
        val screen = compose.onRoot().getBoundsInRoot()
        val chip = compose.onNodeWithTag("roll_bar_0", useUnmergedTree = true).getBoundsInRoot()
        assertTrue("$after: the bar's chip (${chip.top}..${chip.bottom}) is on the screen (${screen.top}..${screen.bottom})",
            chip.bottom > chip.top && chip.top >= screen.top && chip.bottom <= screen.bottom)
    }

    private fun swipeUp(tag: String, x: Float) {
        repeat(3) {
            compose.onNodeWithTag(tag, useUnmergedTree = true).performTouchInput {
                val from = Offset(width * x, height * 0.45f)
                swipe(from, from + Offset(0f, -600f), 300)
            }
            idle()
        }
    }

    @Test
    fun aDragUpOnTheGridLeavesTheHeaderInSight() {
        show()
        assertChipsInSight("opened")
        swipeUp("piano_roll", 0.6f)
        assertChipsInSight("after drags up on the grid")
    }

    @Test
    fun aDragUpOnTheKeysLeavesTheHeaderInSight() {
        show()
        swipeUp("roll_keys", 0.5f)
        assertChipsInSight("after drags up on the keys")
    }
}
