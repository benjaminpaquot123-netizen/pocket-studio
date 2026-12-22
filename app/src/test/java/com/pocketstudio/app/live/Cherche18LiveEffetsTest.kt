package com.pocketstudio.app.live

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsSelected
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
import com.pocketstudio.model.instrumentTracks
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

/** CHERCHE-18, zone live: red proofs on the Live page's effects (the lock, two fingers, TalkBack) and its keys. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18LiveEffetsTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private var shown by mutableStateOf(true)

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
        if (shown) LiveScreen(LiveScreenUi(p, LiveState.on(0), clock = 5, playing = true, chops = chops, fx = fx), actions, initialTab = tab)
    }

    private fun show(vm: RhythmViewModel, tab: LivePanelTab = LivePanelTab.Effets, actions: LiveActions = liveActionsOf(vm)) =
        compose.setContent { PocketStudioTheme { Page(vm, tab, actions) } }

    private fun choose(tag: String) {
        compose.onNodeWithTag(tag).performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
    }

    /** Live › Notes: a key already played follows the track chosen since. */
    @Test
    fun aKeyAlreadyPlayedFollowsTheTrackChosen() {
        val vm = freshVm()
        while (vm.project.value.instrumentTracks.size < 2) vm.addTrack()
        val ids = vm.project.value.instrumentTracks.map { it.id }.take(2)
        assertEquals("two tracks", 2, ids.size)
        val played = ArrayList<Pair<Int, Int>>()
        show(vm, LivePanelTab.Notes, LiveActions(noteOn = { id, pitch, _ -> played += id to pitch }))
        choose("live_notes_track_${ids[0]}")
        compose.onNodeWithTag("live_note_60").performTouchInput { down(center); up() }
        compose.waitForIdle()
        choose("live_notes_track_${ids[1]}")
        compose.onNodeWithTag("live_note_60").performTouchInput { down(center); up() }
        compose.waitForIdle()
        assertEquals("the track lit plays", listOf(ids[0] to 60, ids[1] to 60), played)
    }

    /** « Verrouiller » on, an effect held, « Tout remettre » by another finger, let go: no padlock on an effect that is off. */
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

    /** The lock on, a track's chopper held, another track chosen by another finger: the unlock frees the first track. */
    @Test
    fun aTrackChopperHeldThroughATrackChangeIsFreedByTheUnlock() {
        val vm = freshVm()
        show(vm)
        choose("live_lock")
        choose("live_fx_acid")
        compose.onNodeWithTag("live_track_chop_acid").performScrollTo().performTouchInput { down(center) }
        assertEquals("held", 1, vm.liveChops.value.size)
        choose("live_fx_drums")
        compose.onNodeWithTag("live_track_chop_drums").performTouchInput { up() }
        compose.waitForIdle()
        choose("live_lock")
        assertEquals("tracks still chopped, unlocked", emptySet<Int>(), vm.liveChops.value)
    }

    /** « Clavier » chosen, a look at the effects, back to Notes: still « Clavier ». */
    @Test
    fun theKeyboardChosenStaysAfterAnotherTab() {
        val vm = freshVm()
        show(vm, LivePanelTab.Notes)
        choose("live_notes_piano")
        compose.onNodeWithTag("live_notes_piano").assertIsSelected()
        choose("live_tab_Effets")
        choose("live_tab_Notes")
        compose.onNodeWithTag("live_notes_piano").assertIsSelected()
    }

    /** TalkBack, the lock on: « Remettre » puts the DJ filter back, without a padlock. */
    @Test
    fun putBackWithTheLockOnDoesNotLockTheFilter() {
        val vm = freshVm()
        show(vm)
        choose("live_lock")
        fun custom(label: String) {
            val list = compose.onNodeWithTag("xy_pad").fetchSemanticsNode().config.getOrNull(SemanticsActions.CustomActions).orEmpty()
            val action = list.firstOrNull { it.label == label } ?: error("no « $label » in ${list.map { it.label }}")
            compose.runOnIdle { action.action() }
            compose.waitForIdle()
        }
        val first = compose.onNodeWithTag("xy_pad").fetchSemanticsNode().config.getOrNull(SemanticsActions.CustomActions).orEmpty()[1].label
        custom(first)
        custom("Remettre")
        assertEquals("locks after « Remettre »", emptySet<Int>(), vm.liveFx.value.locks)
    }
}
