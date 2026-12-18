package com.pocketstudio.app.remix

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** SEA-18 on « Mon morceau »: a separation running shows its link with its progress there; a touch opens the Remix. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class SeparationProgressOnSongTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        SeparationJob.set(SeparationState.Idle)
        SeparationJob.openHandled()
        h.finish()
    }

    @Test
    fun mySongShowsTheSeparationRunning() {
        h.start()
        SeparationJob.set(SeparationState.Separating("Ma chanson", 0.5f))
        compose.onNodeWithTag("tab_Structure").performClick()
        h.settle()
        compose.onNodeWithTag("separation_running").assertExists()
        compose.onNodeWithTag("separation_running").performClick()
        h.settle()
        // AppRoot takes the request at once (openHandled) and shows the Remix page.
        assertTrue(!SeparationJob.openRemix.value)
        compose.onNodeWithTag("audio_page_1").assertIsSelected()
    }
}
