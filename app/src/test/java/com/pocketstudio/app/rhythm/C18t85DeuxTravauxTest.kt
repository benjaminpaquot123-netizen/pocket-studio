package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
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
import java.util.Collections

/**
 * C18-rythme, two long jobs at once: the second one, or its message, is lost.
 * Red before the lot's repair: each test says what the user should get. The `control_` tests are green.
 */
@RunWith(RobolectricTestRunner::class)
class C18t85DeuxTravauxTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult = ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray =
            FloatArray(2 * 4800) { 0.1f * kotlin.math.sin(it * 0.05f) }
        override fun exportDestroy(target: Long) = Unit
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long) = repeat((ms / 50).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        Thread.sleep(10)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle(50)
        }
    }

    private val read: MutableList<String> = Collections.synchronizedList(mutableListOf())

    private fun open(p: Project): RhythmViewModel {
        val id = "c18d-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = Sink()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id && vm.multiLoading.value.isEmpty() }
        return vm
    }

    /** A broken .zip opened as a pack, [freezing]: a track being frozen meanwhile. What is left to read at the end. */
    private fun afterABrokenPack(freezing: Boolean): String {
        val vm = open(Project(synthNotes = NoteClip(notes = listOf(Note(0, 96, 60))), song = listOf(SongPart(0))))
        val zip = File(app.cacheDir, "c18-broken.zip").apply { writeBytes(ByteArray(64) { 7 }) }
        // The freeze waits for an instrument being read.
        if (freezing) vm.holdMultiLoading("piano-test")
        vm.importZip(android.net.Uri.fromFile(zip))
        if (freezing) vm.freezeTrack(0)
        waitUntil("the import never failed: ${vm.sampleTask.value}") { vm.sampleTask.value is SampleTask.Failed }
        if (freezing) {
            assertEquals("the freeze goes on", 0, vm.freezing.value)
            vm.holdMultiLoading(null)
            waitUntil("never frozen") { vm.freezing.value == null && Freeze.isFrozen(vm.project.value, 0) }
        }
        idle(500)
        return ((vm.sampleTask.value as? SampleTask.Failed)?.message ?: vm.notice.value).orEmpty()
    }

    @Test
    fun theFailureOfAPackIsStillSaidAfterAFreezeEnds() {
        val said = afterABrokenPack(freezing = true)
        assertTrue("nothing says the pack failed: « $said »", said.contains("zip"))
    }

    @Test
    fun theFailureOfAPackIsStillSaidAfterALaterFreeze() {
        val vm = open(Project(synthNotes = NoteClip(notes = listOf(Note(0, 96, 60))), song = listOf(SongPart(0))))
        val zip = File(app.cacheDir, "c18-broken.zip").apply { writeBytes(ByteArray(64) { 7 }) }
        vm.importZip(android.net.Uri.fromFile(zip))
        waitUntil("the import never failed: ${vm.sampleTask.value}") { vm.sampleTask.value is SampleTask.Failed }
        vm.freezeTrack(0)
        waitUntil("never frozen") { vm.freezing.value == null && Freeze.isFrozen(vm.project.value, 0) }
        idle(500)
        val said = ((vm.sampleTask.value as? SampleTask.Failed)?.message ?: vm.notice.value).orEmpty()
        assertTrue("nothing says the pack failed: « $said »", said.contains("zip"))
    }

    @Test
    fun control_theFailureOfAPackIsSaid() {
        val said = afterABrokenPack(freezing = false)
        assertTrue("« $said »", said.contains("zip"))
    }

    // --- S16: a freeze either freezes or says why not

    private val melody = Project(synthNotes = NoteClip(notes = listOf(Note(0, 96, 60))), song = listOf(SongPart(0)))

    /** [act] done while the freeze of the first track waits; what is said once it is over. */
    private fun changedMeanwhile(act: (RhythmViewModel) -> Unit): String {
        val vm = open(melody)
        vm.holdMultiLoading("piano-test")
        vm.freezeTrack(0)
        assertEquals("the freeze waits", 0, vm.freezing.value)
        act(vm)
        vm.holdMultiLoading(null)
        waitUntil("the freeze never ended") { vm.freezing.value == null }
        idle(500)
        assertTrue("not frozen", !Freeze.isFrozen(vm.project.value, 0))
        return ((vm.sampleTask.value as? SampleTask.Failed)?.message ?: vm.notice.value).orEmpty()
    }

    @Test
    fun aFreezeWithNoAudioTrackLeftAtItsEndSaysSo() {
        val said = changedMeanwhile { vm -> repeat(AudioTrack.MAX) { vm.addAudioTrack() }; assertEquals(AudioTrack.MAX, vm.project.value.audioTracks.size) }
        assertTrue("« $said »", said.contains("Les huit pistes audio sont prises"))
    }

    @Test
    fun aFreezeWhoseSongWentAwaySaysSo() {
        val said = changedMeanwhile { vm -> vm.removeSongPart(0); assertTrue(vm.project.value.song.isEmpty()) }
        assertTrue("« $said »", said.contains("il faut un morceau"))
    }

    @Test
    fun aFreezeWithoutTheAudioEngineSaysSo() {
        val vm = open(melody)
        NativeEngine.sink = null
        vm.freezeTrack(0)
        idle(200)
        val said = vm.notice.value.orEmpty()
        assertTrue("« $said »", said.contains("moteur audio"))
    }

    @Test
    fun aSecondFreezeDuringTheFirstSaysWhy() {
        val vm = open(melody.addTrack("Lead")!!)
        vm.holdMultiLoading("piano-test")
        vm.freezeTrack(0)
        vm.freezeTrack(1)
        idle(200)
        val said = vm.notice.value.orEmpty()
        vm.holdMultiLoading(null)
        waitUntil("never frozen") { vm.freezing.value == null && Freeze.isFrozen(vm.project.value, 0) }
        assertTrue("« $said »", said.startsWith("Gel en cours"))
    }
}
