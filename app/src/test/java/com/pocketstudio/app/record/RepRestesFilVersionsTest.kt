package com.pocketstudio.app.record

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.AudioRecordingUi
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.SongVersion
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** V2-066: « pendant une prise, « Annuler » agit, ou la feuille des versions ne se ferme pas sans rien dire. » */
@RunWith(RobolectricTestRunner::class)
class RepRestesFilVersionsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** The sheet over a song with two versions, a take at the microphone running. */
    private fun duringATake(): RhythmViewModel {
        val app: Application = ApplicationProvider.getApplicationContext()
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.session.edit { p -> p.copy(songVersions = (1..2).map { SongVersion(at = it.toLong(), song = listOf(SongPart(0))) }) }
        vm._audioRecording.value = AudioRecordingUi(0, waiting = false, seconds = 3f, beatsLeft = 0)
        compose.setContent {
            val p by vm.project.collectAsState()
            PocketStudioTheme { SongVersionsContent(p, versionRows(p), SongVersionsActions(drop = vm::dropSongVersion)) }
        }
        return vm
    }

    private fun RhythmViewModel.ats() = project.value.songVersions.map { it.at }
    private val late get() = tr("D'autres changements ont suivi : utilise ↶ en haut pour revenir en arrière pas à pas.")

    /** Something else changed since the ✕: « Annuler » cannot, and says it in the sheet. */
    @Test
    fun anUndoThatCannotIsSaidInTheSheet() {
        val vm = duringATake()
        compose.onNodeWithTag("version_drop_0").performClick()
        compose.runOnIdle { vm.toggleHit(3, 6) }
        compose.onNodeWithTag("versions_undo_drop").performClick()
        compose.waitForIdle()
        assertEquals("the version is still gone", listOf(2L), vm.ats())
        compose.onNodeWithText(late).assertIsDisplayed()
        // Another ✕: its own « Annuler » again.
        compose.onNodeWithTag("version_drop_0").performClick()
        compose.onNodeWithText(late).assertDoesNotExist()
        compose.onNodeWithTag("versions_undo_drop").assertIsDisplayed()
        vm._audioRecording.value = null
    }

    @Test
    fun control_anUndoThatActsSaysNothingMore() {
        val vm = duringATake()
        compose.onNodeWithTag("version_drop_0").performClick()
        compose.onNodeWithTag("versions_undo_drop").performClick()
        compose.waitForIdle()
        assertEquals(listOf(1L, 2L), vm.ats())
        compose.onNodeWithText(late).assertDoesNotExist()
        compose.onNodeWithText("Version supprimée.").assertDoesNotExist()
        vm._audioRecording.value = null
    }
}
