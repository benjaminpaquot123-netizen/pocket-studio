package com.pocketstudio.app.export

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.mixer.ExportCard
import com.pocketstudio.app.mixer.MixerActions
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.app.ui.mixerStrips
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.Locale

/** Lot C18T-55, « Prêt à partager ? »: V1-143, V1-240, C18-langues-29. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class C18t55ShareTest {
    @get:Rule
    val compose = createComposeRule()

    private val locale = Locale.getDefault()

    @After
    fun back() {
        Locale.setDefault(locale)
        I18n.lang = Lang.FR
    }

    private fun checks(listen: Int) = Project().let { shareChecks(it, mixerStrips(it), ShareLevels(), 8, listen) }

    private fun sheet(ui: ShareSheetUi, actions: ShareSheetActions, simple: Boolean = false) {
        compose.setContent { PocketStudioTheme { Box(Modifier.fillMaxSize()) { ShareSheetContent(ui, actions, page = true, simple = simple) } } }
        compose.waitForIdle()
    }

    /** V1-143: « B · sans le master » still on: said, with one touch back to the master. */
    @Test
    fun listeningWithoutTheMasterIsSaid() {
        var back = 0
        sheet(ShareSheetUi("Mon beat", seconds = 96, parts = 3, checks = checks(NativeEngine.LISTEN_WITHOUT)), ShareSheetActions(listenMaster = { back++ }))
        compose.onNodeWithTag("share_check_ok").assertDoesNotExist()
        compose.onNodeWithTag("share_check_without_master", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("share_fix_without_master").performScrollTo().performClick()
        assertEquals(1, back)
    }

    /** V1-143, the control: with the master, nothing about it. */
    @Test
    fun withTheMasterNothingIsSaid() {
        assertEquals(1, checks(NativeEngine.LISTEN_WITHOUT).size - checks(NativeEngine.LISTEN_MASTER).size)
    }

    /** V1-240: WAV chosen, « Sans limiteur » is in sight beside it; in M4A it has no sense. */
    @Test
    fun wavShowsNoLimiterBesideIt() {
        var touched = 0
        var format by mutableStateOf(ExportFormat.M4a)
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize()) {
                    ShareSheetContent(ShareSheetUi("Mon beat", seconds = 96, parts = 3, checks = emptyList(), format = format),
                        ShareSheetActions(setFormat = { format = it }, noLimiter = { touched++ }), page = true, simple = false)
                }
            }
        }
        compose.onNodeWithTag("share_no_limiter").assertDoesNotExist()
        compose.onNodeWithTag("share_format_Wav").performClick()
        compose.onNodeWithTag("share_no_limiter").assertIsDisplayed().performClick()
        assertEquals(1, touched)
    }

    /** V1-240: the same in Mix's export card, without opening « Avancé »; never twice once it is open. */
    @Test
    fun theExportCardShowsItBesideWav() {
        var ui by mutableStateOf(ExportUi().forProject(sceneBars = 4, hasSong = true))
        compose.setContent {
            PocketStudioTheme {
                androidx.compose.foundation.layout.Column(Modifier.verticalScrollForTest()) {
                    ExportCard(ui, MixerActions(setExportNoLimiter = { ui = ui.copy(noLimiter = it) }), hasSong = true)
                }
            }
        }
        compose.onNodeWithTag("export_wav_no_limiter").performScrollTo().performClick()
        assertTrue(ui.noLimiter)
        compose.onNodeWithTag("export_wav_no_limiter").assertIsSelected()
        compose.runOnIdle { ui = ui.copy(format = ExportFormat.M4a) }
        compose.onNodeWithTag("export_wav_no_limiter").assertDoesNotExist()
        compose.runOnIdle { ui = ui.copy(format = ExportFormat.Wav, what = ExportWhat.Stems) }
        compose.onNodeWithTag("export_wav_no_limiter").assertDoesNotExist()
        compose.runOnIdle { ui = ui.copy(what = ExportWhat.Song) }
        compose.onNodeWithTag("export_advanced").performScrollTo().performClick()
        compose.onNodeWithTag("export_no_limiter").performScrollTo().assertIsSelected()
        compose.onNodeWithTag("export_wav_no_limiter").assertDoesNotExist()
    }

    @androidx.compose.runtime.Composable
    private fun Modifier.verticalScrollForTest() = then(Modifier.verticalScroll(rememberScrollState()))

    /** C18-langues-29: the length keeps the app's digits on a phone set to Arabic. */
    @Test
    fun theShareLengthKeepsTheAppsDigitsOnAnArabicPhone() {
        Locale.setDefault(Locale.forLanguageTag("ar-EG"))
        I18n.lang = Lang.AR
        assertEquals("3:05", shareClock(185))
    }

    /** V1-240, big text on a phone: « Sans limiteur » stands on the WAV chip's own line, it costs the sheet no line more. */
    @Test
    @Config(qualifiers = "w411dp-h914dp-xxhdpi")
    @GraphicsMode(GraphicsMode.Mode.NATIVE) // real letter widths
    fun noLimiterStandsOnTheWavLineInBigText() {
        compose.setContent {
            com.pocketstudio.app.ui.UiScaled(1.3f) {
                PocketStudioTheme {
                    Box(Modifier.fillMaxSize()) {
                        ShareSheetContent(ShareSheetUi("Mon beat", seconds = 96, parts = 3, checks = emptyList(), format = ExportFormat.Wav), ShareSheetActions())
                    }
                }
            }
        }
        val wav = compose.onNodeWithTag("share_format_Wav").getUnclippedBoundsInRoot()
        val without = compose.onNodeWithTag("share_no_limiter").getUnclippedBoundsInRoot()
        assertEquals("one line: WAV ends at ${wav.right}, the button is ${without.right - without.left} wide, the line ends at ${compose.onNodeWithTag("share_name").getUnclippedBoundsInRoot().right}", wav.top.value, without.top.value, 1f)
    }
}
