package com.pocketstudio.app

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.percentOffset
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.LiveScreen
import com.pocketstudio.app.live.LiveScreenUi
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.liveActionsOf
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.ui.HelpAbout
import com.pocketstudio.ui.PocketStudioTheme
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** P-47, S-51-4: the titles of the Live effects' settings, over their choices. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class P47ReglagesTest {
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

    /** The words of a setting's title, over its first choice. */
    @Test
    fun aTouchOnASettingsTitleChoosesNothing() {
        val vm = freshVm()
        showVm(vm)
        compose.onNodeWithTag("live_fx_settings").performClick()
        val chosen = vm.project.value
        val titles = compose.onAllNodes(SemanticsMatcher.keyIsDefined(HelpAbout))
        val settings = titles.fetchSemanticsNodes().withIndex().filter { (_, n) -> n.config[HelpAbout].any { it.startsWith("live_set_") } }.map { it.index }
        assertTrue("settings are shown", settings.size >= 3)
        settings.forEach { i ->
            titles[i].performScrollTo()
            listOf(0.1f, 0.5f, 0.9f).forEach { x -> titles[i].performTouchInput { down(percentOffset(x, 0.9f)); up() } }
            compose.waitForIdle()
            assertEquals("the setting $i", chosen, vm.project.value)
        }
    }
}
