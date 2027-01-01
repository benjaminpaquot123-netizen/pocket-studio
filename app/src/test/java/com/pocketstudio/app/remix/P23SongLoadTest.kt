package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongImport
import com.pocketstudio.model.remixSteps
import com.pocketstudio.model.SongPlace
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** P-23: what a separated song does to the project that takes it, and the words that go with it (the real RhythmViewModel). */
@RunWith(RobolectricTestRunner::class)
class P23SongLoadTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** An engine stand-in holding a 20 s song; [cells] = the live Remix cells installed (index, sample). */
    private class Sink : CommandSink {
        private var next = 100L
        val frames = 48_000L * 20
        val cells = ArrayList<Pair<Int, Long>>()
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        @Synchronized override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (kind == CommandSink.Install.RemixCell && target == 0L) cells += (index and 0xFF) to sample
        }
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        /** The folder whose files cannot be read. */
        @Volatile var unreadable: String? = null
        @Synchronized override fun stemsLoad(paths: Array<String>): Long = if (unreadable?.let { paths.first().startsWith(it) } == true) 0L else next++
        override fun stemsFrames(handle: Long): Long = frames
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray =
            FloatArray(maxOf(0L, minOf(count, frames - start)).toInt() * 2) { 0.3f }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        override fun stemsStretched(handle: Long, ratio: Double): Long = 9_000L
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
        @Synchronized fun installs(cell: Int) = cells.filter { it.first == cell && it.second != 0L }.size
    }

    private val sink = Sink()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(times: Int) = repeat(times) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        Thread.sleep(5)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            idle(1)
        }
    }

    private fun song(id: String, name: String, info: SongInfo = SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true)): StemSet {
        val dir = StemStore.dirFor(app, id)
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, name, 20.0, info)
    }

    /** Two bricks at 120 BPM, in [beats] beats a bar; no song yet. */
    private fun open(beats: Int = 4): RhythmViewModel {
        val id = "p23-${System.nanoTime()}"
        val drums = DrumPattern(steps = 4 * beats).toggle(0, 0).toggle(2, 4)
        ProjectStore(File(app.filesDir, "projects")).save(
            id, Project(name = id, tempoBpm = 120.0, beatsPerBar = beats, drums = drums, scenes = listOf(Scene("A", drums), Scene("B", drums)), scene = 0).sanitized(),
        )
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project opened") { vm.project.value.name == id }
        return vm
    }

    private fun openWithSong(info: SongInfo = SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true)): RhythmViewModel {
        val vm = open()
        vm.useSong(song("song-p23", "Ma chanson", info))
        waitUntil("the stems loaded") { vm.stemOverview.value != null }
        return vm
    }

    /** C18-remix-187: « En 3/4, quand je prends 8 mesures d'une chanson, mon morceau fait 8 mesures et la chanson les remplit. » */
    @Test
    fun eightBarsInThreeFourAreEightBarsOfMine() {
        val vm = open(beats = 3)
        val set = StemSet(File(app.filesDir, "stems/passage"), "Ma chanson", 200.0, 1L, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 5, minor = true))
        vm.useSong(set, null, SongImport(takeTempo = true, setKey = true, place = SongPlace.Passage, fromBar = 8, bars = 8))
        val p = vm.project.value
        assertEquals("the project's bars made for the passage", 8, p.song.single().bars)
        // Eight bars of three beats, at 120 BPM: twelve seconds of the song, from its 24th beat.
        assertEquals("the song's steps played", 8L * p.stepsPerBar, p.remixSteps().toLong())
    }

    /** C18-remix-191: « Tempo de la chanson inconnu : je choisis le départ ou on me dit que c'est impossible. » */
    @Test
    fun theStartOfASongWithNoTempoIsRefusedWithWords() {
        val vm = openWithSong(SongInfo(bpm = 0.0, firstBeat = 0.0, root = 9, minor = true))
        vm.dismissNotice()
        vm.setRemixStartAt(0.5f)
        assertEquals("nothing moved", 0, vm.project.value.remix.startBar)
        assertEquals("Le tempo de cette chanson est inconnu : impossible de choisir la mesure de départ, elle part de son début.", vm.notice.value)
    }

    /** V2-217: « Je touche « Retirer du morceau » : un message dit que la chanson est retirée, reste dans Remix, et qu'« Annuler » la remet. » */
    @Test
    fun theSongTakenOutSaysWhereItStaysAndHowItComesBack() {
        val vm = openWithSong()
        vm.dismissNotice()
        vm.clearRemix()
        assertEquals("the song left the project", null, vm.project.value.remix.setId)
        assertEquals("« Ma chanson » est retirée du morceau. Elle reste dans Remix ; « Annuler » la remet.", vm.notice.value)
        vm.undo()
        assertEquals("« Annuler » puts it back", "song-p23", vm.project.value.remix.setId)
        waitUntil("its stems loaded again") { vm.stemOverview.value != null }
    }

    /** C18-remix-54: « Le message de calage s'en va dès qu'il n'y a plus rien à caler. » */
    @Test
    fun theFittingMessageGoesAtOnceWhenTheTempoIsTooFar() {
        val vm = openWithSong()
        vm.setRemixFollowTempo(true)
        vm.setTempo(105.0)
        assertTrue("a fit starts", vm.remixStretching.value)
        vm.setTempo(300.0)
        assertFalse("« Calage de la chanson au tempo… » is still there, past what can be fitted", vm.remixStretching.value)
    }

    /** C18-remix-54: back at the song's own tempo, nothing is left to fit. */
    @Test
    fun theFittingMessageGoesAtTheSongsOwnTempo() {
        val vm = openWithSong()
        vm.setRemixFollowTempo(true)
        vm.setTempo(105.0)
        assertTrue("a fit starts", vm.remixStretching.value)
        vm.setTempo(120.0)
        idle(40)
        assertFalse("the message stays with nothing left to fit", vm.remixStretching.value)
    }

    /** C18-remix-143: « La chanson que je choisis se charge, même si celle d'avant était abîmée. » */
    @Test
    fun theSongChosenLoadsThoughTheOneBeforeIsDamaged() {
        val vm = open()
        val broken = song("song-broken", "Abîmée")
        sink.unreadable = broken.dir.path
        vm.useSong(broken)
        vm.useSong(song("song-good", "Bonne"))
        waitUntil("the song chosen loaded") { vm.stemOverview.value != null }
        assertEquals("song-good", vm.project.value.remix.setId)
    }
}
