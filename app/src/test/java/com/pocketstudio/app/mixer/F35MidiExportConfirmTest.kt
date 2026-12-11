package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Lot MIXEUR-1, SEA-56 (seat: « export_midi | rien »): the MIDI line sits at the card's top, its result was written
 * under the « Créer le fichier » button far below. The confirmation now shows right under the line that was touched.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class F35MidiExportConfirmTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theMidiConfirmationShowsUnderTheLineTouched() {
        val export = mutableStateOf(ExportUi(what = ExportWhat.Song))
        val actions = MixerActions(exportMidi = {
            export.value = export.value.copy(files = listOf(File("Ma-Mix-morceau-20261211-101500.mid")), savedInMusic = true)
        })
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Spacer(Modifier.height(1200.dp))
                    ExportCard(export.value, actions, hasSong = true)
                }
            }
        }
        compose.onNodeWithTag("export_midi").performScrollTo().performClick()
        repeat(10) { compose.mainClock.advanceTimeBy(200); compose.waitForIdle() }
        compose.onNodeWithTag("export_midi").assertIsDisplayed()
        compose.onNodeWithTag("export_midi_done").assertIsDisplayed()
    }
}
