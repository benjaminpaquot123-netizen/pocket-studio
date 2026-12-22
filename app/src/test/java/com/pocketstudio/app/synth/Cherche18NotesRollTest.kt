package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Scale
import com.pocketstudio.ui.Neon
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

/** CHERCHE-18, zone « notes »: defects of the piano roll, each proven by a red test (nothing repaired here). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class Cherche18NotesRollTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val t = NoteClip.TICKS_PER_STEP
    private var clip by mutableStateOf(NoteClip(steps = 16))

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); compose.waitForIdle() }

    private fun show(notes: List<Note>, selection: Set<Note> = emptySet(), steps: Int = 16, harmony: Harmony = Harmony()) {
        clip = NoteClip(steps = steps, notes = notes).sanitized()
        val actions = PianoRollActions(
            // As the app does (RhythmViewModel).
            add = { clip = clip.add(it) },
            remove = { clip = clip.remove(it) },
            change = { old, new -> clip = clip.replace(old, if (new.start != old.start) new.copy(played = null) else new) },
            replaceClip = { c, _ -> clip = c.sanitized() },
            setSteps = { clip = clip.withSteps(it) },
        )
        compose.setContent {
            PocketStudioTheme { Surface(color = Neon.Background) { PianoRoll(clip, emptyList(), -1, actions, initialSelection = selection, harmony = harmony) } }
        }
        idle()
    }

    private fun bounds(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    /** Step [step]'s x and row [pitch]'s y, from the grid's shown part (where the injected touches count from). */
    private fun at(step: Float, pitch: Int = 72): Offset {
        val key = bounds("roll_key_$pitch")
        val grid = bounds("piano_roll")
        assertTrue("row $pitch is in sight", key.height > 0f)
        return Offset(grid.width / clip.steps * step, key.center.y - grid.top)
    }

    private fun drag(from: Float, fromPitch: Int, to: Float, toPitch: Int) {
        val (a, b) = at(from, fromPitch) to at(to, toPitch)
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput { swipe(a, b, 600) }
        idle()
    }

    private fun said(words: String) = compose.onAllNodes(hasText(words, substring = true), useUnmergedTree = true).fetchSemanticsNodes().size

    private fun writeAt64(fit: Boolean) {
        show(listOf(Note(0, t, 60), Note(4 * t, t, 72)))
        if (fit) compose.onNodeWithTag("roll_fit").performClick()
        idle()
        val where = at(8.5f, 64)
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput { down(where); advanceEventTime(60); up() }
        idle()
        assertEquals(listOf(60, 64, 72), clip.notes.map { it.pitch }.sorted())
    }

    /** Witness (green): the same touch without « Tout voir » writes on its row. */
    @Test
    fun witnessATouchWritesOnTheRowTouched() = writeAt64(fit = false)

    /** « Tout voir » on a one-bar loop changes the rows' height alone: the next touch must write on the row it lands on. */
    @Test
    fun afterToutVoirATouchWritesOnTheRowTouched() = writeAt64(fit = true)

    /** A note played a hair late, only moved up: its place in time is not the finger's business. */
    @Test
    fun aNoteDraggedUpKeepsItsTime() {
        show(listOf(Note(4 * t + 8, 2 * t, 72)))
        drag(5f, 72, 5f, 74)
        assertEquals(listOf(74 to 4 * t + 8), clip.notes.map { it.pitch to it.start })
    }

    /** Witness (green): a note on the grid dragged up keeps its time. */
    @Test
    fun witnessANoteOnTheGridDraggedUp() {
        show(listOf(Note(4 * t, 2 * t, 72)))
        drag(5f, 72, 5f, 74)
        assertEquals(listOf(74 to 4 * t), clip.notes.map { it.pitch to it.start })
    }

    /** An out-of-scale note, only moved in time, keeps its pitch (the scale is chosen, not locked). */
    @Test
    fun aNoteDraggedSidewaysKeepsItsPitch() {
        show(listOf(Note(4 * t, 2 * t, 73)), harmony = Harmony(0, Scale.Major, lock = false))
        drag(5f, 73, 9f, 73)
        assertEquals(listOf(73 to 8 * t), clip.notes.map { it.pitch to it.start })
    }

    /** Zoom + on bar 5: bar 5 is still in sight. */
    @Test
    fun zoomKeepsTheBarInSight() {
        show(listOf(Note(64 * t, t, 72)), steps = 128)
        compose.onNodeWithTag("roll_bar_4", useUnmergedTree = true).performScrollTo()
        idle()
        val view = bounds("roll_view")
        assertTrue("bar 5 shown before", bounds("roll_bar_4").width > 0f && bounds("roll_bar_4").left < view.right)
        compose.onNodeWithTag("zoom_in").performClick()
        idle()
        val after = bounds("roll_bar_4")
        assertTrue("bar 5 is out of sight after Zoom +: $after in $view", after.width > 0f && after.left < view.right)
    }

    /** « Sélectionner »: a slow pinch zooms, it does not draw a box that replaces what was chosen. */
    @Test
    fun aPinchKeepsTheSelection() {
        val chosen = setOf(Note(0, t, 72), Note(2 * t, t, 72))
        show(chosen.toList(), selection = chosen)
        assertEquals("witness: two notes chosen before the pinch", 1, said("2 notes"))
        val (a, b) = at(8f, 66) to at(12f, 66)
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput {
            down(0, a); advanceEventTime(30); down(1, b); advanceEventTime(350)
            repeat(10) { i -> updatePointerTo(0, a - Offset(6f * i, 0f)); updatePointerTo(1, b + Offset(6f * i, 0f)); move(20) }
            up(1); up(0)
        }
        idle()
        assertEquals("the pinch emptied the choice", 1, said("2 notes"))
    }

    /** The long press menu's « Dupliquer » with no room left says so, as the bar's own « Dupliquer » does. */
    @Test
    fun theMenusDuplicateSaysThereIsNoRoom() {
        show(listOf(Note(8 * t, 8 * t, 72)))
        val where = at(10f)
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput { down(where) }
        compose.mainClock.advanceTimeBy(800)
        idle()
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput { up() }
        idle()
        compose.onNodeWithTag("roll_note_duplicate", useUnmergedTree = true).performClick()
        idle()
        assertEquals("nothing copied", 1, clip.notes.size)
        assertTrue("nothing says why", said("Plus de place") > 0)
    }

    /** « Plus de place : allonge la boucle »: once the loop is longer, the words go. */
    @Test
    fun plusDePlaceGoesOnceTheLoopIsLonger() {
        val n = Note(8 * t, 8 * t, 72)
        show(listOf(n), selection = setOf(n))
        compose.onNodeWithTag("sel_duplicate").performScrollTo().performClick()
        idle()
        assertTrue("said at first", said("Plus de place") > 0)
        clip = clip.withSteps(32)
        idle()
        assertEquals(0, said("Plus de place"))
    }

    /** Another track with the same notes: what was chosen on the first one is not chosen on it. */
    @Test
    fun theSelectionStaysWithItsTrack() {
        val n = Note(0, t, 60)
        show(listOf(n, Note(4 * t, t, 62)), selection = setOf(n))
        assertEquals(1, compose.onAllNodes(hasTestTag("selection_count") and hasText("1 note"), useUnmergedTree = true).fetchSemanticsNodes().size)
        // The app shows another track in the same roll (SynthScreen gives it the other clip).
        clip = NoteClip(steps = 16, notes = listOf(n, Note(8 * t, t, 67)))
        idle()
        assertEquals("the other track's note is chosen", 0, compose.onAllNodes(hasTestTag("selection_count") and hasText("1 note"), useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    /** One note of a chord up a semitone onto its neighbour, then down again: the chord is whole. */
    @Test
    fun upThenDownASemitoneKeepsTheChord() {
        val c = Note(0, t, 72, 0.8f)
        val cis = Note(0, t, 73, 0.8f)
        val start = NoteClip(steps = 16, notes = listOf(c, cis))
        val up = com.pocketstudio.model.NoteEdits.transpose(start, setOf(c), 1)
        val down = com.pocketstudio.model.NoteEdits.transpose(up.clip, up.selection, -1)
        assertEquals("a note of the chord is gone", start.notes.size, down.clip.notes.size)
    }
}
