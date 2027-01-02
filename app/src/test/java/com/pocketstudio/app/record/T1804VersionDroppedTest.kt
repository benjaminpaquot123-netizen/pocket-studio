package com.pocketstudio.app.record

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.SongVersion
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** V2-066: « Je touche ✕ d'une version : un message dit qu'elle est supprimée et propose de l'annuler sur place. » */
@RunWith(RobolectricTestRunner::class)
class T1804VersionDroppedTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** The sheet as the app opens it, over a song with [n] versions. */
    private fun sheet(n: Int, fontScale: Float = 1f): RhythmViewModel {
        val app: Application = ApplicationProvider.getApplicationContext()
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.session.edit { p -> p.copy(songVersions = (1..n).map { SongVersion(at = it.toLong(), song = listOf(SongPart(0))) }) }
        compose.setContent {
            val p by vm.project.collectAsState()
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                PocketStudioTheme { SongVersionsContent(p, versionRows(p), SongVersionsActions(drop = vm::dropSongVersion)) }
            }
        }
        return vm
    }

    private fun RhythmViewModel.ats() = project.value.songVersions.map { it.at }

    @Test
    fun aVersionDroppedIsSaidAndComesBackOnTheSpot() {
        val vm = sheet(2)
        compose.onNodeWithTag("version_drop_0").performClick()
        assertEquals(listOf(2L), vm.ats())
        compose.onNodeWithText("Version supprimée.").assertIsDisplayed()
        compose.onNodeWithTag("versions_undo_drop").assertIsDisplayed().performClick()
        assertEquals(listOf(1L, 2L), vm.ats())
        compose.onNodeWithTag("versions_undo_drop").assertDoesNotExist()
    }

    @Test
    fun theLastVersionToo() {
        val vm = sheet(1)
        compose.onNodeWithTag("version_drop_0").performClick()
        compose.onNodeWithTag("versions_undo_drop").assertIsDisplayed().performClick()
        assertEquals(listOf(1L), vm.ats())
    }

    /** The fresh review: the list scrolled down to the last of the eight, in big letters. */
    @Test
    fun theLastOfALongListIsUndoneInSight() {
        val vm = sheet(8, fontScale = 2f)
        compose.onNodeWithTag("version_drop_7").performScrollTo().performClick()
        assertEquals((1L..7L).toList(), vm.ats())
        compose.onNodeWithText("Version supprimée.").assertIsDisplayed()
        compose.onNodeWithTag("versions_undo_drop").assertIsDisplayed().performClick()
        assertEquals((1L..8L).toList(), vm.ats())
    }

    /** The second fresh review: ↶ waits for the end of a take at the mic, not this « Annuler ». */
    @Test
    fun duringATakeAtTheMicItComesBackToo() {
        val vm = sheet(2)
        vm._audioRecording.value = com.pocketstudio.app.rhythm.AudioRecordingUi(0, waiting = false, seconds = 3f, beatsLeft = 0)
        compose.onNodeWithTag("version_drop_0").performClick()
        compose.onNodeWithTag("versions_undo_drop").performClick()
        assertEquals(listOf(1L, 2L), vm.ats())
        vm._audioRecording.value = null
    }

    @Test
    fun control_nothingIsOfferedBeforeAnyDrop() {
        sheet(2)
        compose.onNodeWithTag("versions_undo_drop").assertDoesNotExist()
    }
}
