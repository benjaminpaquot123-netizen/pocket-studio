package com.pocketstudio.app.session

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 11, G2c (seat Cb, gesture 161, screens 162-163; seat Cd, screen 158): a part whose name is too long for its row puts
 * its − / + on a second line; added from a short view, that taller row was then brought into view whole and pushed the
 * « + partie » buttons 47 px down: the next touch fell in the void. Acceptance: « La ligne −/+ d'une partie n'abaisse pas
 * les boutons « + partie » sous le doigt. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class T11AppTallPartKeepsButtonsTest {
    @get:Rule val compose = createComposeRule()

    private fun top(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.top

    @Test @Config(qualifiers = "w360dp-h640dp")
    fun aTallPartRowLeavesTheNextButtonInPlace() {
        val names = listOf("Groove", "Intro", "Une montée qui n'en finit plus", "Drop")
        compose.setContent {
            var song by remember { mutableStateOf(List(3) { SongPart(scene = it % 2) }) }
            PocketStudioTheme {
                // The screen above the tuto's panel: a short view, the buttons high in it (scrolled down to the repeats' help).
                Box(Modifier.fillMaxWidth().height(300.dp)) {
                    SessionScreen(
                        SessionScreenUi(
                            scenes = List(Scene.MAX) { if (it < names.size) Scene(name = Scene.NAMES[it], label = names[it]) else null }, current = 0, pending = null,
                            song = song, songIndex = -1, playing = false, tempoBpm = 120.0,
                        ),
                        SessionActions(addPart = { s -> song = song + SongPart(scene = s) }, newPart = { _, _ -> song = song + SongPart(scene = 0) }),
                        arrangeOnly = true,
                    )
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("song_repeats_help").performScrollTo()
        compose.waitForIdle()
        val nextBefore = top("add_part_3")
        // The long-named part: its row is two lines tall.
        compose.onNodeWithTag("add_part_2").performClick()
        compose.mainClock.advanceTimeBy(500)
        compose.waitForIdle()
        val nextAfter = top("add_part_3")
        assertTrue("« + partie » suivante passée de $nextBefore à $nextAfter px après l'ajout d'une partie haute",
            kotlin.math.abs(nextAfter - nextBefore) <= 2f)
    }
}
