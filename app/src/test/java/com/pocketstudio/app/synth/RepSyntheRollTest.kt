package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.NoteEdits
import com.pocketstudio.model.Scale
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** Lot REP-SYNTHE, the piano roll: L-T8, SONS-31-SUITE, SONS-39 and the roll's part of CMA-34. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class RepSyntheRollTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val t = NoteClip.TICKS_PER_STEP
    private var clip by mutableStateOf(NoteClip(steps = 16))

    @After fun reset() = TutoHints.reset()

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); compose.waitForIdle() }

    private fun show(selection: Set<Note> = emptySet(), hints: List<Note> = emptyList(), harmony: Harmony = Harmony()) {
        val actions = PianoRollActions(
            add = { n -> clip = clip.add(n) },
            remove = { n -> clip = clip.copy(notes = clip.notes - n) },
            change = { old, new -> clip = clip.replace(old, new) },
            replaceClip = { c, _ -> clip = c.sanitized() },
            setSteps = { s -> clip = clip.copy(steps = s) },
        )
        compose.setContent {
            PocketStudioTheme {
                Surface(color = Neon.Background) {
                    PianoRoll(clip, emptyList(), -1, actions, initialSelection = selection, hints = hints, harmony = harmony)
                }
            }
        }
        idle()
    }

    private fun at(step: Float, pitch: Int): Offset {
        val key = compose.onNodeWithTag("roll_key_$pitch", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val grid = compose.onNodeWithTag("piano_roll", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        return Offset(grid.width / clip.steps * step, key.center.y - grid.top)
    }

    private fun oneChosen() = assertTrue(
        "the note left is not chosen: " + compose.onAllNodes(hasTestTag("selection_count"), useUnmergedTree = true).fetchSemanticsNodes().map { it.config[androidx.compose.ui.semantics.SemanticsProperties.Text] },
        compose.onAllNodes(hasTestTag("selection_count") and hasText("1 note"), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )

    // L-T8: a note too short on a long dotted one keeps the dots, and a touch there writes the whole note.
    @Test
    fun aShortNoteOnALongDottedOneKeepsTheDots() {
        val long = Note(0, 8 * t, 72, 0.8f)
        TutoHints.active = true
        clip = NoteClip(steps = 16, notes = listOf(long.copy(length = 2 * t)))
        show(hints = listOf(long))
        assertTrue("no line says a note is left", compose.onAllNodes(hasText("Encore 1 note", substring = true), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        val p = at(5f, 72)
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput { down(p); up() }
        idle()
        assertEquals(listOf(8 * t), clip.notes.map { it.length })
        assertTrue("the dots stay on the note written whole", compose.onAllNodes(hasText("Encore 1 note", substring = true), useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
    }

    // SONS-31-SUITE: two notes that a move makes one: the note left is still chosen.
    @Test
    fun theNoteLeftByAMoveIsStillChosen() {
        val a = Note(0, 2 * t, 72, 0.9f)
        val b = Note(4 * t, 4 * t, 72, 0.5f)
        clip = NoteClip(steps = 16, notes = listOf(a, b))
        show(selection = setOf(a))
        val from = at(0.8f, 72)
        val to = at(4.8f, 72)
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput { swipe(from, to, 600) }
        idle()
        assertEquals("the move did not make one note: ${clip.notes}", 1, clip.notes.size)
        oneChosen()
    }

    // The same with the selection's own arrows (every note chosen moves as one edit).
    @Test
    fun theNoteLeftByTheSelectionsToolIsStillChosen() {
        val a = Note(0, 2 * t, 72, 0.9f)
        val b = Note(0, 4 * t, 73, 0.5f)
        clip = NoteClip(steps = 16, notes = listOf(a, b))
        show(selection = setOf(a))
        compose.onNodeWithTag("sel_up", useUnmergedTree = true).performScrollTo().performClick()
        idle()
        assertEquals("the move did not make one note: ${clip.notes}", 1, clip.notes.size)
        oneChosen()
    }

    // « Remettre en rythme »: two notes put on the same step are one, still chosen.
    @Test
    fun theNoteLeftByPuttingInTimeIsStillChosen() {
        val late = Note(2, 2 * t, 72, 0.9f)
        val other = Note(0, 4 * t, 72, 0.5f)
        val clip = NoteClip(steps = 16, notes = listOf(other, late))
        val r = stillChosen(NoteEdits.quantize(clip, setOf(late), t), spotsOf(setOf(late)) { NoteEdits.quantize(clip.copy(notes = listOf(it)), setOf(it), t) })
        assertEquals(1, r.clip.notes.size)
        assertEquals(r.clip.notes.toSet(), r.selection)
    }

    private fun toSixteenBars() {
        show()
        compose.onNodeWithTag("loop_bars", useUnmergedTree = true).performClick()
        idle()
        compose.onNodeWithTag("loop_bars_16", useUnmergedTree = true).performClick()
        idle()
        assertEquals(256, clip.steps)
    }

    // SONS-39: from 1 to 16 bars in three touches at most.
    @Test fun sixteenBarsInTwoTouchesOnAPhone() = toSixteenBars()

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun sixteenBarsInTwoTouchesOnATablet() = toSixteenBars()

    // CMA-34: the roll's spoken notes are named as its keys are (« Mi♭ » in Do mineur, never « Ré♯ »).
    @Test
    fun theRollsNotesAreNamedInTheirKey() {
        clip = NoteClip(steps = 16, notes = listOf(Note(0, t, 63, 0.8f)))
        show(harmony = Harmony(0, Scale.Minor))
        val said = compose.onAllNodes(SemanticsMatcher("any") { true }, useUnmergedTree = true).fetchSemanticsNodes().joinToString("\n") { n ->
            n.config.joinToString { (_, v) -> if (v is List<*>) v.joinToString { (it as? androidx.compose.ui.semantics.CustomAccessibilityAction)?.label ?: it.toString() } else v.toString() }
        }
        assertTrue("Mi♭ is not said:\n$said", "Mi♭" in said)
        assertTrue("Ré♯ is still said", "Ré♯" !in said)
    }

    // The step's own rule: a sixteenth of any length counts, a longer one within half a sixteenth.
    @Test
    fun theDotsFollowTheStepsOwnRule() {
        val long = Note(0, 8 * t, 72, 0.8f)
        val short = Note(0, t, 74, 0.8f)
        assertEquals(emptyList<Note>(), dottedLeft(listOf(long, short), listOf(long.copy(length = 8 * t - t / 2), short.copy(length = t / 2))))
        assertEquals(listOf(long), dottedLeft(listOf(long, short), listOf(long.copy(length = 8 * t - t / 2 - 1), short)))
        assertEquals(listOf(long), dottedLeft(listOf(long), listOf(long.copy(pitch = 73))))
    }
}
