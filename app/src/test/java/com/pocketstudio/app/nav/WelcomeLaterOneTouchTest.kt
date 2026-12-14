package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import com.pocketstudio.app.settings.SettingsStore
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot COQUILLE-1, V26-13: « Sur la bienvenue, un seul toucher sur « Plus tard » la ferme. »
 * The robot touched « Plus tard » and the welcome stayed: it touched again. One touch, as a finger does it
 * (scrolled to, then a press at its centre), and within the robot's 5 s the welcome is gone.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class WelcomeLaterOneTouchTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun back() = h.finish()

    private fun welcomes() = compose.onAllNodesWithTag("welcome").fetchSemanticsNodes().size

    @Test
    fun oneTouchOnLaterClosesTheWelcome() {
        h.start(firstLaunch = true)
        assertTrue("the welcome is up", welcomes() == 1)
        compose.onNodeWithTag("welcome_later").performScrollTo().performTouchInput { click(center) }
        compose.mainClock.advanceTimeBy(5_000)
        compose.waitForIdle()
        assertTrue("one touch: the welcome is gone", welcomes() == 0)
        assertTrue(SettingsStore.state.value.guideSeen)
    }
}
