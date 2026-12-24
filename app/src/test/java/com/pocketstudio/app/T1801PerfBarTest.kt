package com.pocketstudio.app

import android.app.Application
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.padlive.PackMaker
import com.pocketstudio.app.padlive.PadLiveRoute
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.partSteps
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

/**
 * T18-01, Pad Live's « Perf gardée ». Point 2: « La durée dite est celle de ce qui vient d'être joué. » V2-136: « Je reviens
 * dans Pad Live par « Continuer » : je peux réécouter ma dernière prise. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class T1801PerfBarTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private var open by mutableStateOf(true)

    private class Sink : CommandSink {
        private var next = 1L
        @Volatile var step = -1
        @Volatile var mark = -1
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) = ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        override fun transportStep(): Int = step
        override fun transportPosition(): Double = step.toDouble()
        override fun songMarkStep(): Int = mark
    }

    private val sink = Sink()

    private fun shown(): RhythmViewModel {
        NativeEngine.sink = sink
        val id = "t1801-" + System.nanoTime()
        val n = PadLive.newProject()
        ProjectStore(File(app.filesDir, "projects")).save(id, n.copy(tempoBpm = 120.0, live = n.live.withAt(0, LiveClip("a.wav", "Boucle", 4)).withAt(8, LiveClip("b.wav", "Coup", 1, oneShot = true))).sanitized())
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        vm.livePadsSoundingForTest = emptySet()
        vm.padLive.makerForTest = PackMaker { _, _, _ -> emptyList() }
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

    private fun settle() {
        repeat(4) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20)) }
        compose.waitForIdle()
    }

    /** Pad Live's ● from bar line [from] to the bar line after [to]. */
    private fun perf(vm: RhythmViewModel, from: Int, to: Int) {
        compose.runOnIdle {
            if (!vm.transport.value.playing) vm.togglePlay()
            sink.step = from - 8
            vm.padLive.record { vm.togglePerformance() }
            sink.step = from
            sink.mark = from
            vm.tickPerformance()
            sink.step = from + 4
            vm.toggleLive(8)
            sink.step = to
            vm.padLive.record { vm.togglePerformance() }
            assertTrue("written: ${vm.take.value}", vm.take.value is TakeUi.Done)
        }
        settle()
    }

    private fun there(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun said(): String = compose.onNodeWithTag("padlive_perf_text", useUnmergedTree = true).fetchSemanticsNode().config[SemanticsProperties.Text].joinToString("") { it.text }

    /** What the last take wrote in the song, in seconds. */
    private fun own(vm: RhythmViewModel): Int {
        val done = vm.take.value as TakeUi.Done
        val p = vm.project.value
        return (p.song.drop(done.firstPart).take(done.parts).sumOf { p.partSteps(it) } * 15.0 / p.tempoBpm).toInt()
    }

    private fun words(s: Int) = "Perf gardée · %d:%02d".format(s / 60, s % 60)

    @Test
    fun theBarSaysTheLengthOfTheLastPerfOnly() {
        val vm = shown()
        perf(vm, 16, 60)
        assertEquals(words(own(vm)), said())
        perf(vm, 96, 200)
        val p = vm.project.value
        val whole = (p.song.sumOf { p.partSteps(it) } * 15.0 / p.tempoBpm).toInt()
        assertTrue("the first perf is no longer in the song: $whole s", whole > own(vm))
        assertEquals("the whole song's length is said", words(own(vm)), said())
    }

    /** Leaving Pad Live, as AppRoot does it. */
    private fun leave(vm: RhythmViewModel) {
        compose.runOnIdle {
            vm.padLive.played.endForCut()
            vm.leaveLiveEndingTake()
            open = false
        }
        settle()
        compose.runOnIdle { open = true }
        settle()
    }

    @Test
    fun theLastPerfCanBeHeardAgainOncePadLiveIsOpenedAgain() {
        val vm = shown()
        perf(vm, 16, 60)
        val said = said()
        leave(vm)
        assertTrue("« Perf gardée » is gone", there("padlive_perf_listen"))
        assertEquals(said, said())
        compose.runOnIdle { if (vm.transport.value.playing) vm.togglePlay() }
        compose.onNodeWithTag("padlive_perf_listen").performClick()
        settle()
        assertTrue("« Écouter » plays nothing", vm.transport.value.playing)
        // Stopped before the engine's stand-in goes.
        compose.runOnIdle { vm.togglePlay() }
        settle()
    }

    @Test
    fun aPerfClosedOrUndoneDoesNotComeBack() {
        val vm = shown()
        perf(vm, 16, 60)
        compose.onNodeWithTag("padlive_perf_close").performClick()
        settle()
        leave(vm)
        assertTrue("closed with ✕, it is back", !there("padlive_perf_listen"))
        perf(vm, 96, 140)
        assertTrue(there("padlive_perf_listen"))
        compose.runOnIdle { vm.undo() }
        settle()
        leave(vm)
        assertTrue("undone, it is offered again", !there("padlive_perf_listen"))
    }
}
