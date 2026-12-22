package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import android.media.MediaFormat
import android.net.Uri
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Freeze
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowMediaCodec
import org.robolectric.shadows.ShadowMediaExtractor
import org.robolectric.shadows.util.DataSource
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.time.Duration
import kotlin.math.PI
import kotlin.math.sin

/** CHERCHE-18, zone remix (recording): a sound of the phone or a generated one, put on an audio track that holds takes, or a
 * frozen instrument. Red on the frozen code; the controls (« Nouvelle prise ») are green. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixSonSurPisteTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))
    private val screens = com.pocketstudio.app.TestScreens()

    /** A phone's engine as far as a microphone take reads it. */
    private class MicEngine : CommandSink {
        /** How many notes the first instrument was last given to play. */
        @Volatile var firstNotes = -1
        private var next = 1L
        @Volatile private var since = -1L
        @Volatile private var ended = -1L
        @Volatile private var preroll = 0

        private fun frames(): Long = if (ended >= 0) ended else if (since < 0) 0L else (SystemClock.uptimeMillis() - since) * 48L

        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target == 0L && type == CMD_SYNTH_NOTE_COUNT && a shr 16 == 0) firstNotes = a and 0xFFFF
            if (target != 0L || type != CMD_SET_TRANSPORT) return
            if (value > 0f) { since = SystemClock.uptimeMillis(); ended = -1L }
            else {
                if (ended < 0 && since >= 0) ended = frames()
                since = -1L
            }
        }
        override fun micStart(onStart: Boolean, seconds: Int, prerollFrames: Int): Long {
            preroll = prerollFrames
            return 7L
        }
        override fun micStatus(handle: Long): FloatArray = when {
            ended >= 0 -> floatArrayOf(2f, ended.toFloat(), 0.01f)
            since < 0 -> floatArrayOf(0f, 0f, 0f)
            else -> floatArrayOf(1f, frames().toFloat(), 0.2f)
        }
        override fun micFinish(handle: Long): FloatArray =
            FloatArray(preroll + frames().toInt()) { i -> if (i < preroll) 0f else (0.25 * sin(2 * PI * 220.0 * i / 48_000)).toFloat() }
        override fun sceneSwaps(): Int = 0
        override fun playPosition(): Double = if (since < 0) -1.0 else (SystemClock.uptimeMillis() - since) * 8.0 / 1000
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit

        private companion object {
            const val CMD_SET_TRANSPORT = 5
            const val CMD_SYNTH_NOTE_COUNT = 27
        }
    }

    @After
    fun closeScreens() {
        screens.closeAll()
        ShadowMediaCodec.clearCodecs()
        ShadowMediaExtractor.reset()
        NativeEngine.sink = null
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            check(System.currentTimeMillis() < end) { what }
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun RhythmViewModel.audio(id: Int): AudioTrack = project.value.audioTracks.first { it.id == id }

    /** A project of two parts, its part A sung over once: the track's first take, more than two bars long. */
    private fun sung(): Pair<RhythmViewModel, Int> {
        NativeEngine.sink = MicEngine()
        val p = Project(
            name = "Voix",
            scenes = listOf(Scene("A", DrumPattern().toggle(0, 0)), Scene("B", DrumPattern().toggle(0, 4))),
            scene = 0, drums = DrumPattern().toggle(0, 0),
        ).sanitized()
        val id = "mic-" + System.nanoTime()
        store.save(id, p)
        CurrentProject.set(app, id)
        val vm = screens.open { RhythmViewModel(app) }
        until("the project never opened") { vm.project.value.scenes.size == 2 }
        vm.addAudioTrack()
        val track = vm.project.value.audioTracks.last().id
        take(vm, track)
        until("the first take never came: ${vm.notice.value}") { vm.audio(track).clip != null && !vm.takeSaving.value }
        return vm to track
    }

    private fun take(vm: RhythmViewModel, track: Int, during: () -> Unit = {}) {
        vm.recordAudio(track)
        until("the take never recorded") { (vm.audioRecording.value?.seconds ?: 0f) > 1f }
        during()
        until("the take is too short") { (vm.audioRecording.value?.seconds ?: 0f) > 5f }
        vm.stopAudioRecording()
        until("the take was never written") { !vm.takeSaving.value }
        pass(500)
    }

    private fun AudioTrack.files() = takesInOrder().size

    /** Two takes: the second plays, the first is in the takes. */
    private fun two(): Pair<RhythmViewModel, Int> {
        val (vm, id) = sung()
        take(vm, id)
        assertEquals(2, vm.audio(id).files())
        return vm to id
    }

    private fun RhythmViewModel.has(id: Int, take: Int) = audio(id).takesInOrder().any { it.first.take == take }

    /** A sound file of the phone, [seconds] long, as the phone's own decoder would read it. */
    private fun phoneFile(seconds: Int): Uri {
        val file = File(app.cacheDir, "vent.flac").apply { writeBytes(byteArrayOf(1)) }
        val copy = ShadowMediaCodec.CodecConfig.Codec { input, output -> output.put(input) }
        ShadowMediaCodec.addDecoder(MediaFormat.MIMETYPE_AUDIO_FLAC, ShadowMediaCodec.CodecConfig(64 * 1024, 64 * 1024, copy))
        val pcm = ByteBuffer.allocate(48_000 * seconds * 2).order(ByteOrder.LITTLE_ENDIAN)
        repeat(48_000 * seconds) { i -> pcm.putShort((8_000 * sin(2 * PI * 330.0 * i / 48_000)).toInt().toShort()) }
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_FLAC, 48_000, 1)
        ShadowMediaExtractor.addTrack(DataSource.toDataSource(app, Uri.fromFile(file), null), format, pcm.array())
        return Uri.fromFile(file)
    }

    /** « Fichier son » on a track whose second take plays: that take stays in « Prises ». */
    @Test
    fun theTakePlayingStaysInTheTakesUnderASoundFile() {
        val (vm, id) = two()
        val playing = vm.audio(id).clip!!
        val said = vm.notice.value
        vm.importAudio(id, phoneFile(2))
        until("the file never came: ${vm.sampleTask.value}") { vm.audio(id).clip!!.file != playing.file }
        pass(300)
        val takes = vm.audio(id).takesInOrder().map { it.first.file }
        assertTrue("take ${playing.take} still in the takes (${takes.size} left), or said: ${vm.notice.value}", playing.file in takes || vm.notice.value != said)
    }

    @Test
    fun controlTheTakePlayingStaysUnderANewTake() {
        val (vm, id) = two()
        val playing = vm.audio(id).clip!!
        take(vm, id)
        assertTrue(playing.file in vm.audio(id).takesInOrder().map { it.first.file })
        assertEquals(3, vm.audio(id).files())
    }

    /** A song whose first instrument plays one note and is frozen; the id of the audio track with its sound. */
    private fun frozen(): Triple<RhythmViewModel, Int, MicEngine> {
        val engine = MicEngine()
        NativeEngine.sink = engine
        val drums = DrumPattern().toggle(0, 0)
        val notes = NoteClip(16, listOf(Note(0, 96, 60)))
        val p = Project(
            name = "Gel", scenes = listOf(Scene("A", drums, synthNotes = notes)), scene = 0, drums = drums, synthNotes = notes,
            song = listOf(SongPart(0, repeats = 4)),
        ).sanitized()
        val id = "gel-" + System.nanoTime()
        store.save(id, Freeze.frozen(p, 0, "gel.wav", 8.0, "❄ Synthé")!!)
        CurrentProject.set(app, id)
        val vm = screens.open { RhythmViewModel(app) }
        until("the project never opened") { vm.project.value.song.size == 1 && Freeze.audioOf(vm.project.value, 0) != null }
        return Triple(vm, Freeze.audioOf(vm.project.value, 0)!!.id, engine)
    }

    /** The song played from its start: how many notes the engine is given for the first instrument. */
    private fun notesInTheSong(vm: RhythmViewModel, engine: MicEngine): Int {
        engine.firstNotes = -1
        vm.playSongPart(0)
        until("the song's notes never reached the engine") { engine.firstNotes >= 0 }
        pass(300)
        return engine.firstNotes
    }

    private fun wind() = Pcm(FloatArray(96_000) { (0.2 * sin(2 * PI * 330.0 * it / 48_000)).toFloat() }, 1, 48_000)

    /** « Fichier son » on the frozen sound's own track: a wind now plays there, so the synth plays its notes. */
    @Test
    fun aSoundFileOverTheFrozenSoundGivesTheNotesBack() {
        val (vm, track, engine) = frozen()
        vm.importAudio(track, phoneFile(2))
        until("the file never came") { vm.audio(track).clip!!.file != "gel.wav" }
        assertEquals("the synth's note in the song", 1, notesInTheSong(vm, engine))
    }

    /** « Vider la piste », then « Générer un son », « Piste audio ». */
    @Test
    fun aGeneratedSoundOnTheEmptiedTrackDoesNotSilenceTheSynth() {
        val (vm, track, engine) = frozen()
        vm.clearAudioClip(track)
        vm.placeOnAudioTrack(wind(), "Vent")
        until("the sound was never placed") { vm.project.value.audioTracks.any { it.clip?.name == "Vent" } }
        assertEquals("on the emptied track", "Vent", vm.audio(track).clip?.name)
        assertEquals("the synth's note in the song", 1, notesInTheSong(vm, engine))
    }

    @Test
    fun controlFrozenThenEmptiedTheNotesComeBack() {
        val (vm, track, engine) = frozen()
        assertEquals("frozen: its sound plays, not its notes", 0, notesInTheSong(vm, engine))
        vm.stop()
        vm.clearAudioClip(track)
        assertEquals(1, notesInTheSong(vm, engine))
    }

    @Test
    fun controlATakeOverTheFrozenSoundGivesTheNotesBack() {
        val (vm, track, engine) = frozen()
        take(vm, track)
        assertTrue(vm.audio(track).clip!!.file != "gel.wav")
        assertEquals(1, notesInTheSong(vm, engine))
    }

    /** « Enregistrer », then at once (the count-in) the tempo changed: the whole take is sung on the new one. */
    @Test
    fun aTakeSungAfterTheTempoChangedInTheCountInIsNotSaidOutOfTempo() {
        val (vm, id) = sung()
        val before = vm.project.value.tempoBpm
        val first = vm.audio(id).clip!!.file
        vm.recordAudio(id)
        assertTrue("still the count-in", vm.audioRecording.value!!.waiting)
        vm.setSheetTempo(before - 20)
        until("the take is too short") { (vm.audioRecording.value?.seconds ?: 0f) > 5f }
        vm.stopAudioRecording()
        until("the take was never written") { !vm.takeSaving.value && vm.audio(id).clip?.file != first }
        val clip = vm.audio(id).clip!!
        assertTrue("sung at ${vm.project.value.tempoBpm}, said sung at ${clip.bpm}", !clip.tempoDiffers(vm.project.value.tempoBpm))
    }

    @Test
    fun controlATempoChangedAfterTheTakeIsSaid() {
        val (vm, id) = sung()
        assertTrue(!vm.audio(id).clip!!.tempoDiffers(vm.project.value.tempoBpm))
        vm.setSheetTempo(vm.project.value.tempoBpm - 20)
        assertTrue(vm.audio(id).clip!!.tempoDiffers(vm.project.value.tempoBpm))
    }
}
