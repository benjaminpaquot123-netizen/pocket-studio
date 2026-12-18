package com.pocketstudio.app.synth

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.NoteClip
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot SESSION-SYNTH, P-g6: every touch on an empty cell of the grid writes a note, the first and the ones after.
 * Proof without the bench: the seat's text screens draw the grid as « dessin » (notes are drawn, not written), so its
 * later touches looked like « rien » while each one played « 1 note du synthé ».
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class SessionSynthRollTapsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun everyTapOnAnEmptyCellWritesANote() {
        var clip by mutableStateOf(NoteClip(16, emptyList()))
        compose.setContent {
            PocketStudioTheme {
                PianoRoll(clip, emptyList(), playStep = -1, actions = PianoRollActions(add = { clip = clip.add(it) }), gridHeight = 380.dp, trackName = "Lead")
            }
        }
        compose.waitForIdle()
        val grid = compose.onNodeWithTag("piano_roll", useUnmergedTree = true)
        val top = grid.fetchSemanticsNode().boundsInRoot.top
        fun rowY(pitch: Int) = compose.onNodeWithTag("roll_key_$pitch", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.center.y - top
        // Four cells, different steps and rows, touched one after the other as the tester did.
        val cells = listOf(0.05f to 72, 0.3f to 69, 0.55f to 74, 0.8f to 67)
        cells.forEachIndexed { i, (fx, pitch) ->
            val y = rowY(pitch)
            grid.performTouchInput { click(Offset(width * fx, y)) }
            compose.waitForIdle()
            assertEquals("tap ${i + 1}", i + 1, clip.notes.size)
        }
    }
}
