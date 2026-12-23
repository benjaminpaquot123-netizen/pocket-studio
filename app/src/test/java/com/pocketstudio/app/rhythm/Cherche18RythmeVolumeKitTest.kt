package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone « rythme »: the live volume after the drums got other sounds. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeVolumeKitTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Counts the private engines and their renders; reports a Drop-aimed render with a +3.5 dB drive. */
    private class EstimateSink : CommandSink {
        @Volatile var exports = 0
        @Volatile var reportOnly = 0
        @Volatile var arrays = 0
        @Volatile var knownDrive: Float? = null
        @Volatile var knownLevels = 0
        @Volatile var knownLevel: Float? = null
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target == 0L && type == 67 && a == 8) knownDrive = value
            if (target == 0L && type == 67 && a == 10) {
                knownLevels++
                knownLevel = value
            }
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 0L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long {
            exports++
            return next++
        }
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray {
            arrays++
            return FloatArray(2 * 4800)
        }
        override fun exportRenderReportOnly(target: Long, frames: Long, tailFrames: Long): Boolean {
            reportOnly++
            return true
        }
        override fun exportReport(target: Long): FloatArray = floatArrayOf(-9f, -1.2f, 8f, 48000f, 3.5f, 0.5f, -8f, 1f)
        override fun exportDestroy(target: Long) = Unit
    }

    private val sink = EstimateSink()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "drive-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.song.size == p.song.size && vm.project.value.mixVersion == p.mixVersion }
        return vm
    }

    /** An assistant's song (a style, a song) of mix version [mix]. */
    private fun song(mix: Int) = Project(
        style = "techno",
        mixVersion = mix,
        synthNotes = NoteClip(notes = listOf(Note(0, 4, 60))),
        song = listOf(SongPart(0), SongPart(0)),
    )

    private fun estimate(vm: RhythmViewModel) {
        val done = Thread { runBlocking { vm.awaitLiveDriveForTest() } }
        done.start()
        waitUntil("the estimate never ended") { !done.isAlive }
    }

    private fun rendersAfter(edit: RhythmViewModel.() -> Unit): Int {
        val vm = open(song(Project.MIX_V4).copy(drums = com.pocketstudio.model.DrumPattern().toggle(0, 0)))
        estimate(vm)
        waitUntil("no drive estimated") { vm.liveDriveDb != null }
        val before = vm.project.value
        val first = sink.reportOnly + sink.arrays
        vm.edit()
        val until = System.currentTimeMillis() + 4_000
        while (System.currentTimeMillis() < until) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(200)); Thread.sleep(10) }
        assertTrue("the edit changed nothing", vm.project.value != before)
        estimate(vm)
        return sink.reportOnly + sink.arrays - first
    }

    @Test
    fun control_anotherSoundOfATrackIsMeasuredAgain() {
        assertTrue(rendersAfter { applySynthPreset(com.pocketstudio.model.SoundLibrary.SYNTH[5].sound) } > 0)
    }

    @Test
    fun anotherKitIsMeasuredAgain() {
        assertTrue("the kit changed, the live volume was not measured again", rendersAfter { chooseKit("builtin:3") } > 0)
    }
}
