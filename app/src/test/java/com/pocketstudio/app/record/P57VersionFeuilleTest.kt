package com.pocketstudio.app.record

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.SongVersion
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** S-t1804-4, in the sheet: « Annuler » is still there when « Versions du morceau » opens again after a take. */
@RunWith(RobolectricTestRunner::class)
class P57VersionFeuilleTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val open = mutableStateOf(true)

    @After
    fun tearDown() {
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun version(at: Long) = SongVersion(at = at, song = List(at.toInt()) { SongPart(0) })

    private fun shown(): RhythmViewModel {
        val id = "p57-" + System.nanoTime()
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(name = id, songVersions = (1..3).map { version(it.toLong()) }).sanitized())
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        compose.waitUntil(15_000) { vm.project.value.name == id }
        compose.setContent {
            val p by vm.project.collectAsState()
            PocketStudioTheme { if (open.value) SongVersionsContent(p, versionRows(p), SongVersionsActions(drop = vm::dropSongVersion)) }
        }
        return vm
    }

    private fun offered() = compose.onAllNodesWithTag("versions_undo_drop").fetchSemanticsNodes().isNotEmpty()

    @Test
    fun theSheetOpenedAgainAfterATakeStillBringsItBack() {
        val vm = shown()
        compose.onNodeWithTag("version_drop_1").performClick()
        compose.runOnIdle { open.value = false }
        ClosingSaves.awaitIdleBlocking(15_000)
        compose.runOnIdle { vm.session.edit { p -> p.copy(song = List(5) { SongPart(0) }, songVersions = listOf(version(9)) + p.songVersions) } }
        compose.runOnIdle { open.value = true }
        assertTrue("no « Annuler » left in the sheet", offered())
        compose.onNodeWithTag("versions_undo_drop").performClick()
        compose.waitForIdle()
        assertEquals(setOf(9L, 1L, 2L, 3L), vm.project.value.songVersions.map { it.at }.toSet())
        assertTrue("« Annuler » stays although it is back", !offered())
    }

    @Test
    fun control_nothingForgottenNothingOffered() {
        shown()
        assertTrue(!offered())
    }
}
