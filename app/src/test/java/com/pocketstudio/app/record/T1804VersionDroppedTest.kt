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
    private fun sheet(n: Int): RhythmViewModel {
        val app: Application = ApplicationProvider.getApplicationContext()
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.session.edit { p -> p.copy(songVersions = (1..n).map { SongVersion(at = it.toLong(), song = listOf(SongPart(0))) }) }
        compose.setContent {
            val p by vm.project.collectAsState()
            PocketStudioTheme { SongVersionsContent(p, versionRows(p), SongVersionsActions(drop = vm::dropSongVersion)) }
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

    @Test
    fun control_nothingIsOfferedBeforeAnyDrop() {
        sheet(2)
        compose.onNodeWithTag("versions_undo_drop").assertDoesNotExist()
    }
}
