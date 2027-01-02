package com.pocketstudio.app.export

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.TargetChoice
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * R-56-lufs: « J'exporte : le volume annoncé avant est celui du fichier rendu. » Seat n56c: « −8,0 » before, −9,9 in the file.
 * The Club and Auto targets are met on the loudest passage, the file's figure is the whole song's: the line says which one it gives.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class P25VolumeAnnonceTest {
    @get:Rule
    val compose = createComposeRule()

    private fun said(choice: TargetChoice, lufs: Double): String {
        val ui = ShareSheetUi(name = "Trap", seconds = 178, parts = 26, checks = emptyList(), projectName = "Trap", lufs = lufs, exportLufs = lufs,
            target = com.pocketstudio.app.mixer.TargetPick(choice))
        compose.setContent { PocketStudioTheme { ShareSheetContent(ui, ShareSheetActions(), simple = true) } }
        compose.waitForIdle()
        return compose.onNodeWithTag("share_loudness").fetchSemanticsNode().config[SemanticsProperties.Text].joinToString("") { it.text }
    }

    @Test
    fun theClubVolumeSaysItIsTheLoudestPassages() {
        val line = said(TargetChoice.CLUB, -8.0)
        assertTrue(line, "−8,0" in line && "passage le plus fort" in line)
    }

    /** Streaming is met over the whole song: the figure is the file's own. */
    @Test
    fun control_theStreamingVolumeIsTheWholeFiles() {
        val line = said(TargetChoice.STREAMING, -14.0)
        assertTrue(line, "−14,0" in line)
        assertFalse(line, "passage le plus fort" in line)
    }
}
