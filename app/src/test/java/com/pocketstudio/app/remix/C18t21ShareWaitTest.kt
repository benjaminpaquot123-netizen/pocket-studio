package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.app.rhythm.PadSamples
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * CHERCHE-18, zone « remix »: what is asked while the song is still being read or fitted to the project's tempo:
 * sharing it, exporting it track by track, cutting it to a pad.
 */
@RunWith(RobolectricTestRunner::class)
class C18t21ShareWaitTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    private class Sink : CommandSink {
        /** What the reading of the project's own sounds waits for. */
        @Volatile var soundGate: CountDownLatch? = null
        /** The ratio of each fitted copy, and whether one made a second time fails (no memory left). */
        val ratios = HashMap<Long, Double>()
        @Volatile var failsAgain = false
        /** No copy can be made at all, and how many were asked for. */
        @Volatile var noMemory = false
        @Volatile var asked = 0
        /** The song each export engine holds (7: as it is; 8 and more: copies fitted to a tempo), and the files rendered with it. */
        val held = HashMap<Long, Long>()
        val rendered = ArrayList<Pair<String, Long>>()
        private var engines = 100L
        private var copies = 7L
        /** Holds the first file rendered, and says it began. */
        var renderGate: CountDownLatch? = null
        val rendering = CountDownLatch(1)
        /** The songs asked for, by their folder's name. */
        val loads = ArrayList<String>()
        /** A song that cannot be read, and what its reading waits for. */
        var unreadable: String? = null
        var loadGate: CountDownLatch? = null
        /** What the fitting to the tempo waits for (seconds of work on a phone), and whether it has begun. */
        var stretchGate: CountDownLatch? = null
        val stretching = CountDownLatch(1)

        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        @Synchronized override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (kind == CommandSink.Install.Stems) held[target] = sample
        }
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long {
            soundGate?.await(30, TimeUnit.SECONDS)
            return 1L
        }
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = ++engines
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult {
            synchronized(this) { rendered += File(path).name to (held[target] ?: 0L) }
            rendering.countDown()
            renderGate?.await(30, TimeUnit.SECONDS)
            silentWav(File(path), 4_800)
            return ExportResult.Ok
        }
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit

        override fun stemsLoad(paths: Array<String>): Long {
            val song = File(paths[0]).parentFile!!.name
            synchronized(this) { loads += song }
            if (loads.first() == song) loadGate?.await(30, TimeUnit.SECONDS)
            return if (song == unreadable) 0L else 7L
        }
        override fun stemsFromPcm(data: FloatArray): Long = 9L
        override fun stemsFrames(handle: Long): Long = 48_000L * 60
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray = FloatArray(count.toInt() * 2) { 0.2f }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.2f }
        override fun stemsStretched(handle: Long, ratio: Double): Long {
            stretching.countDown()
            stretchGate?.await(30, TimeUnit.SECONDS)
            return synchronized(this) {
                asked++
                if (noMemory || failsAgain && ratio in ratios.values) 0L else (++copies).also { ratios[it] = ratio }
            }
        }
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L

        private fun silentWav(f: File, frames: Int) {
            val data = frames * 4
            val h = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
            h.put("RIFF".toByteArray()).putInt(36 + data).put("WAVE".toByteArray()).put("fmt ".toByteArray()).putInt(16)
                .putShort(1).putShort(2).putInt(48_000).putInt(48_000 * 4).putShort(4).putShort(16).put("data".toByteArray()).putInt(data)
            f.writeBytes(h.array() + ByteArray(data))
        }
    }

    private val sink = Sink()

    @After
    fun tearDown() {
        sink.loadGate?.countDown()
        sink.stretchGate?.countDown()
        sink.renderGate?.countDown()
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle()
            Thread.sleep(5)
        }
    }

    /** A separated song on the phone, as the separation leaves it. */
    private fun song(id: String, bpm: Double = 120.0): StemSet {
        val dir = StemStore.dirFor(app, id)
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, id, 60.0, SongInfo(bpm = bpm, firstBeat = 0.0, root = 9, minor = true))
    }

    /** A project of its own (a kick), at [bpm]: a song put in it follows its tempo. */
    private fun open(bpm: Double = 120.0): RhythmViewModel {
        val drums = DrumPattern().toggle(0, 0)
        val id = "attente-${System.nanoTime()}"
        store.save(id, Project(name = id, tempoBpm = bpm, drums = drums, scenes = listOf(Scene("A", drums)), scene = 0, song = listOf(SongPart(0, bars = 4))).sanitized())
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    /** [seconds] of the app's own clock (its waits run on it), a few seconds for real. */
    private fun pass(seconds: Int) = repeat(seconds * 20) { idle(); Thread.sleep(2) }

    private fun files() = synchronized(sink) { sink.rendered.toList() }

    /** Shared while the song is not ready: the files made, once all is over, each with the song it holds. */
    private fun shared(vm: RhythmViewModel, gate: CountDownLatch?): List<Pair<String, Long>> {
        vm.shareSong(ExportFormat.Wav)
        pass(40)
        val early = files()
        println("CHERCHE18 rendered while the song was not ready: $early")
        gate?.countDown()
        waitUntil("nothing was said, nothing was made") { !vm.export.value.running && (files().isNotEmpty() || vm.export.value.error != null) }
        println("CHERCHE18 end: ${files()} error=${vm.export.value.error} notice=${vm.notice.value}")
        return files()
    }

    /** The song still being read (a few seconds after the project opened), its copy not made yet. */
    private fun whileItLoads(held: Boolean): List<Pair<String, Long>> {
        if (held) sink.loadGate = CountDownLatch(1)
        val vm = open(bpm = 120.0)
        vm.useSong(song("chanson"))
        waitUntil("the song was never asked for") { synchronized(sink) { sink.loads.isNotEmpty() } }
        if (!held) waitUntil("the stems never loaded") { vm.stemOverview.value != null }
        return shared(vm, sink.loadGate)
    }

    private fun whileItIsFitted(held: Boolean): List<Pair<String, Long>> {
        if (held) sink.stretchGate = CountDownLatch(1)
        val vm = open(bpm = 100.0)
        vm.useSong(song("chanson"))
        waitUntil("the fitting never began") { sink.stretching.count == 0L }
        if (!held) waitUntil("the fitting never ended") { !vm.remixStretching.value }
        return shared(vm, sink.stretchGate)
    }

    /** Every file made holds [song]; no file at all is fine when the app says so ([shared] checks it). */
    private fun holds(song: Long, files: List<Pair<String, Long>>) =
        files.forEach { (name, handle) -> assertEquals("the song heard in $name (0: none, 7: at its own tempo, 8: at the project's)", song, handle) }

    @Test fun aSongSharedWhileItIsReadIsInTheFile() = holds(7L, whileItLoads(held = true))
    @Test fun aSongSharedOnceReadIsInTheFile() = holds(7L, whileItLoads(held = false).also { assertTrue(it.isNotEmpty()) })
    @Test fun aSongSharedWhileItIsFittedIsInTime() = holds(8L, whileItIsFitted(held = true))
    @Test fun aSongSharedOnceFittedIsInTime() = holds(8L, whileItIsFitted(held = false).also { assertTrue(it.isNotEmpty()) })

    /** « Piste par piste », the tempo changed (or not) while the first file is made. */
    private fun trackByTrack(newTempo: Double?): List<Long> {
        val vm = open(bpm = 100.0)
        vm.useSong(song("chanson"))
        waitUntil("the fitting never ended") { sink.stretching.count == 0L && !vm.remixStretching.value && vm.stemOverview.value != null }
        vm.setExportWhat(ExportWhat.Stems)
        vm.setExportFormat(ExportFormat.Wav)
        sink.renderGate = CountDownLatch(1)
        vm.exportWav()
        waitUntil("the export never began") { sink.rendering.count == 0L }
        // Its first file held: the screen's state (a derived flow) has the time to say « running » before it is read below.
        pass(1)
        if (newTempo != null) {
            vm.setTempo(newTempo)
            pass(1)
            waitUntil("the new fitting never ended") { !vm.remixStretching.value }
        }
        sink.renderGate!!.countDown()
        waitUntil("the export never ended") { !vm.export.value.running }
        println("CHERCHE18 track by track: ${files()} error=${vm.export.value.error}")
        val remix = files().filter { "remix" in it.first }
        assertTrue("the song's own files are missing", remix.size >= 2)
        return remix.map { it.second }
    }

    @Test fun theTempoChangedDuringATrackByTrackExportLeavesTheSongAsItWas() = trackByTrack(90.0).forEach { assertEquals("the copy at 100 BPM", 8L, it) }
    /** Back to the song's own tempo: the fitted copy goes at once, no waiting needed. */
    @Test fun theSongsOwnTempoSetDuringATrackByTrackExportLeavesTheSongAsItWas() = trackByTrack(120.0).forEach { assertEquals("the copy at 100 BPM", 8L, it) }
    @Test fun theSameExportLeftAloneKeepsTheSong() = trackByTrack(null).forEach { assertEquals("the copy at 100 BPM", 8L, it) }

    // --- What the review found ---

    private fun ended(vm: RhythmViewModel) = waitUntil("the export never ended") { !vm.export.value.running }

    /** The song can no longer be read: no file without it goes out as if it were whole. */
    @Test
    fun aSongThatCannotBeReadIsSaidNeverLeftOut() {
        sink.unreadable = "chanson"
        val vm = open()
        vm.useSong(song("chanson"))
        waitUntil("the reading never failed") { vm.notice.value != null }
        vm.shareSong(ExportFormat.Wav)
        waitUntil("nothing was said, nothing was made") { !vm.export.value.running && (files().isNotEmpty() || vm.export.value.error != null) }
        assertEquals("a file without the song", emptyList<Pair<String, Long>>(), files())
        assertTrue("« ${vm.export.value.error} »", vm.export.value.error.orEmpty().contains("Sépare à nouveau"))
    }

    /** The video's sound, asked for as its sheet does; [meanwhile] while it waits for the song. What it ended with. */
    private fun video(vm: RhythmViewModel, meanwhile: () -> Unit = {}): Result<ExportResult> {
        var end: Result<ExportResult>? = null
        vm.videoBusy = true
        vm.viewModelScope.launch {
            val engine = OfflineExport()
            end = runCatching { vm.renderForVideo(engine, File(app.cacheDir, "video.wav"), 48_000L) }
            engine.close()
            vm.videoBusy = false
        }
        pass(1)
        meanwhile()
        waitUntil("the video's sound never ended") { end != null }
        return end!!
    }

    @Test
    fun aVideoWhoseSongCannotBeReadIsNeverMadeWithoutIt() {
        sink.unreadable = "chanson"
        val vm = open()
        vm.useSong(song("chanson"))
        waitUntil("the reading never failed") { vm.notice.value != null }
        val end = video(vm)
        assertEquals("a video without the song", emptyList<Pair<String, Long>>(), files())
        assertTrue("$end", end.exceptionOrNull()?.message.orEmpty().contains("Sépare à nouveau"))
    }

    /** Its length was counted at the tempo it was asked at: the song stays at that tempo too. */
    @Test
    fun theTempoChangedWhileAVideoWaitsLeavesTheSongAsItWas() {
        sink.stretchGate = CountDownLatch(1)
        val vm = open(bpm = 100.0)
        vm.useSong(song("chanson"))
        waitUntil("the fitting never began") { sink.stretching.count == 0L }
        assertEquals(ExportResult.Ok, video(vm) { vm.setTempo(90.0); pass(1); sink.stretchGate!!.countDown() }.getOrThrow())
        val ratios = synchronized(sink) { sink.ratios.toMap() }
        assertEquals("the song's tempo in the video", ratios[8L]!!, ratios[files().single().second] ?: 1.0, 1e-9)
    }

    /** The copy at the tempo asked for cannot be made: the export stops and says that, not that the song keeps its tempo. */
    @Test
    fun anExportStoppedForWantOfMemorySaysWhatToDo() {
        sink.stretchGate = CountDownLatch(1)
        val vm = open(bpm = 100.0)
        vm.useSong(song("chanson"))
        waitUntil("the fitting never began") { sink.stretching.count == 0L }
        vm.shareSong(ExportFormat.Wav)
        pass(1)
        vm.setTempo(90.0)
        pass(1)
        sink.failsAgain = true
        sink.stretchGate!!.countDown()
        ended(vm)
        val said = vm.export.value.error.orEmpty()
        assertEquals(emptyList<Pair<String, Long>>(), files())
        assertTrue("« $said »", said.contains("mémoire") && !said.contains("il garde son tempo"))
    }

    /** The memory missing from the song's first fitting on (second review): said, and tried again at the next share. */
    @Test
    fun aSongThatCouldNotBeFittedIsNeverSharedOutOfTime() {
        sink.noMemory = true
        val vm = open(bpm = 100.0)
        vm.useSong(song("chanson"))
        waitUntil("the fitting never failed") { sink.asked > 0 && !vm.remixStretching.value }
        vm.shareSong(ExportFormat.Wav)
        ended(vm)
        val said = vm.export.value.error.orEmpty()
        assertEquals("said « $said »", emptyList<Pair<String, Long>>(), files())
        assertTrue("« $said »", said.contains("mémoire"))
        sink.noMemory = false
        vm.dismissShare()
        vm.shareSong(ExportFormat.Wav)
        waitUntil("no file once the memory is back: ${vm.export.value.error}") { files().isNotEmpty() }
        assertEquals("the copy at 100 BPM", 8L, files().single().second)
    }

    /** « Annuler » touched just as the export ended: nothing is left to stop, the next share goes out. */
    @Test
    fun aCancelWithNothingToStopNeverBlocksTheNextShare() {
        val vm = open()
        vm.cancelExport()
        vm.shareSong(ExportFormat.Wav)
        waitUntil("nothing was said, nothing was made") { vm.export.value.error != null || files().isNotEmpty() }
        assertNull("the next share was refused", vm.export.value.error)
        ended(vm)
        assertEquals(1, files().size)
    }

    /** « Annuler », then « Partager » again while the first one still ends: said, and it stays said. */
    @Test
    fun aShareAskedWhileACancelledOneEndsIsAnswered() {
        val vm = open()
        sink.renderGate = CountDownLatch(1)
        vm.shareSong(ExportFormat.Wav)
        waitUntil("the export never began") { sink.rendering.count == 0L }
        // Touched twice in a row: one share, nothing to say.
        vm.shareSong(ExportFormat.Wav)
        pass(1)
        assertNull(vm.export.value.error)
        vm.cancelExport()
        vm.shareSong(ExportFormat.Wav)
        pass(1)
        val wanted = "Un partage est déjà en cours : attends qu'il finisse."
        assertEquals("« Partager » did nothing, without a word", wanted, vm.export.value.error)
        assertTrue("its window is not shown", vm.export.value.sharing)
        sink.renderGate!!.countDown()
        pass(2)
        assertEquals("what was said went with the cancelled export", wanted, vm.export.value.error)
        assertTrue(vm.export.value.sharing)
        vm.dismissShare()
        vm.shareSong(ExportFormat.Wav)
        waitUntil("the next one never went out") { !vm.export.value.running && files().size >= 2 }
        assertNull(vm.export.value.error)
    }

    /** The project's own sounds still being read: the wait is said from its first moment. */
    @Test
    fun theWaitForThePadsSoundsIsSaid() {
        NativeEngine.sink = sink
        val id = "sons-${System.nanoTime()}"
        val kick = PadSamples(File(store.folder(id), "samples")).add(Pcm(FloatArray(9_600) { 0.1f }, 2, 48_000), "Kick").first
        val drums = DrumPattern().toggle(0, 0).let { d -> d.copy(lanes = d.lanes.mapIndexed { i, l -> if (i == 0) l.copy(sample = kick) else l }) }
        store.save(id, Project(name = id, drums = drums, scenes = listOf(Scene("A", drums)), scene = 0, song = listOf(SongPart(0, bars = 4))).sanitized())
        CurrentProject.set(app, id)
        val gate = CountDownLatch(1)
        sink.soundGate = gate
        val vm = RhythmViewModel(app)
        try {
            waitUntil("the project never opened") { vm.project.value.name == id }
            vm.shareSong(ExportFormat.Wav)
            pass(1)
            assertEquals(emptyList<Pair<String, Long>>(), files())
            assertEquals("J'attends que tous les sons soient chargés…", vm.export.value.stage)
        } finally {
            gate.countDown()
        }
        ended(vm)
        assertEquals(1, files().size)
    }
}
