package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/** CHERCHE-18, zone « rythme »: sounds placed while others are being made, and a separated song. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeRemixTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A separated song of 20 s at 120 BPM: a kick each half second, a bass holding one note for its first [bassSeconds]. */
    private class Sink(val bassSeconds: Double = 2.0) : CommandSink {
        private var next = 100L
        val frames = 48_000L * 20
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        @Synchronized override fun stemsLoad(paths: Array<String>): Long = next++
        override fun stemsFrames(handle: Long): Long = frames
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray {
            val n = maxOf(0L, minOf(count, frames - start)).toInt()
            return FloatArray(n * 2) { i ->
                val t = (start + i / 2) / 48_000.0
                when (stem) {
                    0 -> (t % 0.5).let { u -> (0.8 * sin(2 * PI * 55 * u) * exp(-14 * u)).toFloat() }
                    1 -> if (t < bassSeconds) (0.5 * sin(2 * PI * 55 * t)).toFloat() else 0f
                    else -> 0f
                }
            }
        }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        override fun stemsStretched(handle: Long, ratio: Double): Long = 9_000L
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: () -> String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what(), System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun open(p: Project, sink: CommandSink = Sink()): RhythmViewModel {
        val id = "c18r-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil({ "the project never opened" }) { vm.project.value.name == id }
        return vm
    }

    private fun withSong(vm: RhythmViewModel) {
        val dir = StemStore.dirFor(app, "c18-song")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        vm.useSong(StemStore.commit(dir, "Ma chanson", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true)))
        waitUntil({ "the stems never loaded" }) { vm.stemOverview.value != null }
    }

    private fun kitSaid(drums: DrumPattern): String {
        val vm = open(Project(tempoBpm = 120.0, drums = drums))
        withSong(vm)
        vm.drumsToKit()
        waitUntil({ "no kit: ${vm.sampleTask.value}" }) { vm.remixCut.value != null }
        assertNotNull("the kick's pad", vm.project.value.drums.lanes[0].sample)
        return vm.remixCut.value!!.message
    }

    /** « Faire un kit avec la batterie » with an empty grid: nothing plays it yet. */
    @Test
    fun aKitMadeWithAnEmptyGridDoesNotSayTheStepsPlayIt() {
        val said = kitSaid(DrumPattern(steps = 16))
        assertFalse(said, "tes pas le jouent déjà" in said)
    }

    @Test
    fun control_aKitMadeWithStepsSaysTheyPlayIt() {
        val said = kitSaid(DrumPattern(steps = 16).toggle(0, 0))
        assertTrue(said, "tes pas le jouent déjà" in said)
    }

    private fun bassSaid(sink: Sink): String {
        val vm = open(Project(tempoBpm = 120.0, scenes = listOf(Scene("A")), scene = 0, song = listOf(SongPart(0))).sanitized(), sink)
        withSong(vm)
        vm.bassToNotes(false)
        waitUntil({ "no notes: ${vm.sampleTask.value}" }) { vm.notice.value?.contains("notes") == true || vm.notice.value?.contains("note ") == true }
        return vm.notice.value!!
    }

    /** A bass holding one note: « 1 note ». */
    @Test
    fun aBassOfOneNoteIsSingular() {
        val said = bassSaid(Sink(bassSeconds = 2.0))
        assertTrue(said, Regex("\\D1 note\\b").containsMatchIn(said))
    }

    private fun tone(hz: Double, frames: Int = 4800) = Pcm(FloatArray(frames) { (0.4 * sin(2 * PI * hz * it / 48_000)).toFloat() }, 1, 48_000)

    /** A kit of two sounds being prepared, the first one ready; with or without another sound put on a track meanwhile. */
    private fun kitWhile(other: Boolean) {
        val vm = open(Project())
        val gate = CountDownLatch(1)
        val calls = java.util.concurrent.atomic.AtomicInteger()
        vm.tutoKitDecodeForTest = {
            if (calls.incrementAndGet() == 1) tone(100.0) else { gate.await(); tone(300.0) }
        }
        var ok: Boolean? = null
        val sounds = linkedMapOf(0 to Triple("p", "K", PackSound("a.flac", "Kick", "A")), 2 to Triple("p", "K", PackSound("b.flac", "Snare", "B")))
        vm.loadTutoKit(sounds) { ok = it }
        try {
            waitUntil({ "the first sound never came" }) { calls.get() >= 2 }
            pass(100)
            if (other) {
                assertTrue("taken", vm.useAsTrackSound(tone(220.0, 48_000), "Voix"))
                waitUntil({ "the track never got its sound" }) { vm.project.value.instrumentTracks.first().sampled?.file != null }
                pass(200)
            }
        } finally {
            gate.countDown()
        }
        waitUntil({ "the kit never came" }) { ok != null }
        pass(200)
        assertEquals(true, ok)
        val file = vm.project.value.drums.lanes[0].sample!!.file
        assertTrue("the kick's pad has a name and no sound", file in vm.sampleInfo.value)
    }

    /** Sounds being prepared, another one placed meanwhile: the first ones are still there at the end. */
    @Test
    fun aSoundPlacedMeanwhileDoesNotSilenceTheKitBeingMade() = kitWhile(other = true)

    @Test
    fun control_theKitMadeAloneIsHeard() = kitWhile(other = false)

    /** The microphone recording an audio cell, stopped while another sound is being placed or not. */
    private fun micCell(busy: Boolean) {
        val vm = open(Project(name = "x", scenes = listOf(Scene("A"), Scene("B")), scene = 0).sanitized(), BenchEngine())
        vm.addAudioTrack()
        val key = SongPart.audio(vm.project.value.audioTracks.last().id)
        val perStep = 48_000 * 15.0 / vm.project.value.tempoBpm
        vm.cellMicForTest = Pcm(FloatArray((38 * perStep).toInt()) { if (it >= (4 * perStep).toInt()) 0.3f * sin(it * 0.05f) else 0f }, 1, 48_000) to 12.0
        vm.recordCell(key, 1)
        assertNotNull("recording", vm.cellRecording.value)
        if (busy) assertTrue("the pad's sound is taken", vm.placeOnLivePad(5, tone(220.0), "Mon pad", oneShot = true))
        vm.stopCellRecording()
        if (busy) waitUntil({ "the pad never got its sound" }) { vm.project.value.live.clips.getOrNull(5) != null }
        val until = System.currentTimeMillis() + 5_000
        while (!vm.project.value.cellHasContent(key, 1) && System.currentTimeMillis() < until) { pass(20); Thread.sleep(5) }
        vm.stop()
        pass(500)
        assertTrue("the take is lost, said: ${vm.notice.value}", vm.project.value.cellHasContent(key, 1))
    }

    @Test
    fun aMicrophoneCellStoppedWhileASoundIsPlacedIsKept() = micCell(busy = true)

    @Test
    fun control_aMicrophoneCellIsKept() = micCell(busy = false)

    /** A made sound sent to a new audio track, ↶ once: as before. */
    @Test
    fun oneUndoRemovesTheSoundAndItsNewTrack() {
        val base = Project().addAudioTrack("Voix")!!
        val vm = open(base.withAudioTrack(base.audioTracks.last().copy(clip = AudioClip("v.wav", "Voix", 2.0, loopSteps = 16))))
        val before = vm.project.value.audioTracks.size
        vm.placeOnAudioTrack(tone(220.0, 48_000), "Riff")
        waitUntil({ "never placed: ${vm.sampleTask.value}" }) { vm.project.value.audioTracks.any { it.clip?.name == "Riff" } }
        vm.undo()
        assertEquals("audio tracks after ↶", before, vm.project.value.audioTracks.size)
    }
}
