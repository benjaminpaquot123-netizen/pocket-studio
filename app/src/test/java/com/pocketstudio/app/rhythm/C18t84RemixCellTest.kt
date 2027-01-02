package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import android.media.AudioFormat
import android.media.MediaFormat
import android.net.Uri
import org.robolectric.shadows.ShadowMediaCodec
import org.robolectric.shadows.ShadowMediaExtractor
import org.robolectric.shadows.util.DataSource
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemSet
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import kotlinx.coroutines.launch
import org.junit.After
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
 * C18T-84: a Remix cell of the Live whose sound comes back from the disk after an undo or at the
 * project's opening. The engine must be given it again, as the pads and the audio tracks are.
 */
@RunWith(RobolectricTestRunner::class)
class C18t84RemixCellTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    private class Sink : CommandSink {
        private var next = 100L
        val frames = 48_000L * 20
        /** Everything posted: (target, type, a, b, value). */
        val posts = ArrayList<List<Any>>()
        /** Remix cells installed: (target, index, sample). */
        val cells = ArrayList<Triple<Long, Int, Long>>()
        val created = HashMap<Long, Int>()
        val extracted = ArrayList<Triple<Int, Long, Long>>()
        @Volatile var rendered = false

        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            posts += listOf(target, type, a, b, value)
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        @Synchronized override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (kind == CommandSink.Install.RemixCell) cells += Triple(target, index, sample)
        }
        /** Closed: the project's sounds are still being read (long takes), off the main thread. */
        @Volatile var reading: java.util.concurrent.CountDownLatch? = null
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long {
            if (Looper.myLooper() != Looper.getMainLooper()) reading?.await(60, java.util.concurrent.TimeUnit.SECONDS)
            return created(data, channels)
        }
        @Synchronized private fun created(data: FloatArray, channels: Int): Long = (next++).also { created[it] = data.size / channels }
        @Synchronized override fun sampleFrames(handle: Long): Long = (created[handle] ?: 4800).toLong()
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult {
            rendered = true
            return ExportResult.Cancelled
        }
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        override fun stemsLoad(paths: Array<String>): Long = next++
        override fun stemsFrames(handle: Long): Long = frames
        @Synchronized override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray {
            extracted += Triple(stem, start, count)
            val n = maxOf(0L, minOf(count, frames - start)).toInt()
            return FloatArray(n * 2) { i -> if (stem == 3) (0.5 * sin(2 * Math.PI * 220 * (start + i / 2) / 48_000.0)).toFloat() else 0.1f }
        }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        override fun stemsStretched(handle: Long, ratio: Double): Long = 9_000L
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
        /** The transport's step and where the engine marked the take's start. */
        @Volatile var step = -1
        @Volatile var mark = -1
        override fun transportStep(): Int = step
        override fun transportPosition(): Double = step.toDouble()
        override fun songMarkStep(): Int = mark

        @Synchronized fun postsOf(target: (Long) -> Boolean): List<List<Any>> = posts.filter { target(it[0] as Long) }
        @Synchronized fun clear() = posts.clear()
    }

    private val sink = Sink()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun stemSet(): StemSet {
        val dir = StemStore.dirFor(app, "song-d2")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, "Titre", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true))
    }

    private fun open(id: String): RhythmViewModel {
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project opened") { vm.project.value.name == id }
        return vm
    }

    private fun save(vm: RhythmViewModel) {
        var saved: Boolean? = null
        vm.viewModelScope.launch { saved = vm.flushNow() }
        waitUntil("saved") { saved != null }
        assertTrue(saved!!)
    }

    private fun idle(ms: Long = 500) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun soundFile(): Uri {
        val pass = ShadowMediaCodec.CodecConfig.Codec { input, output ->
            val n = minOf(input.remaining(), output.remaining())
            output.put(input.duplicate().also { it.limit(it.position() + n) })
            input.position(input.position() + n)
        }
        ShadowMediaCodec.addDecoder(MediaFormat.MIMETYPE_AUDIO_AAC, ShadowMediaCodec.CodecConfig(16 * 1024, 16 * 1024, pass))
        val file = File(app.cacheDir, "c18-new.m4a").apply { writeBytes(ByteArray(16)) }
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, 48_000, 2).apply {
            setLong(MediaFormat.KEY_DURATION, 1_000_000L)
            setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
        }
        val data = ByteArray(48_000 * 4) { if (it % 2 == 1 && (it / 200) % 2 == 0) 0x40 else 0 }
        ShadowMediaExtractor.addTrack(DataSource.toDataSource(app, Uri.fromFile(file), null), format, data)
        return Uri.fromFile(file)
    }

    /** A project whose brick B has the voice (two bars) in its Remix cell. */
    private fun withCell(): RhythmViewModel {
        val id = "remix-back-${System.nanoTime()}"
        val drums = DrumPattern(steps = 16).toggle(0, 0)
        store.save(id, Project(name = id, tempoBpm = 120.0, drums = drums, scenes = listOf(Scene("A", drums), Scene("B", drums)), scene = 0).sanitized())
        val vm = open(id)
        vm.useSong(stemSet())
        waitUntil("the stems loaded") { vm.stemOverview.value != null }
        vm.liveRemix.choose(1, 3, 1, 2)
        waitUntil("the passage cut") { vm.project.value.remix.cell(1) != null && vm.liveRemix.busy.value == null }
        idle()
        return vm
    }

    /** What the engine heard last for brick B's Remix cell: true when it holds a sound. */
    private fun engineHoldsCell(): Boolean = synchronized(sink) { sink.cells.lastOrNull { it.first == 0L && it.second and 0xFF == 1 } }?.let { it.third != 0L } ?: false

    /** Cell emptied, then [between], then everything undone until the cell is back. */
    private fun undone(between: (RhythmViewModel) -> Unit): RhythmViewModel {
        val vm = withCell()
        val file = vm.project.value.remix.cell(1)!!.file
        assertTrue("the engine has it at first", engineHoldsCell())
        vm.liveRemix.clear(1)
        idle()
        assertTrue("emptied", !engineHoldsCell())
        between(vm)
        while (vm.project.value.remix.cell(1) == null) vm.undo()
        waitUntil("its sound is back in memory") { vm.padSamples.native(file) != null }
        idle(1000)
        return vm
    }

    @Test
    fun aRemixCellBroughtBackByUndoIsHeardAgain() {
        undone { vm ->
            val track = vm.project.value.audioTracks.firstOrNull()?.id ?: run { vm.addAudioTrack(); idle(); vm.project.value.audioTracks.first().id }
            vm.importAudio(track, soundFile())
            waitUntil("the sound put") { vm.project.value.audioTracks.first { it.id == track }.clip != null }
            idle()
        }
        assertTrue("the cell is back on the screen, the engine must hold its sound", engineHoldsCell())
    }

    /** Another cell's file is lost ([lost]) or not; brick B's cell, emptied, comes back with « Annuler », its sound read slowly. */
    private fun undoneBesideAnother(lost: Boolean): Boolean {
        val first = withCell()
        first.liveRemix.choose(0, 2, 1, 2)
        waitUntil("the other passage cut") { first.project.value.remix.cell(0) != null && first.liveRemix.busy.value == null }
        idle()
        val name = first.project.value.name
        val file = first.project.value.remix.cell(1)!!.file
        save(first)
        if (lost) assertTrue(first.padSamples.fileOf(first.project.value.remix.cell(0)!!.file).delete())
        val vm = open(name)
        waitUntil("its sound loaded") { vm.padSamples.native(file) != null }
        vm.engineStarted()
        waitUntil("the stems loaded") { vm.stemOverview.value != null }
        idle(2000)
        assertTrue("the engine has it at first", engineHoldsCell())
        vm.liveRemix.clear(1)
        idle()
        val track = vm.project.value.audioTracks.firstOrNull()?.id ?: run { vm.addAudioTrack(); idle(); vm.project.value.audioTracks.first().id }
        vm.importAudio(track, soundFile())
        waitUntil("the sound put") { vm.project.value.audioTracks.first { it.id == track }.clip != null }
        idle()
        assertTrue("emptied", !engineHoldsCell())
        val gate = java.util.concurrent.CountDownLatch(1)
        sink.reading = gate
        while (vm.project.value.remix.cell(1) == null) vm.undo()
        idle()
        gate.countDown()
        waitUntil("its sound is back in memory") { vm.padSamples.native(file) != null }
        idle(2000)
        return engineHoldsCell()
    }

    @Test
    fun aRemixCellBroughtBackIsHeardBesideALostOne() = assertTrue("a lost file keeps the other cell silent", undoneBesideAnother(lost = true))

    @Test
    fun control_aRemixCellBroughtBackBesideAnotherIsHeard() = assertTrue(undoneBesideAnother(lost = false))

    @Test
    fun control_aRemixCellUndoneAtOnceIsHeardAgain() {
        undone { }
        assertTrue(engineHoldsCell())
    }

    /**
     * Opened again, the engine already started. [songGone]: its separated song is no longer there (a project received).
     * [slow]: its sounds are read after the separated song has answered (loaded, or not found).
     */
    private fun reopened(songGone: Boolean, slow: Boolean): RhythmViewModel {
        val vm = withCell()
        val id = vm.project.value.name
        val file = vm.project.value.remix.cell(1)!!.file
        save(vm)
        if (songGone) StemStore.dirFor(app, "song-d2").deleteRecursively()
        synchronized(sink) { sink.cells.clear() }
        val gate = java.util.concurrent.CountDownLatch(1)
        if (slow) sink.reading = gate
        val again = open(id)
        assertNotNull(again.project.value.remix.cell(1))
        if (!slow) waitUntil("its sound loaded") { again.padSamples.native(file) != null }
        again.engineStarted()
        if (songGone) waitUntil("said") { again.notice.value?.contains("ne sont plus sur l'appareil") == true }
        else waitUntil("the stems loaded") { again.stemOverview.value != null }
        idle()
        gate.countDown()
        waitUntil("its sound loaded") { again.padSamples.native(file) != null }
        idle(2000)
        return again
    }

    private fun assertHeard() = assertTrue("the cell shows its passage, the engine must hold its sound", engineHoldsCell())

    @Test
    fun aRemixCellIsHeardAfterOpeningWithoutTheSong() { reopened(songGone = true, slow = true); assertHeard() }

    @Test
    fun aRemixCellIsHeardWhenItsSoundIsReadAfterTheSong() { reopened(songGone = false, slow = true); assertHeard() }

    @Test
    fun control_aRemixCellIsHeardAfterOpening() { reopened(songGone = false, slow = false); assertHeard() }

    @Test
    fun control_aRemixCellIsHeardAfterOpeningWithoutTheSong() { reopened(songGone = true, slow = false); assertHeard() }

    // The notice « Les pistes de … ne sont plus sur l'appareil », read once and closed.

    private fun noticesWhileChangingScene(songGone: Boolean): List<String> {
        val vm = reopened(songGone, slow = false)
        vm.duplicateScene()
        idle(2000)
        val said = mutableListOf<String>()
        for (scene in listOf(0, 1, 0)) {
            vm.dismissNotice()
            vm.selectScene(scene)
            Thread.sleep(300)
            idle(2000)
            vm.notice.value?.let { said += it }
        }
        return said
    }

    @Test
    fun theSongsAbsenceIsNotSaidAgainAtEachScene() = org.junit.Assert.assertEquals(emptyList<String>(), noticesWhileChangingScene(songGone = true))

    @Test
    fun control_changingSceneSaysNothing() = org.junit.Assert.assertEquals(emptyList<String>(), noticesWhileChangingScene(songGone = false))
}
