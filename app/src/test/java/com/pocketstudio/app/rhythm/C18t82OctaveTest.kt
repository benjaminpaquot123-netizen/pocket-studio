package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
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

/** Lot C18T-82: what the search found, played again on the repaired screen model. */
@RunWith(RobolectricTestRunner::class)
class C18t82OctaveTest {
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

    private val withBass = Project(synthEngine = 2, sampled = SampledPatch(file = "basse.wav", name = "Basse", root = 57f))

    /** The project's note of origin, then the engine's, once [pitch] is written. */
    private fun rootsAfter(pitch: Int): Pair<Float, Float> {
        val vm = open(withBass, "basse.wav")
        assertEquals("both start alike", vm.project.value.sampled.root, sink.root, 0.001f)
        vm.addNote(Note(0, 4 * NoteClip.TICKS_PER_STEP, pitch))
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500))
        return vm.project.value.sampled.root to sink.root
    }

    @Test
    fun aLowNoteWrittenIsHeardInTheOctaveTheProjectKeeps() {
        val (kept, heard) = rootsAfter(36)
        assertEquals("note of origin the engine plays with", kept, heard, 0.001f)
    }

    @Test
    fun control_aNoteInTheMiddleLeavesBothAlone() {
        val (kept, heard) = rootsAfter(60)
        assertEquals(57f, kept, 0.001f)
        assertEquals(kept, heard, 0.001f)
    }

    /** A sampled layer moved by the notes written: the engine follows too. */
    @Test
    fun aLayersOctaveIsHeardAsTheProjectKeepsIt() {
        val sound = LayerSound(engine = InstrumentTrack.ENGINE_SAMPLED, sampled = SampledPatch(file = "basse.wav", name = "Basse", root = 57f))
        val base = Project().addTrack("Deux")!!
        val vm = open(base.withTrack(base.track(1).copy(layers = listOf(TrackLayer(sound)))), "basse.wav")
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1000))
        assertTrue("the layer's root was never sent: ${sink.roots.filterKeys { it and 0xFFFF == 0 }} ${vm.project.value.track(1).layers.map { it.sound.engine to it.sound.sampled }}", 57f in sink.roots.values)
        val number = sink.roots.entries.filter { it.value == 57f }.map { it.key }
        vm.selectTrack(1)
        vm.addNote(Note(0, 4 * NoteClip.TICKS_PER_STEP, 36))
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500))
        val moved: Float = vm.project.value.track(1).layers[0].sound.sampled.root
        assertTrue("the project moved it: $moved", moved < 57f)
        assertTrue("the engine plays with ${number.map { sink.roots[it] }}", number.any { sink.roots[it] == moved })
    }

    /** Page Live: another track's low notes copied into a part neither shown nor heard; the engine follows all the same. */
    @Test
    fun aLowCellCopiedElsewhereIsHeardInTheOctaveTheProjectKeeps() {
        val two = withBass.addTrack("Deux")!!
        val vm = open(two.withTrack(two.track(1).copy(notes = NoteClip(16, listOf(Note(0, 96, 36))))), "basse.wav")
        assertEquals("both start alike", vm.project.value.sampled.root, sink.root, 0.001f)
        assertTrue("copied: ${vm.notice.value}", vm.copyCell("inst:1", 0, "inst:0", 1))
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(300))
        assertTrue("the project moved it: ${vm.project.value.sampled.root}", vm.project.value.sampled.root < 57f)
        assertEquals("note of origin the engine plays with", vm.project.value.sampled.root, sink.root, 0.001f)
    }

    private val chords = NoteClip(16, listOf(60, 64, 67).map { Note(0, 96, it) })

    /** The glide given to an 808 put on a track whose chords are in part A, part B (empty) being shown or not. */
    private fun glideWith(notes: NoteClip, inPartB: Boolean): Float {
        val vm = open(Project(synthNotes = notes, sampled = SampledPatch(root = 57f)))
        if (inPartB) {
            vm.duplicateScene()
            vm.replaceNoteClip(NoteClip(16, emptyList()), null)
            assertEquals("part A keeps its notes", notes.notes.size, vm.project.value.allScenes[0].synthNotes.notes.size)
        }
        assertTrue(vm.useAsTrackSound(tone, "Grave", "808"))
        waitUntil("the sound never came") { vm.project.value.sampled.file != null }
        return vm.project.value.sampled.glide
    }

    @Test
    fun an808ChosenInAnEmptyPartKeepsTheChordsOfTheOther() = assertEquals("glide", 0f, glideWith(chords, true), 0.001f)

    @Test
    fun control_an808ChosenOverTheChordsKeepsThem() = assertEquals("glide", 0f, glideWith(chords, false), 0.001f)

    @Test
    fun control_an808WithoutChordsAnywhereGlides() = assertEquals("glide", SampledPatch.SLIDE, glideWith(NoteClip(16, emptyList()), true), 0.001f)

    private companion object {
        const val MARK = "C18t82OctaveTest"
        const val SAMPLE_PARAM = 65
    }
}
