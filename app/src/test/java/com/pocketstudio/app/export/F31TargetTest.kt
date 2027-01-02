package com.pocketstudio.app.export

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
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

/** Lot F31 (EXPORT 3): SEA-67. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class F31TargetTest {
    @get:Rule
    val compose = createComposeRule()

    private val app = ApplicationProvider.getApplicationContext<Application>()

    @Before
    fun french() { I18n.lang = Lang.FR }

    private fun text(tag: String): String =
        compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)
            ?.joinToString("") { it.text }.orEmpty()

    /**
     * SEA-67: « Quand je choisis une cible de volume (Club, Streaming…), le texte et le niveau affichés correspondent à
     * cette cible, en Simple comme en Pro. » The share line, in both modes, says the target's level and words.
     */
    @Test
    fun theShareLineSaysTheTargetInBothModes() {
        var simple by androidx.compose.runtime.mutableStateOf(true)
        val ui = ShareSheetUi("Mon tube", seconds = 180, parts = 3, checks = emptyList(), lufs = -13.0, exportLufs = -8.0,
            target = TargetPick(TargetChoice.CLUB, -9f))
        compose.setContent { PocketStudioTheme { ShareSheetContent(ui, ShareSheetActions(), page = simple, simple = simple) } }
        for (s in listOf(true, false)) {
            simple = s
            compose.waitForIdle()
            val line = text("share_loudness")
            assertTrue("mode simple=$s: « $line » says Club's −8,0", line.contains("−8,0") && line.contains("club"))
            assertFalse("mode simple=$s: « $line » never says streaming under Club", line.contains("streaming"))
        }
    }

    /**
     * SEA-67, Mix: « Volume −14,0 · comme la musique en streaming » heard under « Club » and nothing said of Club: the
     * panel now says the target aimed at and where the song is, in the same words.
     */
    @Test
    fun theMixSaysWhereTheSongIsAgainstItsTarget() {
        val values = FloatArray(8) { NativeEngine.LOUDNESS_NONE }.also { it[NativeEngine.LOUDNESS_SHORT_TERM] = -14f }
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    MasterLoudnessPanel({ values }, TargetChoice.CLUB, null, -9f, { _, _ -> })
                }
            }
        }
        val line = text("loudness_vs_target")
        assertTrue("« $line » names Club and its −8", line.contains("Club") && line.contains("−8"))
        assertTrue("« $line » says where the song is (−14,0)", line.contains("−14,0"))
    }
}
