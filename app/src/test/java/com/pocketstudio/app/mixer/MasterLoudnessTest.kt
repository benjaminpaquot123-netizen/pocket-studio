package com.pocketstudio.app.mixer

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.model.TargetChoice
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * C10 (tri COMPO): « Le volume annoncé pour mon export est celui que mesure le fichier, à 1 LU près ; sinon l'appli
 * dit l'écart. » The report reads the loudness measured on the render; when it is off the target by more than the
 * tolerance, the gap is said in words; within it, nothing is said.
 */
@RunWith(RobolectricTestRunner::class)
class MasterLoudnessTest {
    @get:Rule
    val compose = createComposeRule()

    private fun made(lufs: Double) = ExportUi(
        what = ExportWhat.Song, files = listOf(File("Mon-morceau.wav")), savedInMusic = true, loudness = lufs, truePeakDb = -1.5,
        seconds = 180.0, writtenFormat = ExportFormat.Wav, targetLufs = -8.0, targetChoice = TargetChoice.CLUB, targetWholeSong = true,
    )

    @Test
    fun aGapOfMoreThanOneLuIsSaid() {
        compose.setContent { PocketStudioTheme { ExportReportLine(made(-9.6)) } }
        compose.onNodeWithTag("export_report").assertTextContains("9,6 LUFS", substring = true)
        compose.onAllNodesWithTag("export_short").assertCountEquals(1)
    }

    @Test
    fun onTheTargetNothingIsSaid() {
        compose.setContent { PocketStudioTheme { ExportReportLine(made(-8.3)) } }
        compose.onAllNodesWithTag("export_short").assertCountEquals(0)
    }
}
