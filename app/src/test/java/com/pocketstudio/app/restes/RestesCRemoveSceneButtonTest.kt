package com.pocketstudio.app.restes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.pocketstudio.app.session.SessionActions
import com.pocketstudio.app.session.SessionScreen
import com.pocketstudio.app.session.SessionScreenUi
import com.pocketstudio.app.ui.SceneChipUi
import com.pocketstudio.app.ui.TopBar
import com.pocketstudio.app.ui.TopBarActions
import com.pocketstudio.app.ui.TopBarUi
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot RESTES-C, REV-73 (button): « Le bouton fait ce que REV-73 décrit, visible et cliquable, sans effet ailleurs. »
 * An empty scene nothing uses shows « Supprimer » in place of « Vider » (Structure) and in the part chip's menu (top bar);
 * a touch takes out that scene only. A full scene, or one the view model keeps, shows no such button.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h2000dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RestesCRemoveSceneButtonTest {
    @get:Rule val compose = createComposeRule()

    private fun scenes(emptyAt: Int) = List(Scene.MAX) {
        when {
            it > 2 -> null
            it == emptyAt -> Scene(name = Scene.NAMES[it])
            else -> Scene(name = Scene.NAMES[it], drums = DrumPattern(steps = 16).toggle(0, 0))
        }
    }

    private fun structure(current: Int, removable: Boolean, removed: MutableList<Int>, cleared: MutableList<Int>) {
        compose.setContent {
            PocketStudioTheme {
                SessionScreen(
                    SessionScreenUi(scenes = scenes(1), current = current, pending = null, song = listOf(SongPart(0), SongPart(2)), songIndex = -1, playing = false, tempoBpm = 120.0),
                    SessionActions(canRemoveScene = { removable && it == 1 }, removeScene = { removed += it }, clear = { cleared += current }),
                    arrangeOnly = true,
                )
            }
        }
    }

    @Test
    fun structureTakesOutTheEmptySceneShown() {
        val removed = mutableListOf<Int>()
        val cleared = mutableListOf<Int>()
        structure(current = 1, removable = true, removed, cleared)
        assertEquals(0, compose.onAllNodesWithTag("scene_clear").fetchSemanticsNodes().size)
        compose.onNodeWithTag("scene_remove").performScrollTo()
        compose.onRoot().captureRoboImage("screenshots/restes-c/structure_remove_scene.png")
        compose.onNodeWithTag("scene_remove").performClick()
        assertEquals(listOf(1), removed)
        assertEquals(emptyList<Int>(), cleared)
    }

    @Test
    fun aFullOrKeptSceneHasNoRemoveButton() {
        val removed = mutableListOf<Int>()
        structure(current = 0, removable = true, removed, mutableListOf())
        assertEquals(0, compose.onAllNodesWithTag("scene_remove").fetchSemanticsNodes().size)
        assertEquals(1, compose.onAllNodesWithTag("scene_clear").fetchSemanticsNodes().size)
    }

    @Test
    fun anEmptySceneTheModelKeepsCanOnlyBeCleared() {
        structure(current = 1, removable = false, mutableListOf(), mutableListOf())
        assertEquals(0, compose.onAllNodesWithTag("scene_remove").fetchSemanticsNodes().size)
        assertEquals(1, compose.onAllNodesWithTag("scene_clear").fetchSemanticsNodes().size)
    }

    @Test
    fun thePartChipMenuTakesOutTheEmptyPart() {
        val removed = mutableListOf<Int>()
        val picked = mutableListOf<Int>()
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.width(411.dp)) {
                    TopBar(
                        TopBarUi("Mon morceau", playing = false, canUndo = true, canRedo = true, saved = true,
                            scene = SceneChipUi(current = 1, titles = listOf("A", "B", "C"), empty = setOf(1))),
                        TopBarActions(canRemoveScene = { it == 1 }, removeScene = { removed += it }, selectScene = { picked += it }),
                    )
                }
            }
        }
        compose.onNodeWithTag("top_scene").performClick()
        compose.waitForIdle()
        captureScreenRoboImage("screenshots/restes-c/topbar_remove_scene.png")
        compose.onNodeWithTag("scene_remove").performClick()
        assertEquals(listOf(1), removed)
        assertEquals(emptyList<Int>(), picked)
        compose.waitForIdle()
        assertEquals("the menu closes", 0, compose.onAllNodesWithTag("scene_menu").fetchSemanticsNodes().size)
    }
}
