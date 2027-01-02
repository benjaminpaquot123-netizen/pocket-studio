package com.pocketstudio.app.mixer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.export.ExportOptions
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.app.rhythm.stemSkips
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot REP-T17-MIX: the export card says the format chosen (T12-41), the bars asked for (MIX-PARTIES), the bits' change until a choice changes it (MIX-BITS). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h1600dp")
class RepT17MixExportTest {
    @get:Rule
    val compose = createComposeRule()

    private var ui by mutableStateOf(ExportUi())

    private fun shown(): String = compose.onAllNodes(SemanticsMatcher("text") { true }, useUnmergedTree = true).fetchSemanticsNodes()
        .flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }.joinToString("\n") { it.text }

    @Test
    fun advancedClosedSaysTheFormatChosen() {
        for ((format, word) in listOf(ExportFormat.Wav to "WAV", ExportFormat.Flac to "FLAC", ExportFormat.M4a to "M4A")) {
            val said = advancedSummary(ExportUi(format = format))
            val formats = said.map { it.text }.filter { it in listOf("WAV", "FLAC", "M4A") }
            assertEquals("$format", listOf(word), formats)
            assertEquals("$format marked as changed", format != ExportFormat.Wav, said.first { it.text == word }.changed)
        }
    }

    private fun stems(pro: ExportOptions): String {
        val beat = Project(drums = DrumPattern(steps = 16).toggle(0, 0)).sanitized()
        ui = ExportUi(what = ExportWhat.Stems, pro = pro)
        compose.setContent { PocketStudioTheme { ExportCard(ui, MixerActions(), hasSong = true, stemSkips = stemSkips(beat, true, mapOf(0 to "Ma batterie"))) } }
        compose.waitForIdle()
        return shown()
    }

    @Test
    fun trackByTrackOfOnePartSaysThatPart() {
        val text = stems(ExportOptions(part = 1))
        assertFalse(text, "sur tout le morceau" in text)
        assertTrue(text, "Tu recevras un fichier WAV par piste, sur la partie 2 : Ma batterie." in text)
    }

    @Test
    fun trackByTrackOfSomeBarsSaysThoseBars() {
        val text = stems(ExportOptions(fromBar = 5, toBar = 8))
        assertFalse(text, "sur tout le morceau" in text)
        assertTrue(text, "Tu recevras un fichier WAV par piste, de la mesure 5 à la mesure 8 : Ma batterie." in text)
    }

    @Test
    fun trackByTrackOfTheWholeSongStillSaysIt() = stems(ExportOptions()).let { assertTrue(it, "sur tout le morceau : Ma batterie." in it) }

    @Test
    fun theBitsSentenceLeavesAtMyNextChoice() {
        ui = ExportUi(what = ExportWhat.Stems)
        compose.setContent { PocketStudioTheme { ExportCard(ui, MixerActions(setExportWhat = { ui = ui.copy(what = it) }), hasSong = true) } }
        compose.waitForIdle()
        compose.onNodeWithTag("export_what_Stems").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("export_bits_changed").assertExists()
        // The export's own progress is not a choice of mine: the sentence stays.
        ui = ui.copy(running = true, progress = 0.4f, stage = "x")
        compose.waitForIdle()
        compose.onNodeWithTag("export_bits_changed").assertExists()
        ui = ui.copy(running = false, noLimiter = false, cdRate = true)
        compose.waitForIdle()
        compose.onNodeWithTag("export_bits_changed").assertDoesNotExist()
    }
}
