package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** Lot P-08 (S-82-1): the note of origin follows a take's note taken back in a part no longer shown. */
@RunWith(RobolectricTestRunner::class)
class P08OctaveTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Keeps the note of origin the engine last received for the first track's sound. */
    private class Sink : CommandSink {
        private var next = 1L
        @Volatile var root = Float.NaN
        /** The same for every sound of the engine, by its number with the parameter (the layers' too). */
        val roots = java.util.concurrent.ConcurrentHashMap<Int, Float>()
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (type != SAMPLE_PARAM) return
            if (a == 0) root = value
            roots[a] = value
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = 1000L + next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(2 * 48_000)
        override fun exportDestroy(target: Long) = Unit
    }

    private val sink = Sink()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private val tone = Pcm(FloatArray(48_000) { kotlin.math.sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000)

    private fun open(p: Project, vararg files: String): RhythmViewModel {
        val id = "c18-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save(id, p.copy(name = MARK))
        files.forEach { f -> FloatWav.write(File(File(store.folder(id), "samples").apply { mkdirs() }, f), tone) }
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == MARK }
        files.forEach { f -> waitUntil("the sound never loaded") { vm.padSamples.native(f) != null } }
        waitUntil("the engine never got the note of origin") { !sink.root.isNaN() }
        return vm
    }

    /** The take makes the loop four times as long: six low notes outnumber the five in the middle, five do not. */
    private val withBass = Project(synthEngine = 2, sampled = SampledPatch(file = "basse.wav", name = "Basse", root = 57f)).copy(synthNotes = NoteClip(notes = listOf(Note(240, 24, 57))))

    @Test
    fun aLowNoteTakenBackAfterAChangeOfPartGivesTheOctaveBack() {
        val vm = open(withBass.copySceneTo(1).switchScene(0).copy(song = listOf(SongPart(0), SongPart(1))), "basse.wav")
        vm.playingForTest = true
        val before = sink.root
        vm.recordTake(TakeSource.KEYS)
        for (at in listOf(1.0, 3.0, 5.0, 7.0, 9.0, 11.0)) {
            vm.recordPositionForTest = at
            vm.synthNoteOn(36, 0.8f)
            vm.recordPositionForTest = at + 1.0
            vm.synthNoteOff(36)
        }
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500))
        assertTrue("the low notes moved the octave (from $before): ${vm.project.value.allScenes.map { s -> s.synthNotes.notes.map { it.pitch } }} ${vm.project.value.sampled}", sink.root != before)
        // The bar turns: the part picked is the one shown and heard now.
        vm.session.edit { it.switchScene(1) }
        assertEquals(1, vm.project.value.scene)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500))
        assertEquals("the take goes on", true, vm.noteTake.value?.running)
        vm.undoLastTakeGesture()
        assertEquals("the project has its octave back", before, vm.project.value.sampled.root, 0.001f)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500))
        val after = sink.root
        if (vm.recording.value) vm.toggleRecord()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
        assertEquals("the octave the project keeps", vm.project.value.sampled.root, after, 0.001f)
    }

    private companion object {
        const val MARK = "P08OctaveTest"
        const val SAMPLE_PARAM = 65
    }
}
