package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** T12-36: « Après ✕ dans le champ du nom, le clavier est là et je tape tout de suite. » */
@RunWith(RobolectricTestRunner::class)
class RepMorceauNameClearTest {
    @get:Rule
    val compose = createComposeRule()

    private var name by mutableStateOf("Mon rythme")
    private var shown = 0

    private val keyboard = object : SoftwareKeyboardController {
        override fun show() { shown++ }
        override fun hide() = Unit
    }

    private fun clearThenType(field: @androidx.compose.runtime.Composable () -> Unit) {
        compose.setContent {
            PocketStudioTheme {
                androidx.compose.runtime.CompositionLocalProvider(LocalSoftwareKeyboardController provides keyboard) {
                    Column {
                        TextButton({}) { Text("x") }
                        field()
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("name_clear", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        assertEquals("", name)
        compose.onNodeWithTag("field").assertIsFocused()
        assertTrue("✕ did not ask for the keyboard", shown > 0)
        // Typed at once, with no touch on the field: into whatever has the focus.
        compose.onNode(isFocused()).performTextInput("Boum")
        compose.waitForIdle()
        assertEquals("Boum", name)
    }

    @Test
    fun theNameFieldTypesRightAfterTheCross() =
        clearThenType { NameField(name, { name = it }, max = 40, label = "Nom", modifier = Modifier.testTag("field")) }

    @Test
    fun theSelectAllFieldTypesRightAfterTheCross() =
        clearThenType { SelectAllTextField(name, { name = it }, modifier = Modifier.testTag("field")) }
}
