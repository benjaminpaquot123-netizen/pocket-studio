package com.pocketstudio.app.midi

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
        // Touch does nothing, and TalkBack or a keyboard cannot reach them either (review: semantic clicks).
        compose.onNodeWithTag("t_controller", useUnmergedTree = true).assertDoesNotExist()
        compose.onNodeWithTag("t_knobs", useUnmergedTree = true).assertDoesNotExist()
        compose.onNodeWithTag("midi_greyed_controller").performScrollTo().performTouchInput { click() }
        compose.onNodeWithTag("midi_greyed_knobs").performScrollTo().performTouchInput { click() }
        assertEquals("the controller's and the knobs' settings must not answer without MIDI", 0, touched)
        compose.onNodeWithTag("midi_import").performScrollTo().assertIsEnabled()
    }

    /** Review of the lot: a finger that starts on a greyed card still scrolls the page. */
    @Test
    fun withoutMidiADragOnAGreyedCardStillScrollsThePage() {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.height(500.dp)) {
                    MidiScreen(
                        MidiUi(available = false), MidiActions(),
                        controller = { Button(onClick = {}, modifier = Modifier.height(300.dp)) { Text("c") } },
                    )
                }
            }
        }
        val card = compose.onNodeWithTag("midi_greyed_controller")
        val before = card.getUnclippedBoundsInRoot().top
        card.performTouchInput { swipeUp(startY = centerY, endY = centerY - 150f) }
        compose.waitForIdle()
        val after = compose.onNodeWithTag("midi_greyed_controller").getUnclippedBoundsInRoot().top
        assertTrue("the page must scroll from a greyed card ($before -> $after)", after < before - 20.dp)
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
