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

/** Lot F31 (EXPORT 3): SEA-64. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class F31ListenTest {
    @get:Rule
    val compose = createComposeRule()

    private val app = ApplicationProvider.getApplicationContext<Application>()

    @Before
    fun french() { I18n.lang = Lang.FR }

    private fun text(tag: String): String =
        compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)
            ?.joinToString("") { it.text }.orEmpty()

    /** SEA-64: « Quand je touche n'importe où sur le bouton Écouter de l'onglet Envoyer, le morceau joue. » */
    @Test
    fun everyPartOfListenPlays() {
        var listens = 0
        val ui = ShareSheetUi("Mon tube", seconds = 180, parts = 3, checks = emptyList(), lufs = -13.0, exportLufs = -8.0,
            target = TargetPick(TargetChoice.CLUB, -9f))
        compose.setContent { PocketStudioTheme { ShareSheetContent(ui, ShareSheetActions(listen = { listens++ }), page = true) } }
        val node = compose.onNodeWithTag("share_listen").performScrollTo()
        val spots: List<(androidx.compose.ui.test.TouchInjectionScope) -> Offset> = listOf(
            { it.center }, { Offset(2f, 2f) }, { Offset(it.width - 2f, 2f) }, { Offset(2f, it.height - 2f) },
            { Offset(it.width - 2f, it.height - 2f) }, { Offset(it.width - 2f, it.height / 2f) },
        )
        val missed = spots.indices.filter { i ->
            val before = listens
            node.performTouchInput { click(spots[i](this)) }
            compose.waitForIdle()
            listens == before
        }
        assertEquals("touches on « Écouter » that did not play (0 = centre, 1-4 = corners, 5 = right edge)", emptyList<Int>(), missed)
    }
}
