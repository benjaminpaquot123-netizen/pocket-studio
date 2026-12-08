package com.pocketstudio.app.projects

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.ProjectInfo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot F07, LP-61: « Mes projets » shows « Mes fichiers » (the exports) at once, as « Plus » does, without scrolling. */
@RunWith(RobolectricTestRunner::class)
class F07MyExportsTest {
    @get:Rule
    val compose = createComposeRule()

    private val listed = (1..12).map { ProjectInfo(id = "p-$it", name = "Morceau $it", modified = 0L, tempoBpm = 120.0, bars = 16, scenes = 2, hasRemix = false) }

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
    fun myFilesAtOnceStandingUp() {
        compose.setContent { PocketStudioTheme { ProjectsScreen(ProjectsUi(projects = listed), "p-1", emptyList(), ProjectsActions()) } }
        compose.waitForIdle()
        compose.onNodeWithTag("projects_my_exports").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w780dp-h360dp-land-hdpi")
    fun myFilesAtOnceLyingDown() {
        compose.setContent { PocketStudioTheme { ProjectsScreen(ProjectsUi(projects = listed), "p-1", emptyList(), ProjectsActions()) } }
        compose.waitForIdle()
        compose.onNodeWithTag("projects_my_exports").assertIsDisplayed()
    }
}
