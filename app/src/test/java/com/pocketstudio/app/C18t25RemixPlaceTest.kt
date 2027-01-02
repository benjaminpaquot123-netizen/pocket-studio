package com.pocketstudio.app

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemSet
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Remix
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.songStepOf
import com.pocketstudio.model.fillAtEnd
import com.pocketstudio.model.splitSongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.sin

/**
 * Lot C18T-25: a separated song placed « au début de : Drop », when the parts before the Drop change,
 * and a passage of it looped in a brick, when the part is cut in two.
 * The controls are named « control ».
 */
@RunWith(RobolectricTestRunner::class)
class C18t25RemixPlaceTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    /** The song: 20 s at 48 kHz, the voice (stem 3) sings from 2 s, 8 s and 14 s after the first beat. */
    private class Sink : CommandSink {
        private var next = 100L
        val frames = 48_000L * 20
        /** Where the song's first beat is (s): every phrase starts on a bar counted from it. */
        var firstBeat = 0.0
        val phrases get() = listOf(2.0 to 3.5, 8.0 to 10.0, 14.0 to 15.5).map { (a, b) -> a + firstBeat to b + firstBeat }
        /** The last stem start (frame) each engine got (0: the live one). */
        val stemStart = HashMap<Long, Int>()
        val extracted = ArrayList<Pair<Long, Long>>()

        fun voice(frame: Long): Float {
            val t = frame / 48_000.0
            return if (phrases.any { (a, b) -> t >= a && t < b }) (0.5 * sin(2 * Math.PI * 220 * t)).toFloat() else 0f
        }

        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (type == 32) stemStart[target] = a  // CMD_STEM_START
        }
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

        override fun stemsLoad(paths: Array<String>): Long = 7L
        override fun stemsFrames(handle: Long): Long = frames
        @Synchronized override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray {
            extracted += start to count
            val n = maxOf(0L, minOf(count, frames - start)).toInt()
            return FloatArray(n * 2) { i -> if (stem == 3) voice(start + i / 2) else 0.1f }
        }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { k ->
            val from = frames * k / buckets
            val to = frames * (k + 1) / buckets
            var peak = 0f
            var f = from
            while (f < to) { peak = maxOf(peak, kotlin.math.abs(if (stem == 3) voice(f) else 0.1f)); f += 24 }
            peak
        }
        override fun stemsStretched(handle: Long, ratio: Double): Long = 8L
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

    /** A separated song on the phone, as the separation leaves it. */
    private fun stemSet(firstBeat: Double): StemSet {
        val dir = StemStore.dirFor(app, "song-r2")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, "Ma chanson", 20.0, SongInfo(bpm = 120.0, firstBeat = firstBeat, root = 9, minor = true))
    }

    /** Intro (8 bars, the kick on pad 1 and the snare on pad 3), Drop (8 bars, the same beat). */
    private fun beat(): Project {
        val drums = DrumPattern(steps = 16).toggle(0, 0).toggle(0, 8).toggle(2, 4).toggle(2, 12)
        return Project(
            tempoBpm = 120.0, drums = drums,
            scenes = listOf(Scene("A", drums, label = "Intro"), Scene("B", drums, label = "Drop")), scene = 0,
            song = listOf(SongPart(0, repeats = 8), SongPart(1, repeats = 8)),
        ).sanitized()
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "remix-voice-${System.nanoTime()}"
        store.save(id, p.copy(name = id))
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    private fun withSong(vm: RhythmViewModel, firstBeat: Double = 0.0): StemSet {
        val set = stemSet(firstBeat)
        vm.useSong(set, null)
        waitUntil("the stems never loaded") { vm.stemOverview.value != null }
        return set
    }

    /** The song placed at the start of the Drop (the second part), then [change]; the part it was placed on is now part [drop]. */
    private fun stepsFromTheDrop(drop: Int, change: (RhythmViewModel) -> Unit): Int {
        val vm = open(beat())
        withSong(vm)
        vm.setRemixAt(vm.project.value.songStepOf(1))
        change(vm)
        assertEquals("the Drop is not where this test thinks", 1, vm.project.value.song[drop].scene)
        // What is sent to the engine: from the Drop's first step the song starts on its first frame.
        vm.playSongPart(drop)
        val start = sink.stemStart[0L]
        vm.togglePlay()
        assertEquals("what the engine is told", (vm.project.value.songStepOf(drop) - vm.project.value.remix.atStep) * 6_000, start)
        return vm.project.value.remix.atStep - vm.project.value.songStepOf(drop)
    }

    @Test
    fun aLongerIntroKeepsTheSongOnTheDrop() =
        assertEquals("steps between the Drop and the song", 0, stepsFromTheDrop(1) { it.setSongRepeats(0, 12) })

    @Test
    fun aPartInsertedBeforeKeepsTheSongOnTheDrop() =
        assertEquals("steps between the Drop and the song", 0, stepsFromTheDrop(2) { it.insertSongPart(1, 0) })

    @Test
    fun aRemovedIntroKeepsTheSongOnTheDrop() =
        assertEquals("steps between the Drop and the song", 0, stepsFromTheDrop(0) { it.removeSongPart(0) })

    @Test
    fun control_aPartAddedAfterKeepsTheSongOnTheDrop() =
        assertEquals("steps between the Drop and the song", 0, stepsFromTheDrop(1) { it.insertSongPart(2, 0) })

    /** A song that starts with the song itself keeps starting there, whatever is put before the first part. */
    @Test
    fun aSongPlacedAtTheStartStaysThere() {
        val vm = open(beat())
        withSong(vm)
        assertEquals(0, vm.project.value.remix.atStep)
        vm.insertSongPart(0, 1)
        vm.setSongRepeats(0, 12)
        assertEquals(0, vm.project.value.remix.atStep)
    }

    /** Control: a recorded voice placed on the Drop follows it. */
    @Test
    fun control_aRecordedVoiceFollowsTheDrop() {
        val p = beat()
        val vm = open(p.copy(audioTracks = listOf(AudioTrack(id = 0, name = "Voix", clip = AudioClip("voix.wav", "Voix", 8.0, song = true, start = p.songStepOf(1))))))
        withSong(vm)
        vm.setSongRepeats(0, 12)
        assertEquals(vm.project.value.songStepOf(1), vm.project.value.audioTracks[0].clip!!.start)
    }

    /** A brick that loops four bars of the song. */
    private fun withPassage(part: SongPart): Project = beat().copy(
        song = listOf(part),
        remix = Remix(setId = "song-r2", name = "Ma chanson", cells = listOf(RemixCell(0, "passage.wav", "Passage", bars = 4))),
    ).sanitized().also { assertEquals(1, it.remix.cells.size) }

    /** That brick, six bars long, cut after two bars. */
    private fun cut(): SongPart = withPassage(SongPart(0, bars = 6)).splitSongPart(0, 2).sanitized().song[1]

    @Test
    fun aPassageOfTheSongGoesOnWhenThePartIsCut() = assertEquals("bars into its loop", 2, cut().fromBars(SongPart.REMIX))

    @Test
    fun control_theAcidLineGoesOnWhenThePartIsCut() = assertEquals("bars into its loop", 2, cut().fromBars(SongPart.ACID))

    /** That brick, eight bars long, with « Fill » asked for: its last bar is a part of its own. */
    private fun filled(): SongPart = withPassage(SongPart(0, repeats = 8)).fillAtEnd(0).sanitized().song.last().also { assertEquals(1, it.bars) }

    @Test
    fun aPassageOfTheSongGoesOnUnderTheFill() = assertEquals("bars into its loop", 7, filled().fromBars(SongPart.REMIX))

    @Test
    fun control_theAcidLineGoesOnUnderTheFill() = assertEquals("bars into its loop", 7, filled().fromBars(SongPart.ACID))
}
