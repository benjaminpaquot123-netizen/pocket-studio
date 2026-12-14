package com.pocketstudio.app

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.Palettes
import com.pocketstudio.ui.PocketStudioTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.export.ExportOptions
import com.pocketstudio.app.export.ExportOptionsPanel
import com.pocketstudio.app.export.MyExport
import com.pocketstudio.app.export.MyExportsDialog
import com.pocketstudio.app.mixer.AutomationActions
import com.pocketstudio.app.mixer.AutomationCard
import com.pocketstudio.app.mixer.AutomationUi
import com.pocketstudio.app.mixer.MasterProActions
import com.pocketstudio.app.mixer.MasterProController
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Channel
import com.pocketstudio.model.Insert
import com.pocketstudio.model.Project
import com.pocketstudio.ui.NeonCard
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 13 (MIX-EXPORT): the screens the lot touched, whole, on a small phone (360 dp), at the phone's
 * default font size and at « Grand » (130 %): the stems' « Fichier final » with its Bits row (S-g20), the
 * automation card with one drawn curve (P-G1, P-g11), « Mes fichiers » with a real size (P-g14).
 * Images: app/screenshots/t13_*.png and t13_*_130.png.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h1400dp-xxhdpi")
open class T13MixExportShots {
    @get:Rule
    val compose = createComposeRule()

    protected open val suffix = ""

    /** The phone's font size (1.3 = « Grand »), over the density's, as [ScreenshotTest] does. */
    protected open val fontScale = 1f

    /**
     * Not a [ScreenshotTest]: these screens are already in the census under their own shots
     * (ScreenshotTest.automation, ShareScreenshotTest.myFiles, MasterProScreenshotTest), kept once there.
     */
    private fun shoot(name: String, prepare: () -> Unit = {}, dialog: Boolean = false, content: @Composable () -> Unit) {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale * fontScale)) {
                PocketStudioTheme(Palettes.Studio) {
                    Box(Modifier.fillMaxSize().background(Neon.Background)) { content() }
                }
            }
        }
        prepare()
        // A dialog is its own window: shoot that window, at the phone's font size (set in @Config too).
        (if (dialog) compose.onNode(androidx.compose.ui.test.isDialog()) else compose.onRoot()).captureRoboImage("screenshots/$name.png")
    }

    private fun actions() = MasterProActions(
        MasterProController(CoroutineScope(Dispatchers.Unconfined), ApplicationProvider.getApplicationContext(), MutableStateFlow(Project()), { _, _ -> }, {}, { _, _, _ -> }, {}, { "shot" }),
    )

    @Test
    fun stemsFile() = shoot("t13_stems_file$suffix", prepare = {
        compose.onNodeWithTag("export_final").performClick()
        compose.waitForIdle()
    }) {
        val export = ExportUi(what = ExportWhat.Stems, parts = 5, songBars = 64, pro = ExportOptions(bits = 24))
        Column(Modifier.verticalScroll(rememberScrollState())) { NeonCard { ExportOptionsPanel(export, hasSong = true, actions()) } }
    }

    @Test
    fun drawnCurve() = shoot("t13_automation$suffix") {
        val lane = AutomationLane(AutoTarget(AutoTarget.VOLUME, 2)).withPoint(0, 0.2f).withPoint(6, 0.8f).withPoint(12, 0.4f)
        Column(Modifier.padding(12.dp)) {
            AutomationCard(AutomationUi(listOf(lane), 16), List(16) { Channel() }, List(4) { Insert() }, AutomationActions())
        }
    }

    @Test
    fun myFiles() = shoot("t13_my_files$suffix", dialog = true) {
        MyExportsDialog(
            shown = listOf(
                MyExport("Retro techno.wav", Uri.parse("content://media/external/audio/media/7"), 72_351_744L, 1_794_160_141, "audio/wav"),
                MyExport("Retro techno-03-accords.wav", Uri.parse("content://media/external/audio/media/8"), 24_117_248L, 1_794_160_100, "audio/wav"),
            ),
        ) {}
    }
}

/** The same screens with the phone's font at « Grand » (130 %). */
@Config(qualifiers = "w360dp-h1400dp-xxhdpi", fontScale = 1.3f)
class T13MixExportLargeTextShots : T13MixExportShots() {
    // The phone's own font scale (@Config) reaches the dialog's window; the density override, the rest.
    override val fontScale = 1f
    override val suffix = "_130"
}
