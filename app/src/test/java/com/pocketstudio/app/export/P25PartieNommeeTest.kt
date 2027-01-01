package com.pocketstudio.app.export

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.mixer.MasterProActions
import com.pocketstudio.app.mixer.MasterProController
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** V2-412: « Je choisis une partie à exporter dans une liste qui donne son nom (Intro, Refrain). » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h1600dp-xxhdpi")
class P25PartieNommeeTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun thePartToExportIsChosenByItsName() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = RhythmViewModel(app)
        vm.session.edit { it.copy(scenes = listOf(Scene("A", label = "Intro"), Scene("B", label = "Refrain")), scene = 0, song = listOf(SongPart(0), SongPart(1))) }
        compose.waitUntil(10_000) { org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle(); vm.export.value.parts == 2 }
        val shown = androidx.compose.runtime.mutableStateOf(vm.export.value)
        val master = MasterProController(CoroutineScope(Dispatchers.Unconfined), app, MutableStateFlow(Project()), { _, _ -> }, {}, { _, _, _ -> }, {}, { "p25" })
        val actions = MasterProActions(master, setExportOptions = { shown.value = shown.value.copy(pro = it) })
        compose.setContent { PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { ExportOptionsPanel(shown.value, hasSong = true, actions) } } }
        compose.onNodeWithTag("export_final").performClick()
        compose.onNodeWithTag("export_range_part").performClick()
        compose.waitForIdle()
        fun named(name: String) = compose.onAllNodes(hasText(name, substring = true)).fetchSemanticsNodes()
        assertTrue("« Intro » is not offered", named("Intro").isNotEmpty())
        assertEquals("« Refrain » is not offered once", 1, named("Refrain").size)
        compose.onAllNodes(hasText("Refrain", substring = true))[0].performClick()
        compose.waitForIdle()
        assertEquals(1, shown.value.pro.part)
        assertTrue("the part chosen is not named", named("Refrain").isNotEmpty())
    }
}
