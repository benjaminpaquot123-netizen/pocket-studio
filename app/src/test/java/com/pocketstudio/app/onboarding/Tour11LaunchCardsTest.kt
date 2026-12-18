package com.pocketstudio.app.onboarding

import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 11, T11 (léger): on « Que veux-tu faire ? », the plain cards were 80 dp high and the Remix, Pad Live and
 * Défis ones 88 dp, side by side in one list. The home's cards have the same shape: one height, one edge.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp-port-hdpi")
class Tour11LaunchCardsTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theCardsHaveOneHeight() {
        compose.setContent {
            PocketStudioTheme { LaunchScreen(LaunchUi(name = "Ma chanson", style = "Techno", length = "3:05"), LaunchActions(voice = {}, learn = {})) }
        }
        compose.waitForIdle()
        val tags = listOf("launch_new", "launch_projects", "launch_remix", "launch_padlive", "launch_challenges", "launch_voice", "launch_learn")
        val heights = tags.associateWith { tag ->
            compose.onNodeWithTag(tag).performScrollTo()
            compose.waitForIdle()
            compose.onNodeWithTag(tag).getBoundsInRoot().let { (it.bottom - it.top).value }
        }
        val ref = heights.getValue("launch_remix")
        heights.forEach { (tag, h) -> assertEquals("$tag is $h dp high, the Remix's card $ref dp ($heights)", ref, h, 1f) }
    }
}
