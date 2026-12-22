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
import androidx.compose.ui.semantics.SemanticsProperties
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

/** CHERCHE-18, zone live: red proofs on the effects held on a short phone, and on the DJ filter with TalkBack. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18LiveTenuTest {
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
        val transport by vm.transport.collectAsState()
        if (shown) LiveScreen(LiveScreenUi(p, LiveState.on(0), clock = 5, playing = transport.playing, chops = chops, fx = fx), actions, initialTab = tab)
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

    /** The three « Sans … » buttons of « Tenu »: their heights as laid out, in dp (in a page that scrolls, whole even when below). */
    private fun killHeights(): List<Int> {
        val vm = freshVm()
        show(vm)
        compose.onNodeWithTag("live_page_HOLDS").performClick()
        compose.waitForIdle()
        return (0..2).map { i -> compose.onNodeWithTag("live_kill_$i").fetchSemanticsNode().size.let { (it.height / compose.density.density).toInt() } }
    }

    /** Witness: on a tall phone, the three buttons are whole. */
    @Test
    @Config(qualifiers = "w400dp-h1100dp-xxhdpi")
    fun theCutsAreWholeOnATallPhone() {
        val h = killHeights()
        assertTrue("heights in dp of « Sans graves / médiums / aigus »: $h", h.all { it >= 44 })
    }

    /** The same on a small phone, then lying down. */
    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun theCutsAreWholeOnAUsualPhone() {
        val h = killHeights()
        assertTrue("heights in dp of « Sans graves / médiums / aigus »: $h", h.all { it >= 44 })
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun theCutsAreWholeOnASmallPhone() {
        val h = killHeights()
        assertTrue("heights in dp of « Sans graves / médiums / aigus »: $h", h.all { it >= 44 })
    }

    @Test
    @Config(qualifiers = "w800dp-h360dp-land-xxhdpi")
    fun theCutsAreWholeLyingDown() {
        val h = killHeights()
        assertTrue("heights in dp of « Sans graves / médiums / aigus »: $h", h.all { it >= 44 })
    }

    /** TalkBack: a first step to the low-pass moves the filter, not the resonance. */
    @Test
    fun theFirstStepOfTheFilterLeavesTheResonance() {
        val vm = freshVm()
        show(vm)
        filter("← Passe-bas")
        assertEquals("the resonance, never asked for", 0.3f, vm.liveFx.value.value(AutoTarget.LIVE_RESONANCE, 0.3f), 0.001f)
    }

    /** Witness: « Remettre » says the filter open again. */
    @Test
    fun putBackSaysTheFilterOpen() {
        val vm = freshVm()
        show(vm)
        filter("← Passe-bas")
        filter("Remettre")
        assertTrue(said(), "ouvert" in said())
    }

    /** ■: the filter opens again, TalkBack must say it open. */
    @Test
    fun afterStopTheFilterIsSaidOpen() {
        val vm = freshVm()
        show(vm)
        compose.runOnIdle { vm.togglePlay() }
        compose.waitForIdle()
        filter("← Passe-bas")
        compose.runOnIdle { vm.togglePlay() }
        compose.waitForIdle()
        val held = vm.liveFx.value.value(AutoTarget.LIVE_FILTER, 0.5f)
        assertTrue("the filter itself: $held; said: ${said()}", "ouvert" in said())
    }
}
