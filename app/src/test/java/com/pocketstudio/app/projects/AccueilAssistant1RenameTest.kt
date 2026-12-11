package com.pocketstudio.app.projects

import android.os.Looper
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.model.ProjectInfo
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Lot ACCUEIL-ASSISTANT-1, DIALOG-43: « Renommer » from « Mes projets » → I can type the name at once (the field has the
 * focus, so the keyboard comes up), without a first touch on the field.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port")
class AccueilAssistant1RenameTest {
    @get:Rule val compose = createComposeRule()

    @Before fun fr() { I18n.lang = Lang.FR }
    @org.junit.After fun leaveTouchMode() = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().setInTouchMode(false)

    private fun frames() = repeat(6) {
        compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun renameFromMyProjectsTypesAtOnce() {
        // A finger, as on a phone: in touch mode a window gives no focus by itself (Robolectric starts out of it).
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().setInTouchMode(true)
        val p = ProjectInfo("p-1", "Nuit trap", 1_800_000_000_000L, 140.0, 16, 2, false)
        compose.setContent { PocketStudioTheme { ProjectsScreen(ProjectsUi(projects = listOf(p), loading = false), "p-0", emptyList(), ProjectsActions()) } }
        compose.waitForIdle()
        compose.onNodeWithTag("project_menu_p-1").performClick()
        compose.onNodeWithText("Renommer").performClick()
        // A text field in a Compose dialog never lets Robolectric rest (Tour3RenameIdleTest): frames instead.
        compose.runWithoutImplicitWait {
            frames()
            val field = compose.onAllNodesWithTag("project_name_field").fetchSemanticsNodes(atLeastOneRootRequired = false).firstOrNull()
                ?: error("project_name_field absent")
            assertEquals("the name field has the focus as the window opens", true, field.config.getOrNull(SemanticsProperties.Focused))
        }
    }
}
