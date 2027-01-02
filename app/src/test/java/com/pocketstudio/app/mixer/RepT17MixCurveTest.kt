package com.pocketstudio.app.mixer

import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Channel
import com.pocketstudio.model.Project
import com.pocketstudio.model.hasPoints
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot REP-T17-MIX, T17-26 (« Je dessine une courbe : la grille reste sous mon doigt du premier au dernier point ») and
 * T17-32 (« Après « Nouvelle courbe : dessine-la ci-dessous », la grille à dessiner est à l'écran »).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-port-hdpi")
class RepT17MixCurveTest {
    @get:Rule
    val compose = createComposeRule()

    private val target = AutoTarget(AutoTarget.VOLUME, 0)
    private var lanes by mutableStateOf(listOf<AutomationLane>())

    private val actions = AutomationActions(
        add = { t -> lanes = lanes + AutomationLane(t) },
        clear = { i -> lanes = lanes.mapIndexed { k, l -> if (k == i) AutomationLane(l.target) else l } },
        setPoint = { i, u, v -> lanes = lanes.mapIndexed { k, l -> if (k == i) l.withPoint(u, v, 0) else l } },
        edit = { i, _, t -> lanes = lanes.mapIndexed { k, l -> if (k == i) t(l, Project()) else l } },
    )

    private fun card(height: Int) {
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.height(height.dp).testTag("page").verticalScroll(rememberScrollState())) {
                    Spacer(Modifier.height(120.dp))
                    AutomationCard(AutomationUi(lanes, 16, songBars = 32), List(16) { Channel() }, emptyList(), actions)
                    Spacer(Modifier.height(900.dp))
                }
            }
        }
        compose.waitForIdle()
    }

    private fun tag() = "lane_${target.pack()}"

    @Test
    fun theGridStaysUnderMyFingerFromTheFirstPoint() {
        lanes = listOf(AutomationLane(target))
        card(640)
        val grid = compose.onNodeWithTag(tag()).performScrollTo()
        compose.waitForIdle()
        compose.onNodeWithTag("auto_song_tip_0").assertExists()
        val before = grid.getUnclippedBoundsInRoot()
        grid.performTouchInput { down(Offset(width * 0.3f, height * 0.3f)); moveTo(Offset(width * 0.4f, height * 0.3f)) }
        compose.waitForIdle()
        assertTrue("a point is drawn", lanes[0].hasPoints)
        assertEquals("the grid moved under the finger", before, grid.getUnclippedBoundsInRoot())
        grid.performTouchInput { moveTo(Offset(width * 0.7f, height * 0.6f)); up() }
        compose.waitForIdle()
        assertEquals("the grid moved after the last point", before, grid.getUnclippedBoundsInRoot())
    }

    @Test
    fun aNewCurvesGridIsOnScreen() {
        card(480)
        compose.onNodeWithTag("automation_add").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("pick_track_0").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("pick_${target.pack()}").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(1, lanes.size)
        val page = compose.onNodeWithTag("page").getUnclippedBoundsInRoot()
        val grid = compose.onNodeWithTag(tag()).assertIsDisplayed().getUnclippedBoundsInRoot()
        assertTrue("the grid $grid is out of the page $page", grid.top >= page.top && grid.bottom <= page.bottom)
    }

    /** Fresh review, n° 2: in the « Automatiser » sheet, held by its foot, a line gone under the grid brings the grid down. */
    @Test
    @Config(qualifiers = "w360dp-h1400dp-port-hdpi")
    fun theGridStaysUnderMyFingerInTheSheetToo() {
        lanes = listOf(AutomationLane(target))
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                    AutomateLaneContent(0, AutomationUi(lanes, 16, songBars = 32), List(16) { Channel() }, emptyList(), BASIC_STRIPS, actions, "Volume", {})
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("auto_song_tip_0").assertIsDisplayed()
        val grid = compose.onNodeWithTag(tag())
        val before = grid.getUnclippedBoundsInRoot()
        grid.performTouchInput { down(Offset(width * 0.3f, height * 0.3f)); moveTo(Offset(width * 0.4f, height * 0.3f)); up() }
        compose.waitForIdle()
        assertTrue("a point is drawn", lanes[0].hasPoints)
        assertEquals("the grid moved under the finger", before, grid.getUnclippedBoundsInRoot())
        // Its place is kept, but no longer said.
        compose.onNodeWithTag("auto_song_tip_0").assertDoesNotExist()
    }

    /** Second reading, n° 8: my empty curve taken away, the drawn one that takes its place has no blank under its grid. */
    @Test
    @Config(qualifiers = "w360dp-h1400dp-port-hdpi")
    fun aCurveTakingTheEmptyOnesPlaceHasNoBlank() {
        val drawn = AutomationLane(AutoTarget(AutoTarget.VOLUME, 1)).withPoint(4, 0.5f, 0)
        lanes = listOf(drawn)
        var fresh by mutableStateOf(0)
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                    androidx.compose.runtime.key(fresh) {
                        AutomateLaneContent(0, AutomationUi(lanes, 16, songBars = 32), List(16) { Channel() }, emptyList(), BASIC_STRIPS, actions, "Volume", {})
                    }
                }
            }
        }
        compose.waitForIdle()
        fun grid() = compose.onNodeWithTag("lane_${drawn.target.pack()}").getUnclippedBoundsInRoot()
        val before = grid()
        lanes = listOf(AutomationLane(target))
        fresh = 1
        compose.waitForIdle()
        compose.onNodeWithTag("auto_song_tip_0").assertIsDisplayed()
        lanes = listOf(drawn)
        compose.waitForIdle()
        assertEquals("a blank is left under the grid", before, grid())
    }
}
