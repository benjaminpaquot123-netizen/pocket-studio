package com.pocketstudio.app.rhythm

import android.app.ActivityManager
import android.app.Application
import android.media.AudioFormat
import android.media.MediaFormat
import android.net.Uri
import android.os.Looper
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.instruments.InstrumentLibrary
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowMediaCodec
import org.robolectric.shadows.ShadowMediaExtractor
import org.robolectric.shadows.util.DataSource
import java.io.File
import java.io.RandomAccessFile
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** CHERCHE-18, zone « rythme »: audio tracks, frozen tracks, MIDI files, banks. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeAudioTest {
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

    /** A recorded take, its track then given what [replace] brings; the names left in « Prises ». */
    private fun takesAfter(replace: (RhythmViewModel, Int) -> Unit): List<String> {
        val vm = open(withClip(clip.copy(name = "Voix", take = 1)), "a.wav")
        val id = vm.project.value.audioTracks[0].id
        replace(vm, id)
        waitUntil("the track kept its take") { vm.project.value.audioTracks[0].clip?.file != "a.wav" }
        return vm.project.value.audioTracks[0].otherTakes.map { it.file }
    }

    @Test
    fun aFilePutOverATakeLeavesItInTheTakes() = assertEquals(listOf("a.wav"), takesAfter { vm, id -> vm.importAudio(id, soundFile()) })

    private fun midiFile(content: ByteArray): Uri = Uri.fromFile(File(app.cacheDir, "c18.mid").apply { writeBytes(content) })

    private fun twoParts() = Project().let { p ->
        p.copy(scenes = listOf(Scene("A", p.drums.toggle(0, 0)), Scene("B", p.drums.toggle(1, 4))), scene = 0, drums = p.drums.toggle(0, 0))
    }.sanitized()

    /** « Refaire » bars of a clip of part B while part A plays: part B plays for the take. */
    @Test
    fun redoingBarsWhileAnotherPartPlaysPlaysTheClipsPart() {
        val vm = open(withClip(clip.copy(loopSteps = 32, scene = 1), twoParts()), "a.wav")
        assertEquals("parts", 2, vm.project.value.allScenes.size)
        vm.togglePlay()
        pass(500)
        vm.recordPunch(vm.project.value.audioTracks[0].id, 1, 1)
        // Read at once: this stand-in engine does not say later which part it plays.
        assertNotNull("a take is on", vm.audioRecording.value)
        assertEquals("part for the take", 1, vm.project.value.scene)
        vm.cancelAudioRecording()
    }

    /** The same, music stopped. */
    @Test
    fun control_redoingBarsWithTheMusicStoppedPlaysTheClipsPart() {
        val vm = open(withClip(clip.copy(loopSteps = 32, scene = 1), twoParts()), "a.wav")
        val c0 = vm.project.value
        val dbg = "scenes ${c0.allScenes.size}, clip ${c0.audioTracks[0].clip}, shown ${c0.scene}"
        vm.recordPunch(vm.project.value.audioTracks[0].id, 1, 1)
        assertNotNull("a take is on", vm.audioRecording.value)
        assertEquals(dbg, 1, vm.project.value.scene)
        vm.cancelAudioRecording()
    }

    /** Row A plays; the microphone recorded in the row B cell of [full]'s column: the column its sound landed in. */
    private fun columnOfAMicCell(full: Boolean): Pair<RhythmViewModel, Int> {
        val base = twoParts()
        val vm = if (full) open(withClip(clip.copy(scene = 0), base), "a.wav") else open(base.addAudioTrack("Voix")!!)
        val first = vm.project.value.audioTracks[0].id
        val perStep = 48_000 * 15.0 / vm.project.value.tempoBpm
        val take = FloatArray((38 * perStep).toInt()) { i -> if (i >= (4 * perStep).toInt()) 0.3f * kotlin.math.sin(i * 0.05f) else 0f }
        vm.launchRow(0)
        pass(300)
        vm.cellMicForTest = Pcm(take, 1, 48_000) to 12.0
        vm.recordCell(com.pocketstudio.model.SongPart.audio(first), 1)
        assertNotNull("the cell records", vm.cellRecording.value)
        vm.stopCellRecording()
        waitUntil("the take never reached a cell: ${vm.notice.value}") { vm.project.value.audioTracks.any { it.clip?.scene == 1 } }
        waitUntil("nothing launched") { vm.liveGrid.value?.slots?.any { it.pending == 1 || it.playing == 1 } == true }
        return vm to com.pocketstudio.model.LiveSlots.audio(vm.project.value.audioTracks.first { it.clip?.scene == 1 }.id)
    }

    /** The microphone in the empty cell of a column that has a sound in another row: the take is what is launched. */
    @Test
    fun aMicCellBesideAFullOneLaunchesTheTake() {
        val (vm, slot) = columnOfAMicCell(full = true)
        val s = vm.liveGrid.value!!.slot(slot)
        assertTrue("the take's column $slot: $s, all: ${vm.liveGrid.value!!.slots.map { it.pending }}", s.pending == 1 || s.playing == 1)
        vm.togglePlay()
        vm.cancelAudioRecording()
        repeat(40) { pass(20); Thread.sleep(5) }
    }

    /** The same in a column with no sound yet. */
    @Test
    fun control_aMicCellInAnEmptyColumnLaunchesTheTake() {
        val (vm, slot) = columnOfAMicCell(full = false)
        val s = vm.liveGrid.value!!.slot(slot)
        assertTrue("the take's column $slot: $s", s.pending == 1 || s.playing == 1)
        vm.togglePlay()
        vm.cancelAudioRecording()
        repeat(40) { pass(20); Thread.sleep(5) }
    }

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

    /** « Fichier son » on a frozen instrument's audio track: that sound is not the instrument any more. */
    @Test
    fun aFileOnAFrozenTracksAudioGivesTheInstrumentBack() {
        val vm = open(frozen(), "a.wav")
        val uri = soundFile()
        vm.importAudio(vm.project.value.audioTracks[0].id, uri)
        waitUntil("the file never landed: ${vm.sampleTask.value}") { vm.project.value.audioTracks[0].clip?.file != "a.wav" }
        assertFalse("the instrument is silent, another sound in its place", Freeze.isFrozen(vm.project.value, 0))
    }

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

    /** The volume moved while « Normaliser » works: it stays where it was put. */
    @Test
    fun theVolumeMovedDuringAClipEditStays() {
        val vm = open(withClip(clip), "a.wav")
        val id = vm.project.value.audioTracks[0].id
        vm.normalizeAudio(id)
        vm.setAudioGain(id, 0.25f)
        waitUntil("never normalised") { vm.project.value.audioTracks[0].clip?.file != "a.wav" }
        assertEquals(0.25f, vm.project.value.audioTracks[0].clip!!.gain, 0.001f)
    }

    /** The clip emptied while « Normaliser » works: it does not come back. */
    @Test
    fun aClipEmptiedDuringItsEditStaysEmpty() {
        val vm = open(withClip(clip), "a.wav")
        val id = vm.project.value.audioTracks[0].id
        vm.normalizeAudio(id)
        vm.clearAudioClip(id)
        assertEquals(null, vm.project.value.audioTracks[0].clip)
        repeat(200) { pass(20); Thread.sleep(5) }
        assertEquals("came back", null, vm.project.value.audioTracks[0].clip)
    }

    /** « Importer des notes » on a frozen track: refused with the word every other notes tool says. */
    @Test
    fun aMidiFileOnAFrozenTrackIsRefusedLikeTheOtherTools() {
        val vm = open(frozen(), "a.wav")
        val before = vm.project.value.synthNotes.notes
        val bytes = MidiFile.export(Project(synthNotes = NoteClip(16, listOf(Note(48, 24, 72)))), song = false)
        vm.importMidi(midiFile(bytes))
        repeat(60) { pass(20); Thread.sleep(5) }
        assertTrue("notes replaced without a word: ${vm.project.value.synthNotes.notes}", vm.project.value.synthNotes.notes == before || vm.notice.value != null)
    }

    /** A MIDI file that cannot be read, chosen on the MIDI page: said where one is. */
    @Test
    fun aBrokenMidiFileIsSaidOnAnyPage() {
        val vm = open(Project())
        vm.importMidi(midiFile("nothing of a midi file".toByteArray()))
        waitUntil("never answered") { vm.transcription.value is SampleTask.Failed }
        assertNotNull("only the notes page's own card says it", vm.notice.value)
    }

    /** « Piste par piste »: a frozen track's file has its name, without a number. */
    @Test
    fun aFrozenTracksStemHasItsPlainName() {
        val p = Project(name = "x", song = listOf(SongPart(0)), scenes = listOf(Scene("A"))).sanitized().addTrack("Mélodie", 0)!!
        val t = p.tracks.last()
        val full = Freeze.frozen(p.withTrack(t.copy(notes = NoteClip(16, listOf(Note(0, 24, 60))))), t.id, "a.wav", 4.0, "Mélodie")!!
        val exports = stemExports(full, true)
        assertTrue("files ${exports.map { it.first }}", exports.any { it.first == "mélodie" })
    }

    /** « Audio vers notes » on a frozen track: refused before the microphone, not after the melody was sung. */
    @Test
    fun notesFromAudioOnAFrozenTrackAreRefusedAtOnce() {
        val vm = open(frozen(), "a.wav")
        vm.recordNotes()
        val said = vm.notice.value
        vm.stopNoteRecording()
        assertNotNull("the microphone opens, nothing said", said)
    }

    private fun installed(bank: String): File {
        val b = InstrumentLibrary.bank(bank)
        val f = InstrumentLibrary.file(app, b)
        f.parentFile!!.mkdirs()
        RandomAccessFile(f, "rw").use { it.setLength(b.sizeBytes) }
        assertTrue(InstrumentLibrary.isInstalled(app, b))
        return f
    }

    private fun memory(free: Long) = shadowOf(app.getSystemService(ActivityManager::class.java))
        .setMemoryInfo(ActivityManager.MemoryInfo().apply { totalMem = 4_000_000_000L; availMem = free })

    /** « Pas assez de mémoire », « Réessayer »: the bank on the phone is opened, not downloaded again. */
    @Test
    fun tryingAgainAfterALackOfMemoryDoesNotDownloadAgain() {
        val file = installed("generaluser")
        try {
            val vm = open(Project())
            memory(10_000_000L)
            vm.selectBank("generaluser")
            assertTrue("${vm.library.value}", vm.library.value is LibraryState.Failed)
            vm.downloadLibrary()
            assertFalse("${vm.library.value}", vm.library.value is LibraryState.Downloading)
            vm.cancelLibraryDownload()
        } finally {
            file.delete()
        }
    }

    /** Another bank chosen while one opens: what is shown is the chosen bank's state. */
    @Test
    fun aBankChosenWhileAnotherOpensShowsItsOwnState() {
        val file = installed("generaluser")
        try {
            val vm = open(Project())
            vm.selectBank("generaluser")
            assertEquals(LibraryState.Loading, vm.library.value)
            vm.selectBank("fluidr3")
            waitUntil("never done") { vm.library.value != LibraryState.Loading }
            assertEquals("fluidr3", vm.bankId.value)
            assertEquals("not on the phone", LibraryState.Missing, vm.library.value)
        } finally {
            file.delete()
        }
    }

    /** The bank shown for a track is the one its instrument comes from. */
    @Test
    fun theBankShownIsTheOneTheTrackPlays() {
        val p = Project().addTrack("Deux", 0)!!
        val second = p.tracks.last()
        val vm = open(p.withTrack(second.copy(instrument = InstrumentChoice(0, 0, "Piano", "musescore"))))
        vm.selectTrack(second.id)
        vm.openLibrary()
        assertEquals("musescore", vm.bankId.value)
    }

    private companion object {
        const val MARK = "C18 audio"
    }

    /** « ▶ cette partie » on a part longer than its scene, then this part moved in the song: it still loops. */
    @Test
    fun aLongPartPlayedOnItsOwnStillLoopsOnceItIsMoved() {
        val vm = longPartLooping()
        vm.moveSongPart(1, 0)
        assertEquals("the order of the scenes", listOf(1, 0), vm.project.value.song.map { it.scene })
        assertEquals("the part heard", 1, vm.project.value.song[vm.sessionUi.value.songIndex].scene)
        assertEquals("the part that comes next", 1, vm.sessionUi.value.pending)
        vm.togglePlay()
    }

    /** The same part left where it is: it loops. */
    @Test
    fun control_aLongPartPlayedOnItsOwnLoops() {
        val vm = longPartLooping()
        assertEquals(1, vm.sessionUi.value.songIndex)
        assertEquals(1, vm.sessionUi.value.pending)
        vm.togglePlay()
    }

    private fun longPartLooping(): RhythmViewModel {
        val vm = open(twoParts())
        val bars = vm.project.value.let { it.sceneSteps(0) / it.stepsPerBar }.coerceAtLeast(1)
        vm.session.edit { it.copy(song = listOf(SongPart(0, bars = bars), SongPart(1, bars = bars * 2))) }
        vm.selectScene(1)
        vm.togglePart()
        assertTrue("⟳ Partie", vm.loopPart.value)
        repeat(20) { pass(20) }
        return vm
    }

    /** The loop that set the tempo undone with the general arrow: the banner no longer says the tempo follows it. */
    @Test
    fun theTempoBannerGoesWithTheLoopUndone() {
        val vm = open(Project(name = "Vide"))
        val seconds = 8 * 60.0 / 113
        val tone = com.pocketstudio.app.audio.Pcm(FloatArray((seconds * 48_000).toInt() * 2) { k -> (0.3 * kotlin.math.sin(k / 2 * 0.03)).toFloat() }, 2, 48_000)
        assertTrue(vm.placeOnLivePad(0, tone, "Boucle", known = 113.0))
        waitUntil("the loop never reached the pad") { vm.project.value.live.clips[0] != null }
        assertTrue("the banner is up", vm.tempoSet.value != null)
        vm.undo()
        assertEquals("the tempo is back", 120.0, vm.project.value.tempoBpm, 0.0)
        assertEquals("the loop is gone", null, vm.project.value.live.clips[0])
        assertEquals("the banner", null, vm.tempoSet.value)
    }
}
