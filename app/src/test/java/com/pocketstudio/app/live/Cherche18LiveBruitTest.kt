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

/** CHERCHE-18, zone live: the noise that rises, touched while a Drop waits for its bar. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18LiveBruitTest {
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

    private class Heard : com.pocketstudio.engine.CommandSink by com.pocketstudio.app.human.BenchEngine() {
        val posts = ArrayList<List<Any>>()
        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) { posts += listOf(type, value, a, b) }
        override fun transportStep(): Int = 5
        override fun transportPosition(): Double = 5.0
    }

    /** What is sent and what is said when « Bruit qui monte » is touched, a Drop waiting ([drop]) or not. */
    private fun touched(drop: Boolean): Pair<Int, String?> {
        val vm = freshVm()
        val ears = Heard()
        com.pocketstudio.engine.NativeEngine.sink = ears
        try {
            vm.togglePlay()
            vm.takeClockForTest = 5
            show(vm)
            choose("live_page_BUILD")
            if (drop) compose.runOnIdle { vm.liveDrop() }
            compose.runOnIdle { ears.posts.clear() }
            choose("live_riser")
            return ears.posts.size to vm.notice.value
        } finally {
            compose.runOnIdle { shown = false }
            compose.waitForIdle()
            vm.stop()
            com.pocketstudio.app.rhythm.ClosingSaves.awaitIdleBlocking(15_000)
            com.pocketstudio.engine.NativeEngine.sink = null
        }
    }

    /** « Drop » waiting, the noise touched: it is played, or the page says why not. */
    @Test
    fun theNoiseTouchedWhileADropWaitsIsPlayedOrSaid() {
        val (sent, said) = touched(drop = true)
        assertTrue("posts sent: $sent, said: $said", sent > 0 || said != null)
    }

    /** Witness: without a Drop, the noise goes to the engine. */
    @Test
    fun theNoiseTouchedAloneIsPlayed() = assertTrue(touched(drop = false).first > 0)
}
