package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.mixer.QuickFxActions
import com.pocketstudio.app.mixer.QuickFxPanel
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.model.Channel
import com.pocketstudio.model.Macros
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.SynthPatch
import com.pocketstudio.model.track
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone « rythme »: what a ready-made ambience or « Au hasard » takes away without a word. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp-port-hdpi")
class Cherche18RythmeAmbianceTest {
    @get:Rule
    val compose = createComposeRule()
    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private val applied = mutableListOf<Pair<Int, String>>()

    private fun touchUnderwater(mine: Channel): Boolean {
        val actions = QuickFxActions(applyFx = { ch, id -> applied += ch to id })
        compose.setContent { PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { QuickFxPanel(1, mine, actions) } } }
        compose.waitForIdle()
        compose.onNodeWithTag("fx_preset_underwater").performClick()
        compose.waitForIdle()
        return compose.onAllNodesWithTag("fx_overwrite").fetchSemanticsNodes().isNotEmpty()
    }

    @Test
    fun anAmbienceOverSendsSetByHandAsksFirst() {
        val asked = touchUnderwater(Channel(sends = listOf(0.4f, 0f)))
        assertTrue("the reverb send set by hand is replaced without a question: $applied", asked && applied.isEmpty())
    }

    @Test
    fun control_anAmbienceOverQuickControlsSetByHandAsksFirst() {
        val mine = Channel(macros = Macros.DEFAULTS.toMutableList().also { it[1] = 0.7f })
        assertTrue(touchUnderwater(mine) && applied.isEmpty())
    }

    private fun open(): RhythmViewModel {
        val id = "c18a-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, Project().copy(name = id))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 20_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20)); Thread.sleep(5)
        }
        return vm
    }

    /** The lit ambience, touched again (the panel sends the same call). */
    @Test
    fun theAmbienceAlreadyLitTouchedAgainKeepsItsParts() {
        val vm = open()
        vm.duplicateScene()
        vm.applyFx(2, "cathedral")
        vm.setInsertScenes(2, 0, setOf(1))
        val mine = vm.project.value.mixer.channels[2]
        assertEquals("kept to the second part", setOf(1), mine.inserts[0].scenes)
        var touched = false
        val actions = QuickFxActions(applyFx = { ch, id -> touched = true; vm.applyFx(ch, id) })
        compose.setContent { PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { QuickFxPanel(2, mine, actions) } } }
        compose.waitForIdle()
        compose.onNodeWithTag("fx_preset_cathedral").performClick()
        compose.waitForIdle()
        val asked = compose.onAllNodesWithTag("fx_overwrite").fetchSemanticsNodes().isNotEmpty()
        assertEquals("the lit ambience touched again (applied: $touched, asked: $asked) plays everywhere",
            setOf(1), vm.project.value.mixer.channels[2].inserts[0].scenes)
    }

    @Test
    fun aRandomSynthSoundKeepsTheVolumeSet() {
        val vm = open()
        vm.applySynthPreset(vm.project.value.track(vm.selectedTrack.value).synth.with(SynthPatch.LEVEL, 0.2f))
        vm.randomSynth()
        assertEquals("the volume set by hand", 0.2f, vm.project.value.track(vm.selectedTrack.value).synth.get(SynthPatch.LEVEL), 0.001f)
    }

    @Test
    fun control_aRandomPlaitsSoundKeepsTheVolumeSet() {
        val vm = open()
        vm.applyPlaits(vm.project.value.track(vm.selectedTrack.value).plaits.copy(level = 0.2f))
        vm.randomPlaits()
        assertEquals(0.2f, vm.project.value.track(vm.selectedTrack.value).plaits.level, 0.001f)
    }

    /** « Changer un son »: the first tile shown is touched; the level the track has then. */
    private fun levelAfterATile(vm: RhythmViewModel, tag: String, count: Int): Float {
        val id = vm.selectedTrack.value
        compose.setContent { PocketStudioTheme { com.pocketstudio.app.ui.SoundChooserSheet(vm, id, close = {}) } }
        compose.waitForIdle()
        val before = vm.project.value.track(id).let { it.synth to it.plaits }
        val tile = (0 until count).first { compose.onAllNodesWithTag("${tag}_$it").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("${tag}_$tile").performScrollTo().performClick()
        compose.waitForIdle(); shadowOf(Looper.getMainLooper()).idle()
        val t = vm.project.value.track(id)
        assertTrue("the tile changed nothing", (t.synth to t.plaits) != before)
        return if (tag == "plaits_sounds") t.plaits.level else t.synth.get(SynthPatch.LEVEL)
    }

    @Test
    fun aSynthSoundOfTheListKeepsTheVolumeSet() {
        val vm = open()
        vm.applySynthPreset(vm.project.value.track(vm.selectedTrack.value).synth.with(SynthPatch.LEVEL, 0.2f))
        assertEquals("the volume set by hand", 0.2f, levelAfterATile(vm, "synth_sounds", SoundLibrary.SYNTH.size), 0.001f)
    }

    @Test
    fun control_aPlaitsSoundOfTheListKeepsTheVolumeSet() {
        val vm = open()
        vm.selectSynthEngine(1)
        vm.applyPlaits(vm.project.value.track(vm.selectedTrack.value).plaits.copy(level = 0.2f))
        assertEquals(0.2f, levelAfterATile(vm, "plaits_sounds", SoundLibrary.PLAITS.size), 0.001f)
    }
}
