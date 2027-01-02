package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import android.os.Looper
import android.os.SystemClock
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
import org.robolectric.shadows.ShadowMediaCodec
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** C18T-81 (46, 49, 42): what a frozen track refuses, a microphone never left open. */
@RunWith(RobolectricTestRunner::class)
class C18t81AudioTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A phone's engine as far as a microphone take reads it; the first opening can be held by [gate]. */
    private class Sink : CommandSink {
        private var next = 100L
        @Volatile private var since = -1L
        @Volatile var gate: CountDownLatch? = null
        val opened = java.util.concurrent.CopyOnWriteArrayList<Long>()
        val finished = java.util.concurrent.CopyOnWriteArrayList<Long>()

        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target == 0L && type == 5) since = if (value > 0f) SystemClock.uptimeMillis() else -1L
        }
        override fun micStart(onStart: Boolean, seconds: Int, prerollFrames: Int): Long {
            val handle = synchronized(this) { 7L + opened.size.also { opened += 7L + it } }
            if (handle == 7L) gate?.await(20, TimeUnit.SECONDS)
            return handle
        }
        override fun micStatus(handle: Long): FloatArray = floatArrayOf(0f, 0f, 0f)
        override fun micFinish(handle: Long): FloatArray { finished += handle; return FloatArray(0) }
        override fun sceneSwaps(): Int = 0
        override fun playPosition(): Double = if (since < 0) -1.0 else (SystemClock.uptimeMillis() - since) * 8.0 / 1000
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(2 * 48_000)
        override fun exportDestroy(target: Long) = Unit
    }

    private val sink = Sink()

    @After
    fun tearDown() {
        sink.gate?.countDown()
        // A microphone a defect left open (aTakeCancelledWhileTheMicrophoneOpensClosesIt) must not hold the tests after it.
        sink.opened.forEach { TakeVault.app.discard(it) }
        repeat(10) { pass(50); Thread.sleep(5) }
        NativeEngine.sink = null
        ShadowMediaCodec.clearCodecs()
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun open(p: Project, vararg files: String): RhythmViewModel {
        val id = "c18a-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save(id, p.copy(name = MARK))
        files.forEach { f ->
            val folder = File(store.folder(id), "samples").apply { mkdirs() }
            FloatWav.write(File(folder, f), Pcm(FloatArray(48_000) { kotlin.math.sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000))
        }
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == MARK }
        files.forEach { f -> waitUntil("the sound never loaded") { vm.padSamples.native(f) != null } }
        return vm
    }

    private fun midiFile(content: ByteArray): Uri = Uri.fromFile(File(app.cacheDir, "c18.mid").apply { writeBytes(content) })

    /** ● cancelled while the microphone opens, then ● again: the first microphone is closed. */
    @Test
    fun aTakeCancelledWhileTheMicrophoneOpensClosesIt() {
        val vm = open(Project().addAudioTrack("Voix")!!)
        val id = vm.project.value.audioTracks[0].id
        sink.gate = CountDownLatch(1)
        vm.recordAudio(id)
        waitUntil("the microphone never asked for") { sink.opened.size == 1 }
        vm.cancelAudioRecording()
        vm.recordAudio(id)
        waitUntil("the second microphone never opened") { sink.opened.size == 2 }
        sink.gate!!.countDown()
        repeat(60) { pass(20); Thread.sleep(5) }
        vm.cancelAudioRecording()
        repeat(60) { pass(20); Thread.sleep(5) }
        assertEquals("microphones closed", listOf(7L, 8L), sink.finished.sorted())
    }

    private fun frozen(): Project {
        val p = Project(song = listOf(SongPart(0), SongPart(0)), synthNotes = NoteClip(16, listOf(Note(0, 24, 60))))
        return Freeze.frozen(p, 0, "a.wav", 4.0, "Synthé")!!
    }

    /** « Importer des notes » on a frozen track: refused with the word every other notes tool says. */
    @Test
    fun aMidiFileOnAFrozenTrackIsRefusedLikeTheOtherTools() {
        val vm = open(frozen(), "a.wav")
        val before = vm.project.value.synthNotes.notes
        val bytes = MidiFile.export(Project(synthNotes = NoteClip(16, listOf(Note(48, 24, 72)))), song = false)
        vm.importMidi(midiFile(bytes))
        repeat(60) { pass(20); Thread.sleep(5) }
        assertEquals("the frozen track's notes", before, vm.project.value.synthNotes.notes)
        assertTrue("said: ${vm.notice.value}", vm.notice.value?.contains("Dégeler") == true)
    }

    /** « Audio vers notes » on a frozen track: refused before the microphone, not after the melody was sung. */
    @Test
    fun notesFromAudioOnAFrozenTrackAreRefusedAtOnce() {
        val vm = open(frozen(), "a.wav")
        vm.recordNotes()
        val said = vm.notice.value
        vm.stopNoteRecording()
        assertTrue("the microphone opens, said: $said", said?.contains("Dégeler") == true)
    }

    private companion object {
        const val MARK = "C18 audio"
    }
}
