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
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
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
 * F14, SEA-01 (tour 9, ~8 seats): « Quand j'ajoute une partie avec un bouton « + », la liste ne saute pas : le bouton
 * suivant reste sous mon doigt et j'ajoute toutes les parties dans l'ordre sans glisser. »
 * As in the app: an empty song at the top of the screen, the chords' strip and the clock appear above the parts after the
 * first add. The parts are added A, B, C… each on its own button, where the finger finds it, without any scroll by hand.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class F14AddPartsInARowTest {
    @get:Rule val compose = createComposeRule()

    private fun top(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.top

    private fun addAllInOrder(scenes: Int, simple: Boolean, height: Int?) {
        compose.setContent {
            var song by remember { mutableStateOf(emptyList<SongPart>()) }
            val ui = SessionScreenUi(
                scenes = List(Scene.MAX) { if (it < scenes) Scene(name = Scene.NAMES[it]) else null }, current = 0, pending = null,
                song = song, songIndex = -1, playing = false, tempoBpm = 120.0,
                chords = song.map { Scene.NAMES[it.scene] to listOf("Do", "Sol", "La m", "Fa") },
            )
            val actions = SessionActions(addPart = { s -> song = song + SongPart(scene = s) }, newPart = { _, _ -> song = song + SongPart(scene = 0) })
            PocketStudioTheme {
                if (height == null) SessionScreen(ui, actions, arrangeOnly = !simple, simple = simple)
                else Box(Modifier.fillMaxWidth().height(height.dp)) { SessionScreen(ui, actions, arrangeOnly = !simple, simple = simple) }
            }
        }
        compose.waitForIdle()
        val screen = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val moves = ArrayList<String>()
        for (n in 0 until scenes) {
            val button = "add_part_$n"
            val at = compose.onNodeWithTag(button, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            assertTrue("add $n: « $button » is not on the screen ($at, screen $screen)\n${moves.joinToString("\n")}", at.top >= screen.top && at.bottom <= screen.bottom)
            compose.onNodeWithTag(button).performClick()
            compose.mainClock.advanceTimeBy(500)
            compose.waitForIdle()
            val now = top(button)
            if (kotlin.math.abs(now - at.top) > 2f) moves += "add $n: « $button » ${at.top} → $now"
        }
        assertTrue("the add buttons left the finger:\n" + moves.joinToString("\n"), moves.isEmpty())
    }

    @Test @Config(qualifiers = "w360dp-h640dp")
    fun structureOnASmallPhoneAddsEightPartsInOrder() = addAllInOrder(8, simple = false, height = null)

    @Test @Config(qualifiers = "w360dp-h640dp")
    fun simpleModeOnASmallPhoneAddsEightPartsInOrder() = addAllInOrder(8, simple = true, height = null)

    @Test @Config(qualifiers = "w360dp-h640dp")
    fun overTheTutoPanelAddsFivePartsInOrder() = addAllInOrder(5, simple = true, height = 420)
}
