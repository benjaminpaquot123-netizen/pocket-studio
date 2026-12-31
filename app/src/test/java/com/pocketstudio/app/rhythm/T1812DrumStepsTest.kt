package com.pocketstudio.app.rhythm

import android.os.Looper
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.ui.LocalFoldStore
import com.pocketstudio.ui.MemoryFoldStore
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * T18-12, the drum steps under the finger. V2-112: « Je touche plusieurs pas à la suite : la grille ne bouge pas entre deux
 * touchers. » V2-113: « Je touche un coup puis « Place » : le curseur règle ce coup-là. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class T1812DrumStepsTest {
    @get:Rule val compose = createComposeRule()
    private var project by mutableStateOf(Project())
    private val folds = MemoryFoldStore()
    private var simple = false
    private var pad by mutableStateOf(0)

    @After fun reset() = TutoHints.reset()

    private fun idle(ms: Long) = repeat((ms / 40).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(40)); compose.mainClock.advanceTimeBy(40); compose.waitForIdle()
    }

    private fun drums(steps: Int, vararg hits: Int) =
        DrumPattern(steps = steps, lanes = List(DrumPattern().lanes.size) { l -> if (l == 0) DrumLane(hits.associateWith { Hit(1f) }) else DrumLane() })

    private fun flip(lane: Int, step: Int) {
        project = project.copy(drums = project.drums.copy(lanes = project.drums.lanes.mapIndexed { l, d ->
            if (l != lane) d else d.copy(hits = if (step in d.hits) d.hits - step else d.hits + (step to Hit(1f)))
        }))
    }

    private fun show(p: Project) {
        project = p
        compose.setContent {
            CompositionLocalProvider(LocalFoldStore provides folds) {
                PocketStudioTheme {
                    Column(Modifier.fillMaxSize().padding(top = 56.dp, bottom = 120.dp)) {
                        RhythmScreen(project = project, transport = TransportUi(playing = false, selectedPad = pad), live = { LiveUi(currentStep = -1) },
                            canUndo = false, canRedo = false, simple = simple, actions = RhythmActions(toggleStep = { flip(0, it) }))
                    }
                }
            }
        }
        idle(400)
    }

    private fun count(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().size

    private fun top(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().positionInRoot.y

    @Test
    fun theDrumGridHoldsStillBetweenTouches() {
        show(Project(drums = drums(16, 0, 1, 2, 3, 4)))
        compose.onNodeWithTag("pan_tool").performScrollTo().performClick()
        compose.onNodeWithTag("step_0").performScrollTo()
        idle(400)
        val before = top("step_0")
        (0..4).forEach { step ->
            compose.onNodeWithTag("step_$step").performClick()
            idle(240)
            assertEquals("the grid moved after step $step", before, top("step_0"), 0.5f)
        }
    }

    /** After a pause the hit's slider still comes in sight by itself (audit ultra round 3, n° 34). */
    @Test
    fun theHitsSliderStillComesInSight() {
        show(Project(drums = drums(16, 0, 1, 2, 3, 4)))
        compose.onNodeWithTag("pan_tool").performScrollTo().performClick()
        compose.onNodeWithTag("step_0").performScrollTo()
        idle(400)
        compose.onNodeWithTag("step_2").performClick()
        idle(2_400)
        val slider = compose.onNodeWithTag("hit_pan", useUnmergedTree = true).fetchSemanticsNode()
        assertTrue("the slider is out of sight: ${slider.boundsInRoot}", slider.boundsInRoot.height >= slider.size.height - 1f)
    }

    private fun placeSays(words: String) {
        compose.onNodeWithTag("pan_tool").performScrollTo().performClick()
        idle(800)
        assertEquals("no slider for the hit touched", 1, count("hit_pan"))
        assertTrue("« $words » is not said", compose.onAllNodes(hasText(words, substring = true), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
    }

    @Test
    fun aHitTouchedThenPlaceSetsThatHit() {
        show(Project(drums = drums(16, 0)))
        compose.onNodeWithTag("step_6").performScrollTo().performClick()
        idle(200)
        placeSays("Place du coup 7")
    }

    @Test
    fun aHitHeldThenPlaceSetsThatHit() {
        show(Project(drums = drums(16, 0, 5)))
        compose.onNodeWithTag("step_5").performScrollTo().performTouchInput { longClick() }
        idle(200)
        compose.onNodeWithTag("roll_close").performScrollTo().performClick()
        idle(200)
        placeSays("Place du coup 6")
    }

    @Test
    fun aHitRolledThenPlaceSetsThatHit() {
        show(Project(drums = drums(16, 0, 5)))
        compose.onNodeWithTag("roll_tool").performScrollTo().performClick()
        compose.onNodeWithTag("step_5").performScrollTo().performClick()
        idle(200)
        placeSays("Place du coup 6")
    }

    /** A hit taken away leaves nothing to set. */
    @Test
    fun aHitTakenAwayLeavesNoSlider() {
        show(Project(drums = drums(16, 0, 5)))
        compose.onNodeWithTag("step_5").performScrollTo().performClick()
        idle(200)
        compose.onNodeWithTag("pan_tool").performScrollTo().performClick()
        idle(800)
        assertEquals(0, count("hit_pan"))
    }

    /** Taking one's time between two hits, or resting the finger on one, moves nothing either. */
    @Test
    fun slowTouchesHoldTheDrumGridStillToo() {
        show(Project(drums = drums(16, 0, 1, 2, 3, 4)))
        compose.onNodeWithTag("pan_tool").performScrollTo().performClick()
        compose.onNodeWithTag("step_0").performScrollTo()
        idle(400)
        val before = top("step_0")
        (0..3).forEach { step ->
            compose.onNodeWithTag("step_$step").performClick()
            idle(600)
            assertEquals("the grid moved after step $step", before, top("step_0"), 0.5f)
        }
        compose.onNodeWithTag("step_4").performTouchInput { down(center) }
        idle(1_600)
        assertEquals("the grid moved under the finger", before, top("step_0"), 0.5f)
        compose.onNodeWithTag("step_4").performTouchInput { up() }
    }

    /** The hit touched on a pad is that pad's: another pad's hit on the same step was never touched. */
    @Test
    fun anotherPadsHitIsNotTheOneTouched() {
        val both = drums(16, 5).let { it.copy(lanes = it.lanes.mapIndexed { l, d -> if (l == 1) DrumLane(mapOf(5 to Hit(1f))) else d }) }
        show(Project(drums = both))
        compose.onNodeWithTag("pan_tool").performScrollTo().performClick()
        compose.onNodeWithTag("step_5").performScrollTo().performClick()
        idle(200)
        assertEquals(1, count("hit_pan"))
        pad = 1
        idle(400)
        assertEquals("a hit never touched on this pad is set", 0, count("hit_pan"))
    }

    /** « Force », another pad chosen, its hit on the same step touched: that pad's hit is the one set. */
    @Test
    fun aHitForcedOnAnotherPadIsThatPads() {
        val both = drums(16, 5).let { it.copy(lanes = it.lanes.mapIndexed { l, d -> if (l == 1) DrumLane(mapOf(5 to Hit(1f))) else d }) }
        show(Project(drums = both))
        compose.onNodeWithTag("velocity_tool").performScrollTo().performClick()
        // Touched on the first pad too: the cell's gesture has already run once there.
        compose.onNodeWithTag("step_5").performScrollTo().performClick()
        idle(400)
        pad = 1
        idle(400)
        compose.onNodeWithTag("step_5").performScrollTo().performClick()
        idle(400)
        compose.onNodeWithText("Force du coup 6", substring = true, useUnmergedTree = true).assertExists("no slider for the hit forced")
        pad = 0
        idle(400)
        compose.onNodeWithText("Force du coup 6", substring = true, useUnmergedTree = true).assertDoesNotExist()
    }

    /** An empty cell touched with « Place » puts nothing: the hit chosen before stays the one set. */
    @Test
    fun anEmptyCellKeepsTheHitChosen() {
        show(Project(drums = drums(16, 0, 5)))
        compose.onNodeWithTag("pan_tool").performScrollTo().performClick()
        compose.onNodeWithTag("step_5").performScrollTo().performClick()
        idle(200)
        compose.onNodeWithTag("step_6").performClick()
        idle(200)
        placeSays("Place du coup 6")
    }
}
