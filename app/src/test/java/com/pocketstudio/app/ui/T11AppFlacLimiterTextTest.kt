package com.pocketstudio.app.ui

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.mixer.ExportCard
import com.pocketstudio.app.mixer.MixerActions
import com.pocketstudio.app.mixer.advancedSummary
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 11, G5 (seat Ba, gesture 49, screen 51): FLAC with « Sans limiteur » chosen showed the chip selected and
 * « FLAC · sans limiteur » on the fold, while the line under it said the limiter stays. The chip, the fold and the
 * line now say the same: in M4A and FLAC the limiter stays.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h1600dp")
class T11AppFlacLimiterTextTest {
    @get:Rule
    val compose = createComposeRule()

    private val stays = "En M4A et en FLAC, le limiteur reste en place : sans lui, les pointes seraient écrêtées. Choisis WAV pour t'en passer."

    @Test
    fun flacSaysTheLimiterStaysEverywhere() {
        val ui = ExportUi(noLimiter = true, format = ExportFormat.Flac).forProject(sceneBars = 4, hasSong = true)
        compose.setContent { PocketStudioTheme { ExportCard(ui, MixerActions(), hasSong = true) } }
        compose.onNodeWithText(stays).assertExists()
        compose.onNodeWithTag("export_no_limiter").assertIsNotSelected().assertIsNotEnabled()
        assertFalse(advancedSummary(ui).joinToString { it.text }.contains("sans limiteur"))
    }

    @Test
    fun wavWithoutTheLimiterStillSaysSo() {
        val ui = ExportUi(noLimiter = true).forProject(sceneBars = 4, hasSong = true)
        compose.setContent { PocketStudioTheme { ExportCard(ui, MixerActions(), hasSong = true) } }
        compose.onNodeWithTag("export_advanced").performClick()
        compose.onNodeWithTag("export_no_limiter").assertIsSelected()
        assertTrue(advancedSummary(ui).joinToString { it.text }.contains("sans limiteur"))
    }
}

