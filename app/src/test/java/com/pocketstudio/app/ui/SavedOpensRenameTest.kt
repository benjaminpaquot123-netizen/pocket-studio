package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * UI-RESTES, P-g12 (« Mon projet 1 » jusqu'au partage): the project is named where it is saved. A tap on
 * « ✓ Sauvegardé » opens the renaming (not « Mes projets »), with no long press to discover.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class SavedOpensRenameTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aTapOnSavedOpensTheRenaming() {
        var renamed = 0
        var projects = 0
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.width(411.dp)) {
                    TopBar(
                        TopBarUi("Mon projet 1", playing = false, canUndo = true, canRedo = false, saved = true),
                        TopBarActions(projects = { projects++ }, rename = { renamed++ }),
                    )
                }
            }
        }
        compose.onNodeWithTag("top_saved", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        assertEquals("« ✓ Sauvegardé » opens the renaming", 1, renamed)
        assertEquals("not « Mes projets »", 0, projects)
    }
}
