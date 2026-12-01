package com.pocketstudio.app.onboarding

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 11, G-2 (grave, = MISC-03; replayed with `nav/land_launch`): lying down, « Continuer » stretched to the height of
 * the cards beside it and centred its words in the middle of that height, far below the screen: a big empty card.
 * Lying down, the big card says which song is resumed, on screen, and one touch on it reopens it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w860dp-h400dp-land-xxhdpi")
class Tour11LaunchLandTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun back() = h.finish()

    @Test
    fun theBigCardSaysTheSongOnScreen() {
        h.start(launchChoice = true)
        h.awaitTag("launch_edited")
        val card = compose.onNodeWithTag("launch_continue").getBoundsInRoot()
        val name = compose.onNodeWithTag("launch_name", useUnmergedTree = true).getBoundsInRoot()
        // Off the visible part of the page, a node's clipped bounds are empty.
        assertTrue("the song's name is not on screen (card $card, name $name): an empty card", name.bottom > name.top)
        assertTrue("the song's name is not inside the card's visible part", name.top >= card.top && name.bottom <= card.bottom)
    }
}
