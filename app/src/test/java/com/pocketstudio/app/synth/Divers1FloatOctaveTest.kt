package com.pocketstudio.app.synth

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.Harmony
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * SONS-28 (lot DIVERS-1): the octave label of the keyboard that follows matches the keys it shows
 * (tester: « Octave 3 » over keys named « Do 4 » to « Si 5 »). Guard: not reproduced since SEA-19.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w480dp-h900dp")
class Divers1FloatOctaveTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun theFloatingKeyboardOctaveLabelMatchesItsLowestKey() {
        compose.setContent {
            PocketStudioTheme {
                FloatingKeyboard(
                    visible = true, folded = false, onFold = {}, octave = 4, octaves = 2, keysHeight = 120.dp,
                    actions = SynthActions(), harmony = Harmony(), chordPads = false, keyOn = { _, _ -> }, keyOff = {},
                )
            }
        }
        compose.waitForIdle()
        val labels = compose.onAllNodesWithText("Octave ", substring = true).fetchSemanticsNodes()
            .flatMap { it.config.getOrElse(SemanticsProperties.Text) { emptyList() } }.map { it.text }
            .filter { Regex("""Octave \d+""").matches(it) }
        assertEquals("one octave label ($labels)", 1, labels.size)
        val shown = labels.single().removePrefix("Octave ").toInt()
        // The lowest key of octave 4 is MIDI 60: its spoken name carries the same octave number as the label.
        val low = compose.onNodeWithTag("float_key_60", useUnmergedTree = true).fetchSemanticsNode()
            .config.getOrElse(SemanticsProperties.ContentDescription) { emptyList() }.joinToString()
        assertTrue("lowest key « $low » vs « Octave $shown »", low.endsWith(" $shown") && low.startsWith("Do"))
    }
}
