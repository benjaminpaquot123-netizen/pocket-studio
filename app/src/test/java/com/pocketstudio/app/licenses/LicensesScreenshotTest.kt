package com.pocketstudio.app.licenses

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.assertIsDisplayed
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** LOT-AUDIT-0-1: the « Licences » screen shows its title and the first bricks with their licences. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class LicensesScreenshotTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun licencesScreen() {
        compose.setContent { PocketStudioTheme { LicensesScreen(onBack = {}) } }
        compose.onNodeWithText("Licences").assertIsDisplayed()
        compose.onNodeWithText("Oboe").assertIsDisplayed()
        compose.onRoot().captureRoboImage("screenshots/licenses_screen.png")
    }
}
