package com.pocketstudio.app.mixer

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F36, SEA-86: the MIDI file sat at the very bottom of « Avancé », folded: whoever looked for it in Mix › Exporter
 * had to guess « Avancé » and scroll. It is now in plain sight, at the top of the card, « Avancé » closed.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class F36ExportMidiTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theMidiFileIsInSightAtTheTopWithAdvancedClosed() {
        compose.setContent {
            PocketStudioTheme { ExportCard(ExportUi().forProject(sceneBars = 4, hasSong = true), MixerActions(), hasSong = true) }
        }
        // « Avancé » closed: its own choices wait under it.
        compose.onNodeWithTag("export_format_Flac").assertDoesNotExist()
        compose.onNodeWithTag("export_midi").assertIsDisplayed()
        val midi = compose.onNodeWithTag("export_midi").getBoundsInRoot()
        val format = compose.onNodeWithTag("export_format_Wav").getBoundsInRoot()
        assertTrue("the MIDI file comes before the formats, not at the bottom", midi.bottom <= format.top)
    }

    @Test
    fun theMidiLineStepsAsideWhileAnExportRuns() {
        compose.setContent {
            PocketStudioTheme {
                ExportCard(ExportUi().forProject(sceneBars = 4, hasSong = true).copy(running = true), MixerActions(), hasSong = true)
            }
        }
        compose.onNodeWithTag("export_midi").assertDoesNotExist()
    }
}
