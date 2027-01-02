package com.pocketstudio.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.onboarding.LaunchActions
import com.pocketstudio.app.onboarding.LaunchScreen
import com.pocketstudio.app.onboarding.LaunchTuto
import com.pocketstudio.app.onboarding.LaunchUi
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** V1-236: « J'ouvre l'accueil avec un cours commencé : la carte pour le reprendre est visible sans défiler. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18t44HomeTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun theCourseUnderWayIsSeenAtOnce() = seen("standing", "Ma chanson")

    @Test
    @Config(qualifiers = "w780dp-h360dp-land-xxhdpi")
    fun theCourseUnderWayIsSeenAtOnce_lyingDown() = seen("lying", "Ma chanson")

    private fun seen(shot: String, name: String) {
        val tuto = LaunchTuto(projectId = "p-1", chapter = 3, chapters = 12, title = "La basse")
        compose.setContent {
            PocketStudioTheme {
                LaunchScreen(LaunchUi(name = name, style = "Techno", length = "3:12", tuto = tuto), LaunchActions(learn = {}, resumeTuto = {}))
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/c18t-44/home_$shot.png")
        val card = compose.onNodeWithTag("launch_tuto_resume")
        card.assertIsDisplayed()
        val n = card.fetchSemanticsNode()
        assertTrue("the whole card is on screen: ${n.boundsInRoot.height} of ${n.size.height} px", n.boundsInRoot.height >= n.size.height - 1)
    }
}
