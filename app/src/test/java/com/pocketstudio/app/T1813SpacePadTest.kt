package com.pocketstudio.app

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.LivePanelTab
import com.pocketstudio.app.live.LiveScreen
import com.pocketstudio.app.live.LiveScreenUi
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.liveActionsOf
import com.pocketstudio.model.LiveState
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** Lot T18-13, the « Espace » pad of the Live's effects: what it gives back (V2-118), what it acts on (V2-117). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class T1813SpacePadTest {
    @get:Rule val compose = createComposeRule()
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun shown(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app).also { it.toggleHit(0, 0) }
        compose.setContent {
            val p by vm.project.collectAsState()
            val fx by vm.liveFx.collectAsState()
            val returns by vm.liveReturns.collectAsState()
            PocketStudioTheme {
                LiveScreen(LiveScreenUi(p, LiveState.on(0), clock = 5, playing = true, returns = returns, fx = fx), liveActionsOf(vm), initialTab = LivePanelTab.Effets)
            }
        }
        return vm
    }

    private fun space() = compose.onNodeWithTag("live_xy_mode_SPACE").performScrollTo().performClick()

    private fun said(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().joinToString()

    private fun seen(text: String) = compose.onAllNodes(hasTestTag("live_xy_scope") and hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()

    /** V2-118: « Cadenas ouvert, je lève le doigt du pavé « Espace » : réverbe et écho reviennent comme avant. » */
    @Test
    fun unlockedTheSpacePadGivesTheReturnsBack() {
        val vm = shown()
        compose.runOnIdle { vm.setLiveReturn(0, 0.3f); vm.setLiveReturn(1, 0.6f) }
        space()
        val pad = compose.onNodeWithTag("live_xy_space")
        pad.performScrollTo().performTouchInput { down(percentOffset(0.97f, 0.08f)) }
        assertTrue("under the finger: ${vm.liveReturns.value}", vm.liveReturns.value[0] > 0.9f && vm.liveReturns.value[1] > 0.9f)
        pad.performTouchInput { moveTo(percentOffset(0.5f, 0.5f)); up() }
        compose.waitForIdle()
        assertEquals("the reverb is back", 0.3f, vm.liveReturns.value[0], 1e-3f)
        assertEquals("the echo is back", 0.6f, vm.liveReturns.value[1], 1e-3f)
    }

    /** V2-118: the lock closed, the place stays, as on the other pads. */
    @Test
    fun lockedTheSpacePadStaysWhereItWasLeft() {
        val vm = shown()
        space()
        compose.onNodeWithTag("live_lock").performClick()
        compose.onNodeWithTag("live_xy_space").performScrollTo().performTouchInput { down(percentOffset(0.97f, 0.08f)); up() }
        compose.waitForIdle()
        assertTrue("it stays: ${vm.liveReturns.value}", vm.liveReturns.value[0] > 0.9f && vm.liveReturns.value[1] > 0.9f)
    }

    /** V2-117: « Une piste choisie, je touche « Espace » : le pavé dit s'il agit sur la piste ou sur tout le morceau, et je le vois. » */
    @Test
    fun theSpacePadSaysWhatItActsOn() {
        shown()
        space()
        assertTrue("the whole song is written over the pad", seen("Tout le morceau"))
        assertTrue(said("live_xy_space"), "Tout le morceau" in said("live_xy_space"))
        compose.onNodeWithTag("live_fx_drums").performScrollTo().performClick()
        space()
        val name = "Batterie"
        assertTrue("the track is written over the pad", seen(name))
        assertTrue(said("live_xy_sends_drums"), name in said("live_xy_sends_drums"))
        assertTrue("the whole song is no longer written", !seen("Tout le morceau"))
    }
}
