package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.export.ShareSheetActions
import com.pocketstudio.app.export.ShareSheetContent
import com.pocketstudio.app.export.ShareSheetUi
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.model.TargetChoice
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Lot T18-06, V2-087: « Après un envoi, je retrouve le choix du volume avant d'en refaire un. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class T1806VolumeApresEnvoiTest {
    @get:Rule
    val compose = createComposeRule()

    @Test fun theVolumeChoiceIsInSightOnceTheFileIsMade() = afterAnExport(640, ExportFormat.Wav)

    /** The Mix between the app's bars. */
    @Test fun theVolumeChoiceIsInSightBetweenTheBars() = afterAnExport(500, ExportFormat.M4a)

    /** « Avancé » open (FLAC opens it): its panel stood between the volume and the button. */
    @Test fun theVolumeChoiceIsInSightWithAdvancedOpen() = afterAnExport(500, ExportFormat.Flac)

    private fun afterAnExport(room: Int, format: ExportFormat) {
        val export = mutableStateOf(ExportUi(what = ExportWhat.Song, format = format))
        var chosen: TargetChoice? = null
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.height(room.dp).verticalScroll(rememberScrollState())) {
                    Spacer(Modifier.height(1200.dp))
                    ExportCard(export.value, MixerActions(chooseTarget = { c, _ -> chosen = c }), hasSong = true, target = TargetPick(TargetChoice.CLUB))
                }
            }
        }
        compose.onNodeWithTag("export").performScrollTo()
        compose.waitForIdle()
        export.value = export.value.copy(
            files = listOf(File("Ma-Mix-club-20261104-201500.wav")), savedInMusic = true, loudness = -8.1, truePeakDb = -1.2, seconds = 158.0,
            writtenFormat = format, targetLufs = -8.0, targetChoice = TargetChoice.CLUB, targetWholeSong = false,
        )
        repeat(10) { compose.mainClock.advanceTimeBy(200); compose.waitForIdle() }
        compose.onRoot().captureRoboImage("build/t1806/volume-$room-$format.png")
        listOf("export_summary", "export_report", "share", "export").forEach { compose.onNodeWithTag(it).assertIsDisplayed() }
        quickTargets(TargetChoice.CLUB).forEach { compose.onNodeWithTag("export_target_${it.name}").assertIsDisplayed() }
        compose.onNodeWithTag("export_target_${TargetChoice.STREAMING.name}").performClick()
        compose.waitForIdle()
        assertEquals("the volume touched without scrolling", TargetChoice.STREAMING, chosen)
    }

    /** « Prêt à partager ? » after a share: its volume is in sight without a scroll, or one « ↓ La suite » away, never gone. */
    @Test
    fun theShareSheetKeepsItsVolumeAfterAShare() {
        var chosen: TargetChoice? = null
        val done = mutableStateOf<String?>(null)
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxWidth().height(640.dp)) {
                    ShareSheetContent(
                        ShareSheetUi(name = "Mon tube", seconds = 180, parts = 3, checks = emptyList(), done = done.value, target = TargetPick(TargetChoice.CLUB)),
                        ShareSheetActions(chooseTarget = { chosen = it }), page = true, simple = true,
                    )
                }
            }
        }
        done.value = "Sauvegardé dans Musique › BenStudio : Mon-tube.m4a"
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/t1806/fiche-apres-envoi.png")
        compose.onNodeWithTag("share_target_${TargetChoice.STREAMING.name}").performScrollTo().assertIsDisplayed().performClick()
        compose.waitForIdle()
        assertEquals(TargetChoice.STREAMING, chosen)
    }
}
