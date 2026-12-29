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
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** Lot P-01, the notes' grid: one test (or more) per sentence of its sheet. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class P01RollTest {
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
    private var away by mutableStateOf(false)
    private var track by mutableStateOf<String?>(null)
    private val density get() = compose.density.density

    private val actions = PianoRollActions(
        // As the app does (RhythmViewModel).
        add = { clip = clip.add(it) },
        remove = { clip = clip.remove(it) },
        change = { old, new -> clip = clip.replace(old, if (new.start != old.start) new.copy(played = null) else new) },
        replaceClip = { c, _ -> clip = c.sanitized() },
        setSteps = { clip = clip.withSteps(it) },
        setHarmony = { harmony = it },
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
        val file = java.io.File(dir, "p01-$name.png").apply { parentFile?.mkdirs() }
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
                        Column(Modifier.fillMaxSize().padding(top = 56.dp, bottom = 120.dp)) {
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
                        PianoRoll(clip, emptyList(), -1, actions, initialSelection = selection, harmony = harmony, hints = hints)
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

    /** R-10-toutvoir: « « Tout voir » : la page remonte la grille et mes notes gardent une taille lisible. » */
    @Test
    fun toutVoirBringsTheGridUpAndKeepsTheRowsReadable() {
        val pitches = listOf(60, 67, 72, 84)
        clip = NoteClip(16, pitches.mapIndexed { i, p -> Note(i * 4 * t, 2 * t, p) })
        screen()
        val before = bounds("roll_view")
        assertTrue("witness: the grid is cut by the page: ${before.height / density} dp in sight", before.height < 379 * density)
        compose.onNodeWithTag("roll_fit").performClick()
        idle()
        shot("toutvoir")
        val row = node("roll_key_60").size.height / density
        assertTrue("rows of $row dp, too thin to be named", row >= 12f)
        assertTrue("the whole grid is in sight: ${bounds("roll_view").height / density} dp", bounds("roll_view").height >= 379 * density)
        assertRowsInSight(pitches)
    }

    /** Fresh review, R-10-toutvoir: notes very far apart: the last row is not pushed out by rounding the rows up. */
    @Test
    fun toutVoirCutsNoNoteVeryFarApart() {
        val pitches = listOf(36, 60, 93)
        clip = NoteClip(16, pitches.mapIndexed { i, p -> Note(i * 4 * t, 2 * t, p) })
        screen()
        compose.onNodeWithTag("roll_fit").performClick()
        idle()
        assertRowsInSight(pitches)
    }

    /** R-10-bas: « Je reviens sur « Grille des notes » : même mes notes les plus graves sont au-dessus du bord. » */
    @Test
    fun myLowestNotesAreAboveTheEdgeWhenIComeBack() {
        val pitches = listOf(24, 25, 26, 27)
        clip = NoteClip(16, pitches.mapIndexed { i, p -> Note(i * 4 * t, 2 * t, p) })
        screen()
        away = true
        idle()
        assertEquals("witness: another page is shown", 0, count("piano_roll"))
        away = false
        idle()
        shot("bas")
        assertRowsInSight(pitches)
    }

    /** Fresh review, R-10-bas: the grid already shown, another track's low notes are above the edge too. */
    @Test
    fun anotherTracksLowNotesAreAboveTheEdge() {
        clip = NoteClip(16, listOf(Note(0, 2 * t, 72)))
        track = "Un"
        screen()
        val pitches = listOf(24, 25, 26, 27)
        clip = NoteClip(16, pitches.mapIndexed { i, p -> Note(i * 4 * t, 2 * t, p) })
        track = "Deux"
        idle()
        assertRowsInSight(pitches)
    }

    /** R-10-boucle1: « Boucle d'une mesure : « Dupliquer » allonge la boucle et pose la copie, comme « Coller ». » */
    @Test
    fun duplicateMakesAOneBarLoopLonger() {
        val phrase = listOf(0, 4, 8, 12).map { Note(it * t, 2 * t, 72) }
        clip = NoteClip(16, phrase)
        roll(phrase.toSet())
        click("sel_duplicate")
        shot("boucle1")
        assertEquals("the loop", 32, clip.steps)
        assertEquals(listOf(0, 4, 8, 12, 16, 20, 24, 28), clip.notes.map { it.start / t }.sorted())
        assertTrue("said: ${words()}", "La boucle s'est allongée pour que tout y tienne" in words())
    }

    /** V1-258: « L'aide dit la mesure de la croix que je vois. » The dotted notes all written, a wrong one left in bar 2. */
    @Test
    fun theLineNamesTheBarOfTheCrossInSight() {
        val asked = Note(0, 2 * t, 72)
        val cross = Note(17 * t, 2 * t, 73)
        clip = NoteClip(32, listOf(asked, cross))
        hints = listOf(asked)
        TutoHints.active = true
        TutoHints.step = "p01"
        TutoHints.strays = 0 to listOf(cross)
        roll()
        // Bar 1 still at the middle of the screen, the cross at its right.
        val stepPx = node("piano_roll").size.width / 32f
        compose.onNode(hasScrollAction() and hasAnyChild(hasTestTag("piano_roll")), useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.ScrollBy) { it(4 * stepPx, 0f) }
        idle()
        shot("croix")
        val grid = bounds("piano_roll")
        val x = node("piano_roll").positionInRoot.x + 17.5f * stepPx
        assertTrue("witness: the cross is in sight ($x in $grid)", x > grid.left && x < grid.right)
        val named = node("tuto_roll_where").config[SemanticsProperties.Text].joinToString { it.text }
        assertTrue("« $named »", named.endsWith("mesure 2/2"))
    }

    /** Second fresh review, V1-258: a cross at the same time but above or under the rows in sight is not the one named. */
    @Test
    fun theLineNamesTheCrossWhoseRowIsInSight() {
        val asked = Note(0, 2 * t, 72)
        val hidden = Note(14 * t, 2 * t, 30)
        val cross = Note(17 * t, 2 * t, 73)
        clip = NoteClip(32, listOf(asked, hidden, cross))
        hints = listOf(asked)
        TutoHints.active = true
        TutoHints.step = "p01"
        TutoHints.strays = 0 to listOf(hidden, cross)
        roll()
        val stepPx = node("piano_roll").size.width / 32f
        compose.onNode(hasScrollAction() and hasAnyChild(hasTestTag("piano_roll")), useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.ScrollBy) { it(4 * stepPx, 0f) }
        idle()
        val view = bounds("roll_view")
        val top = node("roll_key_30").positionInRoot.y
        assertTrue("witness: the low cross is out of sight ($top in $view)", top >= view.bottom)
        val named = node("tuto_roll_where").config[SemanticsProperties.Text].joinToString { it.text }
        assertTrue("« $named »", named.endsWith("mesure 2/2"))
    }

    /** V2-254: « Je vois qu'il y a d'autres boutons à faire défiler. »: a chevron at the cut end of the row, gone at its end. */
    @Test
    fun theToolRowShowsThatMoreButtonsWait() {
        roll()
        fun chevron(): Int {
            val tool = bounds("mode_draw")
            val image = compose.onAllNodes(isRoot())[0].captureToImage().asAndroidBitmap()
            var lit = 0
            for (x in (image.width - 14 * density).toInt() until image.width) for (y in tool.top.toInt() until tool.bottom.toInt()) {
                val c = image.getPixel(x, y)
                if (android.graphics.Color.red(c) > 170 && android.graphics.Color.green(c) > 170 && android.graphics.Color.blue(c) > 170) lit++
            }
            return lit
        }
        shot("outils")
        assertTrue("nothing says that the row goes on: ${chevron()} light pixels", chevron() >= 12)
        compose.onNodeWithTag("zoom_in").performScrollTo()
        compose.onNode(hasScrollAction() and hasAnyChild(hasTestTag("mode_draw")), useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.ScrollBy) { it(5000f, 0f) }
        idle()
        assertTrue("still said at the row's end: ${chevron()} light pixels", chevron() < 12)
    }

    /** V2-300: « Je touche « Touche ici » et la note à poser apparaît au-dessus du panneau. » */
    @Test
    fun toucheIciBringsTheNoteAboveThePanel() {
        val spots = SpotRegistry()
        val cover = 470 * density
        spots.windowHeight = 780 * density
        spots.coverTop = cover
        TutoHints.active = true
        TutoHints.step = "p01"
        TutoHints.panelTop = cover
        clip = NoteClip(64)
        hints = listOf(Note(0, 2 * t, 84), Note(60 * t, 2 * t, 31))
        screen(spots)
        clip = clip.add(hints.first())
        idle()
        assertEquals("witness: « Touche ici » is there", 1, count("tuto_notes_left_go"))
        compose.onNodeWithTag("tuto_notes_left_go", useUnmergedTree = true).performClick()
        repeat(3) { idle() }
        shot("touche-ici")
        assertRowsInSight(listOf(31), floor = cover)
        val stepPx = node("piano_roll").size.width / 64f
        val x = node("piano_roll").positionInRoot.x + 60 * stepPx
        val grid = bounds("piano_roll")
        assertTrue("along the time: $x in $grid", x >= grid.left - 1f && x + 2 * stepPx <= grid.right + 1f)
    }

    private fun assertHiddenSaid(n: Int) {
        val want = if (n == 1) "1 note cachée : elle revient avec « + »." else "$n notes cachées : elles reviennent avec « + »."
        assertTrue("« $want » in ${words()}", want in words())
    }

    /** V2-376: « Je raccourcis la boucle : un mot dit que des notes sont cachées et reviennent avec « + ». » */
    @Test
    fun aShorterLoopSaysThatNotesAreHidden() {
        clip = NoteClip(32, listOf(Note(0, 2 * t, 72), Note(20 * t, 2 * t, 74), Note(24 * t, 2 * t, 76)))
        roll()
        click("loop_minus")
        shot("cachees")
        assertEquals("witness: one note left", 1, clip.notes.size)
        assertHiddenSaid(2)
        click("loop_plus")
        assertEquals("they are back", 3, clip.notes.size)
        assertTrue("the words are gone: ${words()}", "cachée" !in words())
    }

    /** V2-376, by the menu of the usual lengths; one note only. */
    @Test
    fun aShorterLoopByTheMenuSaysItToo() {
        clip = NoteClip(64, listOf(Note(0, 2 * t, 72), Note(20 * t, 2 * t, 74)))
        roll()
        compose.onNodeWithTag("loop_bars", useUnmergedTree = true).performScrollTo().performClick()
        idle()
        compose.onNodeWithTag("loop_bars_1", useUnmergedTree = true).performClick()
        idle()
        assertEquals("witness: the loop", 16, clip.steps)
        assertHiddenSaid(1)
    }

    /** Fresh review, V2-376: one « + » that does not bring them all back says how many still wait. */
    @Test
    fun oneMoreBarSaysWhatIsStillHidden() {
        clip = NoteClip(64, listOf(Note(0, 2 * t, 72), Note(20 * t, 2 * t, 74), Note(52 * t, 2 * t, 76)))
        roll()
        compose.onNodeWithTag("loop_bars", useUnmergedTree = true).performScrollTo().performClick()
        idle()
        compose.onNodeWithTag("loop_bars_1", useUnmergedTree = true).performClick()
        idle()
        assertHiddenSaid(2)
        click("loop_plus")
        assertHiddenSaid(1)
        click("loop_plus")
        click("loop_plus")
        assertEquals("witness: the loop", 64, clip.steps)
        assertTrue(words(), "cachée" !in words())
    }

    /** V2-376, the other way: nothing hidden, nothing said. */
    @Test
    fun aShorterLoopWithNothingHiddenSaysNothing() {
        clip = NoteClip(32, listOf(Note(0, 2 * t, 72)))
        roll()
        click("loop_minus")
        assertEquals("witness: the loop", 16, clip.steps)
        assertTrue(words(), "cachée" !in words())
    }

    @Test
    fun theNewWordsAreTranslated() = listOf("1 note cachée : elle revient avec « + ».", "%d notes cachées : elles reviennent avec « + ».").forEach(::assertTranslated)

    private fun colour(tag: String): Color {
        val texts = ArrayList<Color>()
        fun walk(n: androidx.compose.ui.semantics.SemanticsNode) {
            n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.let { read ->
                val got = ArrayList<TextLayoutResult>()
                read(got)
                got.forEach { texts += it.layoutInput.style.color }
            }
            n.children.forEach(::walk)
        }
        walk(node(tag))
        return texts.first()
    }

    /** V2-378: « Rien n'est choisi : « Effacer » est gris comme ses voisins. » */
    @Test
    fun withNothingChosenDeleteIsAsGreyAsItsNeighbours() {
        clip = NoteClip(16, listOf(Note(0, 2 * t, 72)))
        roll()
        click("mode_select")
        assertEquals(colour("sel_duplicate"), colour("sel_delete"))
        // A note chosen: red again.
        click("select_all")
        assertNotEquals(colour("sel_duplicate"), colour("sel_delete"))
    }

    /** A finger on the strengths' lane at step [step], [strength] high, then off it when [lift]. */
    private fun force(step: Float, strength: Float) {
        compose.onNodeWithTag("velocity_lane", useUnmergedTree = true).performScrollTo()
        idle()
        val lane = node("velocity_lane")
        val place = Offset(lane.size.width / clip.steps * step, lane.size.height * (1f - strength))
        compose.onNodeWithTag("velocity_lane", useUnmergedTree = true).performTouchInput { down(place + Offset(0f, 4f)); moveTo(place); advanceEventTime(60); up() }
        idle()
    }

    /** V2-400: « Je règle la force d'une note : je lis sa valeur. » */
    @Test
    fun theStrengthSetIsRead() {
        clip = NoteClip(16, listOf(Note(4 * t, 2 * t, 72, 0.9f)))
        roll()
        val tall = bounds("velocity_lane")
        force(4.3f, 0.5f)
        shot("force")
        val now = clip.notes.single().velocity
        assertTrue("witness: the strength moved to $now", now in 0.45f..0.55f)
        val read = node("velocity_value").config[SemanticsProperties.Text].joinToString { it.text }
        assertEquals(percent(kotlin.math.round(now * 100).toInt()), read)
        assertEquals("the lane keeps its height", tall.height, bounds("velocity_lane").height, 0.5f)
    }

    /** V2-426: « Je glisse la force d'une note non choisie : elle change, ou un mot me dit pourquoi non. » */
    @Test
    fun theStrengthOfANoteNotChosenChangesToo() {
        val a = Note(2 * t, 2 * t, 72, 0.9f)
        val b = Note(8 * t, 2 * t, 74, 0.9f)
        clip = NoteClip(16, listOf(a, b))
        roll(setOf(a))
        force(8.3f, 0.4f)
        assertEquals("the one chosen keeps its strength", 0.9f, clip.notes.first { it.pitch == 72 }.velocity, 0.01f)
        assertEquals("the one under the finger", 0.4f, clip.notes.first { it.pitch == 74 }.velocity, 0.06f)
        // The choice is the same: « Supprimer » takes the first one only.
        click("sel_delete")
        assertEquals(listOf(74), clip.notes.map { it.pitch })
    }

    /** V2-426, kept: in a chord, the note chosen is the only one the finger sets. */
    @Test
    fun inAChordOnlyTheChosenNoteIsSet() {
        val a = Note(4 * t, 2 * t, 72, 0.9f)
        val b = Note(4 * t, 2 * t, 76, 0.9f)
        clip = NoteClip(16, listOf(a, b))
        roll(setOf(a))
        force(4.3f, 0.4f)
        assertEquals(0.4f, clip.notes.first { it.pitch == 72 }.velocity, 0.06f)
        assertEquals(0.9f, clip.notes.first { it.pitch == 76 }.velocity, 0.01f)
    }

    /** V2-410: « Je mets une note dans la gamme : un message me dit laquelle et où elle est allée. » */
    @Test
    fun theNotePutInTheScaleIsNamedWithItsPlace() {
        harmony = Harmony(0, Scale.Major)
        clip = NoteClip(16, listOf(Note(0, 2 * t, 73), Note(4 * t, 2 * t, 76)))
        roll(panel = true)
        click("fit_to_scale")
        shot("gamme")
        val to = clip.notes.first { it.start == 0 }.pitch
        assertNotEquals("witness: the note moved", 73, to)
        val want = "${keyedName(73, false, harmony)} → ${keyedName(to, false, harmony)}"
        assertTrue("« $want » in ${words()}", want in words())
        assertTrue("the note already in the scale is not named", "${keyedName(76, false, harmony)} →" !in words())
    }

    /** V1-206: « Je touche le milieu d'une note longue : la note entière disparaît. » */
    @Test
    fun aTouchInTheMiddleOfALongNoteTakesItAllAway() {
        clip = NoteClip(16, listOf(Note(2 * t, 8 * t, 72)))
        roll()
        val grid = bounds("piano_roll")
        val stepPx = node("piano_roll").size.width / 16f
        val where = Offset(6 * stepPx, bounds("roll_key_72").center.y - grid.top)
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performTouchInput { down(where); advanceEventTime(60); up() }
        idle()
        assertEquals(emptyList<Note>(), clip.notes)
    }
}
