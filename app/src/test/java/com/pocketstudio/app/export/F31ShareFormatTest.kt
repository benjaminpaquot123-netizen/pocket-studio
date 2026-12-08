package com.pocketstudio.app.export

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.mixer.MasterLoudnessPanel
import com.pocketstudio.app.mixer.TargetPick
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.TargetChoice
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** Lot F31 (EXPORT 3): SEA-66. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class F31ShareFormatTest {
    @get:Rule
    val compose = createComposeRule()

    private val app = ApplicationProvider.getApplicationContext<Application>()

    @Before
    fun french() { I18n.lang = Lang.FR }

    private fun text(tag: String): String =
        compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)
            ?.joinToString("") { it.text }.orEmpty()

    /**
     * SEA-66: « Quand je passe de Simple à Pro, le format choisi (M4A) reste le même. » The share page showed M4A;
     * the Mix's files (Pro) stayed on their own WAV, whatever way one went to Pro.
     */
    @Test
    fun theFormatShownOnTheSharePageIsTheMixs() {
        File(app.filesDir, "projects").deleteRecursively()
        com.pocketstudio.app.projects.CurrentProject.set(app, "f31-format-" + System.nanoTime())
        SettingsStore.forgetForTests()
        SettingsStore.update(app) { it.copy(guideSeen = true) }
        app.getSharedPreferences(SharePrefs.PREFS, 0).edit().clear().commit()
        val prefs = SharePrefs(app)
        val vm = RhythmViewModel(app)
        assertEquals(ExportFormat.Wav, vm.export.value.format)
        compose.setContent { PocketStudioTheme { ShareSheetRoute(vm, prefs, close = {}, toStructure = {}, toMixer = null, otherExports = {}, page = true) } }
        compose.waitForIdle()
        assertEquals("the page shows M4A", ExportFormat.M4a, prefs.format)
        assertEquals("Pro's files start from the M4A shown", ExportFormat.M4a, vm.export.value.format)
        compose.onNodeWithTag("share_format_Wav").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("WAV picked on the page is Pro's too", ExportFormat.Wav, vm.export.value.format)
        compose.onNodeWithTag("share_format_M4a").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(ExportFormat.M4a, vm.export.value.format)
    }
}
