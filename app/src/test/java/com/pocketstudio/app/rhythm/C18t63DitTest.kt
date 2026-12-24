package com.pocketstudio.app.rhythm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18T-63: a hit past the pad's own loop is said as one that does not play. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18t63DitTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    private fun open(l: DrumLane, more: (Project) -> Project = { it }) = compose.setContent {
        PocketStudioTheme {
            val lanes = DrumPattern().lanes.indices.map { if (it == 0) l else DrumLane() }
            RhythmScreen(project = more(Project(drums = DrumPattern(steps = 16, lanes = lanes))), transport = TransportUi(playing = false, selectedPad = 0),
                live = { LiveUi() }, canUndo = false, canRedo = false, actions = RhythmActions())
        }
    }

    private fun said(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)

    /** « Ce pad boucle sur » 8 steps: the hit of step 13, dimmed on screen, is never played. */
    @Test
    fun aStepPastThePadsLoopIsNotSaidLikeOneThatPlays() {
        open(DrumLane(hits = mapOf(4 to Hit(), 12 to Hit()), length = 8))
        assertNotEquals("said the same", said("step_4"), said("step_12"))
    }

    @Test
    fun control_twoStepsThatPlayAreSaidTheSame() {
        open(DrumLane(hits = mapOf(4 to Hit(), 12 to Hit())))
        assertEquals(said("step_4"), said("step_12"))
    }
    /** « Tous les pads » says it as the pad's own grid does. */
    @Test
    fun allPadsSaysAStepPastThePadsLoopToo() {
        open(DrumLane(hits = mapOf(4 to Hit(), 12 to Hit()), length = 8))
        val own = said("step_12")
        compose.onNodeWithTag("all_pads").performScrollTo().performClick()
        compose.waitForIdle()
        assertNotEquals("said the same", said("cell_0_4"), said("cell_0_12"))
        assertEquals("said as in the pad's own grid", own, said("cell_0_12"))
    }
}
