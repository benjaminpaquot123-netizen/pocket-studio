package com.pocketstudio.app.remix

import android.net.ConnectivityManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongSection
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File

/** CHERCHE-18, zone remix (red tests, nothing repaired): a song put in the project, the model's question. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixImportTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun cancelWhileThePartsAreSoughtAddsNothing() {
        val set = StemSet(File("boys"), "Boys", 200.0, 0L, SongInfo(bpm = 113.0, firstBeat = 0.2, root = 9, minor = true))
        val parts = CompletableDeferred<List<SongSection>>()
        var open by mutableStateOf(true)
        var puts = 0
        compose.setContent {
            PocketStudioTheme {
                if (open) SongImportSheet(set, Project(tempoBpm = 120.0), sections = { parts.await() }, put = { _, _ -> puts++ }, cancel = { open = false })
            }
        }
        compose.onNodeWithTag("import_go").performClick()
        compose.waitForIdle()
        assertEquals("the parts are still being read: nothing in yet", 0, puts)
        compose.onNodeWithTag("import_cancel").performClick()
        compose.waitForIdle()
        assertEquals("« Annuler » was touched and the song went in all the same", 0, puts)
    }

    @Test
    fun withoutAnyNetworkTheModelsQuestionNeverSaysWifi() {
        val cm = ApplicationProvider.getApplicationContext<android.app.Application>().getSystemService(ConnectivityManager::class.java)
        shadowOf(cm).setActiveNetworkInfo(null)
        assertNull("the phone has no network at all", cm.activeNetwork)
        compose.setContent {
            PocketStudioTheme { RemixScreen(RemixUi(false, SeparationState.Idle, emptyList(), home = true), RemixActions()) }
        }
        compose.onNodeWithTag("remix_pick").performClick()
        compose.onNodeWithTag("remix_model_ask").assertExists()
        compose.onNode(hasAnyAncestor(hasTestTag("remix_model_ask")) and hasText("Tu es en Wi-Fi.")).assertDoesNotExist()
    }
}
