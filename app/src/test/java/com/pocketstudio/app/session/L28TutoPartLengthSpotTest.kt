package com.pocketstudio.app.session

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.app.learn.LocalSpots
import com.pocketstudio.app.learn.SpotRegistry
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot L28-TUTO-1, SEA-09 (seat on the Structure: the tuto's « Touche une partie, puis sous « Longueur » » framed ▶, and
 * the touch played the song). « Quand le tuto me dit où régler la longueur d'une partie, le geste décrit ouvre bien
 * « Longueur » au lieu de lancer la lecture. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class L28TutoPartLengthSpotTest {
    @get:Rule val compose = createComposeRule()

    @After fun end() { TutoHints.partLength = false; TutoHints.active = false }

    @Test @Config(qualifiers = "w360dp-h780dp")
    fun sea09_theLengthStepFramesThePartNotItsPlayButton() {
        TutoHints.active = true; TutoHints.partLength = true
        val spots = SpotRegistry()
        var plays = 0
        compose.setContent {
            CompositionLocalProvider(LocalSpots provides spots) {
                PocketStudioTheme {
                    Box(Modifier.fillMaxSize().onGloballyPositioned { spots.windowHeight = it.size.height.toFloat() }) {
                        SessionScreen(
                            SessionScreenUi(
                                scenes = List(Scene.MAX) { i -> if (i < 2) Scene(name = Scene.NAMES[i], drums = DrumPattern(steps = 16).toggle(0, 0)) else null },
                                current = 0, pending = null, song = listOf(SongPart(0), SongPart(1)), songIndex = -1, playing = false, tempoBpm = 120.0,
                            ),
                            SessionActions(playPart = { plays++ }),
                            arrangeOnly = true,
                        )
                    }
                }
            }
        }
        compose.waitForIdle()
        val frame = spots.find("part_play_0")
        val play = compose.onNode(hasTestTag("part_play_0"), useUnmergedTree = true).fetchSemanticsNode().boundsInWindow
        val open = compose.onNode(hasTestTag("part_open_0"), useUnmergedTree = true).fetchSemanticsNode().boundsInWindow
        assertTrue("no frame on the first part", frame != null)
        val centre = frame!!.center
        assertTrue("the frame is on ▶ (a touch plays): frame $frame, ▶ $play", !play.contains(centre))
        assertTrue("the frame is not on the part (a touch opens « Longueur »): frame $frame, part $open", open.contains(centre))
        assertTrue(plays == 0)
    }
}
