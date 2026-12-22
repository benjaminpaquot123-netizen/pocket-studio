package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAudioRecord
import java.io.File
import java.time.Duration
import kotlin.math.abs
import kotlin.math.sin

/** CHERCHE-18, zone remix (recording): a second audio cell of the Live asked to record while a first one records. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixDeuxCasesMicroTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))
    private val screens = com.pocketstudio.app.TestScreens()

    /** The engine, as far as the sounds it is given: their loudest frame, in order. */
    private class Sounds : CommandSink {
        private var next = 1L
        val peaks = java.util.concurrent.CopyOnWriteArrayList<Float>()

        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun sceneSwaps(): Int = 0
        override fun playPosition(): Double = -1.0
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long {
            peaks += data.maxOfOrNull { abs(it) } ?: 0f
            return next++
        }
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    /** A microphone (Android's, not the app's), sung into: it gives what is [open] (frames), then waits. */
    private class Singer : ShadowAudioRecord.AudioRecordSource {
        @Volatile var open = 0
        @Volatile var heard = 0

        override fun readInFloatArray(audioData: FloatArray, offsetInFloats: Int, sizeInFloats: Int, isBlocking: Boolean): Int {
            val n = minOf(sizeInFloats, open - heard)
            if (n <= 0) { Thread.sleep(5); return 0 }
            for (i in 0 until n) audioData[offsetInFloats + i] = 0.4f * sin((heard + i) * 0.05f)
            heard += n
            return n
        }
    }

    private val sounds = Sounds()

    @After
    fun closeScreens() {
        screens.closeAll()
        ShadowAudioRecord.clearSource()
        NativeEngine.sink = null
    }

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            check(System.currentTimeMillis() < end) { what }
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }

    private fun open(): RhythmViewModel {
        NativeEngine.sink = sounds
        val p = Project(
            name = "Case", tempoBpm = 120.0,
            scenes = listOf(Scene("A", DrumPattern().toggle(0, 0)), Scene("B")),
            scene = 0, drums = DrumPattern().toggle(0, 0), audioTracks = listOf(AudioTrack(id = 0, name = "Voix"), AudioTrack(id = 1, name = "Chœurs")),
        ).sanitized()
        val id = "twocells-" + System.nanoTime()
        store.save(id, p)
        CurrentProject.set(app, id)
        return screens.open { RhythmViewModel(app) }
    }

    private fun RhythmViewModel.clip(track: Int) = project.value.audioTracks.first { it.id == track }.clip

    private val singers = java.util.concurrent.CopyOnWriteArrayList<Singer>()
    private val byRecorder = java.util.concurrent.ConcurrentHashMap<android.media.AudioRecord, Singer>()

    /** « Jouer et enregistrer ici » on the empty cell of [track] in B, two bars (4 s) sung into its own microphone. */
    private fun RhythmViewModel.sing(track: Int): Singer {
        val before = singers.size
        recordCell(SongPart.audio(track), 1)
        assertEquals(SongPart.audio(track), cellRecording.value?.key)
        until("no microphone opened for track $track") { singers.size > before }
        return singers.last().also { s ->
            s.open = 4 * RATE
            until("4 s never heard") { s.heard == s.open }
        }
    }

    private fun studio(): RhythmViewModel {
        val vm = open()
        // One singer a recorder: Robolectric asks again at each read.
        ShadowAudioRecord.setSourceProvider { rec -> byRecorder.computeIfAbsent(rec) { Singer().also { singers += it } } }
        vm.playedClockForTest = 16.0
        return vm
    }

    /** « ■ Fin », then the room goes on making noise: what the microphone still hears of it, in seconds, and the cell's take. */
    private fun RhythmViewModel.finish(track: Int, singer: Singer): Pair<Int, Int?> {
        stopCellRecording()
        assertNull("the screen says it is over", cellRecording.value)
        singer.open = 60 * RATE
        until("no take placed on track $track") { clip(track) != null }
        return (singer.heard / RATE - 4) to clip(track)?.loopSteps
    }

    private fun secondCell(wait: Boolean): Pair<Int, Int?> {
        val vm = studio()
        vm.sing(0)
        if (wait) {
            vm.stopCellRecording()
            until("the first take never placed") { vm.clip(0) != null }
        }
        val second = vm.sing(1)
        until("the first take never placed") { vm.clip(0) != null }
        assertEquals("the first cell, two bars", 32, vm.clip(0)!!.loopSteps)
        return vm.finish(1, second)
    }

    @Test
    fun finStopsTheMicrophoneOfTheSecondCell() = assertEquals("seconds heard after « ■ Fin »", 0, secondCell(wait = false).first)

    @Test
    fun theSecondCellHoldsWhatWasSungIntoIt() = assertEquals("steps of its loop (two bars sung)", 32, secondCell(wait = false).second)

    /** Control: the first cell stopped by hand, its take placed, then the second one. */
    @Test
    fun control_oneCellAfterTheOther() = assertEquals(0 to 32, secondCell(wait = true))

    /** Control: one cell alone. */
    @Test
    fun control_oneCellAlone() {
        val vm = studio()
        assertEquals(0 to 32, vm.finish(1, vm.sing(1)))
    }

    private companion object {
        const val RATE = 48_000
    }
}
