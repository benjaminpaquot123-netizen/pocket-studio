package com.pocketstudio.app.session

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.pocketstudio.app.learn.LocalSpots
import com.pocketstudio.app.learn.SpotRegistry
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Scene
import com.pocketstudio.ui.PocketStudioTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 10, F106 (tour 9 « Restes »): with 8 parts in the Mode avancé too, at 360 dp and 130 % / 200 %.
 * The tuto brings the add buttons above its panel; the help sentence must stay whole on screen.
 * Acceptance: « La phrase d'aide de la Structure se lit sous la barre du haut, même avec 8 parties en Avancé. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Tour10CoquilleHelpUnderTopTest {
    @get:Rule val compose = createComposeRule()

    private fun helpStaysInSight(scenes: Int, simple: Boolean, shot: String) {
        val spots = SpotRegistry()
        compose.setContent {
            CompositionLocalProvider(LocalSpots provides spots) {
                PocketStudioTheme {
                    Box(Modifier.fillMaxSize().onGloballyPositioned { spots.windowHeight = it.size.height.toFloat() }) {
                        SessionScreen(
                            SessionScreenUi(
                                scenes = List(Scene.MAX) { i ->
                                    if (i < scenes) Scene(name = Scene.NAMES[i], drums = DrumPattern(steps = 16).toggle(0, 0)) else null
                                },
                                current = 0, pending = null, song = emptyList(), songIndex = -1, playing = false, tempoBpm = 120.0,
                            ),
                            SessionActions(),
                            arrangeOnly = true,
                            simple = simple,
                        )
                    }
                }
            }
        }
        compose.waitForIdle()
        val height = compose.onRoot().fetchSemanticsNode().size.height.toFloat()
        // The tuto's panel over the lower 45 % of the screen.
        spots.coverTop = height * 0.55f
        compose.runOnIdle { assertTrue(spots.reveal("song_add")) }
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(2_000)
        compose.waitForIdle()
        val node = compose.onNode(hasText("La ligne du temps met tes parties", substring = true), useUnmergedTree = true).fetchSemanticsNode()
        // The bounds are cut by the scrolling page: a sentence partly scrolled away is shorter than itself.
        val help = node.boundsInRoot
        compose.onRoot().captureRoboImage("screenshots/tour10-L4/$shot.png")
        println("F106($shot): help $help of ${node.size.height} px, panel at ${spots.coverTop}, add ${spots.find("song_add")}")
        val add = spots.find("song_add")!!
        assertTrue("the add buttons were not brought above the panel: $add, panel at ${spots.coverTop}", add.top < spots.coverTop)
        assertTrue("the help sentence went (partly) above the screen's top: $help of ${node.size.height} px", help.top >= 0f && help.height >= node.size.height - 1f)
    }

    @Test @Config(qualifiers = "w360dp-h780dp", fontScale = 1.3f)
    fun eightPartsInAdvancedAt130() = helpStaysInSight(scenes = 8, simple = false, shot = "f106_eight_130")

    @Test @Config(qualifiers = "w360dp-h780dp", fontScale = 2f)
    fun eightPartsInAdvancedAt200() = helpStaysInSight(scenes = 8, simple = false, shot = "f106_eight_200")
}
