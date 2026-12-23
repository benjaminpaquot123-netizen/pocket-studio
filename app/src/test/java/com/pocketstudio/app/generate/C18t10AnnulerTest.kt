package com.pocketstudio.app.generate

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-10, C18-remix-39: the making of a sound can be cancelled from its first second, the model's check. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t10AnnulerTest {
    @get:Rule val compose = createComposeRule()

    private fun checking() = GenerateUi(installed = true, download = ModelDownload.Idle, state = GenerateState.Checking, prompt = "warm pad", seconds = 8f, result = null, resultSeconds = 8.0)

    @Test
    fun theCheckOfTheSoundModelCanBeCancelled() {
        val ui = checking()
        compose.setContent { PocketStudioTheme { GenerateScreen(ui, GenerateActions()) } }
        compose.onNodeWithTag("generate_cancel").assertExists()
    }

    @Test
    fun theCancelOfTheCheckIsHeard() {
        var cancelled = 0
        compose.setContent { PocketStudioTheme { GenerateScreen(checking(), GenerateActions(cancel = { cancelled++ })) } }
        compose.onNodeWithTag("generate_cancel").performScrollTo().performClick()
        assertEquals(1, cancelled)
    }
}
