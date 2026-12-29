package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyChild
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.pinch
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.learn.LocalSpots
import com.pocketstudio.app.learn.SpotRegistry
import com.pocketstudio.app.settings.KeyLayout
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scale
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.percent
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import com.pocketstudio.model.NoteEdits
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** Lot REP-RESTES-NOTES, the notes' grid: one test (or more) per sentence of its sheet. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class RepRestesNotesRollTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun fresh() = TutoHints.reset()

    @After
    fun tidy() {
        SettingsStore.forgetForTests()
        TutoHints.reset()
    }

    private val t = NoteClip.TICKS_PER_STEP
    private var clip by mutableStateOf(NoteClip(16))
    private var harmony by mutableStateOf(Harmony())
    private var hints by mutableStateOf<List<Note>>(emptyList())
    private var underPage by mutableStateOf(120)
    private var away by mutableStateOf(false)
    private var track by mutableStateOf<String?>(null)
    private var trackKey by mutableStateOf<Any?>(null)
    private val density get() = compose.density.density

    private val actions = PianoRollActions(
        // As the app does (RhythmViewModel).
        add = { clip = clip.add(it) },
        remove = { clip = clip.remove(it) },
        change = { old, new -> clip = clip.replace(old, if (new.start != old.start) new.copy(played = null) else new) },
        replaceClip = { c, _ -> clip = c.sanitized() },
        setSteps = { clip = clip.withSteps(it) },
        setHarmony = { harmony = it },
        clear = { clip = clip.cleared() },
        addChord = { start, length, pitch -> clip = listOf(0, 4, 7).fold(clip) { c, up -> c.add(Note(start, length, pitch + up)) } },
    )

    private fun idle() = repeat(8) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(60)); compose.mainClock.advanceTimeBy(120); compose.waitForIdle() }
    private fun count(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().size
    private fun node(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()
    private fun bounds(tag: String) = node(tag).boundsInRoot
    private fun click(tag: String) { compose.onNodeWithTag(tag).performScrollTo().performClick(); idle() }

    /** Every word on the screen, joined. */
    private fun words(): String = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().joinToString(" | ") { root ->
        val out = ArrayList<String>()
        fun walk(n: androidx.compose.ui.semantics.SemanticsNode) {
            n.config.getOrNull(SemanticsProperties.Text)?.forEach { out += it.text }
            n.children.forEach(::walk)
        }
        walk(root)
        out.joinToString(" | ")
    }

    private fun shot(name: String) {
        val dir = System.getenv("PS_SHOTS") ?: return
        val file = java.io.File(dir, "restes-notes-$name.png").apply { parentFile?.mkdirs() }
        file.outputStream().use { compose.onAllNodes(isRoot())[0].captureToImage().asAndroidBitmap().compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** The page between the app's bars (56 dp above, 120 dp under), as SynthScreen is shown by the app. */
    private fun screen(spots: SpotRegistry? = null) {
        SettingsStore.update(ApplicationProvider.getApplicationContext()) { it.copy(keyLayout = KeyLayout.TwoOctaves) }
        compose.setContent {
            PocketStudioTheme {
                val pages = rememberSaveableStateHolder()
                CompositionLocalProvider(LocalSpots provides spots) {
                    if (!away) pages.SaveableStateProvider("synth") {
                        Column(Modifier.fillMaxSize().padding(top = 56.dp, bottom = underPage.dp)) {
                            SynthScreen(Project().synth, 4, SynthActions(), notes = NotesUi(clip, emptyList(), -1, actions, harmony, hints = hints, trackName = track), startWithNotes = true)
                        }
                    }
                }
            }
        }
        idle()
    }

    /** The grid and the scale's panel, scrolled together as in the app. */
    private fun roll(selection: Set<Note> = emptySet(), panel: Boolean = false) {
        compose.setContent {
            PocketStudioTheme {
                Surface(color = Neon.Background) {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        PianoRoll(clip, emptyList(), -1, actions, initialSelection = selection, harmony = harmony, hints = hints, trackName = track, trackKey = trackKey)
                        if (panel) HarmonyPanel(harmony, clip, actions)
                    }
                }
            }
        }
        idle()
    }

    private fun assertRowsInSight(pitches: List<Int>, floor: Float = Float.MAX_VALUE) {
        val view = bounds("roll_view")
        val bottom = minOf(view.bottom, floor)
        for (p in pitches) {
            val key = node("roll_key_$p")
            val top = key.positionInRoot.y
            assertTrue("row $p: $top..${top + key.size.height} in ${view.top}..$bottom", top >= view.top - 1f && top + key.size.height <= bottom + 1f)
        }
    }

    private fun assertTranslated(words: String) {
        val missing = Lang.entries.filter { it != Lang.FR && I18n.table(it)[words].isNullOrBlank() }
        assertTrue("« $words » not translated in $missing", missing.isEmpty())
    }

    /** Where the grid draws [step] (its middle) on the row of [pitch]. */
    private fun at(step: Float, pitch: Int): Offset {
        val key = bounds("roll_key_$pitch")
        val grid = bounds("piano_roll")
        assertTrue("witness: the row $pitch is in sight", key.height > 0f)
        return Offset(grid.width / clip.steps * step, key.center.y - grid.top)
    }

    private fun touch(step: Float, pitch: Int) {
        val where = at(step, pitch)
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput { down(where); advanceEventTime(60); up() }
        idle()
    }

    private fun hold(step: Float, pitch: Int) {
        val where = at(step, pitch)
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput { longClick(where, durationMillis = 900) }
        idle()
    }

    private fun clickWords(words: String) { compose.onNodeWithText(words).performScrollTo().performClick(); idle() }

    /** The words said over the grid (null: none). */
    private fun said(): String? = if (count("paste_no_room") == 0) null else node("paste_no_room").config[SemanticsProperties.Text].joinToString { it.text }

    private val cMajor = Harmony(root = 0, scale = Scale.Major, lock = true)

    /** S-61-1: « Je colle une mesure sur la suivante : une note tenue de la première qui déborde reste entière. » */
    @Test
    fun aNoteHeldFromTheBarBeforeStaysWhole() {
        val held = Note(12 * t, 8 * t, 60)
        val bar = 16 * t
        clip = NoteClip(32, listOf(Note(0, 2 * t, 60), held, Note(bar + 2 * t, 2 * t, 60)))
        val board = NoteEdits.toClipboard(setOf(clip.notes.first()), bar)!!
        val r = pasteReplacing(clip, board, 1, bar)
        assertTrue("the held note is whole: ${r.clip.notes}", held in r.clip.notes)
        assertTrue("the copy is there: ${r.clip.notes}", r.clip.notes.any { it.start == bar && it.pitch == 60 })
    }

    /** p01a-D1: « Gamme verrouillée, je touche une case hors gamme : la note se pose là où je touche, ou l'appli me dit où elle l'a mise et pourquoi. » */
    @Test
    fun aTouchOutOfTheScaleSaysWhereTheNoteWent() {
        harmony = cMajor
        roll()
        touch(2.5f, 73)
        val put = clip.notes.single().pitch
        assertTrue("witness: the scale moved the note", put != 73)
        shot("hors-gamme")
        val words = said()
        assertTrue("said: $words", words != null && words.contains(keyedName(73, false, harmony)) && words.contains(keyedName(put, false, harmony)))
        touch(6.5f, 72)
        assertEquals("a note of the scale: nothing to say", null, said())
    }

    /** S-18-2: the end of a note goes step by step too. */
    @Test
    fun farOutTheEndOfANoteGoesByOneStep() {
        clip = NoteClip(128, listOf(Note(32 * t, 24 * t, 72)))
        roll()
        repeat(8) { if (compose.onNodeWithTag("zoom_out").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Disabled) == null) click("zoom_out") }
        val stepPx = bounds("piano_roll").width / clip.steps
        val from = at(55.5f, 72)
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput {
            down(from)
            for (i in 1..12) moveTo(from + Offset(stepPx * i / 12, 0f), 30)
            up()
        }
        idle()
        assertEquals(listOf(32 to 25), clip.notes.map { it.start / t to it.length / t })
    }

    /** The same for a note drawn, and with « Accords ». */
    @Test
    fun aNoteDrawnOrAChordOutOfTheScaleSaysItToo() {
        harmony = cMajor
        roll()
        val (a, b) = at(2.5f, 73) to at(7.5f, 73)
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput { swipe(a, b, 600) }
        idle()
        assertEquals("witness: one note drawn", 1, clip.notes.size)
        assertTrue("a note drawn: ${said()}", said() != null)
        click("chord_mode")
        touch(10.5f, 73)
        assertEquals("witness: a chord", 4, clip.notes.size)
        assertTrue("a chord: ${said()}", said() != null)
    }

    /**
     * p01a-D2: « « Effacer » ne vide pas toutes mes notes sans que je le sache : une question, ou un message avec « Annuler » bien visible. »
     * The app says it already, over its top bar (T17-39, RepT17AnnulerRougesTest): the grid does not say it a second time, with a
     * second « Annuler » that would write the notes into the part shown by then.
     */
    @Test
    fun effacerIsNotSaidTwice() {
        clip = NoteClip(16, listOf(Note(0, 2 * t, 72), Note(4 * t, 2 * t, 74)))
        roll()
        clickWords("Effacer")
        assertEquals("witness: cleared", 0, clip.notes.size)
        assertEquals(null, said())
    }

    /** p01a-D1: a touch that writes nothing new (the note is there already) is answered at once, never at a later change. */
    @Test
    fun theScalesWordsNeverComeLate() {
        harmony = cMajor
        roll()
        touch(2.5f, 73)
        val put = clip.notes.single()
        clip = NoteClip(16, listOf(put.copy(length = 4 * t)))
        idle()
        assertEquals("witness: the first words are over", null, said())
        touch(put.start / t + 0.5f, 73)
        assertEquals("witness: nothing new", 1, clip.notes.size)
        assertTrue("said at once: ${said()}", said() != null)
        clip = clip.add(Note(12 * t, 2 * t, 72))
        idle()
        assertEquals("another change: nothing about the touch before", null, said())
    }

    /** p01a-D3: « « Dupliquer » sur une mesure déjà remplie : la copie ne s'empile pas en silence. » */
    @Test
    fun dupliquerOnAFilledBarSaysIt() {
        val first = Note(0, 4 * t, 72)
        clip = NoteClip(32, listOf(first, Note(16 * t, 4 * t, 76)))
        roll()
        click("roll_bar_0")
        click("sel_duplicate")
        assertEquals("witness: the copy is there", 3, clip.notes.size)
        shot("dupliquer")
        assertTrue("said: ${said()}", said() != null)
        compose.onNodeWithTag("said_undo").performClick()
        idle()
        assertEquals(2, clip.notes.size)
    }

    /** p01a-D3: bars 2 and 3 of a full loop copied: the loop grows AND the copy joins the notes of bar 4: both are said, « Annuler » gives all back. */
    @Test
    fun aCopyThatMakesTheLoopLongerAndLandsOnNotesSaysBoth() {
        val notes = (0..3).map { Note(it * 16 * t, 4 * t, 72 + it) }
        clip = NoteClip(64, notes)
        roll(setOf(notes[1], notes[2]))
        click("sel_duplicate")
        shot("dupliquer-allonge")
        assertEquals("witness: the loop", 80, clip.steps)
        assertEquals("witness: the copy is there", 6, clip.notes.size)
        assertTrue("the notes under it: ${said()}", "Il y avait déjà des notes ici" in said().orEmpty())
        assertTrue("the loop: ${said()}", "La boucle s'est allongée" in said().orEmpty())
        compose.onNodeWithTag("said_undo").performClick()
        idle()
        assertEquals("the loop is back", 64, clip.steps)
        assertEquals("the notes are back", notes, clip.notes)
    }

    /** p01a-D3: the same with notes played on the keys (their place as played follows the loop's length), and onto notes a shorter loop had hidden. */
    @Test
    fun playedNotesAndHiddenOnesCountWhenTheLoopGrows() {
        val notes = (0..3).map { Note(it * 16 * t, 4 * t, 72 + it, played = if (it == 1) 64 * t - 5 else it * 16 * t + 3) }
        clip = NoteClip(64, notes).sanitized()
        roll(clip.notes.filter { it.pitch in 73..74 }.toSet())
        click("sel_duplicate")
        assertEquals("witness: the loop", 80, clip.steps)
        assertTrue("played: ${said()}", "Il y avait déjà des notes ici" in said().orEmpty())
        val phrase = listOf(Note(0, 4 * t, 72), Note(8 * t, 4 * t, 74))
        clip = NoteClip(16, phrase, hidden = listOf(Note(20 * t, 4 * t, 79)))
        trackKey = 2
        idle()
        click("roll_bar_0")
        click("sel_duplicate")
        assertEquals("witness: the hidden note is back", 5, clip.notes.size)
        assertTrue("hidden: ${said()}", "Il y avait déjà des notes ici" in said().orEmpty())
    }

    /** p01a-D3: « Dupliquer » pressed twice: the second copy lands on filled bar 3 and says it as the first did; a bar's number, or the notes chosen. */
    @Test
    fun dupliquerTwiceOnFilledBarsSaysItTwice() {
        fun bars(first: Int) = (0..2).flatMap { listOf(Note(it * 16 * t, 4 * t, first + it), Note((it * 16 + 8) * t, 4 * t, first + 4 + it)) }
        clip = NoteClip(64, bars(60))
        roll()
        click("roll_bar_0")
        click("sel_duplicate")
        assertTrue("bar, once: ${said()}", said() != null)
        compose.onNodeWithTag("said_undo").performClick()
        idle()
        assertEquals(null, said())
        click("sel_duplicate")
        click("sel_duplicate")
        assertEquals("witness: two copies", 10, clip.notes.size)
        assertEquals("witness: the second one in bar 3", 4, clip.notes.count { it.start / t in 32..47 })
        val before = clip.notes
        assertTrue("bar, twice: ${said()}", "Il y avait déjà des notes ici" in said().orEmpty())
        compose.onNodeWithTag("said_undo").performClick()
        idle()
        assertEquals("only the second one is undone", before.size - 2, clip.notes.size)
    }

    /** p01a-D3: the same with the notes chosen one by one or in a frame. */
    @Test
    fun aPassageDuplicatedTwiceOntoNotesSaysItTwice() {
        // Two notes over a quarter of a bar: the copies go on by the passage's own length.
        val passage = listOf(Note(0, 2 * t, 60), Note(2 * t, 2 * t, 62))
        clip = NoteClip(16, passage + Note(5 * t, t, 70) + Note(9 * t, t, 71))
        roll(passage.toSet())
        click("sel_duplicate")
        assertTrue("once: ${said()}", said() != null)
        click("sel_duplicate")
        assertEquals("witness: two copies", 8, clip.notes.size)
        assertTrue("twice: ${said()}", "Il y avait déjà des notes ici" in said().orEmpty())
    }

    /** p01a-D3: every note of a bar chosen in a frame is that bar, its silences too; a bar copied onto the same notes adds nothing: not said. */
    @Test
    fun aBarChosenInAFrameIsAWholeBarAndTheSameNotesAreNotSaid() {
        val bar = listOf(Note(0, 4 * t, 60), Note(8 * t, 4 * t, 62))
        clip = NoteClip(48, bar + Note(29 * t, 2 * t, 70) + Note(45 * t, 2 * t, 71))
        roll(bar.toSet())
        click("sel_duplicate")
        assertEquals("witness: the copy is there", 6, clip.notes.size)
        assertTrue("in its silence: ${said()}", "Il y avait déjà des notes ici" in said().orEmpty())
        click("sel_duplicate")
        assertEquals("witness: the second copy is there", 8, clip.notes.size)
        assertTrue("and again: ${said()}", "Il y avait déjà des notes ici" in said().orEmpty())
        clip = NoteClip(32, bar + bar.map { it.copy(start = it.start + 16 * t) })
        trackKey = 2
        idle()
        click("roll_bar_0")
        click("sel_duplicate")
        assertEquals("witness: nothing added", 4, clip.notes.size)
        assertEquals(null, said())
    }

    /** p01a-D3: « Annuler » beside the words takes the copy back, not the arpeggio set since. */
    @Test
    fun annulerOfTheCopyKeepsTheArpeggioSetSince() {
        clip = NoteClip(32, listOf(Note(0, 4 * t, 72), Note(16 * t, 4 * t, 76)))
        roll()
        click("roll_bar_0")
        click("sel_duplicate")
        val set = clip.performance.copy(strum = 6)
        clip = clip.copy(performance = set)
        idle()
        compose.onNodeWithTag("said_undo").performClick()
        idle()
        assertEquals(2, clip.notes.size)
        assertEquals(set, clip.performance)
    }

    /** p01a-D3: the same at the longest loop: what found no place is said, and the notes under the copy too. */
    @Test
    fun aCopyCutByTheLongestLoopThatLandsOnNotesSaysBoth() {
        val notes = (13..15).map { Note(it * 16 * t, 4 * t, 60 + it) }
        clip = NoteClip(NoteClip.MAX_STEPS, notes)
        roll(setOf(notes[0], notes[1]))
        click("sel_duplicate")
        assertEquals("witness: one of two found a place", 4, clip.notes.size)
        assertTrue("the notes under it: ${said()}", "Il y avait déjà des notes ici" in said().orEmpty())
        assertTrue("no room: ${said()}", "Plus de place" in said().orEmpty())
        compose.onNodeWithTag("said_undo").performClick()
        idle()
        assertEquals("the notes are back", notes, clip.notes)
    }

    /** D3: a copy in an empty place has nothing to say. */
    @Test
    fun dupliquerInAnEmptyPlaceSaysNothing() {
        clip = NoteClip(32, listOf(Note(0, 4 * t, 72)))
        roll()
        click("roll_bar_0")
        click("sel_duplicate")
        assertEquals("witness: the copy is there", 2, clip.notes.size)
        assertEquals(null, said())
    }

    /** p01a-D3: several notes copied onto others say it, whatever lies between them; one note alone does not (C18T-61). */
    @Test
    fun severalNotesCopiedOntoOthersAreSaid() {
        val bar = 16 * t
        val passage = listOf(Note(0, 4 * t, 60), Note(4 * t, 4 * t, 62))
        val after = Note(8 * t, 4 * t, 72)
        fun onto(ticks: Int, vararg others: Note, chosen: List<Note> = passage) =
            landsOnOthers(NoteClip(64, chosen + others), chosen.toSet(), chosen.map { it.copy(start = it.start + ticks) }.toSet(), bar)
        assertTrue("a passage", onto(8 * t, after))
        assertTrue("a voice among others", onto(8 * t, after, Note(2 * t, 2 * t, 72)))
        assertEquals("an empty place", false, onto(8 * t))
        // A long note begun before the place still sounds there, held over the notes copied or not.
        assertTrue("onto a held note", onto(9 * t, Note(8 * t, 6 * t, 72)))
        assertTrue("one note held under both", onto(8 * t, Note(0, 32 * t, 48), chosen = passage.map { it.copy(start = it.start + 2 * t) }))
        // Copied by bars: the silences of those bars count; the part of a bar before a passage across the line does not.
        assertTrue("in the bar's silence", onto(bar, Note(29 * t, 2 * t, 70)))
        val across = passage.map { it.copy(start = it.start + 12 * t) }
        assertEquals("before a passage across the bar line", false, onto(bar, Note(22 * t, 2 * t, 70), chosen = across))
        assertTrue("a held note chosen with the bar", onto(2 * bar, Note(2 * t, 2 * t, 72), Note(40 * t, 2 * t, 76), chosen = listOf(Note(0, 20 * t, 48), Note(20 * t, 2 * t, 62))))
    }

    /** p01a-D3: a held note that fills the next bar is there already, even begun under the notes copied; and « Annuler » gives it back whole. */
    @Test
    fun aHeldNoteThatFillsTheNextBarIsSaid() {
        val held = Note(20 * t, 28 * t, 60)
        clip = NoteClip(64, listOf(Note(0, 4 * t, 60), Note(8 * t, 4 * t, 64), held))
        roll()
        click("roll_bar_0")
        click("sel_duplicate")
        assertTrue("the first copy: ${said()}", "Il y avait déjà des notes ici" in said().orEmpty())
        val before = clip.notes
        click("sel_duplicate")
        assertTrue("the second copy: ${said()}", "Il y avait déjà des notes ici" in said().orEmpty())
        compose.onNodeWithTag("said_undo").performClick()
        idle()
        assertEquals("the held note is whole again", before, clip.notes)
    }

    /** p01a-D3: a copy the notes already there cut short is said too. */
    @Test
    fun aCopyCutShortByTheNotesThereIsSaid() {
        clip = NoteClip(64, listOf(Note(0, 32 * t, 60), Note(0, 32 * t, 64)) + listOf(60, 64, 67).map { Note(48 * t, 4 * t, it) })
        roll()
        click("roll_bar_0")
        click("sel_duplicate")
        assertEquals("witness: cut at the filled bar", listOf(48 * t, 48 * t), clip.notes.filter { it.start == 32 * t }.map { it.end })
        assertTrue("said: ${said()}", "Il y avait déjà des notes ici" in said().orEmpty())
    }

    /** p01a-D3: a copy changed (an octave up) and copied again onto the next filled bar says it as well. */
    @Test
    fun aCopyChangedThenCopiedAgainSaysIt() {
        val notes = (0..2).flatMap { listOf(Note(it * 16 * t, 4 * t, 60 + 3 * it), Note((it * 16 + 8) * t, 4 * t, 64 + 3 * it)) }
        clip = NoteClip(64, notes)
        roll()
        click("roll_bar_0")
        click("sel_duplicate")
        click("sel_up")
        assertEquals("witness: moved up", null, said())
        click("sel_duplicate")
        assertEquals("witness: two copies", 10, clip.notes.size)
        assertTrue("said: ${said()}", "Il y avait déjà des notes ici" in said().orEmpty())
    }

    /** p01a-D3: a bar whose last note runs into the next one is copied onto that one's notes: said; into an empty bar: not. */
    @Test
    fun aBarThatRunsOverTheNextOneSaysIt() {
        val bar = 16 * t
        val long = Note(12 * t, 8 * t, 72)
        fun said(vararg others: Note) = landsOnOthers(NoteClip(48, listOf(long) + others), setOf(long), setOf(long.copy(start = 28 * t)), bar)
        assertTrue("begun under the long note", said(Note(18 * t, 2 * t, 76)))
        assertEquals("nothing there", false, said())
        assertEquals("a note further than the copy's end", false, said(Note(40 * t, 2 * t, 76)))
        assertTrue("a note under the copy's end", said(Note(34 * t, 2 * t, 76)))
    }

    /** p01a-D1: from an empty track to another empty one, the first touch out of the scale is answered as well. */
    @Test
    fun theFirstTouchOnAnotherEmptyTrackIsAnswered() {
        harmony = cMajor
        trackKey = 1
        roll()
        trackKey = 2
        idle()
        touch(2.5f, 73)
        assertEquals("witness: written", 1, clip.notes.size)
        assertTrue("said: ${said()}", said() != null)
    }

    /** p01a-D5: « Pendant le chapitre 5 du tuto, je touche à côté de la case demandée : j'ai une réponse. » */
    @Test
    fun aTouchBesideTheDottedChordsIsAnswered() {
        hints = listOf(Note(0, 4 * t, 72), Note(0, 4 * t, 76), Note(0, 4 * t, 79))
        TutoHints.active = true
        TutoHints.step = "a"
        roll()
        if (compose.onNodeWithTag("chord_mode").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Selected) != true) click("chord_mode")
        val before = bounds("piano_roll")
        touch(10.5f, 74)
        assertEquals("no stray note (SONS-29)", 0, clip.notes.size)
        shot("a-cote")
        assertTrue("said: ${said()}", said() != null)
        assertEquals("the grid does not move under the finger", before, bounds("piano_roll"))
        touch(1.5f, 72)
        assertEquals("witness: the dotted chord is written", 3, clip.notes.size)
        assertEquals("the words are over", null, said())
    }

    /** p01a-D5: a note already written, far from the dotted ones, answers too. */
    @Test
    fun aTouchOnAWrittenNoteBesideTheDottedOnesIsAnswered() {
        hints = listOf(Note(0, 4 * t, 72), Note(0, 4 * t, 76))
        clip = NoteClip(16, listOf(Note(10 * t, 2 * t, 74)))
        TutoHints.active = true
        TutoHints.step = "a"
        roll()
        touch(11f, 74)
        assertEquals("the note stays", 1, clip.notes.size)
        assertTrue("said: ${said()}", said() != null)
    }

    /** S-18-2, up and down: rows thinner than the finger's reach: the note goes by one or two rows as well. */
    @Test
    @Config(qualifiers = "w411dp-h910dp-port-xhdpi") // the thinnest row is a whole number of pixels
    fun farOutANoteGoesUpByOneOrTwoRows() {
        clip = NoteClip(16, listOf(Note(4 * t, 8 * t, 72)))
        roll()
        repeat(4) {
            compose.onNodeWithTag("roll_view", useUnmergedTree = true).performTouchInput {
                val x = width / 2f
                pinch(Offset(x, height * 0.1f), Offset(x, height * 0.4f), Offset(x, height * 0.9f), Offset(x, height * 0.6f), 300)
            }
            idle()
        }
        // The rows pinched thinner, nothing else changed: a touch is still read on the row under the finger.
        touch(2.5f, 79)
        assertEquals(listOf(72, 79), clip.notes.map { it.pitch }.sorted())
        for (rows in 1..2) {
            clip = NoteClip(16, listOf(Note(4 * t, 8 * t, 72)))
            idle()
            val rowPx = bounds("roll_key_72").height
            assertTrue("witness: a row is thinner than the finger's reach: ${rowPx / density} dp", rowPx / density < 7.5f)
            val from = at(8f, 72)
            compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput {
                down(from)
                for (i in 1..12) moveTo(from - Offset(0f, rows * rowPx * i / 12), 30)
                up()
            }
            idle()
            assertEquals("$rows row(s)", 72 + rows, clip.notes.single().pitch)
        }
    }

    /** S-18-2: « Piano roll très dézoomé : je peux glisser une note d'un ou deux pas. » */
    @Test
    fun farOutANoteDragsByOneOrTwoSteps() {
        val note = Note(32 * t, 8 * t, 72)
        for (steps in listOf(1, 2, 6)) {
            clip = NoteClip(128, listOf(note))
            if (steps == 1) { roll(); repeat(8) { if (compose.onNodeWithTag("zoom_out").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Disabled) == null) click("zoom_out") } }
            idle()
            val stepPx = bounds("piano_roll").width / clip.steps
            assertTrue("witness: a step is thinner than the finger's reach: ${stepPx / density} dp", stepPx / density < 4f)
            val from = at(35f, 72)
            compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput {
                down(from)
                // As the control seat did: from the note to where it is wanted, no further.
                for (i in 1..12) moveTo(from + Offset(steps * stepPx * i / 12, 0f), 30)
                up()
            }
            idle()
            assertEquals("$steps step(s)", 32 + steps, clip.notes.single().start / t)
        }
    }

    /** The grid as far out as it goes, [length] steps, one note at step 32; the width of a step, in pixels. */
    private fun farOut(length: Int, vararg others: Note, chosen: Boolean = false): Float {
        clip = NoteClip(length, listOf(Note(32 * t + 3, 8 * t, 72)) + others)
        roll(selection = if (chosen) clip.notes.toSet() else emptySet())
        repeat(10) { if (compose.onNodeWithTag("zoom_out").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Disabled) == null) click("zoom_out") }
        return bounds("piano_roll").width / clip.steps
    }

    private fun drag(from: Offset, by: Offset, eventMs: Long = 30, stillMs: Long = 0) {
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput {
            down(from)
            for (i in 1..12) moveTo(from + by * (i / 12f), eventMs)
            if (stillMs > 0) advanceEventTime(stillMs)
            up()
        }
        idle()
    }

    /** S-18-2: straight up with a finger that drifts a little aside, far out: the note keeps its exact time. */
    @Test
    fun farOutANoteDrawnUpKeepsItsTime() {
        farOut(128)
        val rowPx = bounds("roll_key_72").height
        drag(at(35f, 72), Offset(3.5f * density, -5 * rowPx))
        assertEquals(listOf(32 * t + 3 to 77), clip.notes.map { it.start to it.pitch })
    }

    /** The same for a chosen group; and aside, by two steps. */
    @Test
    fun farOutAGroupFollowsTheFingerToo() {
        val stepPx = farOut(128, Note(48 * t, 8 * t, 74), chosen = true)
        val rowPx = bounds("roll_key_72").height
        drag(at(35f, 72), Offset(3.5f * density, -2 * rowPx))
        assertEquals("up", listOf(32 * t + 3 to 74, 48 * t to 76), clip.notes.map { it.start to it.pitch })
        drag(at(35f, 74), Offset(2 * stepPx, 0f))
        assertEquals("aside", listOf(34 * t + 3 to 74, 50 * t to 76), clip.notes.map { it.start to it.pitch })
    }

    /** S-18-2: a short quick drag, then the finger still before it lifts: a drag, not a touch. */
    @Test
    fun farOutAQuickDragThenAStillFingerMovesTheNote() {
        val stepPx = farOut(128)
        drag(at(35f, 72), Offset(2 * stepPx, 0f), eventMs = 8, stillMs = 250)
        assertEquals(listOf(34), clip.notes.map { it.start / t })
    }

    /** S-18-2: the longest loop, steps thinner still: drawn out until the note moves, then back to the step wanted. */
    @Test
    fun farOutOnTheLongestLoopTheNoteStopsOnEveryStep() {
        for (steps in 1..2) {
            val stepPx = if (steps == 1) farOut(256) else bounds("piano_roll").width / clip.steps
            clip = NoteClip(256, listOf(Note(32 * t, 8 * t, 72)))
            idle()
            val from = at(35f, 72)
            compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput {
                down(from)
                for (i in 1..12) moveTo(from + Offset(4 * stepPx * i / 12, 0f), 30)
                for (i in 1..12) moveTo(from + Offset((4 - (4 - steps) * i / 12f) * stepPx, 0f), 30)
                up()
            }
            idle()
            assertEquals("$steps step(s)", listOf(32 + steps), clip.notes.map { it.start / t })
        }
    }

    /** Drawn aside first, then up further than aside: the note stays under the finger. */
    @Test
    fun farOutANoteDrawnAsideThenUpStaysUnderTheFinger() {
        farOut(128)
        drawAsideThenUp()
        assertEquals(listOf(42 * t to 75), clip.notes.map { it.start to it.pitch })
    }

    /** The same for a chosen group. */
    @Test
    fun farOutAGroupDrawnAsideThenUpStaysUnderTheFinger() {
        farOut(128, Note(48 * t, 8 * t, 74), chosen = true)
        drawAsideThenUp()
        assertEquals(listOf(42 * t + 3 to 75, 58 * t to 77), clip.notes.map { it.start to it.pitch })
    }

    /** From the note at step 32: ten steps aside, then three rows up. */
    private fun drawAsideThenUp() {
        val aside = 10 * bounds("piano_roll").width / clip.steps
        val rise = -3 * bounds("roll_key_72").height
        val from = at(35f, 72)
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput {
            down(from)
            for (i in 1..12) moveTo(from + Offset(aside * i / 12, 0f), 30)
            for (i in 1..12) moveTo(from + Offset(aside, rise * i / 12), 30)
            up()
        }
        idle()
    }

    /** A long press held still, or nearly, opens the note's menu far out as well. */
    @Test
    fun farOutALongPressOpensTheMenu() {
        farOut(128)
        drag(at(35f, 72), Offset(1f * density, 1f * density), eventMs = 50)
        assertEquals(1, count("roll_note_menu"))
        assertEquals(1, clip.notes.size)
    }

    /** S-18-2: a brief touch whose finger rolls a little is still a touch: it takes the note away, it does not move it. */
    @Test
    fun farOutABriefTouchIsStillATouch() {
        clip = NoteClip(128, listOf(Note(32 * t, 8 * t, 72)))
        roll()
        repeat(8) { if (compose.onNodeWithTag("zoom_out").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Disabled) == null) click("zoom_out") }
        val stepPx = bounds("piano_roll").width / clip.steps
        val from = at(35f, 72)
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput {
            down(from)
            for (i in 1..4) moveTo(from + Offset(stepPx * i / 4, 0f), 20)
            up()
        }
        idle()
        assertEquals("the touch took it away", emptyList<Note>(), clip.notes)
    }

    /** S-18-3: « J'ouvre ou je tourne le piano roll avec « Sélectionner » actif : la grille ne saute pas quand je quitte le choix. » */
    @Test
    fun openedWithAChoiceTheGridStaysWhenItEnds() {
        clip = NoteClip(16, listOf(Note(0, 2 * t, 72)))
        roll(selection = clip.notes.toSet())
        val before = bounds("roll_view").top
        click("mode_draw")
        assertEquals("witness: nothing chosen", 0, count("sel_delete"))
        assertEquals(before, bounds("roll_view").top, 1f)
    }

    /** The same on a tablet, its groups on two lines. */
    @Test
    @Config(qualifiers = "w800dp-h1280dp-port-hdpi")
    fun openedWithAChoiceTheGridStaysOnATabletToo() = openedWithAChoiceTheGridStaysWhenItEnds()

    /** S-18-4: « Je passe à une autre piste du même nom : la mesure touchée n'est pas celle de la piste d'avant. » */
    @Test
    fun anotherTrackOfTheSameNameForgetsTheBarTouched() {
        clip = NoteClip(64, listOf(Note(0, 2 * t, 72)))
        track = "Synthé"
        trackKey = 1
        roll()
        click("roll_bar_0")
        click("sel_copy")
        click("roll_bar_2")
        assertTrue("witness: ${words()}", words().contains("Coller mes. 3"))
        trackKey = 2
        idle()
        assertTrue("the bar after the copied one, not the one touched on the other track: ${words()}", words().contains("Coller mes. 2"))
    }

    /** N-48-1: « J'ai choisi plusieurs notes et j'ouvre le menu de l'une : « Force » les règle toutes, ou dit qu'elle ne règle que celle-ci. » */
    @Test
    fun forceSaysItIsThisNotesOnly() {
        clip = NoteClip(16, listOf(Note(0, 2 * t, 72), Note(6 * t, 2 * t, 74)))
        roll(selection = clip.notes.toSet())
        hold(7f, 74)
        assertEquals("witness: the menu", 1, count("roll_note_menu"))
        shot("force")
        assertTrue("said: ${words()}", words().contains("Force de cette note"))
    }

    /** N-48-1: one note alone: « Force » as before. */
    @Test
    fun forceOfALoneNoteKeepsItsShortName() {
        clip = NoteClip(16, listOf(Note(0, 2 * t, 72)))
        roll()
        hold(1f, 72)
        assertEquals("witness: the menu", 1, count("roll_note_menu"))
        assertTrue(!words().contains("Force de cette note"))
    }

    /** p01a-D6: « La vue ne descend pas vers des notes très graves en laissant sortir celles que je regarde. » */
    @Test
    @Config(qualifiers = "w411dp-h910dp-port-hdpi") // the octave and a few rows more, as on the seat's phone
    fun aStepThatBeginsKeepsTheDottedNotesInSight() {
        // The seat's bass line: Mi1 four times, Si1, Mi2.
        val line = listOf(40, 40, 40, 40, 47, 52)
        hints = line.mapIndexed { i, p -> Note(i * 2 * t, 2 * t, p) }
        clip = NoteClip(16, hints)
        track = "Basse"
        TutoHints.step = "a"
        screen()
        TutoHints.step = "b"
        idle()
        shot("graves")
        assertRowsInSight(listOf(40, 47, 52))
    }

    /** p01a-D6, the control seat (chapter 6): every dotted note written, the next step begins with fewer rows in sight. */
    @Test
    @Config(qualifiers = "w411dp-h910dp-port-hdpi")
    fun aStepWithNothingLeftToTouchLeavesTheViewAlone() {
        val line = listOf(40, 40, 40, 40, 47, 52)
        hints = line.mapIndexed { i, p -> Note(i * 2 * t, 2 * t, p) }
        clip = NoteClip(16, hints)
        track = "Basse"
        TutoHints.step = "a"
        screen()
        val before = node("roll_key_52").positionInRoot.y - bounds("roll_view").top
        assertRowsInSight(listOf(47, 52))
        underPage = 330
        idle()
        TutoHints.step = "b"
        idle()
        assertEquals("the rows looked at did not move", before, node("roll_key_52").positionInRoot.y - bounds("roll_view").top, 1f)
    }

    /** Every new sentence, in the fourteen languages. */
    @Test
    fun theNewWordsAreTranslated() {
        listOf(
            "%1\$s n'est pas dans la gamme : ta note est posée sur %2\$s. « Verrouiller la gamme » éteint, elle reste où tu touches.",
            "Il y avait déjà des notes ici : la copie s'y ajoute.",
            "Rien à poser ici : touche les notes en pointillé.",
            "Force de cette note",
            "Notes effacées : %d",
            "Annuler (défaire)",
        ).forEach(::assertTranslated)
    }
}
