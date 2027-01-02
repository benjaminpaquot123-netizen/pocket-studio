package com.pocketstudio.app

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.percentOffset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.LiveFxUi
import com.pocketstudio.app.live.LiveScreen
import com.pocketstudio.app.live.LiveScreenUi
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.liveActionsOf
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.ui.PocketStudioTheme
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** P-47: the Live effects under a finger that scrolls (S-17-2). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h640dp-xhdpi")
class P47EffetsTest {
    @get:Rule
    val compose = createComposeRule()
    private val app: Application = ApplicationProvider.getApplicationContext()

    private val acid = AcidPattern(steps = List(AcidPattern.MAX_STEPS) { AcidStep(gate = it % 4 == 0) })
    private val project = Project(
        scenes = listOf(Scene("A", DrumPattern().toggle(0, 0), acid = acid, label = "Intro"), Scene("B", DrumPattern().toggle(1, 4))),
        scene = 0, acid = acid,
    ).sanitized()

    private fun freshVm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.toggleHit(0, 0) }
    }

    /** The Live page as the app shows it, on [vm]'s state and gestures. */
    @Composable
    private fun Page(vm: RhythmViewModel) {
        val p by vm.project.collectAsState()
        val fx by vm.liveFx.collectAsState()
        val returns by vm.liveReturns.collectAsState()
        val chops by vm.liveChops.collectAsState()
        val acid by vm.liveAcid.collectAsState()
        PocketStudioTheme {
            LiveScreen(LiveScreenUi(p, LiveState.on(0), clock = 5, playing = true, acid = acid, returns = returns, chops = chops, fx = fx), liveActionsOf(vm), initialTab = com.pocketstudio.app.live.LivePanelTab.Effets)
        }
    }

    private fun showVm(vm: RhythmViewModel) = compose.setContent { Page(vm) }

    private fun page(name: String) = compose.onNodeWithTag("live_page_$name").performClick()

    /** A finger on [tag] that moves up at once, and lifts: what the page does with a scroll. */
    private fun scrollFrom(tag: String) {
        compose.onNodeWithTag(tag).performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag(tag).performTouchInput { swipeUp(startY = centerY, endY = centerY - 90.dp.toPx(), durationMillis = 120) }
        compose.mainClock.advanceTimeBy(400)
        compose.waitForIdle()
    }

    /** Every state of the effects while [gesture] is made. */
    private fun seen(vm: RhythmViewModel, gesture: () -> Unit): List<LiveFxUi> {
        val all = java.util.concurrent.CopyOnWriteArrayList<LiveFxUi>()
        val scope = CoroutineScope(Dispatchers.Unconfined)
        scope.launch { vm.liveFx.collect { all += it } }
        gesture()
        scope.cancel()
        return all
    }

    private fun onTheDrums(vm: RhythmViewModel) {
        showVm(vm)
        compose.onNodeWithTag("live_fx_drums").performScrollTo().performClick()
    }

    @Test
    fun aScrollFromAnEffectOfATrackDoesNotTurnItOn() {
        val vm = freshVm()
        onTheDrums(vm)
        assertTrue(seen(vm) { scrollFrom("live_track_kill_drums_0") }.all { it.trackKills.isEmpty() })
    }

    @Test
    fun aScrollFromALockedEffectOfATrackLeavesItLocked() {
        val vm = freshVm()
        onTheDrums(vm)
        compose.onNodeWithTag("live_lock").performClick()
        compose.onNodeWithTag("live_track_kill_drums_0").performScrollTo().performTouchInput { down(center); up() }
        compose.mainClock.advanceTimeBy(400)
        assertEquals("control: locked", setOf(0), vm.liveFx.value.trackKills[0])
        scrollFrom("live_track_kill_drums_0")
        assertEquals("still locked", setOf(0), vm.liveFx.value.trackKills[0])
    }

    @Test
    fun aScrollFromAnEffectOfTheMixDoesNotTurnItOn() {
        val vm = freshVm()
        showVm(vm)
        page("HOLDS")
        assertTrue(seen(vm) { scrollFrom("live_hold_brake") }.none { it.on(AutoTarget.LIVE_TAPE_STOP) })
    }

    @Test
    fun aScrollFromALockedEffectOfTheMixLeavesItLocked() {
        val vm = freshVm()
        showVm(vm)
        page("HOLDS")
        compose.onNodeWithTag("live_lock").performClick()
        compose.onNodeWithTag("live_hold_brake").performScrollTo().performTouchInput { down(center); up() }
        compose.mainClock.advanceTimeBy(400)
        assertTrue("control: locked", vm.liveFx.value.on(AutoTarget.LIVE_TAPE_STOP))
        scrollFrom("live_hold_brake")
        assertTrue("still locked", vm.liveFx.value.on(AutoTarget.LIVE_TAPE_STOP))
    }

    /** Control: a finger that stays turns it on, and lets it go as it lifts; a quick touch is heard too. */
    @Test
    fun control_anEffectOfATrackHeldIsOnUntilTheFingerLifts() {
        val vm = freshVm()
        onTheDrums(vm)
        val button = compose.onNodeWithTag("live_track_kill_drums_0")
        button.performScrollTo().performTouchInput { down(center); advanceEventTime(300); move() }
        compose.mainClock.advanceTimeBy(300)
        assertEquals(setOf(0), vm.liveFx.value.trackKills[0])
        button.performTouchInput { up() }
        compose.mainClock.advanceTimeBy(300)
        assertTrue(vm.liveFx.value.trackKills.isEmpty())
        assertTrue("a quick touch", seen(vm) { button.performTouchInput { down(center); up() }; compose.mainClock.advanceTimeBy(300) }.any { it.trackKills[0] == setOf(0) })
        assertTrue(vm.liveFx.value.trackKills.isEmpty())
    }

    @Test
    fun aScrollFromTheRepeatDoesNotTurnItOn() {
        val vm = freshVm()
        showVm(vm)
        page("ROLLS")
        assertTrue(seen(vm) { scrollFrom("live_rolls") }.none { it.on(AutoTarget.LIVE_REPEAT) })
    }

    /** Control: a finger that stays rolls, slides to another pad, and stops as it lifts; a quick touch is heard too. */
    @Test
    fun control_theRepeatHeldRollsUntilTheFingerLifts() {
        val vm = freshVm()
        showVm(vm)
        page("ROLLS")
        val pads = compose.onNodeWithTag("live_rolls")
        pads.performScrollTo().performTouchInput { down(percentOffset(0.1f, 0.2f)); advanceEventTime(300); move() }
        compose.mainClock.advanceTimeBy(300)
        assertTrue("rolls", vm.liveFx.value.on(AutoTarget.LIVE_REPEAT))
        val first = vm.liveFx.value.value(AutoTarget.LIVE_DIVISION, -1f)
        pads.performTouchInput { moveTo(percentOffset(0.1f, 0.8f)) }
        compose.mainClock.advanceTimeBy(100)
        assertTrue("another pad", vm.liveFx.value.value(AutoTarget.LIVE_DIVISION, -1f) != first)
        pads.performTouchInput { up() }
        compose.mainClock.advanceTimeBy(300)
        assertTrue("stops", !vm.liveFx.value.on(AutoTarget.LIVE_REPEAT))
        assertTrue("a quick touch", seen(vm) { pads.performTouchInput { down(center); up() }; compose.mainClock.advanceTimeBy(300) }.any { it.on(AutoTarget.LIVE_REPEAT) })
        assertTrue("let go", !vm.liveFx.value.on(AutoTarget.LIVE_REPEAT))
    }

    /** A touch shorter than the wait is heard for a moment: on and off at once would be silent. */
    @Test
    fun aQuickTouchOnAScrollingPageIsHeardAMoment() {
        val vm = freshVm()
        onTheDrums(vm)
        quickTouch("live_track_kill_drums_0")
        assertTrue("an effect", vm.liveFx.value.trackKills.isNotEmpty())
        compose.mainClock.advanceTimeBy(300)
        assertTrue("an effect, let go", vm.liveFx.value.trackKills.isEmpty())
    }

    @Test
    fun aQuickTouchOnTheRepeatIsHeardAMoment() {
        val vm = freshVm()
        showVm(vm)
        page("ROLLS")
        quickTouch("live_rolls")
        assertTrue("the repeat", vm.liveFx.value.on(AutoTarget.LIVE_REPEAT))
        compose.mainClock.advanceTimeBy(300)
        assertTrue("the repeat, let go", !vm.liveFx.value.on(AutoTarget.LIVE_REPEAT))
    }

    /** Two thumbs: the finger that lands right after a quick touch rolls too. */
    @Test
    fun aFingerRightAfterAQuickTouchStillRepeats() {
        val vm = freshVm()
        showVm(vm)
        page("ROLLS")
        quickTouch("live_rolls")
        compose.onNodeWithTag("live_rolls").performTouchInput { down(androidx.compose.ui.geometry.Offset(width * 0.1f, height * 0.9f)) }
        compose.mainClock.advanceTimeBy(300)
        assertTrue("the second finger repeats", vm.liveFx.value.on(AutoTarget.LIVE_REPEAT))
        compose.onNodeWithTag("live_rolls").performTouchInput { up() }
        compose.mainClock.advanceTimeBy(300)
        assertTrue("let go", !vm.liveFx.value.on(AutoTarget.LIVE_REPEAT))
    }

    /** Control: the page gone during that moment leaves nothing on. */
    @Test
    fun control_aQuickTouchThenThePageGoneLeavesNothingOn() {
        val vm = freshVm()
        var shown by androidx.compose.runtime.mutableStateOf(true)
        compose.setContent { if (shown) Page(vm) }
        compose.onNodeWithTag("live_fx_drums").performScrollTo().performClick()
        quickTouch("live_track_kill_drums_0")
        assertTrue("on", vm.liveFx.value.trackKills.isNotEmpty())
        shown = false
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertTrue("nothing left on", vm.liveFx.value.trackKills.isEmpty())
    }

    private fun quickTouch(tag: String) {
        compose.onNodeWithTag(tag).performScrollTo()
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag(tag).performTouchInput { down(center); up() }
        compose.mainClock.advanceTimeBy(40)
    }

    /** « Répéter » kept rolling, on a page that scrolls. */
    @Test
    fun aScrollFromTheLockedRepeatLeavesItLocked() {
        val vm = freshVm()
        showVm(vm)
        page("ROLLS")
        compose.onNodeWithTag("live_lock").performClick()
        compose.onNodeWithTag("live_rolls").performTouchInput { down(percentOffset(0.1f, 0.2f)); advanceEventTime(200); up() }
        compose.mainClock.advanceTimeBy(400)
        assertTrue("control: locked", AutoTarget.LIVE_REPEAT in vm.liveFx.value.locks)
        scrollFrom("live_rolls")
        assertTrue("still locked", AutoTarget.LIVE_REPEAT in vm.liveFx.value.locks)
    }
}
