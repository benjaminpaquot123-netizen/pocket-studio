package com.pocketstudio.app.export

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.mixer.MasterProActions
import com.pocketstudio.app.mixer.MasterProController
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 12, S-g20 (seat Ba #223): « 24 bits » chosen in « Fichier final », then « Pistes séparées »: the bits
 * row stays shown with « 24 bits » lit, and the files are written in 24 bits (not 32 float, row hidden).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h1600dp-xxhdpi")
class T13StemBitsTest {
    @get:Rule
    val compose = createComposeRule()

    private fun actions() = MasterProActions(
        MasterProController(CoroutineScope(Dispatchers.Unconfined), ApplicationProvider.getApplicationContext(), MutableStateFlow(Project()), { _, _ -> }, {}, { _, _, _ -> }, {}, { "shot" }),
    )

    @Test
    fun sg20_twentyFourBitsChosenStaysShownAndKeptForStems() {
        val export = ExportUi(what = ExportWhat.Stems, parts = 5, songBars = 64, pro = ExportOptions(bits = 24))
        val actions = actions()
        compose.setContent { PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { ExportOptionsPanel(export, hasSong = true, actions) } } }
        compose.onNodeWithTag("export_final").performClick()
        compose.onNodeWithTag("export_bits_24").assertIsSelected()
        assertEquals(24, export.pro.bitsFor(export.format, export.limited, export.bits16))
    }

    /** Relecture: 24 bits without a limiter can clip a peak over 0 dB; the panel says so, 32 float does not need it. */
    @Test
    fun sg20_fewerBitsWithoutALimiterWarnOfClipping() {
        val pro = androidx.compose.runtime.mutableStateOf(ExportOptions(bits = 24))
        val actions = actions()
        compose.setContent {
            val export = ExportUi(what = ExportWhat.Stems, parts = 5, songBars = 64, pro = pro.value)
            PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { ExportOptionsPanel(export, hasSong = true, actions) } }
        }
        compose.onNodeWithTag("export_final").performClick()
        compose.onNodeWithTag("export_bits_clip").assertExists()
        pro.value = ExportOptions(bits = 32)
        compose.waitForIdle()
        compose.onNodeWithTag("export_bits_clip").assertDoesNotExist()
    }
}
