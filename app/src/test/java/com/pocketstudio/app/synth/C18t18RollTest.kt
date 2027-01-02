package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasClickAction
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
import com.pocketstudio.model.track
import com.pocketstudio.ui.PocketStudioTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.test.onAllNodesWithTag
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** Lot C18T-18: the piano roll. The first tests come from CHERCHE-18 (eq/cherche-notes, eq/cherche-langues), the others are this lot's. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class C18t18RollTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val t = NoteClip.TICKS_PER_STEP
    private val page = ScrollState(0)
    private var clip by mutableStateOf(NoteClip(steps = 16))
    private var track by mutableStateOf<String?>(null)

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); compose.waitForIdle() }

    private fun show(notes: List<Note>, selection: Set<Note> = emptySet(), steps: Int = 16, harmony: Harmony = Harmony(), playStep: Int = -1, panel: Boolean = false) {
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
            PocketStudioTheme {
                Surface(color = Neon.Background) {
                    // The page of the app: the roll, then the scale's panel, scrolled together.
                    Column(Modifier.verticalScroll(page)) {
                        PianoRoll(clip, emptyList(), playStep, actions, initialSelection = selection, harmony = harmony, trackName = track)
                        if (panel) HarmonyPanel(harmony, clip, actions)
                    }
                }
            }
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

    /**
     * The long press menu's « Dupliquer » with no room left says so, as the bar's own « Dupliquer » does.
     * Lot P-01, R-10-boucle1 (« Boucle d'une mesure : « Dupliquer » allonge la boucle et pose la copie, comme « Coller ». »):
     * room is only missing in the longest loop.
     */
    @Test
    fun theMenusDuplicateSaysThereIsNoRoom() {
        show(listOf(Note(0, NoteClip.MAX_STEPS * t, 72)), steps = NoteClip.MAX_STEPS)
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

    /**
     * « Plus de place »: once the loop has another length, the words go.
     * Lot P-01, R-10-boucle1 (« Boucle d'une mesure : « Dupliquer » allonge la boucle et pose la copie, comme « Coller ». »):
     * room is only missing in the longest loop.
     */
    @Test
    fun plusDePlaceGoesOnceTheLoopIsLonger() {
        val n = Note((NoteClip.MAX_STEPS - 8) * t, 8 * t, 72)
        show(listOf(n), selection = setOf(n), steps = NoteClip.MAX_STEPS)
        compose.onNodeWithTag("sel_duplicate").performScrollTo().performClick()
        idle()
        assertTrue("said at first", said("Plus de place") > 0)
        clip = clip.withSteps(32)
        idle()
        assertEquals(0, said("Plus de place"))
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

    // From CHERCHE-18, eq/cherche-langues (Cherche18LanguesLectureTest).
    @Test
    fun everyButtonOfTheChosenNotesHasASpokenName() {
        val notes = listOf(Note(0, t, 60), Note(t, t, 64))
        show(notes, selection = notes.toSet(), steps = 32, harmony = Harmony(0, Scale.Major), panel = true)
        compose.onNodeWithTag("sel_up").assertExists()
        val mute = compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().map { n ->
            (n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() + n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }).joinToString(" ")
        }.filter { said -> said.isNotBlank() && said.none { it.isLetterOrDigit() } && said.trim() != "?" }
        assertEquals("buttons read as a bare symbol", emptyList<String>(), mute)
    }

    private fun click(tag: String) { compose.onNodeWithTag(tag, useUnmergedTree = true).performClick(); idle() }

    private fun clickFar(tag: String) { compose.onNodeWithTag(tag, useUnmergedTree = true).performScrollTo(); idle(); click(tag) }

    /** The whole of [tag] is on the screen, nothing of it cut by a scrolled row nor by the page. */
    private fun assertWhole(tag: String) {
        val node = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()
        val shown = node.boundsInRoot
        assertTrue("$tag is cut: $shown of ${node.size}", shown.width >= node.size.width - 1f && shown.height >= node.size.height - 1f && shown.width > 0f)
    }

    /** V1-013: « Coller » at the end of the loop makes it longer: said. */
    @Test
    fun aPasteThatMakesTheLoopLongerSaysIt() {
        show(listOf(Note(0, 2 * t, 72)))
        click("roll_bar_0")
        clickFar("sel_copy")
        assertEquals("nothing said before the paste", 0, said("allongée"))
        clickFar("sel_paste")
        assertEquals(32, clip.steps)
        assertTrue("the longer loop is not said", said("La boucle s'est allongée") > 0 && said("2 mesures") > 0)
        // The loop changed again by hand: the words are over.
        clip = clip.withSteps(48)
        idle()
        assertEquals(0, said("allongée"))
    }

    /** V1-013: a paste inside the loop says nothing. */
    @Test
    fun controlAPasteInsideTheLoopSaysNothing() {
        show(listOf(Note(0, 2 * t, 72)), steps = 32)
        click("roll_bar_0")
        clickFar("sel_copy")
        clickFar("sel_paste")
        assertEquals(32, clip.steps)
        assertEquals(2, clip.notes.size)
        assertEquals(0, said("allongée") + said("Plus de place"))
    }

    /** V1-013: the loop at its longest: « allonge la boucle » cannot be done, the words say so. */
    @Test
    fun aPastePastTheLongestLoopSaysItCannotGrow() {
        val notes = listOf(Note(224 * t, 2 * t, 72), Note(240 * t, 2 * t, 74))
        show(notes, selection = notes.toSet(), steps = 256)
        clickFar("sel_copy")
        // Two bars on the last one: left to itself, « Coller » takes bars in sight where all of it fits.
        clickFar("roll_bar_15")
        clickFar("sel_paste")
        assertTrue("nothing says the loop is at its longest", said("longueur maximale") > 0)
        assertEquals("asks for what cannot be done", 0, said("allonge la boucle"))
    }

    private fun barThree(playStep: Int) {
        // Bars 1 to 3 taken, bar 4 free, every bar in sight.
        show(listOf(Note(0, 2 * t, 72), Note(16 * t, 2 * t, 72), Note(32 * t, 2 * t, 72)), steps = 64, playStep = playStep)
        click("roll_fit")
        click("roll_bar_0")
        clickFar("sel_copy")
        click("roll_bar_2")
        assertTrue("« Coller mes. 3 » expected", said("Coller mes. 3") > 0)
        clickFar("sel_paste")
        assertEquals("pasted on bar 3, in the place of its note", listOf(0, 16 * t, 32 * t), clip.notes.map { it.start })
        assertTrue("then the bar after", said("Coller mes. 3") == 0)
    }

    /** V1-014: the bar touched is the one « Coller » names, taken or not. */
    @Test
    fun theBarTouchedIsTheOnePastedOn() = barThree(playStep = -1)

    /** V1-014: while playing too. */
    @Test
    fun theBarTouchedIsTheOnePastedOnWhilePlaying() = barThree(playStep = 2)

    /** V1-014: how to choose the bar is written under the grid while there are notes to paste. */
    @Test
    fun howToChooseTheBarIsSaid() {
        show(listOf(Note(0, 2 * t, 72)), steps = 32)
        assertEquals(0, said("Pour coller ailleurs"))
        click("roll_bar_0")
        clickFar("sel_copy")
        assertTrue(said("Pour coller ailleurs") > 0)
    }

    private fun theGridStays() {
        show(listOf(Note(0, 2 * t, 72), Note(4 * t, 2 * t, 74)))
        val grid = bounds("roll_view")
        val force = bounds("velocity_lane")
        assertTrue("« Force » in sight at first", force.height > 0f)
        click("roll_bar_0")
        assertTrue(compose.onAllNodes(hasTestTag("selection_count"), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        assertEquals("the grid moved", grid.top, bounds("roll_view").top, 0.6f)
        assertEquals("« Force » moved", force, bounds("velocity_lane"))
        clickFar("sel_copy")
        assertEquals("the grid moved after « Copier »", grid.top, bounds("roll_view").top, 0.6f)
        click("mode_draw")
        assertEquals("the grid moved with notes to paste", grid.top, bounds("roll_view").top, 0.6f)
        click("mode_select")
        assertEquals("the grid moved with « Sélectionner »", grid.top, bounds("roll_view").top, 0.6f)
    }

    /** V1-145: the selection's tools take the place of the other ones, the grid and « Force » stay. */
    @Test
    fun theGridStaysWhenTheSelectionsToolsCome() = theGridStays()

    @Test
    @Config(qualifiers = "w360dp-h740dp")
    fun theGridStaysOnASmallPhone() = theGridStays()

    @Test
    @Config(qualifiers = "w800dp-h1280dp")
    fun theGridStaysOnATablet() = theGridStays()

    /** V1-207: ▲ and ▼ touched again and again: the note moved is always whole in the grid's view. */
    @Test
    fun theNoteMovedBySemitonesStaysInSight() {
        val n = Note(0, 2 * t, 72)
        show(listOf(n), selection = setOf(n))
        fun seen(pitch: Int) {
            assertEquals(pitch, clip.notes.single().pitch)
            val view = bounds("roll_view")
            val key = bounds("roll_key_$pitch")
            assertTrue("$pitch out of sight: $key in $view", key.height > 1f && key.top >= view.top - 1f && key.bottom <= view.bottom + 1f)
        }
        clickFar("sel_up")
        seen(73)
        repeat(17) { click("sel_up") }
        seen(90)
        repeat(3) { clickFar("sel_down_octave") }
        seen(54)
    }

    /** V1-208: the notes put in the scale are lit (chosen), and the page stays where it was. */
    @Test
    fun theNotesPutInTheScaleAreLitAndThePageStays() {
        show(listOf(Note(0, 2 * t, 73), Note(4 * t, 2 * t, 72), Note(8 * t, 2 * t, 78)), harmony = Harmony(0, Scale.Major), panel = true)
        compose.onNodeWithTag("fit_to_scale").performScrollTo()
        idle()
        val before = bounds("progression_Pop").top
        val length = page.maxValue
        val at = page.value
        click("fit_to_scale")
        assertTrue(clip.notes.all { Harmony(0, Scale.Major).inScale(it.pitch) })
        assertEquals("the page changed its length", length, page.maxValue)
        assertEquals("the page moved", at, page.value)
        assertEquals("what is under the finger moved", before, bounds("progression_Pop").top, 0.6f)
        assertEquals("the two notes moved are lit", 1,
            compose.onAllNodes(hasTestTag("selection_count") and hasText("2 notes"), useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    private fun deleteIsWhole() {
        show(listOf(Note(0, 2 * t, 72), Note(4 * t, 2 * t, 74)))
        click("roll_bar_0")
        assertWhole("sel_delete")
        click("sel_delete")
        assertEquals(emptyList<Note>(), clip.notes)
    }

    /** V1-247: « Supprimer » is there whole, without scrolling the row. */
    @Test
    fun deleteIsInSightAsSoonAsANoteIsChosen() = deleteIsWhole()

    @Test
    @Config(qualifiers = "w360dp-h740dp")
    fun deleteIsInSightOnASmallPhone() = deleteIsWhole()

    /** Fresh review: « − » on a loop already whole on the screen moves nothing, and « + » later keeps the rows looked at by then. */
    @Test
    fun aZoomThatChangedNothingIsForgotten() {
        show(listOf(Note(4 * t, t, 72)))
        click("zoom_out")
        val before = bounds("roll_key_72").top
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput {
            swipe(Offset(width * 0.8f, height * 0.7f), Offset(width * 0.8f, height * 0.3f), 600)
        }
        idle()
        val moved = visibleKeys()
        assertTrue("the rows were scrolled", bounds("roll_key_72").top != before)
        click("zoom_in")
        assertEquals("the grid jumped back to other notes", moved, visibleKeys())
    }

    private fun visibleKeys() = (24..108).filter { k ->
        compose.onAllNodesWithTag("roll_key_$k", useUnmergedTree = true).fetchSemanticsNodes().any { it.boundsInRoot.height > 1f }
    }

    /** Fresh review: the bar touched on one track is not the one « Coller » proposes on another. */
    @Test
    fun theBarTouchedIsForgottenOnAnotherTrack() {
        track = "Mélodie"
        show(listOf(Note(0, 2 * t, 72), Note(32 * t, 2 * t, 72)), steps = 64)
        click("roll_bar_0")
        clickFar("sel_copy")
        // Every bar in sight: the bar « Coller » chooses alone is the first free one, not the only one shown.
        clickFar("roll_fit")
        click("roll_bar_2")
        val asked = pasteWords()
        assertTrue("bar 3 asked: $asked", asked.contains("3"))
        track = "Accords"
        idle()
        // Bar 3 has notes: left to itself, « Coller » does not choose it.
        assertTrue("still bar 3 on the other track: ${pasteWords()}", !pasteWords().contains("3"))
        // And a bar touched there counts.
        click("roll_bar_3")
        assertTrue("bar 4 asked: ${pasteWords()}", pasteWords().contains("4"))
    }

    private fun pasteWords() = compose.onNodeWithTag("sel_paste").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString { it.text }

    /** C18-notes-05 by the real button and the app's own project: up a semitone onto the neighbour, then down: the chord is whole. */
    @Test
    fun theChordIsWholeInTheProjectToo() {
        val app: android.app.Application = androidx.test.core.app.ApplicationProvider.getApplicationContext()
        java.io.File(app.filesDir, "projects").deleteRecursively()
        val vm = com.pocketstudio.app.rhythm.RhythmViewModel(app)
        val c = Note(0, t, 72, 0.8f)
        vm.replaceNoteClip(NoteClip(steps = 16, notes = listOf(c, Note(0, t, 73, 0.8f))), null)
        fun now() = vm.project.value.track(vm.selectedTrack.value).notes
        val start = now().notes
        compose.setContent {
            val project by vm.project.collectAsState()
            PocketStudioTheme {
                PianoRoll(project.track(vm.selectedTrack.value).notes, emptyList(), -1,
                    PianoRollActions(add = {}, remove = {}, change = { _, _ -> }, replaceClip = vm::replaceNoteClip, setSteps = {}), initialSelection = setOf(c))
            }
        }
        idle()
        clickFar("sel_up")
        assertEquals("one note on the other", 1, now().notes.size)
        compose.onNode(androidx.compose.ui.test.hasText("▼ ½ ton")).performScrollTo().performClick()
        idle()
        assertEquals(start.toSet(), now().notes.toSet())
    }

    /**
     * Fresh review: a copy shortened by a note of its pitch, another one lost: the missing room is still said.
     * Lot P-01, R-10-boucle1 (« Boucle d'une mesure : « Dupliquer » allonge la boucle et pose la copie, comme « Coller ». »):
     * room is only missing in the longest loop.
     */
    @Test
    fun aCopyLostBesideAShortenedOneIsSaid() {
        val bar = (NoteClip.MAX_STEPS - 16) * t
        val chosen = setOf(Note(bar + 4 * t, 4 * t, 72), Note(bar + 8 * t, 4 * t, 74))
        show(chosen.toList() + Note(bar + 14 * t, 2 * t, 72), selection = chosen, steps = NoteClip.MAX_STEPS)
        clickFar("sel_duplicate")
        assertEquals("one copy laid down, one lost", 4, clip.notes.size)
        assertTrue("nothing says why", said("Plus de place") > 0)
    }
}
