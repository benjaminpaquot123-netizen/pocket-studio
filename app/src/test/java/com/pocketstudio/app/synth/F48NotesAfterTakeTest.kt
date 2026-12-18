package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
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
 * Lot F48 (SONS-53): a take played low (or high) on the keys, then « Notes » opened: the grid opens on the melody
 * recorded, not on Do4-Do5 with the notes out of sight.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class F48NotesAfterTakeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); compose.waitForIdle() }

    private fun take(vararg pitches: Int) = NoteClip(
        steps = 16,
        notes = pitches.mapIndexed { i, p -> Note(i * 2 * NoteClip.TICKS_PER_STEP, NoteClip.TICKS_PER_STEP, p) },
    )

    private fun assertInSight(clip: NoteClip) {
        compose.setContent { PocketStudioTheme { PianoRoll(clip, emptyList(), -1, PianoRollActions()) } }
        idle()
        val view = compose.onNodeWithTag("roll_view", useUnmergedTree = true).getBoundsInRoot()
        for (p in clip.notes.map { it.pitch }.distinct()) {
            val row = compose.onNodeWithTag("roll_key_$p", useUnmergedTree = true).getBoundsInRoot()
            assertTrue("the row of $p (${row.top}..${row.bottom}) is in the grid's sight (${view.top}..${view.bottom})",
                row.top >= view.top && row.bottom <= view.bottom)
        }
    }

    @Test
    fun aLowTakeIsInSightWhenNotesOpens() = assertInSight(take(43, 45, 47, 48, 50))

    @Test
    fun aHighTakeIsInSightWhenNotesOpens() = assertInSight(take(91, 93, 95, 96))

    @Test
    fun aMelodyAroundDo4KeepsItsUsualRowsAllInSight() = assertInSight(take(60, 64, 67, 72))

    @Test
    fun aLowTakeOverAnOctaveIsAllInSight() = assertInSight(take(36, 40, 43, 48))
}
