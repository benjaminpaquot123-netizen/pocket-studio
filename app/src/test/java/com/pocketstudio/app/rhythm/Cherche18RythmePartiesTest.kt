package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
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

/** CHERCHE-18, zone « rythme »: parts, curves, undo and the song's tempo. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmePartiesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Counts the audio clips handed to the engine. */
    private class Sink : CommandSink {
        private var next = 100L
        @Volatile var clips = 0
        @Volatile var tempos = 0
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (kind == CommandSink.Install.AudioClip) clips++
        }
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        @Synchronized override fun stemsLoad(paths: Array<String>): Long = next++
        override fun stemsFrames(handle: Long): Long = 48_000L * 20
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

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun open(p: Project, sink: CommandSink): RhythmViewModel {
        val id = "c18y-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        pass(500)
        return vm
    }

    // --- The song's tempo taken by a project whose loop follows the tempo.

    private fun withLoop(): Pair<RhythmViewModel, Sink> {
        val p = Project(tempoBpm = 120.0, drums = DrumPattern().toggle(0, 0)).addAudioTrack("Boucle")!!
        val loop = AudioClip("loop.wav", "Boucle", seconds = 2.0, loopSteps = 16, bpm = 120.0, fit = true)
        val sink = Sink()
        val vm = open(p.withAudioTrack(p.audioTracks.last().copy(clip = loop)).sanitized(), sink)
        assertTrue("the loop follows the tempo", vm.project.value.audioTracks.last().clip!!.follows)
        sink.clips = 0
        return vm to sink
    }

    /** « Mettre … dans mon projet », the song's tempo taken: the loop goes to the new tempo with the rest. */
    @Test
    fun theSongsTempoTakenMovesTheLoopsToo() {
        val (vm, sink) = withLoop()
        val dir = StemStore.dirFor(app, "c18-tempo").also { it.mkdirs() }
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        val set = StemStore.commit(dir, "Ma chanson", 20.0, SongInfo(bpm = 100.0, firstBeat = 0.0, root = 9, minor = true))
        vm.useSong(set, null, SongImport(takeTempo = true, setKey = false))
        assertEquals(100.0, vm.project.value.tempoBpm, 0.01)
        waitUntil("the stems never loaded") { vm.stemOverview.value != null }
        pass(3_000)
        assertTrue("the loop at the new tempo never reached the engine", sink.clips > 0)
    }

    @Test
    fun control_theTempoTypedMovesTheLoops() {
        val (vm, sink) = withLoop()
        vm.setTempo(100.0)
        pass(3_000)
        assertTrue("the loop at the new tempo", sink.clips > 0)
    }

    // --- « Enregistrer » on the Courbes card.

    private fun recorded(target: AutoTarget, gesture: (RhythmViewModel) -> Unit) {
        val vm = open(Project(tempoBpm = 100.0, drums = DrumPattern().toggle(0, 0)), BenchEngine())
        vm.togglePlay()
        pass(20)
        vm.toggleAutomationRecord()
        pass(800)
        gesture(vm)
        val lanes = vm.project.value.automation
        vm.stop()
        pass(500)
        assertEquals("the curve written by the gesture (notice: ${vm.notice.value})", listOf(target), lanes.map { it.target })
    }

    @Test
    fun aQuickKnobTurnedIsRecorded() = recorded(AutoTarget.macro(2, 0)) { it.setMacro(2, 0, 0.7f) }

    @Test
    fun aSynthKnobTurnedIsRecorded() = recorded(AutoTarget.synth(0, 0)) { it.setSynthParam(0, 0.7f) }

    @Test
    fun control_aPanTurnedIsRecorded() = recorded(AutoTarget(AutoTarget.PAN, 2)) { it.setChannelPan(2, 0.4f) }

    // --- The first track deleted.

    /** Silent in the first part, deleted, another added: the new one is heard in the first part. */
    @Test
    fun theTrackAddedAfterTheFirstIsDeletedIsHeardEverywhere() {
        val p = Project(scenes = listOf(Scene("A"), Scene("B")), song = listOf(SongPart(0, muted = setOf("inst:0")), SongPart(1))).sanitized()
        assertFalse("the first track is silent in part 1", p.song[0].plays("inst:0"))
        val vm = open(p, Sink())
        vm.deleteTrack(0)
        pass(100)
        vm.addTrack()
        pass(100)
        val now = vm.project.value
        assertFalse("a track in the first place", now.firstTrackHidden)
        assertTrue("the new track in part 1", now.song[0].plays("inst:0"))
    }

    // --- A part copied with its passage of the song.

    @Test
    fun aPartCopiedKeepsItsPassage() {
        val vm = open(Project(scenes = listOf(Scene("A")), drums = DrumPattern().toggle(0, 0)).sanitized(), Sink())
        vm.session.edit { it.copy(remix = it.remix.withCell(0, RemixCell(0, "a.wav", "Passage A"))) }
        assertEquals("Passage A", vm.project.value.remix.cell(0)?.name)
        vm.duplicateScene()
        pass(100)
        val now = vm.project.value
        assertTrue("on the copy", now.scenes.size == 2 && now.scene == 1)
        assertTrue("the drums came along", now.drums.lanes[0].hits.isNotEmpty())
        assertEquals("the copy's passage", "Passage A", now.remix.cell(1)?.name)
    }

    // --- « Annulé : … ».

    @Test
    fun theUndoOfACopiedPartDoesNotSayChords() {
        val vm = open(Project(scenes = listOf(Scene("A")), drums = DrumPattern().toggle(0, 0)).sanitized(), Sink())
        vm.duplicateScene()
        pass(100)
        vm.undo()
        pass(100)
        assertEquals("the copy is gone", 1, vm.project.value.scenes.size)
        val said = vm.undoneSaid.orEmpty()
        assertTrue(said, said.startsWith("Annulé"))
        assertFalse(said, "accords" in said)
    }

    @Test
    fun control_theUndoOfAHitSaysTheDrums() {
        val vm = open(Project(scenes = listOf(Scene("A"))).sanitized(), Sink())
        vm.toggleHit(0, 0)
        vm.undo()
        pass(100)
        assertTrue("${vm.undoneSaid}", "batterie" in vm.undoneSaid.orEmpty())
    }

    // --- The first track's column in Live.

    private fun heardAgain(ch: Int, key: String): String {
        val vm = open(Project(drums = DrumPattern().toggle(0, 0)), Sink())
        vm.toggleMute(ch)
        vm.toggleLiveMute(key)
        pass(50)
        return vm.notice.value.orEmpty()
    }

    @Test
    fun theFirstTrackGivenBackIsNamed() = heardAgain(InstrumentTrack.mixerChannel(0), "inst:0").let {
        assertTrue(it, "était coupé" in it)
        assertFalse(it, "inst:0" in it)
    }

    @Test
    fun control_theDrumsGivenBackAreNamed() = heardAgain(0, "drums").let { assertTrue(it, "Batterie" in it) }
}
