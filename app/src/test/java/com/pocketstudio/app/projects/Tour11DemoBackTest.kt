package com.pocketstudio.app.projects

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.library.QuickUi
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 11, T5-DEMO-VIDE (verdicts tour 5): with no project at all, « Nouveau morceau » is the whole screen, so its
 * « Retour » leaves the page where it is (under « Que veux-tu faire ? ») and a demo being listened to kept playing.
 * « Retour », the arrow or the phone's own, stops the demo even when the page stays.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp-port-hdpi")
class Tour11DemoBackTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var stops = 0

    private fun show() {
        val actions = ProjectsActions(stopDemo = { stops++ })
        compose.setContent {
            PocketStudioTheme {
                // close does nothing visible: the page stays, as with no project.
                NewProjectPage(listOf(ProjectStarter("Démo", "Une démo", "demo_0", StarterGroup.Demo)), QuickUi(demoPlaying = 0), actions, close = {})
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun theArrowStopsTheDemo() {
        show()
        compose.onNodeWithTag("new_project_back").performClick()
        compose.waitForIdle()
        assertTrue("« Retour » left the demo playing", stops > 0)
    }

    @Test
    fun thePhonesBackStopsTheDemo() {
        show()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
        assertTrue("the phone's Retour left the demo playing", stops > 0)
    }
}
