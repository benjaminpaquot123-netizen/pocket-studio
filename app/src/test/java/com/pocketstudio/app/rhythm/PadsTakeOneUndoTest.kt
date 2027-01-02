package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.Project
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File

/**
 * Lot CODE-REMIX (v36), D4: « une prise de pads (du premier appui au relâchement de la session de jeu) s'annule d'un
 * seul retour arrière ; refaire la rétablit entière. » Several pads tapped, several times, in one take: one undo
 * puts the project back as before the take, one redo brings the whole take back.
 */
@RunWith(RobolectricTestRunner::class)
class PadsTakeOneUndoTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Silent : CommandSink {
        private var next = 1L
        @Volatile var clock = -1
        @Volatile var mark = -1
        override fun sceneSwaps(): Int = 0
        override fun transportStep(): Int = clock
        override fun transportPosition(): Double = clock.toDouble()
        override fun songMarkStep(): Int = mark
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private var vmUnderTest: RhythmViewModel? = null

    @After
    fun noEngine() {
        vmUnderTest?.let { if (it.transport.value.playing) it.togglePlay() }
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    private fun settle(vm: RhythmViewModel, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 15_000
        while (System.currentTimeMillis() < until && !done()) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(20)
        }
        shadowOf(Looper.getMainLooper()).idle()
    }

    /** The parts of the project a take changes, compared as a whole. */
    private fun shape(p: Project) = Triple(p.audioTracks.map { it.name to it.clip?.file }, p.song.size, p.live.all.map { it?.name })

    @Test
    fun aTakeOfManyPadTapsGoesWithOneUndoAndComesBackWithOneRedo() {
        File(app.filesDir, "projects").deleteRecursively()
        val sink = Silent()
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app).also { it.playingForTest = true }
        vmUnderTest = vm
        vm.playingForTest = false
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.toggleHit(2, 4)
        vm.selectScene(0)
        listOf(0, 1).forEach(vm::addSongPart)
        val rate = 48_000
        val tone = FloatArray(rate) { i -> 0.5f * kotlin.math.sin(2.0 * Math.PI * 220.0 * i / rate).toFloat() }
        listOf(0, 1).forEach { pad ->
            val (sample, prepared) = vm.padSamples.add(Pcm(tone, 1, rate), "Son $pad")
            vm.padSamples.register(prepared)
            vm.session.edit { it.copy(live = it.live.with(pad, LiveClip(sample.file, "Son $pad", beats = 4))) }
        }
        shadowOf(Looper.getMainLooper()).idle()
        val before = shape(vm.project.value)
        val depth = vm.session.undoDepth

        vm.togglePlay()
        sink.clock = 5
        vm.togglePerformance()
        sink.clock = 16
        sink.mark = 16
        vm.tickPerformance()
        assertTrue(vm.take.value is TakeUi.Recording)
        // Many taps, two pads (each starts on the next bar line): pad 0 plays twice, pad 1 once, all in the same take.
        listOf(17 to 0, 18 to 1, 40 to 0, 50 to 0).forEach { (at, pad) ->
            sink.clock = at
            vm.toggleLive(pad)
        }
        sink.clock = 80
        vm.togglePerformance()
        settle(vm) { vm.project.value.audioTracks.any { it.name == "Pads live" } }
        val after = shape(vm.project.value)
        assertNotNull("the take kept its pads: ${vm.sampleTask.value}", vm.project.value.audioTracks.firstOrNull { it.name == "Pads live" })

        assertEquals("the whole take is one step of « Annuler »", depth + 1, vm.session.undoDepth)

        vm.undo()
        settle(vm) { shape(vm.project.value) == before }
        assertEquals("one undo takes the whole take of pads away", before, shape(vm.project.value))
        vm.redo()
        settle(vm) { shape(vm.project.value) == after }
        assertEquals("one redo brings the whole take back", after, shape(vm.project.value))
    }

    @Test
    fun padsPlayedOutsideATakeLeaveNoStepToUndo() {
        File(app.filesDir, "projects").deleteRecursively()
        val sink = Silent()
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app).also { it.playingForTest = true }
        vmUnderTest = vm
        vm.playingForTest = false
        val rate = 48_000
        val tone = FloatArray(rate) { i -> 0.5f * kotlin.math.sin(2.0 * Math.PI * 220.0 * i / rate).toFloat() }
        listOf(0, 1).forEach { pad ->
            val (sample, prepared) = vm.padSamples.add(Pcm(tone, 1, rate), "Son $pad")
            vm.padSamples.register(prepared)
            vm.session.edit { it.copy(live = it.live.with(pad, LiveClip(sample.file, "Son $pad", beats = 4))) }
        }
        shadowOf(Looper.getMainLooper()).idle()
        val depth = vm.session.undoDepth
        vm.togglePlay()
        listOf(0, 1, 0, 1, 0, 1).forEachIndexed { i, pad -> sink.clock = 4 * i; vm.toggleLive(pad) }
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals("playing pads (no take) is not an edit: no « Annuler » per pad", depth, vm.session.undoDepth)
    }
}
