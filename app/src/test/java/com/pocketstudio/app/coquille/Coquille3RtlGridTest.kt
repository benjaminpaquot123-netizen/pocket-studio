package com.pocketstudio.app.coquille

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.rhythm.LiveUi
import com.pocketstudio.app.rhythm.RhythmActions
import com.pocketstudio.app.rhythm.RhythmScreen
import com.pocketstudio.app.rhythm.TransportUi
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.layoutDirectionOf
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot COQUILLE-3, SEA-48: « Quand l'appli est en arabe, la grille des pas va dans le même sens que celle de
 * l'assistant. » The assistant's grid reads left to right in Arabic (WizardGridDirectionTest); the Simple mode's step
 * grid too, one pad or « Tous les pads », its cell 1 on the left.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class Coquille3RtlGridTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun back() {
        I18n.lang = Lang.FR
    }

    private fun simpleGrid() {
        I18n.lang = Lang.AR
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDirectionOf(true)) {
                PocketStudioTheme {
                    RhythmScreen(project = Project(), transport = TransportUi(selectedPad = 0), live = { LiveUi() }, canUndo = false, canRedo = false, actions = RhythmActions(), simple = true)
                }
            }
        }
    }

    @Test
    fun theSimpleStepGridRunsLeftToRightInArabic() {
        simpleGrid()
        compose.onNodeWithTag("step_0").performScrollTo()
        val first = compose.onNodeWithTag("step_0").getBoundsInRoot()
        val second = compose.onNodeWithTag("step_1").getBoundsInRoot()
        assertTrue("cell 1 at ${first.left}, cell 2 at ${second.left}", first.left < second.left)
    }

    @Test
    fun allThePadsRunLeftToRightInArabic() {
        simpleGrid()
        compose.onNodeWithTag("all_pads").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("cell_0_0").performScrollTo()
        val first = compose.onNodeWithTag("cell_0_0").getBoundsInRoot()
        val second = compose.onNodeWithTag("cell_0_1").getBoundsInRoot()
        assertTrue("cell 1 at ${first.left}, cell 2 at ${second.left}", first.left < second.left)
    }
}
