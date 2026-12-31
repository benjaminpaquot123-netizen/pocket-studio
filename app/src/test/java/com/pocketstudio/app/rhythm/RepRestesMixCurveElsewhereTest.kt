package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.mixer.PlayedCurves
import com.pocketstudio.app.mixer.QuickFxPanel
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.ui.quickFxActions
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.FxPresets
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.matchingFx
import com.pocketstudio.model.withFx
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration

/**
 * S-60-1, away from the mixer (the effects under a sound, the « Effets » window): the mixer is closed, so nothing it
 * shows can say which curves the song has. A curve drawn by hand still never leaves without a question.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp-port-hdpi")
class RepRestesMixCurveElsewhereTest {
    @get:Rule val compose = createComposeRule()
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    @Before fun mixerClosed() { PlayedCurves.ui = null }

    private val song: Project by lazy {
        val style = StarterWizard.STYLES.first { it.id == "techno" }
        val parts = StarterWizard.Part.entries.mapNotNull { part -> StarterWizard.soundsFor(part, style).firstOrNull()?.let { part to it } }.toMap()
        StarterWizard.build(style, style.lines.associate { it.role to null }, style.melody.mood, parts)
    }

    private fun onEffectOf(lane: AutomationLane, ch: Int) = lane.target.kind == AutoTarget.INSERT_PARAM && lane.target.ch == ch

    /** A strip of the assistant with a curve on one of its effects. */
    private val curved: Int by lazy {
        song.mixer.channels.indices.first { ch -> song.mixer.channels[ch].matchingFx() == null && song.automation.any { onEffectOf(it, ch) } }
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "rrm-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 20_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20)); Thread.sleep(5)
        }
        return vm
    }

    private fun touch(vm: RhythmViewModel, ch: Int, id: String) {
        compose.setContent {
            PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { QuickFxPanel(ch, vm.project.value.mixer.channels[ch], quickFxActions(vm)) } }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("fx_preset_$id").performScrollTo().performClick()
        compose.waitForIdle()
    }

    private fun asked(times: Int) = compose.onAllNodesWithTag("fx_overwrite").assertCountEquals(times)

    @Test
    fun aCurveRedrawnByHandOnTheAssistantsEffectAsks() {
        val vm = open(song.copy(automation = song.automation.map { if (onEffectOf(it, curved)) it.withSongPoint(1, 0.123f) else it }))
        val lanes = vm.project.value.automation
        touch(vm, curved, "none")
        asked(1)
        assertEquals("the curve left before the answer", lanes, vm.project.value.automation)
    }

    @Test
    fun aCurveDrawnOnAReadyMadeAmbienceAsks() {
        val ch = 2
        val preset = FxPresets.byId("cathedral")!!
        val bare = Project()
        val drawn = AutomationLane(AutoTarget(AutoTarget.INSERT_PARAM, ch, 0, 0), values = List(16) { 0.3f })
        val vm = open(bare.copy(
            mixer = bare.mixer.copy(channels = bare.mixer.channels.mapIndexed { i, c -> if (i == ch) c.withFx(preset) else c }),
            automation = listOf(drawn),
        ))
        assertEquals("the curve is in the open song", 1, vm.project.value.automation.size)
        touch(vm, ch, "none")
        asked(1)
        assertEquals(1, vm.project.value.automation.size)
    }

    @Test
    fun control_theAssistantsOwnCurveStillAsksNothing() {
        val vm = open(song)
        touch(vm, curved, "none")
        asked(0)
        assertEquals("none", vm.project.value.mixer.channels[curved].matchingFx()?.id)
    }
}
