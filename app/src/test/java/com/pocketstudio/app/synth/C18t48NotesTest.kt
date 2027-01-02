package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.settings.KeyLayout
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scale
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestName
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** Lot C18T-48, the notes' grid and its keyboard: V1-089, V1-005, V1-016, V1-025 and C18-notes-08. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp-port-xhdpi")
class C18t48NotesTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val named = TestName()

    @After
    fun tidy() {
        SettingsStore.forgetForTests()
        TutoHints.active = false
        TutoHints.step = null
    }

    private val t = NoteClip.TICKS_PER_STEP
    private val low = Note(0, t, 60)
    private var clips by mutableStateOf(mapOf(0 to NoteClip(16, listOf(low, Note(4 * t, 2 * t, 72)))))
    private var track by mutableIntStateOf(0)
    private var hints by mutableStateOf<List<Note>>(emptyList())
    private var harmony by mutableStateOf(Harmony())
    private var undoKeys = mutableListOf<String?>()
    private val clip get() = clips.getValue(track)

    private fun put(c: NoteClip) { clips = clips + (track to c.sanitized()) }

    private val actions = PianoRollActions(
        // As the app does (RhythmViewModel).
        add = { put(clip.add(it)) },
        remove = { put(clip.remove(it)) },
        change = { old, new -> put(clip.replace(old, if (new.start != old.start) new.copy(played = null) else new)) },
        replaceClip = { c, key -> undoKeys += key; put(c) },
        setSteps = { put(clip.withSteps(it)) },
        setHarmony = { harmony = it },
    )

    private fun idle() = repeat(8) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(60)); compose.waitForIdle() }
    private fun count(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().size
    private fun said(words: String) = compose.onAllNodes(hasText(words, substring = true), useUnmergedTree = true).fetchSemanticsNodes().size
    private fun bounds(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    private fun click(tag: String) { compose.onNodeWithTag(tag).performScrollTo().performClick(); idle() }

    /** The page between the app's bars (56 dp above, 120 dp under), as SynthScreen is shown by the app. */
    private fun screen(withNotes: Boolean = true, layout: KeyLayout = KeyLayout.TwoOctaves, tracks: List<InstrumentTrack> = emptyList()) {
        SettingsStore.update(ApplicationProvider.getApplicationContext()) { it.copy(keyLayout = layout) }
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.fillMaxSize().padding(top = 56.dp, bottom = 120.dp)) {
                    SynthScreen(
                        Project().synth, 4, SynthActions(),
                        notes = NotesUi(clip, emptyList(), -1, actions, harmony, hints = hints),
                        startWithNotes = withNotes,
                        tracks = if (tracks.isEmpty()) null else TracksUi(tracks, track, select = { track = it }),
                    )
                }
            }
        }
        idle()
    }

    /** The grid alone, the track it shows given by its key as SynthScreen does. */
    private fun roll(selection: Set<Note> = emptySet()) {
        compose.setContent {
            PocketStudioTheme { Surface(color = Neon.Background) { PianoRoll(clip, emptyList(), -1, actions, initialSelection = selection, trackKey = track) } }
        }
        idle()
    }

    /** The middle of [n] in the grid's own touches. */
    private fun at(n: Note): Offset {
        val key = bounds("roll_key_${n.pitch}")
        val grid = bounds("piano_roll")
        assertTrue("witness: the row ${n.pitch} is in sight", key.height > 0f)
        return Offset(grid.width / clip.steps * ((n.start + n.length / 2f) / t), key.center.y - grid.top)
    }

    private fun touch(n: Note) {
        val where = at(n)
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput { down(where); advanceEventTime(60); up() }
        idle()
    }

    private fun holdFinger(n: Note) {
        val where = at(n)
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput { longClick(where, durationMillis = 900) }
        idle()
    }

    /** V1-089: « Je choisis un outil de la grille : il reste choisi, et toucher une note ne l'efface pas. » */
    @Test
    fun theToolChosenStaysAfterTheKeyboard() {
        screen()
        click("mode_select")
        click("mode_keyboard")
        assertEquals("witness: the keyboard is shown", 0, count("piano_roll"))
        click("mode_notes")
        compose.onNodeWithTag("mode_select").assertIsSelected()
        val n = clip.notes.last()
        touch(n)
        assertTrue("the note touched is still there", n in clip.notes)
        assertEquals("it is chosen", 1, compose.onAllNodes(hasTestTag("selection_count") and hasText("1 note"), useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    /** V1-005: « Je choisis une gamme : le clavier ne joue que ses notes, ou le verrou visible à côté dit qu'il est éteint. » */
    @Test
    @Config(qualifiers = "w392dp-h2400dp-port-xhdpi")
    fun theScaleChosenUnderTheGridSaysItsLockIsOff() {
        screen()
        compose.onNodeWithTag("scale_Minor").performScrollTo().performClick()
        idle()
        assertEquals("witness: the scale is chosen, its lock is off", Harmony(harmony.root, Scale.Minor, lock = false), harmony)
        compose.onNodeWithTag("scale_lock").assertIsDisplayed().assertIsOff()
        assertEquals("the lock says it is off", 1, said(OFF))
        val gap = bounds("scale_lock").top - bounds("scale_Minor").bottom
        assertTrue("right beside the scales: ${gap / 2} dp under", gap / 2 < 64)
        shot("off")
        compose.onNodeWithTag("scale_lock").performClick()
        idle()
        compose.onNodeWithTag("scale_lock").assertIsOn()
        assertEquals("once on, no longer said off", 0, said(OFF))
    }

    @Test
    @Config(qualifiers = "w392dp-h2400dp-port-xhdpi")
    fun theScaleChosenUnderTheKeysSaysItsLockIsOff() {
        screen(withNotes = false, layout = KeyLayout.Scale)
        click("key_scale_Minor")
        assertEquals("witness: the scale is chosen", Scale.Minor, harmony.scale)
        assertEquals("the lock beside says it is off", 1, said(OFF))
        shot("off")
        click("key_lock")
        assertTrue("one touch locks", harmony.lock)
        assertEquals(0, said(OFF))
    }

    /** V1-025: « Je garde le doigt sur une note comme le dit la visite : le réglage de sa force apparaît. » */
    @Test
    fun aLongPressOnANoteShowsItsStrength() {
        screen()
        holdFinger(clip.notes.last())
        compose.onNodeWithTag("roll_note_force").assertIsDisplayed()
        // Its name written over it: a slider alone does not say what it sets.
        compose.onNode(androidx.compose.ui.test.hasText("Force") and androidx.compose.ui.test.hasAnyAncestor(hasTestTag("roll_note_menu"))).assertIsDisplayed()
        shot("menu", last = true)
    }

    /** V1-016: « J'ouvre la grille : la force se règle sans passer sous la carte du tuto, en deux gestes au plus. » */
    @Test
    fun theStrengthIsSetInTwoGesturesWithoutScrolling() {
        screen()
        val n = clip.notes.last()
        // One: the finger held on the note. Two: a touch on its strength, in the menu's own window over every card.
        holdFinger(n)
        compose.onNodeWithTag("roll_note_force").performTouchInput { down(Offset(width * 0.25f, height / 2f)); up() }
        idle()
        val now = clip.notes.last()
        assertEquals("the same note", n.copy(velocity = now.velocity), now)
        assertTrue("softer: ${now.velocity}", now.velocity < n.velocity - 0.1f)
        assertEquals("the other note keeps its strength", low, clip.notes.first())
        // The menu stays on the note: a second touch goes on with it.
        compose.onNodeWithTag("roll_note_force").performTouchInput { down(Offset(width * 0.9f, height / 2f)); up() }
        idle()
        assertTrue("louder again: ${clip.notes.last().velocity}", clip.notes.last().velocity > 0.8f)
        assertEquals("one undo for the whole setting", 1, undoKeys.distinct().size)
        assertTrue("an undo of its own", undoKeys.first() != null)
    }

    /** From the lot's review: a first note held stays chosen; the menu of the next one sets that one alone. */
    @Test
    fun theStrengthOfASecondNoteHeldLeavesTheFirstOne() {
        val first = Note(0, 2 * t, 74)
        clips = mapOf(0 to NoteClip(16, listOf(first, Note(6 * t, 2 * t, 72))))
        screen()
        holdFinger(first)
        compose.onNodeWithTag("roll_note_menu").assertIsDisplayed()
        androidx.test.espresso.Espresso.pressBack()
        idle()
        assertEquals("witness: the menu is closed", 0, count("roll_note_menu"))
        val second = clip.notes.last()
        holdFinger(second)
        compose.onNodeWithTag("roll_note_force").performTouchInput { down(Offset(width * 0.25f, height / 2f)); up() }
        idle()
        assertTrue("witness: the note held is softer", clip.notes.last().velocity < second.velocity - 0.1f)
        assertEquals("the first one keeps its strength", first, clip.notes.first())
    }

    /** From the lot's review: the tool kept over « Clavier » must not swallow the notes a tutorial's step asks for. */
    @Test
    fun aStepWithDottedNotesBeginsWithThePencil() {
        screen()
        click("mode_select")
        click("mode_keyboard")
        val asked = Note(8 * t, 2 * t, 74)
        TutoHints.active = true
        TutoHints.step = "c18t48"
        hints = listOf(asked)
        idle()
        click("mode_notes")
        touch(asked)
        assertTrue("the dotted note is written: ${clip.notes}", clip.notes.any { it.start == asked.start && it.pitch == asked.pitch })
        // Chosen again during the step, the tool is the user's.
        click("mode_select")
        compose.onNodeWithTag("mode_select").assertIsSelected()
    }

    /** C18-notes-08: « en changeant de piste, rien n'est choisi. » (from CHERCHE-18, the other track given by its key). */
    @Test
    fun theSelectionStaysWithItsTrack() {
        clips = mapOf(0 to NoteClip(16, listOf(low, Note(4 * t, t, 62))), 1 to NoteClip(16, listOf(low, Note(8 * t, t, 67))))
        roll(setOf(low))
        fun one() = compose.onAllNodes(hasTestTag("selection_count") and hasText("1 note"), useUnmergedTree = true).fetchSemanticsNodes().size
        assertEquals(1, one())
        track = 1
        idle()
        assertEquals("the other track's note is chosen", 0, one())
    }

    /** The same on the screen the app shows, the track changed by its own chip. */
    @Test
    fun theSelectionStaysWithItsTrackOnTheScreen() {
        val both = Note(0, t, 72)
        clips = mapOf(1 to NoteClip(16, listOf(both, Note(4 * t, t, 74))), 2 to NoteClip(16, listOf(both, Note(8 * t, t, 74))))
        track = 1
        screen(tracks = listOf(InstrumentTrack(1, "Piano"), InstrumentTrack(2, "Orgue")))
        click("mode_select")
        touch(both)
        fun one() = compose.onAllNodes(hasTestTag("selection_count") and hasText("1 note"), useUnmergedTree = true).fetchSemanticsNodes().size
        assertEquals("witness: chosen on the first track", 1, one())
        track = 2
        idle()
        assertEquals("the other track's note is chosen", 0, one())
        compose.onNodeWithTag("mode_select").assertIsSelected()
    }

    /** The whole screen, kept only when C18T_48_SHOTS names a folder (to look at, never a reference). */
    private fun shot(name: String, last: Boolean = false) {
        val dir = System.getenv("C18T_48_SHOTS") ?: return
        val to = "$dir/${named.methodName}-$name.png"
        // A menu is a window of its own: the whole screen then.
        if (last) com.github.takahirom.roborazzi.captureScreenRoboImage(to, com.github.takahirom.roborazzi.RoborazziOptions(
            taskType = com.github.takahirom.roborazzi.RoborazziTaskType.Record, captureType = com.github.takahirom.roborazzi.RoborazziOptions.CaptureType.Screenshot(),
        )) else compose.onAllNodes(isRoot())[0].captureToImage().asAndroidBitmap().let { b ->
            java.io.File(to).outputStream().use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    private companion object {
        const val OFF = "Verrou éteint"
    }
}
