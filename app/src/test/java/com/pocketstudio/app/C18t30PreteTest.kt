package com.pocketstudio.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.onboarding.LaunchActions
import com.pocketstudio.app.onboarding.LaunchScreen
import com.pocketstudio.app.onboarding.LaunchUi
import com.pocketstudio.app.remix.SeparationJob
import com.pocketstudio.app.remix.SeparationState
import com.pocketstudio.app.remix.StemSet
import com.pocketstudio.ui.PocketStudioTheme
import java.io.File
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** V1-105: the separation ends while the home is on screen: it says the song is ready, and a touch opens it. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class C18t30PreteTest {
    @get:Rule val compose = createComposeRule()
    private val dir = File("build/c18t30/prete")
    private val done = SeparationState.Done(StemSet(dir, "Ma chanson", 60.0, 1L))

    @Before
    fun setUp() {
        dir.mkdirs()
    }

    @After
    fun tearDown() {
        SeparationJob.set(SeparationState.Idle)
        SeparationJob.openHandled()
        dir.deleteRecursively()
    }

    private fun home() = compose.setContent {
        PocketStudioTheme { LaunchScreen(LaunchUi(name = "Mon morceau", style = "Techno", length = "3:05"), LaunchActions()) }
    }

    @Test
    fun theHomeSaysTheSongIsReadyAndATouchOpensIt() {
        SeparationJob.set(SeparationState.Separating("Ma chanson", 0.9f))
        home()
        compose.onNodeWithTag("separation_running").assertExists()
        SeparationJob.set(done)
        compose.waitForIdle()
        compose.onNodeWithTag("separation_running").assertDoesNotExist()
        compose.onNodeWithText("« Ma chanson » est prête : touche pour l'ouvrir.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("separation_ready").performClick()
        assertTrue("the touch opens nothing", SeparationJob.openRemix.value)
    }

    /** Once opened, the news is told: coming back to the home does not say it again. */
    @Test
    fun onceOpenedItIsNotSaidAgain() {
        SeparationJob.set(done)
        home()
        compose.onNodeWithTag("separation_ready").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("separation_ready").assertDoesNotExist()
    }

    @Test
    fun aSongDeletedSinceIsNotSaidToBeReady() {
        dir.deleteRecursively()
        SeparationJob.set(done)
        home()
        compose.onNodeWithTag("separation_ready").assertDoesNotExist()
    }
}
