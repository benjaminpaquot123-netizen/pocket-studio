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
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * F01, SEA-83: Retour with the keyboard up on a name only lets the keyboard go: the project stays open,
 * the name typed stays; the next Retour does what it did before (the rename bar closes, the studio goes home).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class F01TypingBackTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var back: OnBackPressedDispatcher

    private fun pressBack() {
        compose.runOnIdle { back.onBackPressed() }
        compose.waitForIdle()
    }

    private fun text(tag: String): String? =
        compose.onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.EditableText)?.text

    @Test
    fun backOnTheRenameBarKeepsTheNameTyped() {
        var shown by mutableStateOf(true)
        var dismissed = false
        compose.setContent {
            back = LocalOnBackPressedDispatcherOwner.current!!.onBackPressedDispatcher
            PocketStudioTheme { if (shown) RenameProjectBar("Mon morceau", onDone = {}, onDismiss = { dismissed = true; shown = false }) }
        }
        compose.onNodeWithTag("rename_project_field").performClick()
        compose.onNodeWithTag("rename_project_field").performTextReplacement("Nouveau nom")
        compose.onNodeWithTag("rename_project_field").assertIsFocused()
        pressBack()
        assertFalse("the first Retour only drops the keyboard", dismissed)
        compose.onNodeWithTag("rename_project_field").assertIsNotFocused()
        assertEquals("Nouveau nom", text("rename_project_field"))
        pressBack()
        // Lot F31, SEA-63: that Retour says the name typed is not kept yet; the one after it closes the bar.
        assertFalse("the next Retour first says the name typed is not kept", dismissed)
        pressBack()
        assertTrue("then a Retour closes the bar", dismissed)
    }

    @Test
    fun backWhileTypingInTheStudioStaysInTheProject() {
        var homed = false
        compose.setContent {
            back = LocalOnBackPressedDispatcherOwner.current!!.onBackPressedDispatcher
            // The studio's last Retour (home), registered first as in AppRoot.
            BackHandler { homed = true }
            var name by androidx.compose.runtime.remember { mutableStateOf("Mon morceau") }
            Box(typingBack()) {
                BasicTextField(name, { name = it }, Modifier.testTag("share_name"))
            }
        }
        compose.onNodeWithTag("share_name").performClick()
        compose.onNodeWithTag("share_name").performTextReplacement("Lo-fi")
        pressBack()
        assertFalse("the first Retour only drops the keyboard", homed)
        compose.onNodeWithTag("share_name").assertIsNotFocused()
        assertEquals("Lo-fi", text("share_name"))
        pressBack()
        assertTrue("the next Retour goes home, as before", homed)
    }
}
