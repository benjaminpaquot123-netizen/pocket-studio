package com.pocketstudio.app

import com.pocketstudio.app.remix.*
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
import org.junit.Assert.assertNotNull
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

/** P-47, S-67-1: an audio cell sung into at once, then left waiting for longer than a loop before « ■ Fin ». */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class P47CaseMicroTest {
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

    /** The microphone (Android's, not the app's): [seconds] long: four sung, then silence; then it waits. */
    private class Singer(seconds: Int) : ShadowAudioRecord.AudioRecordSource {
        private val total = seconds * RATE
        @Volatile var heard = 0

        override fun readInFloatArray(audioData: FloatArray, offsetInFloats: Int, sizeInFloats: Int, isBlocking: Boolean): Int {
            val n = minOf(sizeInFloats, total - heard)
            if (n <= 0) { Thread.sleep(5); return 0 }
            for (i in 0 until n) audioData[offsetInFloats + i] = (if (heard + i < 4 * RATE) SOFT else 0f) * sin((heard + i) * 0.05f)
            heard += n
            return n
        }

        val done get() = heard >= total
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
            scene = 0, drums = DrumPattern().toggle(0, 0), audioTracks = listOf(AudioTrack(id = 0, name = "Voix")),
        ).sanitized()
        val id = "cellmic-" + System.nanoTime()
        store.save(id, p)
        CurrentProject.set(app, id)
        return screens.open { RhythmViewModel(app) }
    }

    private fun RhythmViewModel.clip() = project.value.audioTracks.firstNotNullOfOrNull { it.clip }

    /** « Jouer et enregistrer ici » on the empty audio cell of B, [singer] at the microphone. */
    private fun record(singer: Singer): RhythmViewModel {
        val vm = open()
        ShadowAudioRecord.setSourceProvider { singer }
        vm.playedClockForTest = 16.0
        vm.recordCell(KEY, 1)
        assertNotNull("the cell records", vm.cellRecording.value)
        return vm
    }

    /** Sung for a minute at 120 BPM, then « ■ Fin ». */
    private fun aMinute(): Pair<RhythmViewModel, Singer> {
        val singer = Singer(60)
        val vm = record(singer)
        until("neither a minute heard nor a take placed") { singer.done || vm.clip() != null }
        return vm to singer
    }

    /** Sung for 4 s, then a minute goes by: the last bars alone would be silence. */
    @Test
    fun whatWasSungFirstIsKept() {
        val (vm, _) = aMinute()
        vm.stopCellRecording()
        until("no take placed") { vm.clip() != null }
        assertEquals("the voice sung at the start", SOFT, sounds.peaks.last(), 0.02f)
    }

    private companion object {
        const val RATE = 48_000
        const val SOFT = 0.1f
        val KEY = SongPart.audio(0)
    }
}
