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
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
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
 * Lot L03 (note grid):
 * - SONS-44: 5 notes pasted with the roll standing still are 5 more notes; a paste that would take the place of
 *   notes says so before the touch.
 * - SONS-37: In time, Legato, Humanize and Paste have a help that says what they do, beside them.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class L03RollTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val t = NoteClip.TICKS_PER_STEP

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); compose.waitForIdle() }

    private var clip by mutableStateOf(NoteClip(steps = 16))
    private val actions = PianoRollActions(
        add = { n -> clip = clip.copy(notes = clip.notes + n) },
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

    @Test
    fun fiveNotesPastedStandingStillAreFiveMoreNoneLost() {
        val five = (0 until 5).map { Note(it * 2 * t, t, 72 + it) }
        clip = NoteClip(steps = 16, notes = five)
        // The roll standing still, its only bar in sight holds the five notes copied.
        show(board = NoteClipboard(five, bars = 1, fromBar = 0), selection = setOf(five.first()))
        compose.onNodeWithTag("sel_paste").performClick()
        idle()
        assertEquals("5 notes pasted, 5 more: ${clip.notes}", 10, clip.notes.size)
        assertTrue("a note was lost", clip.notes.containsAll(five))
    }

    @Test
    fun aPasteThatTakesThePlaceOfNotesSaysSoBeforeTheTouch() {
        val one = listOf(Note(0, 4 * t, 60), Note(4 * t, 4 * t, 62))
        // Bar 1, the only one in sight, holds notes of the same pitches, shifted: the paste there takes their place.
        val there = listOf(Note(t, 4 * t, 60), Note(5 * t, 4 * t, 62))
        clip = NoteClip(steps = 16, notes = there)
        show(board = NoteClipboard(one, bars = 1, fromBar = 3), selection = setOf(there.first()))
        val said = compose.onAllNodesWithTag("paste_replaces", useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("the paste on bar 1 takes the place of 2 notes, unsaid", said.isNotEmpty())
        for (w in listOf("remplace 2 notes", "mes. 1")) {
            val found = compose.onAllNodesWithText(w, substring = true, useUnmergedTree = true).fetchSemanticsNodes()
            assertTrue("the paste does not say « $w »", found.isNotEmpty())
        }
    }

    private fun helpSays(vararg words: String) {
        compose.onNodeWithTag("help_Outils des notes", useUnmergedTree = true).performClick()
        idle()
        for (w in words) {
            val found = compose.onAllNodesWithText(w, substring = true, useUnmergedTree = true).fetchSemanticsNodes()
            // The button's own label counts too: the help must say it a second time.
            assertTrue("the tools help does not explain « $w »", found.size >= 2)
        }
    }

    @Test
    fun theToolRowHasAHelpThatSaysWhatInTimeDoes() {
        clip = NoteClip(steps = 16, notes = listOf(Note(0, t, 60)))
        show()
        helpSays("En rythme 50 %")
    }

    @Test
    fun theSelectionToolsHaveAHelpThatSaysWhatLegatoHumanizeAndPasteDo() {
        val n = Note(0, t, 60)
        clip = NoteClip(steps = 16, notes = listOf(n))
        show(board = NoteClipboard(listOf(n), bars = 1, fromBar = 0), selection = setOf(n))
        helpSays("Legato", "Humaniser", "Coller mes.")
    }
}
