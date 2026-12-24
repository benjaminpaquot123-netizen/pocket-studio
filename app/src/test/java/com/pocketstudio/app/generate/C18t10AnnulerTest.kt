package com.pocketstudio.app.generate

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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

    /** Fresh review: the check itself stops, and a check not finished neither blames nor deletes the model. */
    @Test
    fun aCancelledCheckStopsAndKeepsTheModel() {
        val app: Application = ApplicationProvider.getApplicationContext()
        try {
            GenerationModel.dir(app).mkdirs()
            val first = GenerationModel.file(app, GenerationModel.SPECS.first()).apply { writeText("damaged") }
            val vm = GenerateViewModel(app)
            val verify = GenerateViewModel::class.java.getDeclaredMethod("verify", Application::class.java).apply { isAccessible = true }
            vm.cancel()
            assertNull("the cancelled check gives no verdict", verify.invoke(vm, app))
            assertTrue("the model is still there", first.exists())
        } finally {
            GenerationModel.remove(app)
        }
    }
}
