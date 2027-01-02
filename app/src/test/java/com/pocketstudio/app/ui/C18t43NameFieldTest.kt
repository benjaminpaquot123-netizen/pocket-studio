package com.pocketstudio.app.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * Lot C18T-43, V1-235: a name's field that takes the cursor by itself asks for the keyboard too. Measured on the
 * keyboard's controller: Robolectric's own keyboard stays shut even for a field touched by hand.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18t43NameFieldTest {
    @get:Rule val compose = createComposeRule()

    private var shown = 0
    private val keyboard = object : SoftwareKeyboardController {
        override fun show() { shown++ }
        override fun hide() = Unit
    }

    private fun field(autoFocus: Boolean) {
        compose.setContent {
            PocketStudioTheme {
                CompositionLocalProvider(LocalSoftwareKeyboardController provides keyboard) { NameField("Basse", {}, 24, "Nom", autoFocus = autoFocus) }
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun theFieldThatTakesTheCursorAsksForTheKeyboard() {
        field(autoFocus = true)
        assertTrue("the keyboard is never asked for", shown > 0)
    }

    @Test
    fun controlAFieldThatWaitsAsksForNothing() {
        field(autoFocus = false)
        assertEquals(0, shown)
    }
}
