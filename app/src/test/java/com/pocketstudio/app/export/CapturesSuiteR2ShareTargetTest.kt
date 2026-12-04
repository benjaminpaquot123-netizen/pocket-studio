package com.pocketstudio.app.export

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.LoudnessTarget
import com.pocketstudio.ui.PocketStudioTheme
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Lot CAPTURES-SUITE, R2 (rest of RESTES R2, S-g21): in a drill course, the share sheet of the unstyled tutorial
 * project says drill's target (−8,5), the one the file is exported at, not the default (−9).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h1600dp")
class CapturesSuiteR2ShareTargetTest {
    @get:Rule
    val compose = createComposeRule()

    private val app = ApplicationProvider.getApplicationContext<Application>()

    @Test
    fun aDrillCourseSheetSaysTheStyleTarget() {
        File(app.filesDir, "projects").deleteRecursively()
        com.pocketstudio.app.projects.CurrentProject.set(app, "r2-share-" + System.nanoTime())
        SettingsStore.forgetForTests()
        SettingsStore.update(app) { it.copy(guideSeen = true) }
        app.getSharedPreferences(SharePrefs.PREFS, 0).edit().clear().commit()
        val vm = RhythmViewModel(app)
        vm.setLoudnessTarget(LoudnessTarget.AUTO)
        assertNull("a tutorial project keeps no style of its own", vm.project.value.style)
        vm.setCourseStyle("drill")
        // Lot L19 (LOT-CAPTURES-5): the course's style is let go even when an assertion fails.
        try {
            compose.setContent {
                PocketStudioTheme { ShareSheetRoute(vm, SharePrefs(app), close = {}, toStructure = {}, toMixer = null, otherExports = {}) }
            }
            compose.waitForIdle()
            val said = compose.onNodeWithTag("share_loudness").fetchSemanticsNode().config
                .getOrNull(SemanticsProperties.Text)?.joinToString { it.text }.orEmpty()
            assertTrue("the sheet says drill's −8,5: $said", said.contains("−8,5") || said.contains("−8.5"))
            assertEquals(-8.5, shareExportLufs(vm.project.value, "drill")!!, 1e-6)
        } finally {
            vm.setCourseStyle(null)
        }
    }
}
