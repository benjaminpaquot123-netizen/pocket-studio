package com.pocketstudio.app.rhythm

import android.app.Application
import android.media.AudioFormat
import android.media.MediaFormat
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchMic
import com.pocketstudio.app.library.PackStore
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.Freeze
import com.pocketstudio.model.MidiFile
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.PackSound
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.track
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
import org.robolectric.shadows.ShadowToast
import org.robolectric.shadows.util.DataSource
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * C18T-DOUTES, the suspicions S01 to S26 of the hunt n° 18 about sounds, takes and files. One test a suspicion (named
 * after it), red when the defect is there; `control…` shows the same gesture going well where nothing is in the way.
 */
@RunWith(RobolectricTestRunner::class)
class C18tDoutesSonsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        private var next = 1L
        @Volatile var clock = 0
        @Volatile var mark = 0
        /** The phone's memory is full: a sound handed to the engine does not fit. */
        @Volatile var full = false
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long {
            if (full) throw OutOfMemoryError("bench: no memory left")
            return next++
        }
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(
            target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int,
        ): ExportResult = ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(2 * 4800) { 0.1f * kotlin.math.sin(it * 0.05f) }
        override fun exportDestroy(target: Long) = Unit
        override fun transportStep(): Int = clock
        override fun transportPosition(): Double = clock.toDouble()
        override fun songMarkStep(): Int = mark
        override fun sceneSwaps(): Int = 0
    }

    private val sink = Sink()
    private var latch: CountDownLatch? = null

    @After
    fun tearDown() {
        latch?.countDown()
        BenchMic.unplug()
        NativeEngine.sink = null
        ShadowMediaCodec.clearCodecs()
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long) = repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(10) }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle(50)
        }
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "c18d-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id && vm.multiLoading.value.isEmpty() }
        return vm
    }

    private val tone = Pcm(FloatArray(48_000) { 0.4f * kotlin.math.sin(it * 0.03f) }, 1, 48_000)

    /** Every word the app has for the user about it. */
    private fun RhythmViewModel.said(): String? = notice.value ?: (sampleTask.value as? SampleTask.Failed)?.message
        ?: ShadowToast.getTextOfLatestToast()

    private val passThrough = ShadowMediaCodec.CodecConfig.Codec { input, output ->
        latch?.await(30, TimeUnit.SECONDS)
        val n = minOf(input.remaining(), output.remaining())
        output.put(input.duplicate().also { it.limit(it.position() + n) })
        input.position(input.position() + n)
    }

    /** A file the phone can read: a half second tone. */
    private fun readable(file: File): Uri {
        file.parentFile!!.mkdirs()
        file.writeBytes(ByteArray(64) { it.toByte() })
        ShadowMediaCodec.addDecoder(MediaFormat.MIMETYPE_AUDIO_VORBIS, ShadowMediaCodec.CodecConfig(64 * 1024, 64 * 1024, passThrough))
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_VORBIS, 48_000, 2).apply {
            setLong(MediaFormat.KEY_DURATION, 500_000L)
            setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_8BIT)
        }
        val data = ByteArray(48_000) { (128 + 60 * kotlin.math.sin(it / 2 * 0.06)).toInt().toByte() }
        ShadowMediaExtractor.addTrack(DataSource.toDataSource(app, Uri.fromFile(file), null), format, data)
        return Uri.fromFile(file)
    }

    private fun pack(id: String, vararg kinds: String): PackManifest {
        val m = PackManifest(id = id, name = "Boite $id", sounds = kinds.mapIndexed { i, k -> PackSound("s$i.ogg", k, "Son $i") })
        val dir = File(PackStore.dir(app), id).apply { mkdirs() }
        m.sounds.forEach { readable(File(dir, it.file)) }
        File(dir, "pack.json").writeText(kotlinx.serialization.json.Json.encodeToString(PackManifest.serializer(), m))
        return m
    }

    private fun RhythmViewModel.withPack(m: PackManifest) {
        refreshPacks()
        waitUntil("the pack never showed") { packsOnPhone.value.any { it.id == m.id } }
    }

    private val kinds = arrayOf("kick", "snare", "clap", "hat", "open_hat", "tom", "perc", "ride", "fx")

    // --- S01: « Annuler » beside « Fait : … » ------------------------------------------------

    private fun midi(): Uri {
        val uri = Uri.parse("content://bench/song.mid")
        val bytes = MidiFile.export(Project(synthNotes = NoteClip(notes = listOf(Note(0, 24, 72), Note(48, 24, 76)))), song = false)
        shadowOf(app.contentResolver).registerInputStream(uri, bytes.inputStream())
        return uri
    }

    private fun frozen(): RhythmViewModel {
        val vm = open(Project(synthNotes = NoteClip(notes = listOf(Note(0, 96, 60))), song = listOf(SongPart(0))))
        vm.freezeTrack(0)
        waitUntil("never frozen") { vm.freezing.value == null && Freeze.isFrozen(vm.project.value, 0) }
        assertNotNull(vm.done.value)
        return vm
    }

    @Test
    fun s01_undoBesideDoneUndoesWhatItSays() {
        val vm = frozen()
        vm.importMidi(midi())
        waitUntil("the MIDI file never came") { vm.project.value.synthNotes.notes.any { it.pitch == 76 } }
        if (vm.done.value == null) return  // the line left: nothing to touch
        val line = vm.done.value
        vm.undoDone()
        idle(200)
        assertTrue("« $line · Annuler » took the MIDI file back and left the track frozen", !Freeze.isFrozen(vm.project.value, 0))
    }

    @Test
    fun controlS01_rightAfterItUndoesTheFreeze() {
        val vm = frozen()
        vm.undoDone()
        idle(200)
        assertFalse(Freeze.isFrozen(vm.project.value, 0))
    }

    // --- S02: a kit without every kind ---------------------------------------------------------

    private fun kitOver808(m: PackManifest): RhythmViewModel {
        val vm = open(Project())
        vm.chooseKit("kit808:trap")
        waitUntil("no 808") { vm.project.value.padVoices.isNotEmpty() && vm.sampleTask.value is SampleTask.Idle }
        vm.withPack(m)
        vm.chooseKit("pack:${m.id}")
        waitUntil("the kit never came: ${vm.sampleTask.value}") { vm.project.value.drums.lanes.any { it.sample != null } && vm.sampleTask.value is SampleTask.Idle }
        return vm
    }

    @Test
    fun s02_aKitLeavesNoVoiceOfTheKitBefore() {
        val vm = kitOver808(pack("caisses", "snare"))
        val left = vm.project.value.padVoices.filterKeys { vm.project.value.drums.lanes[it].sample == null }
        assertTrue("« ${vm.done.value} », and the 808 kit still plays on pads ${left.keys.map { it + 1 }}", left.isEmpty())
    }

    @Test
    fun controlS02_aFullPackCoversEveryPad() {
        val vm = kitOver808(pack("complet", *kinds))
        assertTrue(vm.project.value.drums.lanes.all { it.sample != null })
    }

    // --- S04: two audio cells recorded one after the other ----------------------------------------

    private fun cells(two: Boolean): Pair<RhythmViewModel, List<String>> {
        BenchMic.plugIn()
        val vm = open(Project(audioTracks = listOf(AudioTrack(id = 0, name = "Voix"), AudioTrack(id = 1, name = "Voix 2"))))
        val keys = listOf(SongPart.audio(0), SongPart.audio(1))
        vm.recordCell(keys[0], 0)
        waitUntil("the microphone never opened") { BenchMic.opened == 1 }
        idle(1500); sink.clock = 16
        if (two) {
            vm.recordCell(keys[1], 0)
            assertEquals(keys[1], vm.cellRecording.value?.key)
            waitUntil("no second microphone") { BenchMic.opened == 2 }
            idle(1500); sink.clock = 40
        }
        vm.stopCellRecording()
        idle(1500)
        if (vm.transport.value.playing) vm.togglePlay()
        idle(200)
        return vm to keys
    }

    private fun micStillRuns(): Boolean {
        val before = BenchMic.delivered
        idle(1000)
        return BenchMic.delivered > before
    }

    @Test
    fun s04_theSecondCellTouchedAgainStopsItsMicrophone() {
        val (vm, _) = cells(two = true)
        assertFalse("nothing records on screen (${vm.cellRecording.value}) and the microphone still listens", micStillRuns())
    }

    @Test
    fun controlS04_oneCellAloneStopsItsMicrophone() {
        val (vm, _) = cells(two = false)
        assertEquals(null, vm.cellRecording.value)
        assertFalse(micStillRuns())
    }

    // --- S06: a take in a full clip ------------------------------------------------------------------

    private fun takeIn(count: Int): Pair<Note, RhythmViewModel> {
        val notes = List(count) { Note((it / 8) * 6, 6, 48 + it % 8) }
        val vm = open(Project(synthNotes = NoteClip(steps = 64, notes = notes)))
        assertEquals(count, vm.project.value.synthNotes.notes.size)
        vm.recordPositionForTest = 0.5
        vm.toggleRecord()
        vm.recordNoteOn(80, 0.8f)
        vm.recordPositionForTest = 1.5
        vm.recordNoteOff(80)
        vm.toggleRecord()
        idle(300)
        assertTrue("the note played is written", vm.project.value.synthNotes.notes.any { it.pitch == 80 })
        return notes.last() to vm
    }

    @Test
    fun s06_aNotePlayedInAFullClipLosesNoOtherOrSaysSo() {
        val (last, vm) = takeIn(NoteClip.MAX_NOTES)
        val kept = vm.project.value.synthNotes.notes.any { it.start == last.start && it.pitch == last.pitch }
        assertTrue("the clip's last note went, and nothing says it", kept || vm.said() != null)
    }

    @Test
    fun controlS06_withRoomEveryNoteStays() {
        val (last, vm) = takeIn(NoteClip.MAX_NOTES - 1)
        assertTrue(vm.project.value.synthNotes.notes.any { it.start == last.start && it.pitch == last.pitch })
    }

    // --- S09, S10: a pack whose sounds do not go in ---------------------------------------------------

    /** The project's sounds folder replaced by a file: nothing can be written there (a full or broken storage). */
    private fun loadKitWithoutRoom(): RhythmViewModel {
        val m = pack("plein", *kinds)
        val vm = open(Project())
        vm.withPack(m)
        val dir = File(File(File(app.filesDir, "projects"), CurrentProject.get(app)), "samples")
        dir.deleteRecursively(); dir.parentFile!!.mkdirs(); dir.writeText("x")
        vm.chooseKit("pack:${m.id}")
        waitUntil("neither done nor failed: ${vm.sampleTask.value}") { vm.sampleTask.value !is SampleTask.Busy }
        return vm
    }

    @Test
    fun s09_aKitThatFailsSaysItInPlainWords() {
        val said = (loadKitWithoutRoom().sampleTask.value as SampleTask.Failed).message
        assertFalse("raw words of the system: « $said »", Regex("[A-Za-z]+Exception|/|E[A-Z]{4,}|\\bnull\\b|[Nn]o such|[Nn]ot a").containsMatchIn(said))
    }

    @Test
    fun controlS09_thePackWithItsRoomLoads() {
        val m = pack("va", *kinds)
        val vm = open(Project())
        vm.withPack(m)
        vm.chooseKit("pack:${m.id}")
        waitUntil("never done: ${vm.sampleTask.value}") { vm.done.value != null }
        assertEquals(SampleTask.Idle, vm.sampleTask.value)
    }

    private fun withFullMemory(ask: (RhythmViewModel, PackManifest) -> Unit): RhythmViewModel {
        val m = pack("lourd", *kinds)
        val vm = open(Project())
        vm.withPack(m)
        val before = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { _, _ -> }
        try {
            sink.full = true
            ask(vm, m)
            val until = System.currentTimeMillis() + 15_000
            while (vm.sampleTask.value is SampleTask.Busy && System.currentTimeMillis() < until) {
                try { idle(50) } catch (e: OutOfMemoryError) { break }
            }
        } finally {
            sink.full = false
            Thread.setDefaultUncaughtExceptionHandler(before)
        }
        return vm
    }

    @Test
    fun s10_aKitTooBigForTheMemorySaysSoAndLetsGo() {
        val vm = withFullMemory { v, m -> v.chooseKit("pack:${m.id}") }
        assertTrue("the app falls or waits for ever: ${vm.sampleTask.value}", vm.sampleTask.value is SampleTask.Failed)
    }

    /** One's own file in the same full memory: said, the page free again. */
    @Test
    fun controlS10_anImportedFileInAFullMemorySaysSo() {
        val file = readable(File(app.cacheDir, "import/gros.ogg"))
        val vm = withFullMemory { v, _ -> v.selectPad(0); v.importSample(file) }
        assertTrue("${vm.sampleTask.value}", vm.sampleTask.value is SampleTask.Failed)
    }

    // --- S11: a file imported while something else comes -------------------------------------------------

    private fun importWhile(busy: Boolean): Pair<RhythmViewModel, () -> Unit> {
        val m = pack("lent", *kinds)
        val file = readable(File(app.cacheDir, "import/mien.ogg"))
        val vm = open(Project())
        vm.withPack(m)
        vm.selectPad(0)
        if (busy) {
            latch = CountDownLatch(1)
            vm.chooseKit("pack:${m.id}")
            assertTrue("${vm.sampleTask.value}", vm.sampleTask.value is SampleTask.Busy)
        }
        vm.importSample(file)
        return vm to { latch?.countDown(); Unit }
    }

    @Test
    fun s11_aSoundImportedWhileAKitComesIsKeptOrRefusedAloud() {
        val (vm, go) = importWhile(busy = true)
        val refused = vm.said()
        go()
        waitUntil("never ended ${vm.sampleTask.value}") { vm.sampleTask.value !is SampleTask.Busy && vm.done.value != null }
        idle(2000)
        val name = vm.project.value.drums.lanes[0].sample?.name
        assertTrue("pad 1 has « $name » in place of my file, nothing said", refused != null || name?.contains("mien") == true)
    }

    @Test
    fun controlS11_aloneMyFileIsOnThePad() {
        val (vm, _) = importWhile(busy = false)
        waitUntil("never came: ${vm.sampleTask.value}") { vm.project.value.drums.lanes[0].sample != null }
        idle(1000)
        assertTrue(vm.project.value.drums.lanes[0].sample!!.name!!.contains("mien"))
    }

    // --- S12, S14: « Découper en tranches » --------------------------------------------------------------

    private fun withPad(loaded: Boolean): RhythmViewModel {
        val vm = open(Project())
        val (sample, prepared) = vm.padSamples.add(tone, "Boucle")
        if (loaded) vm.padSamples.register(prepared)
        vm.session.edit { p -> p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(sample = sample) else l })) }
        vm.selectPad(0)
        idle(100)
        return vm
    }

    @Test
    fun s12_cuttingASoundThatCannotPlaySaysWhy() {
        val vm = withPad(loaded = false)
        // The button « Découper en tranches » is only drawn once the sound's picture is there (RhythmScreen « info != null »).
        val button = vm.project.value.drums.lanes[0].sample!!.file in vm.sampleInfo.value
        vm.openSlicer()
        idle(500)
        assertTrue("the button is there and touching it says nothing", !button || vm.said() != null)
    }

    @Test
    fun controlS12_aLoadedSoundOpensTheSlicer() {
        val vm = withPad(loaded = true)
        assertTrue(vm.project.value.drums.lanes[0].sample!!.file in vm.sampleInfo.value)
        vm.openSlicer()
        idle(500)
        assertNotNull(vm.slicer.value)
    }

    @Test
    fun s14_aCutPlacedByHandStaysWhenTheSensitivityMoves() {
        val vm = withPad(loaded = true)
        vm.openSlicer()
        idle(500)
        vm.toggleSliceMarker(0.37f)
        val mine = vm.slicer.value!!.markers.first { kotlin.math.abs(it - 0.37f) < 0.02f }
        vm.setSliceSensitivity(0.8f)
        idle(600)
        assertTrue("my cut went: ${vm.slicer.value!!.markers}", mine in vm.slicer.value!!.markers || vm.said() != null)
    }

    @Test
    fun controlS14_aCutPlacedByHandStaysByItself() {
        val vm = withPad(loaded = true)
        vm.openSlicer()
        idle(500)
        vm.toggleSliceMarker(0.37f)
        idle(600)
        assertTrue(vm.slicer.value!!.markers.any { kotlin.math.abs(it - 0.37f) < 0.02f })
    }

    // --- S16: a freeze that cannot end -------------------------------------------------------------------

    private fun freezeWhile(change: (RhythmViewModel) -> Unit): RhythmViewModel {
        val vm = open(Project(synthNotes = NoteClip(notes = listOf(Note(0, 96, 60))), song = listOf(SongPart(0))))
        vm.holdMultiLoading("piano-test")
        vm.freezeTrack(0)
        assertEquals(0, vm.freezing.value)
        idle(200)
        change(vm)
        vm.holdMultiLoading(null)
        waitUntil("the freeze never ended") { vm.freezing.value == null }
        idle(200)
        return vm
    }

    @Test
    fun s16_aFreezeWithNoRoomLeftSaysSo() {
        val vm = freezeWhile { v -> repeat(AudioTrack.MAX) { v.addAudioTrack() } }
        assertTrue("not frozen and nothing said", Freeze.isFrozen(vm.project.value, 0) || vm.said() != null)
    }

    @Test
    fun controlS16_undisturbedTheTrackFreezes() {
        val vm = freezeWhile { }
        assertTrue(Freeze.isFrozen(vm.project.value, 0) && vm.done.value != null)
    }

    // --- S19: a take too short ------------------------------------------------------------------------------

    private fun shortTake(until: Int, parts: Int = 2, meanwhile: (RhythmViewModel) -> Unit = {}): Pair<RhythmViewModel, Project> {
        val vm = open(Project(song = List(parts) { SongPart(0) }))
        if (parts > 2) vm.setTakeAppend(true)
        vm.togglePlay()
        idle(100)
        val before = vm.project.value
        sink.clock = 5
        vm.togglePerformance()
        sink.clock = 16; sink.mark = 16
        vm.tickPerformance()
        assertTrue("the take runs: ${vm.take.value}", vm.take.value is com.pocketstudio.app.live.TakeUi.Recording)
        vm.liveNoteOn(0, 64, 0.8f)
        sink.clock = 18
        vm.liveNoteOff(0, 64)
        idle(100)
        assertTrue("the note is written", vm.project.value.synthNotes.notes.any { it.pitch == 64 })
        meanwhile(vm)
        sink.clock = until
        vm.togglePerformance()
        idle(300)
        return vm to before
    }

    /** ■ as soon as it can be touched: the take is a whole bar all the same, and ↶ takes it and its note back. */
    @Test
    fun s19_theShortestTakeIsWrittenAndUndone() {
        val (vm, before) = shortTake(until = 18)
        assertTrue("${vm.take.value} ${vm.notice.value}", vm.take.value is com.pocketstudio.app.live.TakeUi.Done)
        vm.undo()
        idle(100)
        assertEquals(before.synthNotes, vm.project.value.synthNotes)
    }

    /** The one way to a take without a part: the song's 128th part laid by hand during a take « à la suite ». */
    @Test
    fun s19_aTakeWithoutAPartLeavesNoNoteOnceAllIsUndone() {
        val (vm, before) = shortTake(until = 40, parts = SongPart.MAX_PARTS - 1) { v ->
            v.session.edit { it.copy(song = it.song + SongPart(0)) }
        }
        assertTrue("${vm.take.value}", vm.take.value is com.pocketstudio.app.live.TakeUi.Ready)
        assertNotNull(vm.notice.value)
        repeat(5) { vm.undo(); idle(50) }
        assertEquals("« ${vm.notice.value} », and no ↶ takes the note back", before.synthNotes, vm.project.value.synthNotes)
    }

    @Test
    fun controlS19_aWholeTakeIsUndoneInOneStep() {
        val (vm, before) = shortTake(until = 80)
        assertTrue("${vm.take.value}", vm.take.value is com.pocketstudio.app.live.TakeUi.Done)
        vm.undo()
        idle(100)
        assertEquals(before.synthNotes, vm.project.value.synthNotes)
    }

    // --- S20: a MIDI file, asked from a track's Notes ---------------------------------------------------

    /** Asked with track [asked] shown (0 the first, 1 the second); [then] the one touched while it is read. */
    private fun midiInto(asked: Int, then: Int = asked): Pair<Project, List<Int>> {
        val vm = open(Project())
        vm.addTrack()
        idle(100)
        val ids = vm.project.value.instrumentTracks.map { it.id }
        assertTrue("two tracks: $ids", ids.size >= 2)
        vm.selectTrack(ids[asked])
        idle(100)
        vm.importMidi(midi())
        if (then != asked) vm.selectTrack(ids[then])
        waitUntil("never came") { vm.project.value.let { p -> ids.any { p.hasTune(it) } } }
        idle(300)
        return vm.project.value to ids
    }

    private fun Project.hasTune(id: Int) = track(id).notes.notes.any { it.pitch == 76 }

    @Test
    fun s20_aMidiFileAskedFromTheSecondTrackGoesOnIt() {
        val (p, ids) = midiInto(asked = 1)
        assertTrue("on ${ids.filter { p.hasTune(it) }} and not on ${ids[1]}, the track shown", p.hasTune(ids[1]))
    }

    /** As the suspicion was worded: changing track while the file is read moves nothing. */
    @Test
    fun s20_changingTrackMeanwhileMovesNothing() {
        val (p, ids) = midiInto(asked = 0, then = 1)
        assertTrue("on ${ids.filter { p.hasTune(it) }}", p.hasTune(ids[0]) && !p.hasTune(ids[1]))
    }

    @Test
    fun controlS20_askedFromTheFirstTrackItGoesThere() {
        val (p, ids) = midiInto(asked = 0)
        assertTrue(p.hasTune(ids[0]) && !p.hasTune(ids[1]))
    }

    // --- S25: a MIDI file while « Lecture du fichier… » ------------------------------------------------------------

    private fun reading(import: Boolean): RhythmViewModel {
        val file = readable(File(app.cacheDir, "import/chant.ogg"))
        val vm = open(Project())
        latch = CountDownLatch(1)
        vm.transcribeFile(file)
        idle(200)
        assertTrue("${vm.transcription.value}", vm.transcription.value is SampleTask.Busy)
        if (import) {
            vm.importMidi(midi())
            waitUntil("never came") { vm.project.value.synthNotes.notes.any { it.pitch == 76 } }
        }
        idle(300)
        return vm
    }

    @Test
    fun s25_theFileBeingReadStillShowsAfterAMidiImport() {
        val vm = reading(import = true)
        assertTrue("still reading, and the screen says ${vm.transcription.value}", vm.transcription.value is SampleTask.Busy)
    }

    @Test
    fun controlS25_theFileBeingReadShows() {
        assertTrue(reading(import = false).transcription.value is SampleTask.Busy)
    }

    // --- S26: a second sound for the track while the first one comes -----------------------------------------------

    private fun trackSounds(two: Boolean): RhythmViewModel {
        val a = readable(File(app.cacheDir, "import/premier.ogg"))
        val b = readable(File(app.cacheDir, "import/second.ogg"))
        val vm = open(Project())
        ShadowToast.reset()
        latch = CountDownLatch(1)
        vm.importTrackSound(a)
        if (two) vm.importTrackSound(b)
        idle(200)
        latch!!.countDown()
        waitUntil("no sound came: ${vm.trackSoundBusy.value}") { vm.project.value.track(0).sampled.file != null && vm.trackSoundBusy.value != RhythmViewModel.BUSY_TRACK_SOUND }
        idle(1500)
        return vm
    }

    @Test
    fun s26_aSecondFileIsTakenOrRefusedAloud() {
        val vm = trackSounds(two = true)
        val name = vm.project.value.track(0).sampled.name
        assertTrue("the track plays « $name », my second file is nowhere and nothing says it", "second" in name || vm.said() != null)
    }

    @Test
    fun controlS26_oneFileAloneIsTaken() {
        assertTrue(trackSounds(two = false).project.value.track(0).sampled.name!!.contains("premier"))
    }

    // --- S22: « Calé au tempo » of a sound too short to be stretched ------------------------------------
    // The recording engine here never stretches (NativeSample.stretched gives null): what the real one answers for a
    // sound under about 60 ms at 124 BPM (measured apart with the app's own Signalsmith library).

    @Test
    fun s22_aSoundTooShortToFitSaysSo() {
        val vm = withPad(loaded = true)
        vm.editPadSample(null) { it.copy(fitBeats = 1) }
        idle(2000)
        assertEquals("the screen reads « Calé au tempo : 1 temps »", 1, vm.project.value.drums.lanes[0].sample!!.fitBeats)
        assertTrue("the fit could not be done and nothing says so", vm.said() != null || vm.done.value != null)
    }

    @Test
    fun controlS22_aFitThatFailsIsKnownToTheApp() {
        val vm = withPad(loaded = true)
        vm.editPadSample(null) { it.copy(fitBeats = 1) }
        idle(2000)
        assertTrue("the journal has it", "Calage au tempo impossible" in com.pocketstudio.app.report.AppLog.dump(200))
    }
}
