package com.pocketstudio.app.synth

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.SynthPatch
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 11, lot S, T17 (TRI-ECRANS-10:100): « En paysage sur tablette, le clavier a une taille jouable. »
 * Lying down, the keys were capped at a phone's 220 dp: on an 11" tablet they stood in the bottom third, about 180 dp
 * of nothing above them. Also T9 (TRI-ECRANS-10:93, « Sur tablette, la grille du piano roll remplit la hauteur. »):
 * not reproduced in the app, the grid is given the tablet's height (only the bare piano-roll captures, which pass a
 * fixed 300 dp, left room under it); the proof is [theGridFillsAnUprightTablet].
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Tour11SLandKeysTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land-hdpi")
    fun theKeysTakeTheirRoomOnATabletLyingDown() {
        compose.setContent { PocketStudioTheme { SynthScreen(patch = SynthPatch.PRESETS[2].second, octave = 4, actions = SynthActions()) } }
        compose.waitForIdle()
        val h = with(compose.density) { compose.onNodeWithTag("keyboard").fetchSemanticsNode().size.height.toDp() }
        assertTrue("the keys are $h high on an 800 dp tablet lying down", h >= 280.dp)
    }

    @Test
    @Config(qualifiers = "w800dp-h360dp-land-hdpi")
    fun aPhoneLyingDownKeepsItsKeys() {
        compose.setContent { PocketStudioTheme { SynthScreen(patch = SynthPatch.PRESETS[2].second, octave = 4, actions = SynthActions()) } }
        compose.waitForIdle()
        val h = with(compose.density) { compose.onNodeWithTag("keyboard").fetchSemanticsNode().size.height.toDp() }
        assertTrue("the keys are $h high on a phone lying down", h in 110.dp..220.dp)
    }

    @Test
    @Config(qualifiers = "w800dp-h1280dp-port-hdpi")
    fun theGridFillsAnUprightTablet() {
        val notes = listOf(60, 64, 67, 72).mapIndexed { i, p -> com.pocketstudio.model.Note(start = i * 96, length = 72, pitch = p, velocity = 1f) }
        compose.setContent {
            PocketStudioTheme {
                SynthScreen(
                    patch = SynthPatch.PRESETS[2].second, octave = 4, actions = SynthActions(),
                    notes = NotesUi(com.pocketstudio.model.NoteClip(16, notes), emptyList(), playStep = -1, actions = PianoRollActions(),
                        harmony = com.pocketstudio.model.Harmony(0, com.pocketstudio.model.Scale.Major)),
                    startWithNotes = true,
                )
            }
        }
        compose.waitForIdle()
        // The rows in sight (the grid's box clipped by the roll's own scroll), not the whole scrolled grid.
        val seen = with(compose.density) { compose.onNodeWithTag("piano_roll").fetchSemanticsNode().boundsInRoot.height.toDp() }
        assertTrue("the grid shows $seen of rows on an upright tablet", seen >= 560.dp)
    }
}
