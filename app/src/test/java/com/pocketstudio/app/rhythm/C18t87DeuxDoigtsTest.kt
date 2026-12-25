package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** C18T-87: a slider of the pad held while another pad is played. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18t87DeuxDoigtsTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = BenchEngine()
        return RhythmViewModel(app).also { v ->
            v.session.edit { it.copy(drums = DrumPattern(steps = 16, lanes = List(DrumPattern().lanes.size) { DrumLane() })) }
        }
    }

    private fun bounds(tag: String): Rect = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private fun volumeWhilePlaying(playAnother: Boolean): Pair<Float, Float> {
        val vm = vm()
        val actions = RhythmActions(
            selectPad = vm::selectPad, hitPad = vm::hitPad, setPadVolume = vm::setPadVolume,
        )
        vm.selectPad(0)
        compose.setContent {
            PocketStudioTheme {
                val p by vm.project.collectAsState()
                val t by vm.transport.collectAsState()
                Box(Modifier.fillMaxSize().testTag("root")) { RhythmScreen(p, t, { LiveUi() }, canUndo = false, canRedo = false, actions = actions) }
            }
        }
        val slider = SemanticsMatcher("the pad's volume") { n ->
            n.config.getOrNull(SemanticsProperties.ProgressBarRangeInfo) != null &&
                n.config.getOrNull(SemanticsProperties.ContentDescription)?.any { it.startsWith("Volume du pad") } == true
        }
        compose.onNode(slider).performScrollTo()
        val s = compose.onNode(slider).fetchSemanticsNode().boundsInRoot
        val pad = bounds("pad_4")
        compose.onNodeWithTag("root").performTouchInput {
            down(0, Offset(s.left + s.width * 0.8f, s.center.y))
            for (i in 1..10) moveTo(0, Offset(s.left + s.width * (0.8f - 0.02f * i), s.center.y))
            if (playAnother) { down(1, pad.center); up(1) }
        }
        compose.waitForIdle()
        if (playAnother) assertEquals("the other pad was not played", 4, vm.transport.value.selectedPad)
        compose.onNodeWithTag("root").performTouchInput {
            for (i in 1..10) moveTo(0, Offset(s.left + s.width * (0.6f - 0.04f * i), s.center.y))
            up(0)
        }
        compose.waitForIdle()
        fun volume(lane: Int) = vm.project.value.mixer.channels[Mixer.padChannel(lane)].volume
        return volume(0) to volume(4)
    }

    @Test
    @Config(qualifiers = "w1200dp-h800dp-land")
    fun aSliderHeldKeepsToItsPadWhenAnotherIsPlayed() {
        val untouched = Channel().volume
        val (held, played) = volumeWhilePlaying(playAnother = true)
        assertTrue("the held slider moved nothing ($held)", held < untouched)
        assertEquals("the pad only played was turned down", untouched, played, 0.001f)
    }

    @Test
    @Config(qualifiers = "w1200dp-h800dp-land")
    fun control_aSliderAloneTurnsItsPadDown() {
        val (held, other) = volumeWhilePlaying(playAnother = false)
        assertTrue("$held", held < 0.4f)
        assertEquals(Channel().volume, other, 0.001f)
    }
}
