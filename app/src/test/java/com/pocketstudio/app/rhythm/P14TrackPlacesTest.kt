package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemDestination
import com.pocketstudio.app.remix.StemSelection
import com.pocketstudio.app.remix.StemSet
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SimpleMelody
import com.pocketstudio.model.TrackKind
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.firstTrackDeleted
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.sin

/** What the P-14 tests share: a project opened from disk, an engine stand-in that holds a song sung from 2, 8 and 14 s. */
abstract class P14Vm {
    protected val app: Application = ApplicationProvider.getApplicationContext()
    protected val store get() = ProjectStore(File(app.filesDir, "projects"))

    protected open class Sink : CommandSink {
        private var next = 100L
        val frames = 48_000L * 20
        /** Every command: target, type, value, a, b. */
        val posted = java.util.Collections.synchronizedList(ArrayList<List<Any>>())

        private fun voice(frame: Long): Float {
            val t = frame / 48_000.0
            return if (listOf(2.0 to 3.5, 8.0 to 10.0, 14.0 to 15.5).any { (a, b) -> t >= a && t < b }) (0.5 * sin(2 * Math.PI * 220 * t)).toFloat() else 0f
        }

        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) { posted += listOf<Any>(target, type, value, a, b) }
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
            return FloatArray(n * 2) { i -> if (stem == 3) voice(start + i / 2) else 0.1f }
        }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { k -> kotlin.math.abs(voice(frames * k / buckets + 37)) }
        override fun stemsStretched(handle: Long, ratio: Double): Long = 9_000L
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    protected open val sink: Sink = Sink()

    @After
    fun tearDownP14() {
        NativeEngine.sink = null
        ClosingSaves.awaitIdleBlocking(15_000)
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    protected fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    protected fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle()
            Thread.sleep(5)
        }
    }

    protected fun open(p: Project = Project()): RhythmViewModel {
        val id = "p14-${System.nanoTime()}"
        store.save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    protected fun withSong(vm: RhythmViewModel): StemSet {
        val dir = StemStore.dirFor(app, "song-p14")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        val set = StemStore.commit(dir, "Ma chanson", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true))
        vm.useSong(set)
        waitUntil("the stems never loaded") { vm.stemOverview.value != null }
        return set
    }

    /** Eight tracks: the first one and seven more. */
    protected fun full(name: String = "Piste"): Project = generateSequence(Project()) { it.addTrack(name) }.last()
}

/**
 * P-14, C18-rythme-137: « J'ai huit pistes et j'efface la première : tous les choix de « + Piste » en ajoutent une. »
 * (and every other way of making a track: my melody, a piece of a song at the keyboard, a voice in notes).
 */
@RunWith(RobolectricTestRunner::class)
class P14TrackPlacesTest : P14Vm() {
    private fun sevenLeft(): RhythmViewModel {
        val vm = open(full())
        assertEquals(8, vm.project.value.instrumentTracks.size)
        vm.deleteTrack(0)
        assertTrue(vm.project.value.firstTrackDeleted)
        vm.dismissNotice()
        return vm
    }

    private fun RhythmViewModel.eightAgain(others: List<com.pocketstudio.model.InstrumentTrack>) {
        assertFalse("refused: ${notice.value}", project.value.firstTrackDeleted)
        assertEquals("the seven others stay as they were", others, project.value.tracks)
        assertEquals("the new track is the one shown", 0, selectedTrack.value)
    }

    @Test
    fun everyKindAddsOneOnceTheFirstOfEightIsDeleted() {
        TrackKind.entries.forEach { kind ->
            val vm = sevenLeft()
            val others = vm.project.value.tracks
            vm.addTrackOf(kind)
            vm.eightAgain(others)
            assertEquals(kind.trackName, vm.project.value.track(0).name)
            vm.undo()
            assertTrue("one « Annuler »", vm.project.value.firstTrackDeleted)
        }
    }

    @Test
    fun aWrittenMelodyAddsOneOnceTheFirstOfEightIsDeleted() {
        val vm = sevenLeft()
        val others = vm.project.value.tracks
        vm.addTrackOf(TrackKind.Melody, write = true)
        vm.eightAgain(others)
        assertTrue("no melody", vm.project.value.track(0).notes.notes.isNotEmpty())
    }

    @Test
    fun myMelodyTakesThePlaceOfTheFirstOfEight() {
        val vm = sevenLeft()
        val others = vm.project.value.tracks
        assertEquals(0, vm.simpleMelodyTrack())
        vm.eightAgain(others)
        assertEquals(SimpleMelody.NAME, vm.project.value.track(0).name)
    }

    /** With a melody in the song, « Ma mélodie » plays its sound, and holds none of its notes. */
    @Test
    fun myMelodyTakesThatPlaceWithTheSoundOfTheSongsMelody() {
        val vm = sevenLeft()
        val song = com.pocketstudio.model.SoundLibrary.SYNTH[5].sound
        vm.session.edit { p -> p.withTrack(p.track(3).copy(name = "Mélodie", synth = song, notes = NoteClip(16, listOf(Note(0, 60, 2))))) }
        val others = vm.project.value.tracks
        assertEquals(0, vm.simpleMelodyTrack())
        vm.eightAgain(others)
        assertEquals(song, vm.project.value.track(0).synth)
        assertTrue(vm.project.value.track(0).notes.notes.isEmpty())
    }

    @Test
    fun aPieceOfASongTakesThePlaceOfTheFirstOfEight() {
        val vm = sevenLeft()
        val set = withSong(vm)
        val others = vm.project.value.tracks
        vm.stemBoard.send(StemSelection(set.id, 3, 2L * 48_000, 3L * 48_000), StemDestination.Instrument)
        waitUntil("the board never finished") { vm.stemBoard.state.value.let { it.busy == null && it.message != null } }
        vm.eightAgain(others)
        assertEquals(vm.stemBoard.state.value.message, 2, vm.project.value.track(0).engine)
        assertTrue(vm.project.value.track(0).sampled.file != null)
    }

    @Test
    fun aVoiceInNotesTakesThePlaceOfTheFirstOfEight() {
        val vm = sevenLeft()
        withSong(vm)
        val others = vm.project.value.tracks
        vm.voiceToNotes()
        waitUntil("the analysis never ended") { vm.sampleTask.value !is SampleTask.Busy }
        idle()
        vm.eightAgain(others)
        assertTrue("no notes", vm.project.value.track(0).notes.notes.isNotEmpty())
        assertEquals(com.pocketstudio.model.SongMatter.VOICE_SOUND, vm.project.value.track(0).synth)
    }

    /** Eight tracks for good: refused as before, in words. */
    @Test
    fun controlEightTracksStayEight() {
        val vm = open(full())
        val before = vm.project.value
        vm.addTrackOf(TrackKind.Melody)
        assertEquals(before, vm.project.value)
        assertTrue(vm.notice.value!!.startsWith("Huit pistes"))
        vm.dismissNotice()
        assertNull(vm.simpleMelodyTrack())
        assertEquals(before, vm.project.value)
    }

    /** Fewer than eight and the first one deleted: its place is taken, as before. */
    @Test
    fun controlWithRoomLeftTheFirstPlaceIsStillTaken() {
        val vm = open(Project().addTrack("Basse")!!)
        vm.deleteTrack(0)
        val others = vm.project.value.tracks
        vm.addTrackOf(TrackKind.Chords)
        vm.eightAgain(others)
        assertEquals("Accords", vm.project.value.track(0).name)
    }
}
