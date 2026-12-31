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

/** T18-12, V2-018: « Je touche « Tous les pads » : la grille s'ouvre. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class T1812AllPadsTest {
    @get:Rule val compose = createComposeRule()
    private var project by mutableStateOf(Project())
    private val folds = MemoryFoldStore()
    private var simple = false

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
                        RhythmScreen(project = project, transport = TransportUi(playing = false, selectedPad = 0), live = { LiveUi(currentStep = -1) },
                            canUndo = false, canRedo = false, simple = simple, actions = RhythmActions(toggleStep = { flip(0, it) }))
                    }
                }
            }
        }
        idle(400)
    }

    private fun count(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().size

    private fun top(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().positionInRoot.y

    /** A folded card only cuts what is under its title: seen, a node has a height left. */
    private fun seen(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().count { it.boundsInRoot.height > 1f }

    @Test
    fun allPadsOpenTheFoldedGrid() {
        folds.setFolded("Pas", true)
        show(Project(drums = drums(16, 0)))
        assertEquals("folded", 0, seen("step_0"))
        compose.onNodeWithTag("all_pads").performScrollTo().performClick()
        idle(400)
        assertEquals("the grid stays folded", 1, seen("cell_0_0"))
    }

    /** Folded with « Tous les pads » already lit: a touch goes back to the pad's grid, open too. */
    @Test
    fun theChipOpensTheGridBothWays() {
        show(Project(drums = drums(16, 0)))
        compose.onNodeWithTag("all_pads").performScrollTo().performClick()
        idle(400)
        compose.runOnIdle { folds.setFolded("Pas", true) }
        idle(400)
        compose.onNodeWithTag("all_pads").performScrollTo().performClick()
        idle(400)
        assertEquals("a grid is open", 1, seen("step_0") + seen("cell_0_0"))
    }
}
