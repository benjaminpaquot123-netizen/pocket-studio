package com.pocketstudio.app.rhythm

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.SemanticsMatcher
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** CHERCHE-18, zone « rythme »: the sentence under a pad's own loop brought down to one step. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Cherche18RythmeUnPasTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    private fun open(l: DrumLane, steps: Int = 16) = compose.setContent {
        PocketStudioTheme {
            val lanes = DrumPattern().lanes.indices.map { if (it == 0) l else DrumLane() }
            RhythmScreen(project = Project(drums = DrumPattern(steps = steps, lanes = lanes)), transport = TransportUi(playing = false, selectedPad = 0),
                live = { LiveUi() }, canUndo = false, canRedo = false, actions = RhythmActions())
        }
    }

    private fun shown(text: String) = compose.onAllNodes(SemanticsMatcher("« $text »") { n ->
        n.config.getOrNull(SemanticsProperties.Text)?.any { text in it.text } == true
    }).fetchSemanticsNodes().size

    @Test
    fun aPadThatLoopsOnOneStepIsSaidInCorrectFrench() {
        open(DrumLane(hits = mapOf(0 to Hit()), length = 1))
        assertEquals("« 1 pas » beside − and +", 1, shown("Ce pad boucle sur"))
        assertEquals("« tous les 1 pas »", 0, shown("tous les 1 pas"))
    }

    @Test
    fun control_aPadThatLoopsOnThreeStepsSaysSo() {
        open(DrumLane(hits = mapOf(0 to Hit()), length = 3))
        assertEquals(1, shown("tous les 3 pas"))
    }
}
