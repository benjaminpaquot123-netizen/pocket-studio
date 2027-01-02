package com.pocketstudio.app.export

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.ui.PocketStudioTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Tour 11, seat B a: WAV picked in the Mix, then « Partager » and « Autres fichiers »: the format
 * picked stays (the share sheet's own M4A no longer overwrites it on the way back).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h1600dp")
class T11AppShareKeepsMixFormatTest {
    @get:Rule
    val compose = createComposeRule()

    private val app = ApplicationProvider.getApplicationContext<Application>()

    @Test
    fun theFormatPickedInTheMixSurvivesOtherFiles() {
        File(app.filesDir, "projects").deleteRecursively()
        com.pocketstudio.app.projects.CurrentProject.set(app, "t11-share-" + System.nanoTime())
        SettingsStore.forgetForTests()
        SettingsStore.update(app) { it.copy(guideSeen = true) }
        app.getSharedPreferences(SharePrefs.PREFS, 0).edit().clear().commit()
        val prefs = SharePrefs(app)
        assertEquals(ExportFormat.M4a, prefs.format)
        val vm = RhythmViewModel(app)
        vm.setExportFormat(ExportFormat.Wav)
        compose.setContent {
            PocketStudioTheme {
                ShareSheetRoute(
                    vm, prefs, close = {}, toStructure = {}, toMixer = null,
                    // As the app does (AppRoot's carryShareFormat) on the way to the Mix's export card.
                    otherExports = { if (vm.export.value.format != ExportFormat.Flac) vm.setExportFormat(prefs.format) },
                )
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("share_other").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(ExportFormat.Wav, vm.export.value.format)
    }

    /** Review of T11: M4A picked in the share sheet, closed, opened again: M4A stays (the Mix's WAV no longer comes back). */
    @Test
    fun aFormatPickedInTheSheetSurvivesReopening() {
        File(app.filesDir, "projects").deleteRecursively()
        com.pocketstudio.app.projects.CurrentProject.set(app, "t11-share2-" + System.nanoTime())
        SettingsStore.forgetForTests()
        SettingsStore.update(app) { it.copy(guideSeen = true) }
        app.getSharedPreferences(SharePrefs.PREFS, 0).edit().clear().commit()
        val prefs = SharePrefs(app)
        val vm = RhythmViewModel(app)
        vm.setExportFormat(ExportFormat.Wav)
        var open by mutableStateOf(true)
        compose.setContent {
            PocketStudioTheme {
                if (open) ShareSheetRoute(vm, prefs, close = {}, toStructure = {}, toMixer = null, otherExports = {})
            }
        }
        compose.waitForIdle()
        assertEquals("the Mix's WAV is where the sheet starts", ExportFormat.Wav, prefs.format)
        compose.onNodeWithTag("share_format_M4a").performClick()
        compose.waitForIdle()
        assertEquals(ExportFormat.M4a, prefs.format)
        open = false
        compose.waitForIdle()
        compose.onNodeWithTag("share_format_M4a").assertDoesNotExist()
        open = true
        compose.waitForIdle()
        compose.onNodeWithTag("share_format_M4a").assertExists()
        assertEquals(ExportFormat.M4a, prefs.format)
    }
}
