package com.pocketstudio.app.midi

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F16, LP-62: « Quand je veux importer un fichier MIDI, je trouve un bouton pour l'importer » on the MIDI page,
 * even on a phone without MIDI (a file needs no keyboard).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class F16MidiImportTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theMidiPageHasAButtonToImportAMidiFile() {
        compose.setContent { PocketStudioTheme { MidiScreen(MidiUi(), MidiActions()) } }
        compose.onNodeWithText("Fichier MIDI", ignoreCase = true, useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("midi_import").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Importer des notes", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun itIsThereEvenWithoutMidiOnThePhone() {
        compose.setContent { PocketStudioTheme { MidiScreen(MidiUi(available = false), MidiActions()) } }
        compose.onNodeWithTag("midi_import").performScrollTo().assertIsDisplayed()
    }
}
