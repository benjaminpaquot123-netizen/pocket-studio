package com.pocketstudio.app.live

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.liveActionsOf
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.LiveState
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** Lot C18T-N8: with the lock on, a finger that slides off the button before it lifts locks nothing (wanted). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18tN8LiveLockTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private var shown by mutableStateOf(true)
    /** ■ and ▶ as the transport says (else: playing, the effects need no ▶ here). */
    private var ownTransport = false

    private fun freshVm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { vm ->
            vm.toggleHit(0, 0)
            vm.session.edit { it.copy(acid = AcidPattern(steps = List(AcidPattern.MAX_STEPS) { s -> AcidStep(gate = s % 4 == 0) })) }
        }
    }

    @Composable
    private fun Page(vm: RhythmViewModel, tab: LivePanelTab, actions: LiveActions) {
        val p by vm.project.collectAsState()
        val fx by vm.liveFx.collectAsState()
        val chops by vm.liveChops.collectAsState()
        val transport by vm.transport.collectAsState()
        if (shown) LiveScreen(LiveScreenUi(p, LiveState.on(0), clock = 5, playing = !ownTransport || transport.playing, chops = chops, fx = fx), actions, initialTab = tab)
    }

    private fun show(vm: RhythmViewModel, tab: LivePanelTab = LivePanelTab.Effets, actions: LiveActions = liveActionsOf(vm)) =
        compose.setContent { PocketStudioTheme { Page(vm, tab, actions) } }

    private fun choose(tag: String) {
        compose.onNodeWithTag(tag).performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
    }

    /** The finger slides off sideways (no scroll there), then lifts: the effect stops, no padlock. */
    @Test
    fun aFingerSlidOffTheButtonLocksNothing() {
        val vm = freshVm()
        show(vm)
        choose("live_lock")
        compose.onNodeWithTag("live_page_HOLDS").performClick()
        compose.onNodeWithTag("live_hold_chop").performTouchInput { down(center) }
        assertTrue("held", vm.liveFx.value.on(AutoTarget.LIVE_CHOP))
        compose.onNodeWithTag("live_hold_chop").performTouchInput { moveTo(center.copy(x = width + 60f)) }
        compose.onNodeWithTag("live_hold_chop").performTouchInput { up() }
        compose.waitForIdle()
        assertFalse("off", vm.liveFx.value.on(AutoTarget.LIVE_CHOP))
        assertEquals("locks", emptySet<Int>(), vm.liveFx.value.locks)
    }

    /** Witness: let go on it, it locks. */
    @Test
    fun aFingerLiftedOnTheButtonLocksIt() {
        val vm = freshVm()
        show(vm)
        choose("live_lock")
        compose.onNodeWithTag("live_page_HOLDS").performClick()
        compose.onNodeWithTag("live_hold_chop").performTouchInput { down(center) }
        compose.onNodeWithTag("live_hold_chop").performTouchInput { up() }
        compose.waitForIdle()
        assertTrue("on", vm.liveFx.value.on(AutoTarget.LIVE_CHOP))
        assertEquals("locks", 1, vm.liveFx.value.locks.size)
    }
}
