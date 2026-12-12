package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.onboarding.LaunchActions
import com.pocketstudio.app.onboarding.LaunchScreen
import com.pocketstudio.app.onboarding.LaunchUi
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * SEA-18: while a Remix separation runs, the home shows how far it is, and one touch opens the Remix page
 * (the same link stands on « Mon morceau », [SeparationProgressLink] in AppRoot).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class SeparationProgressLinkTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun reset() {
        SeparationJob.set(SeparationState.Idle)
        SeparationJob.openHandled()
    }

    @Test
    fun theLineSaysTheSongAndHowFar() {
        assertNull(SeparationProgressLink.line(SeparationState.Idle))
        val (text, fraction) = SeparationProgressLink.line(SeparationState.Separating("Ma chanson", 0.5f))!!
        assertEquals("Séparation de « Ma chanson » : 50 %", text)
        assertEquals(0.5f, fraction, 0.001f)
        assertEquals("Téléchargement du modèle… 30 %", SeparationProgressLink.line(SeparationState.DownloadingModel(0.3f))!!.first)
    }

    @Test
    fun theHomeShowsTheSeparationAndOneTouchOpensTheRemix() {
        SeparationJob.set(SeparationState.Separating("Ma chanson", 0.5f))
        compose.setContent {
            PocketStudioTheme { LaunchScreen(LaunchUi(name = "Ma chanson", style = "Techno", length = "3:05"), LaunchActions()) }
        }
        compose.onNodeWithTag("separation_running").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Séparation de « Ma chanson » : 50 %").assertIsDisplayed()
        compose.onNodeWithTag("separation_running").performClick()
        assertTrue(SeparationJob.openRemix.value)
    }

    @Test
    fun nothingShowsWhenNoSeparationRuns() {
        compose.setContent {
            PocketStudioTheme { LaunchScreen(LaunchUi(name = "Ma chanson", style = "Techno", length = "3:05"), LaunchActions()) }
        }
        compose.onNodeWithTag("separation_running").assertDoesNotExist()
    }
}
