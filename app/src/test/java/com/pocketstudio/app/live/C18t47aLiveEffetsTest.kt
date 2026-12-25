package com.pocketstudio.app.live

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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

/** Lot C18T-47A: the Live page's effects let go after a reset, on leaving the page, and the DJ filter as TalkBack says it. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t47aLiveEffetsTest {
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

    private fun filter(label: String) {
        val list = compose.onNodeWithTag("xy_pad").fetchSemanticsNode().config.getOrNull(SemanticsActions.CustomActions).orEmpty()
        val action = list.firstOrNull { it.label == label } ?: error("no « $label » in ${list.map { it.label }}")
        compose.runOnIdle { action.action() }
        compose.waitForIdle()
    }

    private fun said(): String = compose.onNodeWithTag("xy_pad").fetchSemanticsNode().config[SemanticsProperties.ContentDescription].joinToString()

    @Test
    fun anEffectResetUnderTheFingerDoesNotComeBackLocked() {
        val vm = freshVm()
        show(vm)
        choose("live_lock")
        compose.onNodeWithTag("live_page_HOLDS").performClick()
        compose.onNodeWithTag("live_hold_chop").performTouchInput { down(center) }
        assertTrue("held", vm.liveFx.value.on(AutoTarget.LIVE_CHOP))
        compose.runOnIdle { vm.liveResetAll() }
        compose.onNodeWithTag("live_hold_chop").performTouchInput { up() }
        compose.waitForIdle()
        assertFalse("off", vm.liveFx.value.on(AutoTarget.LIVE_CHOP))
        assertEquals("locks", emptySet<Int>(), vm.liveFx.value.locks)
    }

    /** The same on « Répéter » (its own touch code): let go after « Tout remettre », no padlock. */
    @Test
    fun aRollResetUnderTheFingerDoesNotComeBackLocked() {
        val vm = freshVm()
        show(vm)
        choose("live_lock")
        compose.onNodeWithTag("live_page_ROLLS").performClick()
        compose.onNodeWithTag("live_rolls").performTouchInput { down(center) }
        assertTrue("held", vm.liveFx.value.on(AutoTarget.LIVE_REPEAT))
        compose.runOnIdle { vm.liveResetAll() }
        compose.onNodeWithTag("live_rolls").performTouchInput { up() }
        compose.waitForIdle()
        assertEquals("locks", emptySet<Int>(), vm.liveFx.value.locks)
    }

    /** The same on the filter pad. */
    @Test
    fun theFilterResetUnderTheFingerDoesNotComeBackLocked() {
        val vm = freshVm()
        show(vm)
        choose("live_lock")
        compose.onNodeWithTag("xy_pad").performScrollTo().performTouchInput { down(center); moveTo(topRight) }
        compose.runOnIdle { vm.liveResetAll() }
        compose.onNodeWithTag("xy_pad").performTouchInput { up() }
        compose.waitForIdle()
        assertEquals("locks", emptySet<Int>(), vm.liveFx.value.locks)
    }

    /** The page left (its ←, as AppRoot's closeLive) with an effect held and the lock on: in Pad Live, « Bégaie » stops when let go. */
    @Test
    fun anEffectHeldOnLeavingDoesNotStickInPadLive() {
        val vm = freshVm()
        show(vm)
        choose("live_lock")
        compose.onNodeWithTag("live_page_HOLDS").performClick()
        compose.onNodeWithTag("live_hold_chop").performTouchInput { down(center) }
        compose.runOnIdle { vm.leaveLive(); shown = false }
        compose.waitForIdle()
        vm.liveHold(AutoTarget.LIVE_CHOP, true)
        vm.liveHold(AutoTarget.LIVE_CHOP, false)
        assertFalse("« Bégaie » let go, still on (locks ${vm.liveFx.value.locks})", vm.liveFx.value.on(AutoTarget.LIVE_CHOP))
    }


    /** Witness: « Remettre » says the filter open again. */
    @Test
    fun putBackSaysTheFilterOpen() {
        val vm = freshVm()
        ownTransport = true
        show(vm)
        filter("← Passe-bas")
        filter("Remettre")
        assertTrue(said(), "ouvert" in said())
    }

    /** ■: the filter opens again, TalkBack must say it open. */
    @Test
    fun afterStopTheFilterIsSaidOpen() {
        val vm = freshVm()
        ownTransport = true
        show(vm)
        compose.runOnIdle { vm.togglePlay() }
        compose.waitForIdle()
        filter("← Passe-bas")
        compose.runOnIdle { vm.togglePlay() }
        compose.waitForIdle()
        val held = vm.liveFx.value.value(AutoTarget.LIVE_FILTER, 0.5f)
        assertTrue("the filter itself: $held; said: ${said()}", "ouvert" in said())
    }

    /** The page left by its ← with [touch] held on [tag] and the lock on: nothing stays locked. */
    private fun leaveHolding(tag: String, page: String?, touch: androidx.compose.ui.test.TouchInjectionScope.() -> Unit): RhythmViewModel {
        val vm = freshVm()
        show(vm)
        choose("live_lock")
        if (page != null) compose.onNodeWithTag(page).performClick()
        compose.onNodeWithTag(tag).performTouchInput(touch)
        compose.runOnIdle { vm.leaveLive(); shown = false }
        compose.waitForIdle()
        return vm
    }

    /** The same on « Répéter ». */
    @Test
    fun aRollHeldOnLeavingDoesNotStickInPadLive() {
        val vm = leaveHolding("live_rolls", "live_page_ROLLS") { down(center) }
        assertEquals("locks", emptySet<Int>(), vm.liveFx.value.locks)
        assertFalse("off", vm.liveFx.value.on(AutoTarget.LIVE_REPEAT))
    }

    /** The same on the filter pad. */
    @Test
    fun theFilterHeldOnLeavingDoesNotStickInPadLive() {
        val vm = leaveHolding("xy_pad", null) { down(center); moveTo(topRight) }
        assertEquals("locks", emptySet<Int>(), vm.liveFx.value.locks)
        assertEquals("open", 0.5f, vm.liveFx.value.value(AutoTarget.LIVE_FILTER, 0.5f), 0.001f)
    }

    /** Controls: what the lock is for. Let go while it sounds, each stays, with its padlock. */
    @Test
    fun controlATapStillLocksTheEffect() {
        val vm = freshVm()
        show(vm)
        choose("live_lock")
        compose.onNodeWithTag("live_page_HOLDS").performClick()
        compose.onNodeWithTag("live_hold_chop").performTouchInput { down(center); up() }
        compose.waitForIdle()
        assertTrue("on", vm.liveFx.value.on(AutoTarget.LIVE_CHOP))
        assertEquals("locks", setOf(AutoTarget.LIVE_CHOP), vm.liveFx.value.locks)
    }

    @Test
    fun controlTheRollStillLocks() {
        val vm = freshVm()
        show(vm)
        choose("live_lock")
        compose.onNodeWithTag("live_page_ROLLS").performClick()
        compose.onNodeWithTag("live_rolls").performTouchInput { down(center); up() }
        compose.waitForIdle()
        assertTrue("on", vm.liveFx.value.on(AutoTarget.LIVE_REPEAT))
        assertEquals("locks", setOf(AutoTarget.LIVE_REPEAT), vm.liveFx.value.locks)
    }

    @Test
    fun controlTheFilterStillLocks() {
        val vm = freshVm()
        show(vm)
        choose("live_lock")
        compose.onNodeWithTag("xy_pad").performScrollTo().performTouchInput { down(center); moveTo(topRight) }
        compose.waitForIdle()
        compose.onNodeWithTag("xy_pad").performTouchInput { up() }
        compose.waitForIdle()
        assertEquals("locks", setOf(AutoTarget.LIVE_FILTER, AutoTarget.LIVE_RESONANCE), vm.liveFx.value.locks)
    }

    /** Reset under the finger, which then plays on: what it plays now is what it keeps. */
    @Test
    fun theFilterPlayedAgainAfterAResetStillLocks() {
        val vm = freshVm()
        show(vm)
        choose("live_lock")
        compose.onNodeWithTag("xy_pad").performScrollTo().performTouchInput { down(center); moveTo(topRight) }
        compose.runOnIdle { vm.liveResetAll() }
        compose.waitForIdle()
        compose.onNodeWithTag("xy_pad").performTouchInput { moveTo(bottomLeft) }
        compose.waitForIdle()
        compose.onNodeWithTag("xy_pad").performTouchInput { up() }
        compose.waitForIdle()
        assertEquals("locks", setOf(AutoTarget.LIVE_FILTER, AutoTarget.LIVE_RESONANCE), vm.liveFx.value.locks)
    }

    /** Moved without a finger, the filter is said where it is, and the next step goes on from there. */
    @Test
    fun aSecondStepGoesOnFromTheFirst() {
        val vm = freshVm()
        show(vm)
        filter("← Passe-bas")
        filter("← Passe-bas")
        assertEquals(0.3f, vm.liveFx.value.value(AutoTarget.LIVE_FILTER, 0.5f), 0.001f)
        assertTrue(said(), "30" in said())
    }
}
