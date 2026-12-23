package com.pocketstudio.app.rhythm

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.ArpMode
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Performance
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import com.pocketstudio.app.synth.PianoRoll
import com.pocketstudio.app.synth.PianoRollActions
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** Lot C18T-61 (C18-rythme-156, C18-rythme-157, C18-rythme-208): « Copier », « Coller », « Dupliquer » and « Humaniser » of the piano roll. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp-xxhdpi")
class C18t61RollTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val t = NoteClip.TICKS_PER_STEP

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); compose.waitForIdle() }
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private var shown by mutableStateOf(NoteClip())

    private fun roll(clip: NoteClip, chosen: Set<Note>) {
        shown = clip
        compose.setContent {
            PocketStudioTheme { PianoRoll(shown, emptyList(), -1, PianoRollActions(replaceClip = { next, _ -> shown = next }), initialSelection = chosen) }
        }
        idle()
    }

    /** The bar « Coller mes. N » names after « Copier » on bar 1, whose last note lasts [steps] steps from step 12. */
    private fun pasteOffered(steps: Int): String {
        val notes = listOf(Note(0, 4 * t, 60), Note(12 * t, steps * t, 64))
        roll(NoteClip(steps = 64, notes = notes), notes.toSet())
        compose.onNodeWithTag("sel_copy").performClick()
        idle()
        return compose.onNodeWithTag("sel_paste").fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.Text].joinToString { it.text }
    }

    @Test
    fun aBarWhoseLastNoteRingsOnIsPastedOnTheNextBar() {
        assertEquals("Coller mes. 2", pasteOffered(6))
    }

    @Test
    fun control_aBarIsPastedOnTheNextBar() {
        assertEquals("Coller mes. 2", pasteOffered(4))
        compose.onNodeWithTag("sel_paste").performClick()
        idle()
        assertEquals("notes in the loop", 4, shown.notes.size)
    }

    /** A chord held over two bars, copied: the paste goes after both (zoomed out once: the bar after them is near enough to be named). */
    @Test
    fun aChordHeldOverTwoBarsIsPastedAfterThem() {
        val held = listOf(60, 64).map { Note(0, 32 * t, it) }
        roll(NoteClip(steps = 64, notes = held), held.toSet())
        compose.onNodeWithTag("zoom_out").performScrollTo().performClick()
        idle()
        compose.onNodeWithTag("sel_copy").performClick()
        idle()
        val text = compose.onNodeWithTag("sel_paste").fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.Text].joinToString { it.text }
        assertEquals("Coller mes. 3", text)
    }

    /** « Humaniser » touched on an arpeggiated chord: the arpeggio plays as many notes as before. */
    @Test
    fun anArpeggioGoesOnAfterHumaniser() {
        val chord = NoteClip(notes = listOf(60, 64, 67, 72).map { Note(4 * t, 4 * t, it) }, performance = Performance(arp = ArpMode.Up))
        roll(chord, chord.notes.toSet())
        // The nudge is drawn at random, none included: several touches, each seen.
        repeat(6) {
            compose.onNodeWithText("Humaniser", substring = true, useUnmergedTree = true).performScrollTo().performClick()
            idle()
            assertEquals("arpeggio notes", chord.performance.expand(chord).size, shown.performance.expand(shown).size)
        }
    }

    /** The first of two notes duplicated in a loop of two bars, almost empty: is « Plus de place » said? */
    private fun noRoomSaid(pitch: Int): Boolean {
        val first = Note(0, 4 * t, 60)
        roll(NoteClip(steps = 32, notes = listOf(first, Note(4 * t, 8 * t, pitch))), setOf(first))
        compose.onNodeWithTag("sel_duplicate").performClick()
        idle()
        return has("paste_no_room")
    }

    @Test
    fun duplicatingOntoTheSameNoteDoesNotAskForALongerLoop() {
        assertFalse(noRoomSaid(60))
    }

    @Test
    fun control_duplicatingBesideAnotherNoteSaysNothing() {
        assertFalse(noRoomSaid(64))
    }
}
