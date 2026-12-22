package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.settings.KeyLayout
import com.pocketstudio.app.sounds.SoundBrowserUi
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scale
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.ui.PocketStudioTheme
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

/** Lot REP-SYNTHE, the synth's page: T17-33, T17-73, T17-58, MISC-12, ACCORDS-DE and the keys' part of CMA-34. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp-port-xhdpi")
class RepSyntheScreenTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private var left = 0
    /** The whole screen, kept only when REP_SYNTHE_SHOTS names a folder (to look at, never a reference). */
    private fun shot(name: String) {
        val dir = System.getenv("REP_SYNTHE_SHOTS") ?: return
        java.io.File(dir, name).outputStream().use { compose.onRoot().captureToImage().asAndroidBitmap().compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }
    private fun idle() = repeat(10) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(80)); compose.waitForIdle() }
    private fun back() { compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }; idle() }

    /** The page between the app's bars (56 dp above, 120 dp under), with the record bar's room. */
    private fun show(recordDp: Int = 100, simple: Boolean = false, harmony: Harmony = Harmony()) {
        val clip = NoteClip(16, listOf(Note(0, 24, 48, 0.8f), Note(24, 24, 55, 0.8f)))
        compose.setContent {
            PocketStudioTheme {
                BackHandler { left++ }
                Column(Modifier.fillMaxSize().padding(top = 56.dp, bottom = 120.dp)) {
                    SynthScreen(
                        Project().synth, 4, SynthActions(), Modifier,
                        notes = NotesUi(clip, emptyList(), -1, PianoRollActions(), harmony = harmony),
                        browser = SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, emptyList(), current = SoundLibrary.SYNTH[1].name),
                        record = { Box(Modifier.fillMaxWidth().height(recordDp.dp)) },
                        simple = simple,
                    )
                }
            }
        }
        idle()
    }

    private fun page() = compose.onNodeWithTag("synth").fetchSemanticsNode().boundsInRoot
    private fun shown(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    // T17-33: « Notes » touched on a phone: at least half a screen of grid.
    @Test
    fun notesShowHalfAScreenOfGrid() {
        show()
        compose.onNodeWithTag("mode_notes").performClick()
        idle()
        shot("rep_synthe_notes.png")
        val screen = compose.onRoot().fetchSemanticsNode().boundsInRoot.height
        val grid = shown("piano_roll").height
        assertTrue("the grid shows $grid px of a $screen px screen", grid >= screen / 2)
    }

    // T17-73: « Régler le son de la piste ↓ » shows the sound's settings, not the list of sounds.
    @Test
    fun theSoundButtonShowsTheSettings() {
        show()
        compose.onNodeWithTag("mode_notes").performClick()
        idle()
        compose.onNodeWithTag("synth_to_sound").performScrollTo().performClick()
        idle()
        shot("rep_synthe_reglages.png")
        compose.onNode(hasText("Réglages du son", ignoreCase = true), useUnmergedTree = true).assertIsDisplayed()
        // The knobs themselves, not only the title at the bottom edge.
        val wave = compose.onNode(hasText("Forme d'onde"), useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertTrue("the settings are at the page's bottom: $wave in ${page()}", wave.height > 0f && wave.bottom < page().center.y)
    }

    // T17-58: Notes, then the keys, then out: no Back that shows nothing new.
    @Test
    fun eachBackChangesWhatIsShown() {
        show(recordDp = 430)
        compose.onNodeWithTag("mode_notes").performClick()
        idle()
        back()
        compose.onNodeWithTag("mode_notes").assertExists()
        assertEquals(0, left)
        // The page slid by a finger's width, the keys still under the fold: going up shows them no better.
        compose.onNodeWithTag("synth").performTouchInput { swipe(center, center.copy(y = center.y - 60f), 800) }
        idle()
        back()
        assertEquals("Back from the keys did not leave the screen", 1, left)
    }

    private fun wholeOctave(tag: String) {
        val nodes = compose.onAllNodes(SemanticsMatcher("octave") { n ->
            n.config.getOrNull(SemanticsProperties.Text)?.any { Regex("Octave \\d").matches(it.text) } == true
        }, useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("$tag: no « Octave N »", nodes.isNotEmpty())
        val page = page()
        nodes.forEach { n ->
            val layout = ArrayList<TextLayoutResult>().also { n.config[SemanticsActions.GetTextLayoutResult].action?.invoke(it) }.first()
            val b = n.boundsInRoot
            assertTrue("$tag: « ${layout.layoutInput.text} » is cut (${layout.size} for ${layout.getLineRight(0)}; $b)", !layout.isLineEllipsized(0) && layout.getLineRight(0) <= n.size.width + 1f)
            assertTrue("$tag: out of the page: $b in $page", b.left >= page.left && b.right <= page.right)
            assertTrue("$tag: hidden sideways: $b, ${n.size}", b.width >= n.size.width - 1f)
        }
        val more = compose.onAllNodes(hasContentDescription("Octave plus haut"), useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("$tag: « + » is pushed out: ${more.map { it.boundsInRoot }}", more.isNotEmpty() && more.all { it.boundsInRoot.right <= page.right && it.size.width > 0 })
    }

    // MISC-12: Mode simple at 200 %: « Octave 3 » whole on the keyboard's card and on the floating keyboard.
    @Test
    @Config(qualifiers = "w360dp-h800dp-port-xhdpi", fontScale = 2f)
    fun theOctaveIsWholeOnTheCard() {
        show(simple = true)
        compose.onNode(hasContentDescription("Octave plus haut"), useUnmergedTree = true).performScrollTo()
        idle()
        shot("rep_synthe_octave_carte.png")
        wholeOctave("card")
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-port-xhdpi", fontScale = 2f)
    fun theOctaveIsWholeOnTheFloatingKeyboard() {
        run {
            compose.setContent {
                PocketStudioTheme {
                    Box(Modifier.fillMaxSize().testTag("synth")) {
                        FloatingKeyboard(true, false, {}, 4, 2, 120.dp, SynthActions(), Harmony(), false, { _, _ -> }, {})
                    }
                }
            }
            idle()
            shot("rep_synthe_octave_flottant.png")
            wholeOctave("floating")
            val title = compose.onNode(hasText("Clavier", substring = true), useUnmergedTree = true).fetchSemanticsNode()
            val lines = ArrayList<TextLayoutResult>().also { title.config[SemanticsActions.GetTextLayoutResult].action?.invoke(it) }.first().lineCount
            assertEquals("« Clavier » is broken over lines", 1, lines)
        }
    }

    // ACCORDS-DE: German at 200 %: « Akkord-Pads » whole, on one line, on its chip and as the card's title.
    @Test
    @Config(qualifiers = "w360dp-h800dp-port-xhdpi", fontScale = 2f)
    fun theChordPadsWordIsWholeInGerman() {
        I18n.lang = Lang.DE
        try {
            show(simple = true)
            shot("rep_synthe_akkord_chip.png")
            oneLine("Akkord-Pads", "chip")
            compose.onNodeWithTag("chord_pads_switch").performScrollTo().performClick()
            idle()
            shot("rep_synthe_akkord_pads.png")
            oneLine("Akkord-Pads", "chip and title", ignoreCase = true)
        } finally { I18n.lang = Lang.FR }
    }

    private fun oneLine(word: String, where: String, ignoreCase: Boolean = false) {
        val nodes = compose.onAllNodes(hasText(word, ignoreCase = ignoreCase), useUnmergedTree = true).fetchSemanticsNodes()
            .filter { it.config.getOrNull(SemanticsActions.GetTextLayoutResult) != null }
        assertTrue("$where: no « $word »", nodes.isNotEmpty())
        nodes.forEach { n ->
            val l = ArrayList<TextLayoutResult>().also { n.config[SemanticsActions.GetTextLayoutResult].action?.invoke(it) }.first()
            assertEquals("$where: « $word » is broken over lines", 1, l.lineCount)
            assertTrue("$where: « $word » is cut (${l.size}, right ${l.getLineRight(0)}, node ${n.size})", !l.isLineEllipsized(0) && l.getLineRight(0) <= n.size.width + 1f)
        }
    }

    // CMA-34: in a flat key the keys say and show the roll's own names.
    @Test
    fun theKeysAreNamedInTheirKey() {
        // Mi♭ mineur: its Si is written Do♭, on a white key (the black ones carry no written name).
        val harmony = Harmony(3, Scale.Minor)
        compose.setContent {
            PocketStudioTheme { PlayKeys(KeyLayout.OneOctave, 4, 1, harmony, false, { _, _ -> }, {}, 200.dp) }
        }
        idle()
        assertEquals("shown", 1, compose.onAllNodes(hasText("Do♭"), useUnmergedTree = true).fetchSemanticsNodes().size)
        val said = compose.onAllNodes(hasTestTag("key_63"), useUnmergedTree = true).fetchSemanticsNodes().single().config[SemanticsProperties.ContentDescription].joinToString()
        assertTrue("said « $said »", said.startsWith("Mi♭ "))
    }
}
