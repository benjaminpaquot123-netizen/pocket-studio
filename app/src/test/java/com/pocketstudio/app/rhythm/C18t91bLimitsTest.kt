package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import com.pocketstudio.model.i18n.tr
import java.io.File
import java.time.Duration
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** Lot C18T-91B: what the app says when it reaches a limit. */
@RunWith(RobolectricTestRunner::class)
class C18t91bLimitsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A separated song of 20 s at 120 BPM: a kick each half second, a bass holding one note for its first [bassSeconds]. */
    private class Sink(val bassSeconds: Double = 2.0) : CommandSink {
        private var next = 100L
        val frames = 48_000L * 20
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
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
        @Synchronized override fun stemsLoad(paths: Array<String>): Long = next++
        override fun stemsFrames(handle: Long): Long = frames
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray {
            val n = maxOf(0L, minOf(count, frames - start)).toInt()
            return FloatArray(n * 2) { i ->
                val t = (start + i / 2) / 48_000.0
                when (stem) {
                    0 -> (t % 0.5).let { u -> (0.8 * sin(2 * PI * 55 * u) * exp(-14 * u)).toFloat() }
                    1 -> if (t < bassSeconds) (0.5 * sin(2 * PI * 55 * t)).toFloat() else 0f
                    else -> 0f
                }
            }
        }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        override fun stemsStretched(handle: Long, ratio: Double): Long = 9_000L
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: () -> String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what(), System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun open(p: Project, sink: CommandSink = Sink()): RhythmViewModel {
        val id = "c18m-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil({ "the project never opened" }) { vm.project.value.name == id }
        return vm
    }

    private fun withSong(vm: RhythmViewModel) {
        val dir = StemStore.dirFor(app, "c18-limit-song")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        vm.useSong(StemStore.commit(dir, "Ma chanson", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true)))
        waitUntil({ "the stems never loaded" }) { vm.stemOverview.value != null }
    }

    private fun midiOf(p: Project, song: Boolean): Uri =
        Uri.fromFile(File(app.cacheDir, "c18-limit.mid").apply { writeBytes(MidiFile.export(p, song = song)) })

    /** Imports what [source] exports in an empty project, and gives back the model once its notes are there. */
    private fun imported(source: Project, song: Boolean): RhythmViewModel {
        val vm = open(Project())
        vm.dismissNotice()
        vm.importMidi(midiOf(source, song))
        waitUntil({ "nothing was imported: ${vm.sampleTask.value}" }) { vm.project.value.synthNotes.notes.isNotEmpty() }
        pass(500)
        return vm
    }

    private fun oneNoteABar(bars: List<Int>) =
        Project(synthNotes = NoteClip(notes = listOf(Note(0, 4, 60))), scenes = listOf(Scene("A")), scene = 0, song = bars.map { SongPart(0, it) }).sanitized()

    /** A MIDI file of 32 bars: the second half is left out, and the user is told. */
    @Test
    fun aMidiFileTooLongSaysWhatWasLeftOut() {
        val vm = imported(oneNoteABar(listOf(16, 16)), song = true)
        assertEquals("the first 16 bars", 16, vm.project.value.synthNotes.notes.size)
        assertTrue("what was left out: ${vm.notice.value}", tr("Notes en trop : %d.", 16) in vm.notice.value.orEmpty())
    }

    /** A MIDI file with nine channels of notes, as the app itself writes: one is left out, and the user is told. */
    @Test
    fun aMidiFileWithTooManyChannelsSaysOneWasLeftOut() {
        var p = Project(synthNotes = NoteClip(notes = listOf(Note(0, 4, 60))))
        repeat(7) { p = p.addTrack("Piste ${it + 2}")!! }
        p = p.copy(
            tracks = p.tracks.map { it.copy(notes = NoteClip(notes = listOf(Note(0, 4, 64)))) },
            acid = p.acid.copy(steps = p.acid.steps.mapIndexed { i, s -> if (i == 0) s.copy(gate = true) else s }),
        ).sanitized()
        val written = MidiFile.read(MidiFile.export(p, song = false)).notes.map { it.channel }.filter { it != 9 }.distinct().size
        assertEquals("channels written by the app", 9, written)
        val vm = imported(p, song = false)
        assertEquals("tracks in the project", 8, vm.project.value.instrumentTracks.size)
        assertTrue("what was left out: ${vm.notice.value}", tr("Canaux sans piste libre : %d.", 1) in vm.notice.value.orEmpty())
    }

    /** T18-04, V2-123: « J'importe un fichier MIDI : un message dit combien de notes sont entrées et sur quelle piste. » (it used to say nothing). */
    @Test
    fun control_aShortMidiFileArrivesWholeAndIsCounted() {
        val vm = imported(oneNoteABar(listOf(2)), song = true)
        assertEquals(2, vm.project.value.synthNotes.notes.size)
        val said = vm.notice.value.orEmpty()
        assertTrue("said: « $said »", "2 notes" in said && tr("Le fichier MIDI n'est pas entré en entier.") !in said)
    }

    /** Part A holds 16 bars (32 s) of a 20 s song: part B starts after its end. */
    private fun answered(scene: Int, act: (RhythmViewModel) -> Unit): Boolean {
        val vm = open(Project(tempoBpm = 120.0, scenes = listOf(Scene("A"), Scene("B")), scene = scene, song = listOf(SongPart(0, 16), SongPart(1, 4))).sanitized())
        withSong(vm)
        vm.dismissNotice()
        pass(300)
        val before = vm.project.value
        val task = vm.sampleTask.value
        act(vm)
        val until = System.currentTimeMillis() + 6_000
        while (System.currentTimeMillis() < until) {
            if (vm.notice.value != null || vm.sampleTask.value != task || vm.project.value != before) return true
            pass(20)
            Thread.sleep(5)
        }
        return false
    }

    /** « Rejouer la basse en notes » and its two sisters on a part placed after the end of the song. */
    @Test
    fun replayingAStemAfterTheEndOfTheSongAnswers() {
        val silent = listOf<Pair<String, (RhythmViewModel) -> Unit>>(
            "basse en notes" to { it.bassToNotes(false) },
            "basse sur la 303" to { it.bassToNotes(true) },
            "voix en notes" to { it.voiceToNotes() },
        ).filterNot { answered(1, it.second) }.map { it.first }
        assertEquals("buttons that do nothing at all", emptyList<String>(), silent)
    }

    @Test
    fun control_replayingAStemInsideTheSongAnswers() {
        assertTrue(answered(0) { it.bassToNotes(false) })
    }

    /** The Remix start moved to [bar] of a 20 s song at 120 BPM, then [act]: whether anything at all was said. */
    private fun answeredFrom(bar: Int, act: (RhythmViewModel) -> Unit) = answered(0) { vm ->
        vm.setRemixStartBar(bar)
        val before = vm.project.value
        val task = vm.sampleTask.value
        val notice = vm.notice.value
        act(vm)
        val until = System.currentTimeMillis() + 4_000
        while (System.currentTimeMillis() < until && vm.sampleTask.value == task && vm.notice.value == notice && vm.project.value == before) { pass(20); Thread.sleep(5) }
        kitAnswer = vm.sampleTask.value != task || vm.notice.value != notice || vm.project.value != before
    }.let { kitAnswer }

    private var kitAnswer = false

    /** Remix starting after the end of the song, « Faire un kit avec la batterie »: something is said, as « Mettre la voix sur les pads » does. */
    @Test
    fun aKitFromAfterTheEndOfTheSongAnswers() {
        assertTrue("the button does nothing at all", answeredFrom(500) { it.drumsToKit() })
    }

    /** Controls: the voice speaks from the same place, and the kit starts from inside the song. */
    @Test
    fun control_theVoiceSpeaksAndTheKitStartsInsideTheSong() {
        assertTrue("the voice speaks", answeredFrom(500) { it.splitVoice() })
        assertTrue("the kit starts", answeredFrom(0) { it.drumsToKit() })
    }

    /** 178: « → Live » in a song of three beats a bar: two bars are six beats, not eight. */
    @Test
    fun twoBarsToLiveInThreeFourLastSixBeats() {
        val vm = open(Project(tempoBpm = 120.0, beatsPerBar = 3).sanitized())
        withSong(vm)
        vm.stemToLive(0, 2)
        waitUntil({ "the loop never landed: ${vm.sampleTask.value}" }) { vm.project.value.live.clips.any { it != null } }
        val pad = vm.project.value.live.clips.firstNotNullOf { it }
        assertEquals("beats", 6, pad.beats)
        assertEquals("seconds of sound", 3.0, vm.padSamples.read(pad.file).let { it.data.size / it.channels / 48_000.0 }, 0.01)
    }

    /** 178: a piece of the song put on a live pad from the stem board, three beats a bar. */
    @Test
    fun aPieceOnALivePadInThreeFourLoopsOnWholeBars() {
        val vm = open(Project(tempoBpm = 120.0, beatsPerBar = 3).sanitized())
        val beats = listOf(120.0, 0.0).map { bpm ->
            kotlinx.coroutines.runBlocking(kotlinx.coroutines.Dispatchers.IO) {
                vm.stemBoardHost.putOnLivePad(Pcm(FloatArray(3 * 48_000 * 2) { 0.2f }, 2, 48_000), "Voix", 0, bpm)
            }
            vm.project.value.live.at(0)!!.beats
        }
        assertEquals("six beats, at the song's tempo and at the project's", listOf(6, 6), beats)
    }
}
