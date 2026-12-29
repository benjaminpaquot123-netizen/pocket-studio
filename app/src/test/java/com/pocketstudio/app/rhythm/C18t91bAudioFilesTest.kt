package com.pocketstudio.app.rhythm

import android.app.Application
import android.media.AudioFormat
import android.media.MediaFormat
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
import com.pocketstudio.model.MidiFile
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowMediaCodec
import org.robolectric.shadows.ShadowMediaExtractor
import org.robolectric.shadows.util.DataSource

/** Lot C18T-91B: audio tracks, frozen tracks, MIDI files, banks. */
@RunWith(RobolectricTestRunner::class)
class C18t91bAudioFilesTest {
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

    private fun withClip(clip: AudioClip, base: Project = Project()): Project {
        val p = base.addAudioTrack("Voix")!!
        val t = p.audioTracks.last()
        return p.withAudioTrack(t.copy(clip = clip))
    }

    private val clip = AudioClip("a.wav", "Voix", 1.0, loopSteps = 16, bpm = 120.0)

    /** A second of sound in a file the decoder can read. */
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

    private fun midiFile(content: ByteArray): Uri = Uri.fromFile(File(app.cacheDir, "c18.mid").apply { writeBytes(content) })

    /** « Fichier son » in place of a « Tout le morceau » clip starting at bar 9: the new one plays there too. */
    @Test
    fun aFileInPlaceOfASongClipKeepsItsPlace() {
        val song = Project(song = List(4) { SongPart(0) })
        val vm = open(withClip(clip.copy(song = true, start = 128), song), "a.wav")
        vm.importAudio(vm.project.value.audioTracks[0].id, soundFile())
        waitUntil("the file never landed: ${vm.sampleTask.value}") { vm.project.value.audioTracks[0].clip?.file != "a.wav" }
        val now = vm.project.value.audioTracks[0].clip!!
        assertEquals("song, start", true to 128, now.song to now.start)
    }

    /** A MIDI file that cannot be read, chosen on the MIDI page: said where one is. */
    @Test
    fun aBrokenMidiFileIsSaidOnAnyPage() {
        val vm = open(Project())
        vm.importMidi(midiFile("nothing of a midi file".toByteArray()))
        waitUntil("never answered") { vm.transcription.value is SampleTask.Failed }
        assertNotNull("only the notes page's own card says it", vm.notice.value)
    }

    private companion object {
        const val MARK = "C18 audio"
    }

    /** R23: the clip's own settings stay too. */
    @Test
    fun aFileInPlaceOfASongClipKeepsItsSettings() {
        val song = Project(song = List(4) { SongPart(0) })
        val vm = open(withClip(clip.copy(song = true, start = 128, gain = 0.4f, fadeIn = 0.2f, fadeOut = 0.3f), song), "a.wav")
        vm.importAudio(vm.project.value.audioTracks[0].id, soundFile())
        waitUntil("the file never landed: ${vm.sampleTask.value}") { vm.project.value.audioTracks[0].clip?.file != "a.wav" }
        val now = vm.project.value.audioTracks[0].clip!!
        assertEquals("gain, fades", listOf(0.4f, 0.2f, 0.3f), listOf(now.gain, now.fadeIn, now.fadeOut))
    }

    /** S25: « Pendant « Écoute des notes… », j'importe un fichier MIDI : l'écoute se voit toujours. » */
    @Test
    fun aMidiFileImportedWhileListeningLeavesTheListeningShown() {
        for (content in listOf(MidiFile.export(Project(synthNotes = NoteClip(notes = listOf(Note(0, 4, 60)))), song = false), "nothing of a midi file".toByteArray())) {
            val vm = open(Project())
            val f = RhythmViewModel::class.java.getDeclaredField("_transcription").apply { isAccessible = true }
            val listening = SampleTask.Busy("Écoute des notes…")
            @Suppress("UNCHECKED_CAST")
            (f.get(vm) as MutableStateFlow<SampleTask>).value = listening
            vm.dismissNotice()
            vm.importMidi(midiFile(content))
            waitUntil("never answered") { vm.project.value.synthNotes.notes.isNotEmpty() || vm.notice.value != null || vm.transcription.value != listening }
            pass(200)
            assertEquals(listening, vm.transcription.value)
        }
    }
}
