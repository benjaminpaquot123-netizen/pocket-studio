package com.pocketstudio.app.midi

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot ACID-ASSIST-1, LP-64: « Quand mon appareil ne gère pas le MIDI, la page le dit clairement une seule fois et les
 * réglages MIDI sont grisés. » Without MIDI the clock switches, MIDI learn, the controller's and the automatic knobs'
 * cards were all still live; the MIDI file import (no keyboard needed) stays.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h2400dp")
class AcidAssist1MidiTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun withoutMidiThePageSaysItOnceAndGreysTheMidiSettings() {
        var touched = 0
        compose.setContent {
            PocketStudioTheme {
                MidiScreen(
                    MidiUi(available = false), MidiActions(),
                    learn = LearnUi(),
                    controller = { Button(onClick = { touched++ }, modifier = Modifier.testTag("t_controller")) { Text("c") } },
                    autoKnobs = { Button(onClick = { touched++ }, modifier = Modifier.testTag("t_knobs")) { Text("k") } },
                )
            }
        }
        assertEquals(1, compose.onAllNodesWithText("Cet appareil ne gère pas le MIDI.", substring = true, useUnmergedTree = true).fetchSemanticsNodes().size)
        compose.onNodeWithTag("midi_follow").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithTag("midi_send_clock").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithTag("midi_learn_add").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithTag("t_controller", useUnmergedTree = true).performScrollTo().performClick()
        compose.onNodeWithTag("t_knobs", useUnmergedTree = true).performScrollTo().performClick()
        assertEquals("the controller's and the knobs' settings must not answer without MIDI", 0, touched)
        compose.onNodeWithTag("midi_import").performScrollTo().assertIsEnabled()
    }

    @Test
    fun withMidiEverythingAnswers() {
        var touched = 0
        compose.setContent {
            PocketStudioTheme {
                MidiScreen(
                    MidiUi(available = true), MidiActions(),
                    controller = { Button(onClick = { touched++ }, modifier = Modifier.testTag("t_controller")) { Text("c") } },
                )
            }
        }
        compose.onNodeWithTag("midi_follow").performScrollTo().assertIsEnabled()
        compose.onNodeWithTag("midi_learn_add").performScrollTo().assertIsEnabled()
        compose.onNodeWithTag("t_controller").performScrollTo().performClick()
        assertEquals(1, touched)
    }
}
