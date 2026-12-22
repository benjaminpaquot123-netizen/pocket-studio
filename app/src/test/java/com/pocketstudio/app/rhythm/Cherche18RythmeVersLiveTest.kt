package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, « rythme »: « → Live » of the Remix page and of a made sound, against the same sound put by the tracks' board. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeVersLiveTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    private class Sink : CommandSink {
        private var next = 100L
        private val created = HashMap<Long, Int>()
        val frames = 48_000L * 20
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = (next++).also { created[it] = data.size / channels }
        @Synchronized override fun sampleFrames(handle: Long): Long = (created[handle] ?: 4800).toLong()
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult = ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        @Synchronized override fun stemsLoad(paths: Array<String>): Long = next++
        override fun stemsFrames(handle: Long): Long = frames
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray = FloatArray(maxOf(0L, minOf(count, frames - start)).toInt() * 2) { 0.2f }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        override fun stemsStretched(handle: Long, ratio: Double): Long = 9_000L
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    @After
    fun tearDown() {
        repeat(5) { idle() }
        NativeEngine.sink = null
        com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            idle()
            Thread.sleep(5)
        }
    }

    private fun open(p: Project = Project()): RhythmViewModel {
        val id = "to-live-${System.nanoTime()}"
        store.save(id, p.copy(tempoBpm = 120.0, drums = DrumPattern(steps = 16).toggle(0, 0)).sanitized().copy(name = id))
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = Sink()
        val vm = RhythmViewModel(app)
        waitUntil("the project opened") { vm.project.value.name == id }
        return vm
    }

    /** A song at 100 in a project whose tempo is then set to [tempo]. */
    private fun withSong(tempo: Double): RhythmViewModel {
        val vm = open()
        val dir = StemStore.dirFor(app, "song-to-live")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        vm.useSong(StemStore.commit(dir, "Titre", 20.0, SongInfo(bpm = 100.0, firstBeat = 0.0, root = 9, minor = true)))
        waitUntil("the song loaded") { !vm.remixLoading.value && vm.project.value.remix.setId != null }
        repeat(10) { idle() }
        vm.session.edit { it.copy(tempoBpm = tempo) }
        return vm
    }

    private fun done(vm: RhythmViewModel) = waitUntil("the sound put") { vm.sampleTask.value !is SampleTask.Busy }

    /** How long the pad's sound lasts, over how long its loop does, at the project's tempo (1: it fits). */
    private fun LiveClip.fill(seconds: Double, tempo: Double): Double =
        (if (follows) seconds * bpm / tempo else seconds) / (beats * 60.0 / tempo)

    /** Two bars of the song at 100: 4.8 s. */
    private fun fillOfTheVoiceSent(tempo: Double): Double {
        val vm = withSong(tempo)
        vm.stemToLive(3, 2)
        done(vm)
        return vm.project.value.live.clips[0]!!.fill(4.8, vm.project.value.tempoBpm)
    }

    @Test
    fun aVoiceSentToALivePadFollowsTheTempo() = assertEquals(1.0, fillOfTheVoiceSent(120.0), 0.01)

    @Test
    fun control_aVoiceSentAtTheSongsTempoFits() = assertEquals(1.0, fillOfTheVoiceSent(100.0), 0.01)

    @Test
    fun control_aVoiceSentByTheTracksBoardFollowsTheTempo() {
        val vm = withSong(120.0)
        runBlocking { vm.stemBoardHost.putOnLivePad(Pcm(FloatArray(48_000 * 48 / 10) { 0.2f }, 1, 48_000), "Voix", 0, 100.0) }
        assertEquals(1.0, vm.project.value.live.clips[0]!!.fill(4.8, 120.0), 0.01)
    }

    private fun fullGrid(): RhythmViewModel = open(Project().let { p -> p.copy(live = (0 until 8).fold(p.live.copy(size = 8)) { l, i -> l.with(i, LiveClip("s$i.wav", "Son $i", 4)) }) })
        .also { assertEquals(8, it.project.value.live.size) }

    /** The size of the grid, and the pads taken, after a sound put by [put] on a full grid and one ↶. */
    private fun afterOneUndo(put: (RhythmViewModel, Pcm) -> Unit): Pair<Int, Int> {
        val vm = fullGrid()
        put(vm, Pcm(FloatArray(48_000) { 0.2f }, 1, 48_000))
        done(vm)
        assertEquals(9, vm.project.value.live.clips.count { it != null })
        vm.undo()
        idle()
        return vm.project.value.live.let { l -> l.size to l.clips.count { it != null } }
    }

    @Test
    fun oneUndoTakesBackTheSoundAndTheGrownGrid() = assertEquals(8 to 8, afterOneUndo { vm, pcm -> vm.placeOnLive(pcm, "Son") })

    @Test
    fun control_oneUndoTakesBackASoundOfTheTracksBoard() =
        assertEquals(8 to 8, afterOneUndo { vm, pcm -> runBlocking { vm.stemBoardHost.putOnLivePad(pcm, "Son", 8, 0.0) } })
}
