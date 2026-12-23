package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.PlayUi
import com.pocketstudio.app.settings.KeyLayout
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.app.sounds.SoundBrowserUi
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scale
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** Lot C18T-04, the synth's page: C18-notes-01, V1-061, V1-081 and V1-176. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp-port-xhdpi")
class C18t04SynthScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val heard = mutableListOf<String>()

    @After
    fun tidy() = SettingsStore.forgetForTests()

    /** The whole screen, kept only when C18T_04_SHOTS names a folder (to look at, never a reference). */
    private fun shot(name: String) {
        val dir = System.getenv("C18T_04_SHOTS") ?: return
        java.io.File(dir, name).outputStream().use { compose.onRoot().captureToImage().asAndroidBitmap().compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun idle() = repeat(8) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(60)); compose.waitForIdle() }
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun shown(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    private fun page() = shown("synth")

    /** The page between the app's bars (56 dp above, 120 dp under), the take's card of [record] dp above the keys. */
    private fun show(record: Int = 100, simple: Boolean = false, harmony: Harmony = Harmony(), layout: KeyLayout = KeyLayout.TwoOctaves) {
        SettingsStore.update(ApplicationProvider.getApplicationContext()) { it.copy(keyLayout = layout) }
        val actions = SynthActions(
            noteOn = { n, _ -> heard += "note $n" }, noteOff = { n -> heard += "off $n" },
            chordOn = { n -> heard += "chord $n" }, chordOff = { n -> heard += "chord off $n" },
        )
        val clip = NoteClip(16, listOf(Note(0, 24, 48, 0.8f), Note(24, 24, 55, 0.8f)))
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.fillMaxSize().padding(top = 56.dp, bottom = 120.dp)) {
                    SynthScreen(
                        Project().synth, 4, actions,
                        notes = NotesUi(clip, emptyList(), -1, PianoRollActions(setHarmony = {}), harmony),
                        browser = SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, emptyList(), current = SoundLibrary.SYNTH[1].name),
                        play = if (simple) null else PlayUi(),
                        record = { Box(Modifier.fillMaxWidth().height(record.dp)) },
                        simple = simple,
                    )
                }
            }
        }
        idle()
    }

    private fun touch(tag: String) {
        compose.onNodeWithTag(tag, useUnmergedTree = true).performTouchInput { down(center); advanceEventTime(120) }
        idle()
        compose.onNodeWithTag(tag, useUnmergedTree = true).performTouchInput { up() }
        idle()
    }

    /** « dès que j'allume « Accords », la touche suivante joue un accord ; éteint, elle rejoue une note. » */
    private fun chordsFollowTheirSwitch(layout: KeyLayout) {
        show(record = 0, layout = layout)
        fun play(): List<String> {
            heard.clear()
            compose.onNodeWithTag("key_60", useUnmergedTree = true).performScrollTo()
            touch("key_60")
            return heard.toList()
        }
        fun switch() { compose.onNodeWithTag("chord_keys").performScrollTo().performClick(); idle() }
        assertEquals(listOf("note 60", "off 60"), play())
        switch()
        assertEquals("« Accords » on", listOf("chord 60", "chord off 60"), play())
        switch()
        assertEquals("« Accords » off again", listOf("note 60", "off 60"), play())
    }

    @Test
    fun thePianoKeysPlayChordsOnceTurnedOn() = chordsFollowTheirSwitch(KeyLayout.TwoOctaves)

    @Test
    fun theScaleKeysPlayChordsOnceTurnedOn() = chordsFollowTheirSwitch(KeyLayout.Scale)

    /** « Pendant l'enregistrement, j'ouvre Gamme : des touches du clavier restent visibles et jouables. » */
    private fun theKeysStayWithTheScaleOpen(font: Boolean = false) {
        show(record = if (font) 130 else 100, harmony = Harmony(9, Scale.Minor))
        compose.onNodeWithTag("key_layout_Scale").performScrollTo()
        idle()
        val before = shown("keyboard")
        compose.onNodeWithTag("key_layout_Scale").performClick()
        idle()
        shot("c18t04_gamme${if (font) "_130" else ""}.png")
        assertTrue("the key's choice is there", has("key_root_0"))
        val keys = shown("keyboard")
        assertEquals("the keys did not move", before.top, keys.top, 2f)
        assertTrue("keys in sight: $keys in ${page()}", keys.height >= 60 * 2f)
        val tag = "key_69"
        assertTrue("$tag in sight", shown(tag).let { it.height >= 60 * 2f && it.width >= 60f })
        heard.clear()
        touch(tag)
        assertEquals(listOf("note 69", "off 69"), heard)
    }

    @Test
    fun theKeysStayInSightWithTheScaleOpen() = theKeysStayWithTheScaleOpen()

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-xhdpi")
    fun theKeysStayInSightWithTheScaleOpenOnASmallPhone() = theKeysStayWithTheScaleOpen()

    @Test
    @Config(fontScale = 1.3f)
    fun theKeysStayInSightWithTheScaleOpenInBigLetters() = theKeysStayWithTheScaleOpen(font = true)

    /** Lying down (a tablet), big letters: the key's choice does not squeeze the keys. */
    @Test
    @Config(qualifiers = "w960dp-h640dp-land-xhdpi", fontScale = 1.3f)
    fun lyingDownTheScaleDoesNotSqueezeTheKeys() {
        show(harmony = Harmony(9, Scale.Minor))
        val before = shown("keyboard").height
        compose.onNodeWithTag("key_layout_Scale").performClick()
        idle()
        shot("c18t04_gamme_couche.png")
        assertTrue("the key's choice is there", has("key_root_0"))
        assertEquals("the keys keep their height", before, shown("keyboard").height, 2f)
    }

    /** « Je ferme le mini clavier puis je lance la lecture : il reste fermé. » */
    @Test
    fun theFloatingKeyboardFoldedByHandStaysFolded() {
        show(record = 0)
        fun settings() = repeat(2) { compose.onNodeWithTag("sounds_save").performScrollTo(); idle() }
        settings()
        assertTrue("it opens by itself on a tall page", has("float_keyboard"))
        compose.onNodeWithTag("float_keyboard_fold", useUnmergedTree = true).performClick()
        idle()
        assertTrue(has("float_keyboard_open"))
        // The real keyboard back in sight for a moment (the page moved, the play bar came and went), then away again.
        compose.onNodeWithTag("keyboard").performScrollTo()
        idle()
        settings()
        assertFalse("it opened again by itself", has("float_keyboard"))
        assertTrue("its « Clavier » button", has("float_keyboard_open"))
        // Opened by hand: it follows again by itself.
        compose.onNodeWithTag("float_keyboard_open", useUnmergedTree = true).performClick()
        idle()
        compose.onNodeWithTag("keyboard").performScrollTo()
        idle()
        settings()
        assertTrue("opened by hand, it follows", has("float_keyboard"))
    }

    /** « Depuis la grille des notes, un bouton visible m'amène à « Gamme et accords » en une touche. » */
    private fun theGridLeadsToTheHarmony(half: Boolean) {
        show()
        compose.onNodeWithTag("mode_notes").performClick()
        idle()
        shot("c18t04_grille_${compose.onRoot().fetchSemanticsNode().size.width}.png")
        val button = shown("synth_to_harmony")
        assertTrue("the button is in sight with the grid: $button in ${page()}", button.height >= 30 * 2f && button.top >= page().top - 1f && button.bottom <= page().bottom)
        assertTrue("the grid is in sight", shown("piano_roll").height > 0f)
        if (half) assertTrue("half a screen of grid", shown("piano_roll").height >= compose.onRoot().fetchSemanticsNode().boundsInRoot.height / 2)
        assertFalse("not in sight yet", inSight("Progression"))
        compose.onNodeWithTag("synth_to_harmony").performClick()
        idle()
        shot("c18t04_harmonie_${compose.onRoot().fetchSemanticsNode().size.width}.png")
        assertTrue("« Gamme et accords » in sight", inSight("Progression"))
    }

    private fun inSight(text: String): Boolean =
        compose.onAllNodes(hasText(text), useUnmergedTree = true).fetchSemanticsNodes().any { it.boundsInRoot.height > 0f }

    @Test
    fun theGridLeadsToTheHarmonyInOneTouch() = theGridLeadsToTheHarmony(half = true)

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-xhdpi")
    fun theGridLeadsToTheHarmonyInOneTouchOnASmallPhone() = theGridLeadsToTheHarmony(half = false)

    /** A tablet lying down has the height for the foot; a phone lying down does not. */
    @Test
    @Config(qualifiers = "w1280dp-h800dp-land-xhdpi")
    fun theGridLeadsToTheHarmonyInOneTouchOnATabletLyingDown() = theGridLeadsToTheHarmony(half = false)
}
