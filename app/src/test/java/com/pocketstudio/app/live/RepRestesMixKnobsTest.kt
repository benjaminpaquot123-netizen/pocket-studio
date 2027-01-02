package com.pocketstudio.app.live

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.liveActionsOf
import com.pocketstudio.model.FxPresets
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Macros
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** V2-382, the rest: in the Live's page of a track, two quick touches put a knob back where its ambience had it, as in « Effets ». */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-420dpi")
class RepRestesMixKnobsTest {
    @get:Rule val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun page(presetId: String?): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app).also { it.toggleHit(0, 0) }
        presetId?.let { vm.applyFx(0, it) }
        compose.setContent {
            val p by vm.project.collectAsState()
            val fx by vm.liveFx.collectAsState()
            val chops by vm.liveChops.collectAsState()
            PocketStudioTheme {
                LiveScreen(LiveScreenUi(p, LiveState.on(0), clock = 5, playing = true, chops = chops, fx = fx), liveActionsOf(vm), initialTab = LivePanelTab.Effets)
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("live_fx_${SongPart.DRUMS}").performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        return vm
    }

    private fun twoTouches(tag: String) {
        compose.onNodeWithTag(tag).performScrollTo().performTouchInput { doubleClick(Offset(width / 2f, 30f)) }
        compose.mainClock.advanceTimeBy(600)
        compose.waitForIdle()
    }

    private fun RhythmViewModel.macro(m: Int) = project.value.mixer.channels[0].macros[m]

    @Test
    fun twoTouchesGiveTheAmbiencesValueBack() {
        val p = FxPresets.ALL.first { it.macros[Macros.SPACE] > 0.1f }
        val vm = page(p.id)
        vm.setMacro(0, Macros.SPACE, 0.93f)
        compose.waitForIdle()
        twoTouches("macro_0_${Macros.SPACE}")
        assertEquals(p.macros[Macros.SPACE], vm.macro(Macros.SPACE), 0.001f)
    }

    /** Its neighbour, « Son cassé », says « Deux touchers : son de départ »: the same start. */
    @Test
    fun theBrokenSoundPadGoesBackToTheAmbienceToo() {
        val p = FxPresets.ALL.first { it.macros[Macros.DIRT] > 0.1f }
        val vm = page(p.id)
        compose.onNodeWithTag("live_xy_mode_${XyMode.CRUSH.name}").performScrollTo().performClick()
        vm.setMacro(0, Macros.DIRT, 0.93f)
        compose.waitForIdle()
        compose.onNodeWithTag("live_xy_crush_${SongPart.DRUMS}").performScrollTo().performTouchInput { doubleClick(center) }
        compose.mainClock.advanceTimeBy(600)
        compose.waitForIdle()
        assertEquals(p.macros[Macros.DIRT], vm.macro(Macros.DIRT), 0.001f)
        assertEquals(p.macros[Macros.COLOR], vm.macro(Macros.COLOR), 0.001f)
    }

    @Test
    fun control_withoutAnAmbienceItGoesBackToRest() {
        val vm = page(null)
        vm.setMacro(0, Macros.SPACE, 0.93f)
        compose.waitForIdle()
        twoTouches("macro_0_${Macros.SPACE}")
        assertEquals(Macros.DEFAULTS[Macros.SPACE], vm.macro(Macros.SPACE), 0.001f)
    }
}
