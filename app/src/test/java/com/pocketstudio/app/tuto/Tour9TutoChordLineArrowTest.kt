package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.material3.Surface
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.synth.PianoRoll
import com.pocketstudio.app.synth.PianoRollActions
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * Tour 9, T16 (the pad's step, « Accords » on): one touch writes a whole dotted chord from its bottom note, the one the
 * grid aims at. With the bottom notes in sight and the upper ones above the rows, the line still said « Touche ici »
 * and pointed up: its arrow was read off every dotted note, not off the ones a touch aims at.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h480dp-port-hdpi")
class Tour9TutoChordLineArrowTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val t = NoteClip.TICKS_PER_STEP

    @After
    fun end() = TutoHints.reset()

    private fun idle() = repeat(10) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        compose.mainClock.advanceTimeBy(100)
        compose.waitForIdle()
    }
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun node(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()

    /** The row of [pitch] drawn whole in the roll's view. */
    private fun inSight(pitch: Int): Boolean {
        val canvas = node("piano_roll")
        val view = node("roll_view").boundsInRoot
        val rowPx = canvas.size.height / (108 - 24 + 1f)
        val y = canvas.positionInRoot.y + (108 - pitch) * rowPx
        return y >= view.top - 1f && y + rowPx <= view.bottom + 1f
    }

    private fun chordsLeftAimAtTheBottomNotes(chord: List<Int>) {
        TutoHints.active = true
        TutoHints.step = "pad_do"
        val chords = listOf(0, 6, 12).flatMap { s -> chord.map { Note(s * t, 2 * t, it) } }
        compose.setContent {
            PocketStudioTheme { Surface(color = Neon.Background) { PianoRoll(NoteClip(steps = 16), emptyList(), -1, PianoRollActions(), hints = chords) } }
        }
        idle()
        compose.onNodeWithTag("chord_mode", useUnmergedTree = true).fetchSemanticsNode()
        // The user's touch on the line: the roll goes to the bottom note of the next chord.
        compose.onNodeWithTag("tuto_notes_left", useUnmergedTree = true).performClick()
        idle()
        val text = node("tuto_notes_left_text").config[SemanticsProperties.Text].joinToString()
        assertTrue("the bottom notes in sight", inSight(chord.min()))
        assertFalse("the top notes above the rows (the case under test)", inSight(chord.max()))
        assertFalse("every chord's bottom note in sight: no « Touche ici » (« $text »)", has("tuto_notes_left_go"))
        assertTrue("no arrow on the line: « $text »", listOf("↑", "↓", "→", "←").none { it in text })
    }

    @Test
    fun theBottomNotesInSightTheLineHasNoArrow() = chordsLeftAimAtTheBottomNotes(listOf(48, 60, 72))

    @Test
    @Config(fontScale = 2f)
    fun theBottomNotesInSightTheLineHasNoArrowAt200() = chordsLeftAimAtTheBottomNotes(listOf(48, 60, 72))

    @Test
    @Config(qualifiers = "w800dp-h600dp-land-mdpi")
    fun theBottomNotesInSightTheLineHasNoArrowOnTablet() = chordsLeftAimAtTheBottomNotes(listOf(48, 60, 72, 84))
}
