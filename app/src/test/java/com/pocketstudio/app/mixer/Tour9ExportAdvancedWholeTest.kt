package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.model.Project
import com.pocketstudio.model.TargetChoice
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Tour 9, lot « tuto-fix-0.22.1 » (T35, seat d, screen 225): the Mix brought « Autres fichiers » into view by its foot
 * (the file made, « Partager »), and the « Avancé » title above was left cut in half at the top, under the tempo bar.
 * « Le titre « Avancé » se lit en entier, sous la barre du tempo. »: after the Mix brings the export card into view
 * (« Autres exports », or a file just made), the title is whole or wholly out of sight, never cut.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-port-hdpi")
class Tour9ExportAdvancedWholeTest {
    @get:Rule
    val compose = createComposeRule()

    private val made = ExportUi(
        what = ExportWhat.Song, files = listOf(File("Mon-morceau-club-20261129-084629.wav")), savedInMusic = true, loudness = -8.0, truePeakDb = -3.5,
        seconds = 233.0, writtenFormat = ExportFormat.Wav, targetLufs = -8.0, targetChoice = TargetChoice.AUTO, targetWholeSong = true,
    )

    private fun settle() = repeat(12) { compose.mainClock.advanceTimeBy(200); compose.waitForIdle() }

    /** The « Avancé » title's top cut by the list's top edge: null when whole or out of sight. */
    private fun cut(): String? {
        val n = compose.onAllNodes(hasTestTag("export_advanced"), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull() ?: return null
        val seen = n.boundsInRoot
        val whole = n.size.height.toFloat()
        return if (seen.height > 0.5f && seen.height < whole - 0.5f) "${seen.height.toInt()} of ${whole.toInt()} px seen" else null
    }

    @Test
    fun otherExportsBringTheCardWithItsTitleWhole() {
        val p = Project()
        var h by mutableStateOf(500)
        compose.setContent {
            key(h) {
                PocketStudioTheme {
                    Box(Modifier.fillMaxWidth().height(h.dp)) {
                        MixerScreen(p.mixer.channels, { FloatArray(32) }, MixerActions(), export = made, hasSong = true, focus = Where.Export)
                    }
                }
            }
        }
        val wrong = ArrayList<String>()
        for (height in 420..900 step 9) {
            h = height
            settle()
            cut()?.let { wrong += "${height} dp: $it" }
        }
        assertTrue("« Avancé » cut at the top after « Autres exports »:\n" + wrong.joinToString("\n"), wrong.isEmpty())
    }

    @Test
    fun aFileMadeComesIntoViewWithTheTitleWhole() {
        val p = Project()
        var h by mutableStateOf(500)
        val export = mutableStateOf(ExportUi(what = ExportWhat.Song))
        compose.setContent {
            key(h) {
                PocketStudioTheme {
                    Box(Modifier.fillMaxWidth().height(h.dp)) {
                        MixerScreen(p.mixer.channels, { FloatArray(32) }, MixerActions(), export = export.value, hasSong = true)
                    }
                }
            }
        }
        val wrong = ArrayList<String>()
        for (height in 420..900 step 9) {
            export.value = ExportUi(what = ExportWhat.Song)
            h = height
            settle()
            export.value = made
            settle()
            cut()?.let { wrong += "${height} dp: $it" }
        }
        assertTrue("« Avancé » cut at the top once the file is made:\n" + wrong.joinToString("\n"), wrong.isEmpty())
    }
}
