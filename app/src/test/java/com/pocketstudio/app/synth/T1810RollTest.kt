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
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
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
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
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
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** Lot T18-10, the notes' grid: V2-121 (V2-146), V2-131, V2-072, V2-143, V2-145 and V2-095. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp-port-xhdpi")
class T1810RollTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun tidy() {
        SettingsStore.forgetForTests()
        TutoHints.active = false
        TutoHints.step = null
    }

    private val t = NoteClip.TICKS_PER_STEP
    private var clips by mutableStateOf(mapOf(0 to NoteClip(16, listOf(Note(0, 2 * t, 72)))))
    private var track by mutableIntStateOf(0)
    private var hints by mutableStateOf<List<Note>>(emptyList())
    private var harmony by mutableStateOf(Harmony())
    private val clip get() = clips.getValue(track)

    /** Another page of the app is shown: this one comes back with its saved state only. */
    private var away by mutableStateOf(false)
    private val names = listOf("Mélodie", "Accords")

    private fun put(c: NoteClip) { clips = clips + (track to c.sanitized()) }

    private val actions = PianoRollActions(
        // As the app does (RhythmViewModel).
        add = { put(clip.add(it)) },
        remove = { put(clip.remove(it)) },
        change = { old, new -> put(clip.replace(old, if (new.start != old.start) new.copy(played = null) else new)) },
        replaceClip = { c, _ -> put(c) },
        setSteps = { put(clip.withSteps(it)) },
        setHarmony = { harmony = it },
    )

    private fun idle() = repeat(8) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(60)); compose.mainClock.advanceTimeBy(120); compose.waitForIdle() }
    private fun count(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().size
    private fun has(words: String) = compose.onAllNodes(hasText(words), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun said(words: String) = compose.onAllNodes(hasText(words, substring = true), useUnmergedTree = true).fetchSemanticsNodes().size
    private fun bounds(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    private fun click(tag: String) { compose.onNodeWithTag(tag).performScrollTo().performClick(); idle() }

    /** The page between the app's bars (56 dp above, 120 dp under), as SynthScreen is shown by the app. */
    private fun screen(withNotes: Boolean = true, layout: KeyLayout = KeyLayout.TwoOctaves, tracks: List<InstrumentTrack> = emptyList()) {
        SettingsStore.update(ApplicationProvider.getApplicationContext()) { it.copy(keyLayout = layout) }
        compose.setContent {
            PocketStudioTheme {
                val pages = rememberSaveableStateHolder()
                if (!away) pages.SaveableStateProvider("synth") { Column(Modifier.fillMaxSize().padding(top = 56.dp, bottom = 120.dp)) {
                    SynthScreen(
                        Project().synth, 4, SynthActions(),
                        notes = NotesUi(clip, emptyList(), -1, actions, harmony, hints = hints),
                        startWithNotes = withNotes,
                        tracks = if (tracks.isEmpty()) null else TracksUi(tracks, track, select = { track = it }),
                    )
                } }
            }
        }
        idle()
    }

    /** The grid alone, the track it shows given by its key as SynthScreen does. */
    private fun roll(selection: Set<Note> = emptySet()) {
        compose.setContent {
            PocketStudioTheme { Surface(color = Neon.Background) { PianoRoll(clip, emptyList(), -1, actions, initialSelection = selection, trackKey = track, trackName = names[track]) } }
        }
        idle()
    }

    /** The middle of the cell of step [step], row [pitch], in the grid's own touches. */
    private fun cell(step: Float, pitch: Int): Offset {
        val grid = bounds("piano_roll")
        if (bounds("roll_key_$pitch").height <= 0f) {
            compose.onNodeWithTag("roll_key_$pitch", useUnmergedTree = true).performScrollTo()
            idle()
        }
        val key = bounds("roll_key_$pitch")
        assertTrue("witness: the row $pitch is in sight", key.height > 0f)
        return Offset(grid.width / clip.steps * step, key.center.y - bounds("piano_roll").top)
    }

    private fun touch(where: Offset) {
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput { down(where); advanceEventTime(60); up() }
        idle()
    }

    /** A touch on the empty cell of step [step], row [pitch]. */
    private fun write(step: Int, pitch: Int): Note {
        val before = clip.notes.toSet()
        touch(cell(step + 0.5f, pitch))
        val wrote = clip.notes - before
        assertEquals("witness: one note written", 1, wrote.size)
        return wrote.single()
    }

    private fun length(label: String) { compose.onNodeWithText(label).performScrollTo().performClick(); idle() }

    /** V2-121: « Je passe à une autre piste et ma première note a la durée courte de départ. » */
    @Test
    fun anotherTrackStartsWithTheShortLength() {
        clips = clips + (1 to NoteClip(16))
        roll()
        length("1/2")
        assertEquals("witness: the length chosen", 8 * t, write(4, 71).length)
        track = 1
        idle()
        assertEquals("the first note of the other track", 2 * t, write(4, 71).length)
        track = 0
        idle()
        assertEquals("back on the first one, its length is kept", 8 * t, write(4, 69).length)
    }

    /** V2-146, kept: « Je vais au clavier et je reviens dans « Notes » : ma longueur est restée. » */
    @Test
    fun theLengthStaysAfterTheKeyboard() {
        screen(tracks = twoTracks())
        length("1/2")
        click("mode_keyboard")
        click("mode_notes")
        assertEquals(8 * t, write(4, 71).length)
    }

    /** V2-121: the track changed while the keyboard was shown. */
    @Test
    fun theTrackChangedOnTheKeyboardStartsShortToo() {
        clips = clips + (1 to NoteClip(16))
        screen(tracks = twoTracks())
        length("1/2")
        click("mode_keyboard")
        track = 1
        idle()
        click("mode_notes")
        assertEquals(2 * t, write(4, 71).length)
    }

    private fun twoTracks() = names.mapIndexed { i, n -> InstrumentTrack(id = i, name = n) }

    /** The rows of [pitches] whole in the grid as the page shows it now. */
    private fun assertRowsInSight(pitches: List<Int>) {
        val view = bounds("roll_view")
        for (p in pitches) {
            val key = compose.onNodeWithTag("roll_key_$p", useUnmergedTree = true).fetchSemanticsNode()
            val top = key.positionInRoot.y
            assertTrue("row $p: $top..${top + key.size.height} in ${view.top}..${view.bottom}", top >= view.top - 1f && top + key.size.height <= view.bottom + 1f)
        }
    }

    /** V2-131, the seat's melody: six notes around Do3 over four bars, tall rows. */
    private val melody = listOf(60, 62, 64, 65, 64, 62).mapIndexed { i, p -> Note(i * 8 * t, 2 * t, p) }

    /** The seat's way back: « Tout voir » made the rows tall, then another page of the app and back to this one. */
    @Test
    @Config(qualifiers = "w360dp-h780dp-port-hdpi")
    fun myNotesAreInSightWhenIComeBackToTheGrid() {
        clips = mapOf(0 to NoteClip(64, melody))
        screen()
        away = true
        idle()
        assertEquals("witness: another page is shown", 0, count("piano_roll"))
        away = false
        idle()
        shot("v2-131")
        assertRowsInSight(melody.map { it.pitch }.distinct())
    }

    /** V2-131, back from « Clavier ». */
    @Test
    @Config(qualifiers = "w360dp-h780dp-port-hdpi")
    fun myNotesAreInSightWhenIComeBackFromTheKeyboard() {
        clips = mapOf(0 to NoteClip(64, melody))
        screen()
        click("mode_keyboard")
        click("mode_notes")
        assertRowsInSight(melody.map { it.pitch }.distinct())
    }

    /** V2-131, found by the fresh review: many rows in sight, most notes in the usual ones, the lowest just under them. */
    @Test
    @Config(qualifiers = "w392dp-h1000dp-port-xhdpi")
    fun myLowNoteIsInSightOnATallPhone() {
        val low = listOf(55, 62, 64, 67)
        clips = mapOf(0 to NoteClip(16, low.mapIndexed { i, p -> Note(i * 4 * t, 2 * t, p) }))
        screen()
        away = true
        idle()
        away = false
        idle()
        assertRowsInSight(low)
    }

    private val chords = listOf(listOf(60, 64, 67), listOf(57, 60, 64)).flatMapIndexed { i, c -> c.map { Note(i * 8 * t, 8 * t, it) } }

    private fun toutVoir(notes: List<Note>, steps: Int = 16) {
        clips = mapOf(0 to NoteClip(steps, notes))
        screen()
        // As a finger does: the button where it is, the page not brought anywhere else.
        compose.onNodeWithTag("roll_fit").performClick()
        idle()
        shot("v2-143-${notes.size}")
        assertRowsInSight(notes.map { it.pitch }.distinct())
    }

    /** V2-143: « Je touche « Tout voir » : toutes mes notes tiennent à l'écran. » */
    @Test
    @Config(qualifiers = "w600dp-h1006dp-port-hdpi")
    fun toutVoirShowsEveryNoteOnTheSeatsTablet() = toutVoir(chords)

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-hdpi")
    fun toutVoirShowsEveryNoteOnAPhone() = toutVoir(melody, 64)

    /** The page shows only a part of the grid: the notes are framed in that part. */
    @Test
    @Config(qualifiers = "w600dp-h800dp-port-hdpi")
    fun toutVoirFramesInThePartOfTheGridInSight() = toutVoir(chords)

    /** The rows' height for the part of the grid in sight: every note in it, or none said. */
    @Test
    fun theRowsAreFramedOnlyWhereTheGridCanScrollThem() {
        // 13 rows (57 to 67, one free above and under) in 260 dp.
        assertEquals(20f, rowToFrame(listOf(57, 67), 0f, 260f, 400f)!!, 0.01f)
        assertEquals("too thin", null, rowToFrame(listOf(30, 90), 0f, 100f, 400f))
        assertEquals("the whole grid fits: no scrolling to the notes", null, rowToFrame(listOf(57, 67), 0f, 82f, 560f))
        assertEquals("never taller than the tallest rows", 40f, rowToFrame(listOf(72), 0f, 400f, 400f)!!, 0.01f)
    }

    /** V2-072: a bar filled only on its first half, chosen by its number, is a bar all the same. */
    @Test
    fun aHalfFilledBarChosenByItsNumberStartsAgainOnBarTwo() {
        clips = mapOf(0 to NoteClip(64, listOf(Note(0, 2 * t, 72), Note(4 * t, 2 * t, 74))))
        roll()
        compose.onNodeWithTag("roll_bar_0", useUnmergedTree = true).performClick()
        idle()
        click("sel_duplicate")
        assertEquals(listOf(0, 4, 16, 20), clip.notes.map { it.start / t }.sorted())
        click("sel_duplicate")
        assertEquals("the copy copied: bar 3", listOf(0, 4, 16, 20, 32, 36), clip.notes.map { it.start / t }.sorted())
    }

    /** V2-072 by the button: the bar chosen by its number, « Dupliquer ». */
    @Test
    fun aBarDuplicatedStartsAgainOnBarTwo() {
        clips = mapOf(0 to NoteClip(32, listOf(Note(0, 2 * t, 72), Note(8 * t, 2 * t, 74))))
        roll()
        compose.onNodeWithTag("roll_bar_0", useUnmergedTree = true).performClick()
        idle()
        click("sel_duplicate")
        assertEquals(listOf(0, 8, 16, 24), clip.notes.map { it.start / t }.sorted())
    }

    private fun translated(words: String) {
        val missing = Lang.entries.filter { it != Lang.FR && I18n.table(it)[words].isNullOrBlank() }
        assertTrue("not translated in $missing", missing.isEmpty())
    }

    /** V2-145: « l'aide me dit de tenir le doigt d'abord. » */
    @Test
    fun theHelpSaysToHoldTheFingerBeforeTheBox() {
        roll()
        click("mode_select")
        assertTrue("the help of « Sélectionner »", has(SELECT_HELP))
        translated(SELECT_HELP)
    }

    /** V2-145: what the help says is what the grid does. */
    @Test
    fun aFingerHeldThenDraggedChoosesTheNotesInTheBox() {
        roll()
        click("mode_select")
        val note = cell(1f, 72)
        val row = bounds("roll_key_72").height
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput {
            down(note + Offset(width * 0.3f, row * 2)); advanceEventTime(400)
            moveTo(note + Offset(width * 0.1f, 0f)); moveTo(note - Offset(width * 0.03f, row)); up()
        }
        idle()
        assertTrue("one note chosen", has("1 note"))
    }

    /** V2-095: « l'aide me dit qu'il faut deux touches. » */
    @Test
    fun theHelpSaysAChosenNoteTakesTwoTouches() {
        roll()
        assertTrue("the help of « Dessiner »", has(DRAW_HELP))
        translated(DRAW_HELP)
    }

    /** V2-095: the two touches the help names take the note away, whatever else is chosen. */
    @Test
    fun aucuneThenTheNoteTakesItAway() {
        val other = Note(8 * t, 2 * t, 74)
        clips = mapOf(0 to NoteClip(16, listOf(Note(0, 2 * t, 72), other)))
        roll()
        // The pencil still in hand: the bar's number chooses its notes.
        compose.onNodeWithTag("roll_bar_0", useUnmergedTree = true).performClick()
        idle()
        assertTrue("witness: two notes chosen", has("2 notes"))
        compose.onNodeWithText("Aucune").performScrollTo().performClick()
        idle()
        touch(cell(1f, 72))
        assertEquals(listOf(other), clip.notes)
    }

    /** Only looked at (PS_SHOTS=a folder), never committed. */
    private fun shot(name: String) {
        val dir = System.getenv("PS_SHOTS") ?: return
        val image = compose.onNode(isRoot()).captureToImage().asAndroidBitmap()
        java.io.File(dir, "$name.png").outputStream().use { image.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    private companion object {
        const val SELECT_HELP = "Touche des notes ou trace un cadre pour les choisir (cadre : tiens d'abord le doigt sur une case vide, puis glisse) ; glisse une note choisie pour tout déplacer. Couloir du bas : la force de chaque note."
        const val DRAW_HELP = "Touche une case : ajoute une note. Touche une note : l'enlève ; si elle est choisie, il faut deux touches : « Aucune », puis la note. Appui long : son menu (force, copier, supprimer…). Glisse : déplace, le bout : allonge. Numéros en haut : toute une mesure. Couloir du bas : glisse pour régler la force."
    }
}
