package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.sin

/**
 * CHERCHE-18, zone remix (red tests, nothing repaired): a passage longer than a minute sent from the stem board. The
 * engine stand-in gives at most what the phone's engine gives in one read: the cap is read in JniBridge.cpp itself, so
 * lifting it there or reading in several times both turn these green.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixPassageLongTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    /** The song: 200 s at 48 kHz, the voice never silent. */
    private class Sink : CommandSink {
        private var next = 100L
        val frames = 48_000L * 200
        @Volatile var fitted = false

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
            val n = maxOf(0L, minOf(count, CAP, frames - start)).toInt()
            return FloatArray(n * 2) { i -> (0.5 * sin(2 * Math.PI * 220 * (start + i / 2) / 48_000.0)).toFloat() }
        }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        override fun stemsStretched(handle: Long, ratio: Double): Long {
            fitted = true
            return 9_000L
        }
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    private val sink = Sink()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle()
            Thread.sleep(5)
        }
    }

    private fun stemSet(id: String = "song-long"): StemSet {
        val dir = StemStore.dirFor(app, id)
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, "Ma chanson", 200.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true))
    }

    /** The kick on pad 1 and the snare on pad 3 in both scenes, a song of the two. */
    private fun beat(): Project {
        val drums = DrumPattern(steps = 16).toggle(0, 0).toggle(0, 8).toggle(2, 4).toggle(2, 12)
        return Project(
            tempoBpm = 120.0, drums = drums,
            scenes = listOf(Scene("A", drums, label = "Intro"), Scene("B", drums, label = "Drop")), scene = 0,
            song = listOf(SongPart(0, repeats = 8), SongPart(1, repeats = 8)),
        ).sanitized()
    }

    private fun open(p: Project = beat()): RhythmViewModel {
        val id = "stem-long-${System.nanoTime()}"
        store.save(id, p.copy(name = id))
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    private fun withSong(vm: RhythmViewModel): StemSet {
        val set = stemSet()
        vm.useSong(set)
        waitUntil("the stems never loaded") { vm.stemOverview.value != null }
        return set
    }

    /** Waits for the board's work to end; what it said. */
    private fun said(vm: RhythmViewModel): String {
        waitUntil("the board never finished") { vm.stemBoard.state.value.let { it.busy == null && it.message != null } }
        return vm.stemBoard.state.value.message!!
    }

    private fun sel(set: StemSet, seconds: Int) = StemSelection(set.id, 3, 0, seconds * 48_000L)

    /** Sends [seconds] of voice on a new audio track; what was said, and how long the clip put there lasts. */
    private fun inTheMorceau(seconds: Int, p: Project = beat()): Pair<String, Double> {
        val vm = open(p)
        val set = withSong(vm)
        if (p.tempoBpm != 120.0) {
            vm.setRemixFollowTempo(true)
            waitUntil("the song never fitted to the tempo") { sink.fitted && !vm.remixStretching.value }
        }
        vm.stemBoard.send(sel(set, seconds), StemDestination.Track())
        val said = said(vm)
        val clip = vm.project.value.audioTracks.mapNotNull { it.clip }.singleOrNull()
        assertNotNull("no clip in the morceau: $said", clip)
        return said to clip!!.seconds
    }

    @Test
    fun twoMinutesOfVoiceInTheMorceauLastTwoMinutes() {
        val (said, seconds) = inTheMorceau(120)
        assertEquals("cut without a word: « $said »", 120.0, seconds, 0.1)
    }

    /** 55 s of a song at 120 BPM last 66 s in a morceau at 100. */
    @Test
    fun aPassageUnderAMinuteInASlowerMorceauKeepsItsEnd() {
        val (said, seconds) = inTheMorceau(55, beat().copy(tempoBpm = 100.0))
        assertEquals("cut without a word: « $said »", 66.0, seconds, 0.1)
    }

    @Test
    fun ninetySecondsOnAPadLastNinetySeconds() {
        val vm = open()
        val set = withSong(vm)
        vm.stemBoard.send(sel(set, 90), StemDestination.Pad())
        val said = said(vm)
        val pad = vm.project.value.live.at(0)
        assertNotNull("nothing on the pad: $said", pad)
        assertEquals("cut without a word: « $said »", 90.0, vm.padSamples.info.value[pad!!.file]!!.seconds, 0.1)
    }

    @Test
    fun control_fortySecondsInTheMorceauLastFortySeconds() {
        assertEquals(40.0, inTheMorceau(40).second, 0.1)
    }

    @Test
    fun control_aShortPassageInASlowerMorceauKeepsItsEnd() {
        assertEquals(48.0, inTheMorceau(40, beat().copy(tempoBpm = 100.0)).second, 0.1)
    }

    private companion object {
        /** What one read gives at most on the phone, in frames (stemsExtract, JniBridge.cpp); no cap written there: none here. */
        val CAP: Long by lazy {
            val source = listOf("../engine", "engine").map { File(it, "src/main/cpp/android/JniBridge.cpp") }.first { it.isFile }.readText()
            val body = source.substringAfter("NativeEngine_stemsExtract(").substringBefore("JNIEXPORT")
val cap = Regex("""min<jlong>\(count, (\d+)LL \* (\d+)\)""").find(body)?.destructured?.let { (a, b) -> a.toLong() * b.toLong() }
            check(cap != null || "min" !in body) { "a cap written another way: read it here too" }
            cap ?: Long.MAX_VALUE
        }
    }
}
