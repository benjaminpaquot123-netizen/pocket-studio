package com.pocketstudio.app.ui

import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F31, SEA-63: « Quand je renomme mon morceau depuis Envoyer, Retour ne perd pas le nom tapé sans prévenir. » Retour
 * dropped the keyboard, then the next one closed the bar and the name typed was gone, without a word.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class F31RenameBackTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var back: OnBackPressedDispatcher

    private fun pressBack() {
        compose.runOnIdle { back.onBackPressed() }
        compose.waitForIdle()
    }

    @Test
    fun retourWarnsBeforeLosingTheNameTyped() {
        var shown by mutableStateOf(true)
        var dismissed = false
        compose.setContent {
            back = LocalOnBackPressedDispatcherOwner.current!!.onBackPressedDispatcher
            PocketStudioTheme { if (shown) RenameProjectBar("Mon morceau", onDone = {}, onDismiss = { dismissed = true; shown = false }) }
        }
        compose.onNodeWithTag("rename_project_field").performClick()
        compose.onNodeWithTag("rename_project_field").performTextReplacement("Nouveau nom")
        pressBack()
        assertFalse("the first Retour only drops the keyboard", dismissed)
        pressBack()
        assertFalse("the next Retour does not drop the name typed without a word", dismissed)
        compose.onNodeWithTag("rename_project_unsaved").assertIsDisplayed()
        pressBack()
        assertTrue("told, a Retour more closes the bar", dismissed)
    }

    @Test
    fun retourWithTheNameUntouchedClosesAtOnce() {
        var dismissed = false
        compose.setContent {
            back = LocalOnBackPressedDispatcherOwner.current!!.onBackPressedDispatcher
            PocketStudioTheme { RenameProjectBar("Mon morceau", onDone = {}, onDismiss = { dismissed = true }) }
        }
        compose.onNodeWithTag("rename_project_field").performClick()
        pressBack()
        pressBack()
        assertTrue("nothing typed: nothing to lose, the bar closes", dismissed)
        assertEquals(0, compose.onAllNodesWithTag("rename_project_unsaved").fetchSemanticsNodes().size)
    }
}
