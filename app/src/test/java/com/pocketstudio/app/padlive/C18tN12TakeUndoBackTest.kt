package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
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

/** C18T-N12, V2-003: a loop put on its pad, Pad Live left and opened again: « annuler » still asks before it goes. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class C18tN12TakeUndoBackTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    private var open by mutableStateOf(true)

    private class Recorder(private val frames: Int) : ResampleSource {
        @Volatile var state = 0
        override fun start(seconds: Int): Long { state = 0; return 7L }
        override fun status(handle: Long): LongArray = longArrayOf(state.toLong(), if (state >= 1) frames.toLong() else 0L)
        override fun stop(handle: Long) { state = 2 }
        override fun finish(handle: Long): FloatArray = FloatArray(frames * 2) { i -> 0.25f * kotlin.math.sin(i * 0.003f) }
    }

    private fun tone() = Pcm(FloatArray(48_000) { 0.2f * kotlin.math.sin(it * 0.01f) }, 2, 48_000)

    private fun shown(): RhythmViewModel {
        NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val id = "c18-" + System.nanoTime()
        val n = PadLive.newProject()
        ProjectStore(File(app.filesDir, "projects")).save(id, n.copy(live = n.live.withAt(0, LiveClip("a.wav", "Avant", 4))).sanitized())
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        vm.livePadsSoundingForTest = emptySet()
        vm.padLive.makerForTest = PackMaker { _, _, _ -> listOf(PackSound(0, tone(), "Neuf") { file -> LiveClip(file, "Neuf", 4) }) }
        compose.setContent {
            PocketStudioTheme {
                if (open) PadLiveRoute(
                    vm, LocalLifecycleOwner.current, close = {}, browse = {}, openLive = {}, openEffects = {},
                    fete = { emptyMap() }, welcome = false, welcomed = {},
                )
            }
        }
        compose.waitForIdle()
        return vm
    }

    @After
    fun end() {
        NativeEngine.sink = null
    }

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 15_000
        while (!ok()) {
            check(System.currentTimeMillis() < end) { "never: $what" }
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }

    private fun there(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun placeATake(vm: RhythmViewModel) {
        val recorder = Recorder(Math.round(2 * 4 * 60.0 / vm.project.value.tempoBpm * 48_000).toInt())
        vm.padLive.played.sourceForTest = recorder
        vm.padLive.played.press()
        recorder.state = 1
        until("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        vm.padLive.played.press()
        until("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
        compose.waitForIdle()
        assertTrue(vm.padLive.played.placeOnPad())
        compose.waitForIdle()
        until("the take on its pad") { vm.project.value.live.at(1) != null }
        compose.waitForIdle()
    }

    private fun leave(during: () -> Unit = {}) {
        open = false
        compose.waitForIdle()
        during()
        open = true
        compose.waitForIdle()
    }

    private fun undo() {
        // « Garder » leaves « Plus » open.
        if (!there("padlive_undo")) compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_undo").performClick()
        compose.waitForIdle()
    }

    @Test
    fun undoStillAsksOncePadLiveWasLeftAndOpenedAgain() {
        val vm = shown()
        placeATake(vm)
        val loop = vm.project.value.live.at(1)
        leave()
        undo()
        assertTrue("« annuler » asks before the loop goes (pad 2: ${vm.project.value.live.at(1)?.name})", there("padlive_undo_confirm"))
        assertEquals(loop, vm.project.value.live.at(1))
        compose.onNodeWithTag("padlive_undo_keep").performClick()
        compose.waitForIdle()
        assertEquals("« garder » keeps it", loop, vm.project.value.live.at(1))
        undo()
        compose.onNodeWithTag("padlive_undo_yes").performClick()
        compose.waitForIdle()
        assertEquals(null, vm.project.value.live.at(1))
    }

    /** Witness: something else changed while away is what « annuler » undoes, with no question about the loop. */
    @Test
    fun anotherChangeMadeOutsideIsUndoneWithoutTheLoopsQuestion() {
        val vm = shown()
        placeATake(vm)
        val loop = vm.project.value.live.at(1)
        val tempo = vm.project.value.tempoBpm
        leave { vm.session.edit { it.copy(tempoBpm = tempo + 10) } }
        undo()
        assertTrue("no question about the loop", !there("padlive_undo_confirm"))
        assertEquals(tempo, vm.project.value.tempoBpm, 0.0)
        assertEquals(loop, vm.project.value.live.at(1))
    }

    /** Witness: no take, out and in again: « annuler » asks nothing. */
    @Test
    fun withNoTakeNothingIsAsked() {
        val vm = shown()
        vm.session.edit { it.copy(tempoBpm = it.tempoBpm + 10) }
        leave()
        undo()
        assertTrue(!there("padlive_undo_confirm"))
    }
}
